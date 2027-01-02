package dev.ralva.shared.room

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import dev.ralva.shared.DatabaseKeyStore
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import net.zetetic.database.sqlcipher.SupportOpenHelperFactory

/**
 * Opens a SQLCipher-encrypted Room database using [keyStore], loading the native `sqlcipher`
 * library, passing a defensive copy of the key to [SupportOpenHelperFactory], and zeroing the
 * loaded key buffer in `finally`.
 */
public suspend fun <T : RoomDatabase> openEncryptedRoomDatabase(
    context: Context,
    databaseClass: Class<T>,
    databaseName: String,
    keyStore: DatabaseKeyStore,
    migrations: List<Migration> = emptyList(),
    configure: RoomDatabase.Builder<T>.() -> Unit = {},
): T {
    val factory =
        withZeroedDatabaseKeyCopy(
            loadLibrary = { System.loadLibrary("sqlcipher") },
            loadKey = { keyStore.loadOrCreateKey() },
            block = { keyCopy -> SupportOpenHelperFactory(keyCopy) },
        )
    return Room
        .databaseBuilder(context.applicationContext, databaseClass, databaseName)
        .apply {
            if (migrations.isNotEmpty()) {
                @Suppress("SpreadOperator")
                addMigrations(*migrations.toTypedArray())
            }
            configure()
        }.openHelperFactory(factory)
        .build()
}

/**
 * Creates a [LazyDatabaseOpener] that opens a SQLCipher-encrypted Room database lazily on
 * [dispatcher] (defaults to [Dispatchers.IO]).
 */
public fun <T : RoomDatabase> lazyEncryptedRoomDatabase(
    context: Context,
    databaseClass: Class<T>,
    databaseName: String,
    keyStore: DatabaseKeyStore,
    migrations: List<Migration> = emptyList(),
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    configure: RoomDatabase.Builder<T>.() -> Unit = {},
): LazyDatabaseOpener<T> {
    val appContext = context.applicationContext
    return LazyDatabaseOpener(dispatcher = dispatcher) {
        openEncryptedRoomDatabase(
            context = appContext,
            databaseClass = databaseClass,
            databaseName = databaseName,
            keyStore = keyStore,
            migrations = migrations,
            configure = configure,
        )
    }
}
