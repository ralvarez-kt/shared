package dev.ralva.shared

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyPermanentlyInvalidatedException
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.GeneralSecurityException
import java.security.KeyStore
import javax.crypto.AEADBadTagException
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * Android Keystore AES-GCM envelope encryption shared by Ralva Android clients.
 * Avoids the deprecated `androidx.security:security-crypto` / `EncryptedSharedPreferences`.
 */
public object KeystoreCipher {
    public fun encrypt(
        alias: String,
        plaintext: ByteArray,
    ): String {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateSecretKey(alias))
        val ct = cipher.doFinal(plaintext)
        val ivB64 = Base64.encodeToString(cipher.iv, Base64.NO_WRAP)
        val ctB64 = Base64.encodeToString(ct, Base64.NO_WRAP)
        return "$ivB64$DELIMITER$ctB64"
    }

    /**
     * Decrypts a non-null [encoded] payload produced by [encrypt].
     * Callers must check for absent storage values before calling this method; any failure here
     * throws [KeystoreDecryptionException] rather than silently returning `null`.
     */
    public fun decrypt(
        alias: String,
        encoded: String,
    ): ByteArray {
        val (ivB64, ctB64) = parsePayload(alias, encoded)
        val key =
            loadExistingKey(alias)
                ?: throw KeystoreDecryptionException("Keystore key '$alias' not found")
        return decryptWithKey(alias, key, ivB64, ctB64)
    }

    private fun parsePayload(
        alias: String,
        encoded: String,
    ): Pair<String, String> {
        val parts = encoded.split(DELIMITER, limit = 2)
        if (parts.size != 2) {
            throw KeystoreDecryptionException("Malformed keystore payload for alias '$alias'")
        }
        return parts[0] to parts[1]
    }

    private fun decryptWithKey(
        alias: String,
        key: SecretKey,
        ivB64: String,
        ctB64: String,
    ): ByteArray =
        try {
            val iv = Base64.decode(ivB64, Base64.NO_WRAP)
            val ct = Base64.decode(ctB64, Base64.NO_WRAP)
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(GCM_TAG_BITS, iv))
            cipher.doFinal(ct)
        } catch (e: IllegalArgumentException) {
            throw KeystoreDecryptionException("Malformed keystore payload for alias '$alias'", e)
        } catch (e: GeneralSecurityException) {
            throw decryptionFailure(alias, e)
        }

    private fun decryptionFailure(
        alias: String,
        cause: GeneralSecurityException,
    ): KeystoreDecryptionException {
        val reason =
            when (cause) {
                is KeyPermanentlyInvalidatedException -> "Keystore key '$alias' permanently invalidated"
                is AEADBadTagException -> "Ciphertext authentication failed for alias '$alias'"
                else -> "Failed to decrypt keystore payload for alias '$alias'"
            }
        return KeystoreDecryptionException(reason, cause)
    }

    private fun loadExistingKey(alias: String): SecretKey? {
        val ks = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
        return ks.getKey(alias, null) as? SecretKey
    }

    private fun getOrCreateSecretKey(alias: String): SecretKey {
        loadExistingKey(alias)?.let { return it }
        val gen = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
        gen.init(
            KeyGenParameterSpec
                .Builder(alias, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setRandomizedEncryptionRequired(true)
                .build(),
        )
        return gen.generateKey()
    }

    private const val ANDROID_KEYSTORE = "AndroidKeyStore"
    private const val TRANSFORMATION = "AES/GCM/NoPadding"
    private const val GCM_TAG_BITS = 128
    private const val DELIMITER = ":"
}

/**
 * Thrown when [KeystoreCipher.decrypt] cannot decrypt a stored ciphertext because the payload
 * is malformed, tampered with, or the underlying Keystore key is missing or invalidated.
 */
public class KeystoreDecryptionException(
    message: String,
    cause: Throwable? = null,
) : RuntimeException(message, cause)
