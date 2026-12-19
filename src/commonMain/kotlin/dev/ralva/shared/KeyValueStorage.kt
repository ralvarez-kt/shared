package dev.ralva.shared

/**
 * Platform-free key-value storage port for small preferences and encrypted session blobs.
 * Android implements it with DataStore; future KMP targets can substitute their own store.
 */
public interface KeyValueStorage {
    /** Returns the stored string for [key], or `null` when absent. */
    public suspend fun readString(key: String): String?

    /** Stores [value] under [key]. */
    public suspend fun writeString(
        key: String,
        value: String,
    )

    /** Stores the boolean [value] under [key]. */
    public suspend fun writeBoolean(
        key: String,
        value: Boolean,
    )

    /** Reads the boolean stored under [key], or [defaultValue] when absent. */
    public suspend fun readBoolean(
        key: String,
        defaultValue: Boolean,
    ): Boolean

    /** Removes all given [keys]. */
    public suspend fun remove(vararg keys: String)
}
