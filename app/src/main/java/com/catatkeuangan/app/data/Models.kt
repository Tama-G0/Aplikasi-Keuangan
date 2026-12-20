package com.catatkeuangan.app.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

enum class TxType { PEMASUKAN, PENGELUARAN }

@Entity(tableName = "transactions")
data class Transaction(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: TxType,
    val amount: Long,
    val category: String,
    val note: String,
    val merchant: String = "",
    /** Waktu dalam milidetik (epoch). */
    val date: Long,
)

@Entity(
    tableName = "receipt_items",
    foreignKeys = [ForeignKey(
        entity = Transaction::class,
        parentColumns = ["id"],
        childColumns = ["transactionId"],
        onDelete = ForeignKey.CASCADE,
    )],
    indices = [Index("transactionId")],
)
data class ReceiptItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val transactionId: Long,
    val name: String,
    val qty: Int,
    val unitPrice: Long,
    val total: Long,
)

object Categories {
    val pengeluaran = listOf(
        "Makanan & Minuman", "Belanja Harian", "Transportasi", "Tagihan",
        "Kesehatan", "Hiburan", "Pendidikan", "Lainnya",
    )
    val pemasukan = listOf("Gaji", "Bonus", "Usaha", "Hadiah", "Lainnya")
}
