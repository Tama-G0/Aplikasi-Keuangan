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
import androidx.room.Update
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow

class Converters {
    @TypeConverter fun fromType(t: TxType): String = t.name
    @TypeConverter fun toType(s: String): TxType = TxType.valueOf(s)
    @TypeConverter fun fromKind(k: WalletKind): String = k.name
    @TypeConverter fun toKind(s: String): WalletKind = WalletKind.valueOf(s)
}

@Dao
interface FinanceDao {
    @Query("SELECT * FROM transactions ORDER BY date DESC, id DESC")
    fun allTransactions(): Flow<List<Transaction>>

    @Query("SELECT * FROM receipt_items WHERE transactionId = :txId ORDER BY id")
    fun itemsFor(txId: Long): Flow<List<ReceiptItem>>

    @Query("SELECT * FROM wallets ORDER BY id")
    fun allWallets(): Flow<List<Wallet>>

    @Query("SELECT COUNT(*) FROM transactions WHERE walletId = :id OR toWalletId = :id")
    suspend fun txCountForWallet(id: Long): Int

    @Insert suspend fun insert(tx: Transaction): Long
    @Insert suspend fun insertItems(items: List<ReceiptItem>)
    @Delete suspend fun delete(tx: Transaction)

    @Insert suspend fun insertWallet(w: Wallet): Long
    @Update suspend fun updateWallet(w: Wallet)
    @Delete suspend fun deleteWallet(w: Wallet)

    @RoomTx
    suspend fun insertWithItems(tx: Transaction, items: List<ReceiptItem>): Long {
        val id = insert(tx)
        if (items.isNotEmpty()) insertItems(items.map { it.copy(transactionId = id) })
        return id
    }
}

private const val DEFAULT_WALLET_SQL =
    "INSERT OR IGNORE INTO wallets (id, name, kind, color, initialBalance) VALUES (1, 'Tunai', 'TUNAI', ${0xFF12A36B}, 0)"

/** Versi 1 -> 2: tambah dompet. Catatan lama masuk ke dompet "Tunai". */
val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `wallets` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "`name` TEXT NOT NULL, `kind` TEXT NOT NULL, `color` INTEGER NOT NULL, `initialBalance` INTEGER NOT NULL)",
        )
        db.execSQL(DEFAULT_WALLET_SQL)
        db.execSQL("ALTER TABLE `transactions` ADD COLUMN `walletId` INTEGER NOT NULL DEFAULT 1")
        db.execSQL("ALTER TABLE `transactions` ADD COLUMN `toWalletId` INTEGER")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_transactions_walletId` ON `transactions` (`walletId`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_transactions_toWalletId` ON `transactions` (`toWalletId`)")
    }
}

@Database(entities = [Transaction::class, ReceiptItem::class, Wallet::class], version = 2, exportSchema = false)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun dao(): FinanceDao

    companion object {
        @Volatile private var instance: AppDatabase? = null
        fun get(context: Context): AppDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, "catat_uang.db")
                .addMigrations(MIGRATION_1_2)
                .addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) { db.execSQL(DEFAULT_WALLET_SQL) }
                })
                .build().also { instance = it }
        }
    }
}
