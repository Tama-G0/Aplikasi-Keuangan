package com.catatkeuangan.app.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

enum class TxType { PEMASUKAN, PENGELUARAN, TRANSFER }

enum class WalletKind(val label: String) { TUNAI("Tunai"), BANK("Bank"), EWALLET("E-wallet") }

@Entity(tableName = "wallets")
data class Wallet(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val kind: WalletKind,
    /** Warna kartu dompet (ARGB). */
    val color: Long,
    val initialBalance: Long = 0,
)

@Entity(tableName = "transactions", indices = [Index("walletId"), Index("toWalletId")])
data class Transaction(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: TxType,
    val amount: Long,
    val category: String,
    val note: String,
    val merchant: String = "",
    /** Waktu dalam milidetik (epoch). */
    val date: Long,
    /** Dompet yang dipakai (untuk transfer: dompet asal). */
    val walletId: Long = 1,
    /** Dompet tujuan, hanya untuk transfer. */
    val toWalletId: Long? = null,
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
    const val TRANSFER = "Transfer"
}

/** Pilihan cepat saat membuat dompet baru: hanya nama dan warna khas, tanpa logo resmi. */
data class WalletPreset(val name: String, val kind: WalletKind, val color: Long)

object WalletPresets {
    val all = listOf(
        WalletPreset("Tunai", WalletKind.TUNAI, 0xFF12A36B),
        WalletPreset("Mandiri", WalletKind.BANK, 0xFF003D79),
        WalletPreset("BRI", WalletKind.BANK, 0xFF00529C),
        WalletPreset("BCA", WalletKind.BANK, 0xFF0060AF),
        WalletPreset("BNI", WalletKind.BANK, 0xFFF15A23),
        WalletPreset("BSI", WalletKind.BANK, 0xFF00A39D),
        WalletPreset("GoPay", WalletKind.EWALLET, 0xFF00AED6),
        WalletPreset("OVO", WalletKind.EWALLET, 0xFF4C3494),
        WalletPreset("DANA", WalletKind.EWALLET, 0xFF118EEA),
        WalletPreset("ShopeePay", WalletKind.EWALLET, 0xFFEE4D2D),
    )
    val colors = listOf(
        0xFF12A36B, 0xFF003D79, 0xFF00529C, 0xFF0060AF, 0xFFF15A23, 0xFF00A39D,
        0xFF00AED6, 0xFF4C3494, 0xFF118EEA, 0xFFEE4D2D, 0xFFB45CFF, 0xFF37474F,
    )
}
