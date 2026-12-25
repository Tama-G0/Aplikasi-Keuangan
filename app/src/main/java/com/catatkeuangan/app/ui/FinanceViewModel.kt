package com.catatkeuangan.app.ui

import android.app.Application
import android.content.Context
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.catatkeuangan.app.data.AppDatabase
import com.catatkeuangan.app.data.Categories
import com.catatkeuangan.app.data.ReceiptItem
import com.catatkeuangan.app.data.Transaction
import com.catatkeuangan.app.data.TxType
import com.catatkeuangan.app.data.Wallet
import com.catatkeuangan.app.ocr.OcrLineBuilder
import com.catatkeuangan.app.ocr.ParsedReceipt
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale

sealed interface ScanState {
    data object Idle : ScanState
    data object Reading : ScanState
    data class Done(val receipt: ParsedReceipt) : ScanState
    data class Failed(val message: String) : ScanState
}

enum class ThemeMode(val label: String) { SYSTEM("Ikuti sistem"), LIGHT("Terang"), DARK("Gelap") }

/** Saldo tiap dompet = saldo awal + pemasukan - pengeluaran - transfer keluar + transfer masuk. */
fun walletBalances(wallets: List<Wallet>, txs: List<Transaction>): Map<Long, Long> {
    val bal = wallets.associate { it.id to it.initialBalance }.toMutableMap()
    for (t in txs) {
        when (t.type) {
            TxType.PEMASUKAN -> bal[t.walletId] = (bal[t.walletId] ?: 0) + t.amount
            TxType.PENGELUARAN -> bal[t.walletId] = (bal[t.walletId] ?: 0) - t.amount
            TxType.TRANSFER -> {
                bal[t.walletId] = (bal[t.walletId] ?: 0) - t.amount
                t.toWalletId?.let { bal[it] = (bal[it] ?: 0) + t.amount }
            }
        }
    }
    return bal
}

class FinanceViewModel(app: Application) : AndroidViewModel(app) {
    private val dao = AppDatabase.get(app).dao()
    private val prefs = app.getSharedPreferences("pengaturan", Context.MODE_PRIVATE)

    val transactions: StateFlow<List<Transaction>> =
        dao.allTransactions().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val wallets: StateFlow<List<Wallet>> =
        dao.allWallets().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _theme = MutableStateFlow(
        runCatching { ThemeMode.valueOf(prefs.getString("tema", null) ?: "") }.getOrDefault(ThemeMode.SYSTEM),
    )
    val theme: StateFlow<ThemeMode> = _theme.asStateFlow()

    fun setTheme(mode: ThemeMode) {
        prefs.edit().putString("tema", mode.name).apply()
        _theme.value = mode
    }

    /** Dompet yang terakhir dipakai, agar tidak perlu memilih ulang tiap kali. */
    var lastWalletId: Long
        get() = prefs.getLong("dompet_terakhir", 1L)
        set(v) { prefs.edit().putLong("dompet_terakhir", v).apply() }

    private val _scan = MutableStateFlow<ScanState>(ScanState.Idle)
    val scan: StateFlow<ScanState> = _scan.asStateFlow()

    fun itemsFor(txId: Long): Flow<List<ReceiptItem>> = dao.itemsFor(txId)

    fun addManual(type: TxType, amount: Long, category: String, note: String, date: Long, walletId: Long) {
        lastWalletId = walletId
        viewModelScope.launch {
            dao.insert(Transaction(type = type, amount = amount, category = category, note = note, date = date, walletId = walletId))
        }
    }

    fun addTransfer(fromId: Long, toId: Long, amount: Long, note: String, date: Long) {
        viewModelScope.launch {
            dao.insert(
                Transaction(
                    type = TxType.TRANSFER, amount = amount, category = Categories.TRANSFER, note = note,
                    date = date, walletId = fromId, toWalletId = toId,
                ),
            )
        }
    }

    fun delete(tx: Transaction) = viewModelScope.launch { dao.delete(tx) }

    fun saveWallet(w: Wallet) = viewModelScope.launch {
        if (w.id == 0L) dao.insertWallet(w) else dao.updateWallet(w)
    }

    /** Hapus dompet hanya bila belum dipakai transaksi apa pun. Mengembalikan pesan gagal bila tidak bisa. */
    fun deleteWallet(w: Wallet, onResult: (String?) -> Unit) = viewModelScope.launch {
        val count = dao.txCountForWallet(w.id)
        when {
            wallets.value.size <= 1 -> onResult("Minimal harus ada satu dompet.")
            count > 0 -> onResult("Dompet ${w.name} masih punya $count transaksi. Hapus transaksinya dulu.")
            else -> {
                dao.deleteWallet(w)
                if (lastWalletId == w.id) lastWalletId = wallets.value.first { it.id != w.id }.id
                onResult(null)
            }
        }
    }

    fun readReceipt(uri: Uri) {
        _scan.value = ScanState.Reading
        viewModelScope.launch {
            _scan.value = try {
                val r = OcrLineBuilder.readReceipt(getApplication(), uri)
                if (r.items.isEmpty() && r.total == 0L) {
                    ScanState.Failed("Tidak ada barang yang terbaca. Coba foto lebih dekat, lurus, dan terang.")
                } else ScanState.Done(r)
            } catch (e: Exception) {
                ScanState.Failed("Gagal membaca struk: ${e.message}")
            }
        }
    }

    fun resetScan() { _scan.value = ScanState.Idle }

    fun saveReceipt(merchant: String, category: String, dateText: String?, items: List<EditableItem>, walletId: Long) {
        lastWalletId = walletId
        val clean = items.filter { it.name.isNotBlank() && it.total != 0L }
        val total = clean.sumOf { it.total }
        val date = dateText?.let { runCatching { SimpleDateFormat("dd/MM/yyyy", Locale.US).parse(it)?.time }.getOrNull() }
            ?: System.currentTimeMillis()
        viewModelScope.launch {
            dao.insertWithItems(
                Transaction(
                    type = TxType.PENGELUARAN,
                    amount = total,
                    category = category,
                    note = "Belanja di ${merchant.ifBlank { "toko" }} (${clean.size} barang)",
                    merchant = merchant,
                    date = date,
                    walletId = walletId,
                ),
                clean.map { ReceiptItem(transactionId = 0, name = it.name, qty = it.qty, unitPrice = if (it.qty > 0) it.total / it.qty else it.total, total = it.total) },
            )
            _scan.value = ScanState.Idle
        }
    }
}

data class EditableItem(val name: String, val qty: Int, val total: Long)
