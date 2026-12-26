package dev.ralva.shared

import java.security.SecureRandom

/**
 * Generates and persists the SQLCipher database key wrapped via [KeystoreCipher] in a shared
 * [KeyValueStorage]. The alias and storage key stay configurable per app/database.
 */
public class DatabaseKeyStore(
    private val storage: KeyValueStorage,
    private val alias: String,
    private val storageKey: String = DEFAULT_STORAGE_KEY,
    private val keyBytes: Int = DEFAULT_KEY_BYTES,
) {
    public suspend fun loadOrCreateKey(): ByteArray {
        val encoded = storage.readString(storageKey)
        if (encoded != null) {
            val existing = KeystoreCipher.decrypt(alias, encoded)
            if (existing.size != keyBytes) {
                throw KeystoreDecryptionException(
                    "Decrypted database key for alias '$alias' has length ${existing.size}, expected $keyBytes",
                )
            }
            return existing
        }
        val fresh = ByteArray(keyBytes)
        SecureRandom().nextBytes(fresh)
        storage.writeString(storageKey, KeystoreCipher.encrypt(alias, fresh))
        return fresh
    }

    private companion object {
        const val DEFAULT_STORAGE_KEY = "wrapped_db_key"
        const val DEFAULT_KEY_BYTES = 32
    }
}
