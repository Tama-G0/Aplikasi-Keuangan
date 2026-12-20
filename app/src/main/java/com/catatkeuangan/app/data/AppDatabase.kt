package com.catatkeuangan.app.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Transaction as RoomTx
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import kotlinx.coroutines.flow.Flow

class Converters {
    @TypeConverter fun fromType(t: TxType): String = t.name
    @TypeConverter fun toType(s: String): TxType = TxType.valueOf(s)
}

@Dao
interface FinanceDao {
    @Query("SELECT * FROM transactions ORDER BY date DESC, id DESC")
    fun allTransactions(): Flow<List<Transaction>>

    @Query("SELECT * FROM receipt_items WHERE transactionId = :txId ORDER BY id")
    fun itemsFor(txId: Long): Flow<List<ReceiptItem>>

    @Insert suspend fun insert(tx: Transaction): Long
    @Insert suspend fun insertItems(items: List<ReceiptItem>)
    @Delete suspend fun delete(tx: Transaction)

    @RoomTx
    suspend fun insertWithItems(tx: Transaction, items: List<ReceiptItem>): Long {
        val id = insert(tx)
        if (items.isNotEmpty()) insertItems(items.map { it.copy(transactionId = id) })
        return id
    }
}

@Database(entities = [Transaction::class, ReceiptItem::class], version = 1, exportSchema = false)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun dao(): FinanceDao

    companion object {
        @Volatile private var instance: AppDatabase? = null
        fun get(context: Context): AppDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, "catat_uang.db")
                .build().also { instance = it }
        }
    }
}
