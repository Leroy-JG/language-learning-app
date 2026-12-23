@file:Suppress("unused", "PackageDirectoryMismatch", "UNUSED_PARAMETER")
package androidx.room

import kotlin.reflect.KClass

annotation class ColumnInfo(val name: String = "")
annotation class Dao
annotation class Database(val entities: Array<KClass<*>>, val version: Int, val exportSchema: Boolean = true)
annotation class Entity(val tableName: String = "", val indices: Array<Index> = [])
annotation class Index(vararg val value: String)
annotation class Insert(val onConflict: Int = 0)
annotation class PrimaryKey(val autoGenerate: Boolean = false)
annotation class Query(val value: String)
annotation class Transaction
annotation class Upsert
object OnConflictStrategy { const val REPLACE = 1; const val IGNORE = 5 }
abstract class RoomDatabase
object Room {
    fun <T : RoomDatabase> databaseBuilder(c: android.content.Context, k: Class<T>, name: String) = Builder(k)
    class Builder<T : RoomDatabase>(private val k: Class<T>) {
        @Suppress("UNCHECKED_CAST") fun build(): T = lab.Fakes.database(k) as T
    }
}
