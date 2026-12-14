package com.digitalkhata.pro

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "customers")
data class Customer(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val phone: String = "",
    val address: String = ""
)

@Entity(tableName = "entries")
data class LedgerEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val customerId: Long,
    val amount: Double,
    val type: String, // DUE, PAYMENT, EXPENSE
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Dao
interface KhataDao {
    @Query("SELECT * FROM customers ORDER BY name COLLATE NOCASE")
    fun customers(): Flow<List<Customer>>

    @Query("SELECT * FROM entries ORDER BY createdAt DESC")
    fun entries(): Flow<List<LedgerEntry>>

    @Insert
    suspend fun addCustomer(customer: Customer): Long

    @Insert
    suspend fun addEntry(entry: LedgerEntry)

    @Query("SELECT * FROM customers WHERE id = :id LIMIT 1")
    suspend fun customer(id: Long): Customer?

    @Query("SELECT COALESCE(SUM(CASE WHEN type='DUE' THEN amount WHEN type='PAYMENT' THEN -amount ELSE 0 END),0) FROM entries WHERE customerId=:id")
    suspend fun balance(id: Long): Double
}

@Database(entities = [Customer::class, LedgerEntry::class], version = 1, exportSchema = false)
abstract class KhataDatabase : RoomDatabase() {
    abstract fun dao(): KhataDao
    companion object {
        @Volatile private var INSTANCE: KhataDatabase? = null
        fun get(context: Context): KhataDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext, KhataDatabase::class.java, "digital_khata.db"
                ).build().also { INSTANCE = it }
            }
    }
}
