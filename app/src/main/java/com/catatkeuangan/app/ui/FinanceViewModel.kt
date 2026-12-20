package com.catatkeuangan.app.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.catatkeuangan.app.data.AppDatabase
import com.catatkeuangan.app.data.ReceiptItem
import com.catatkeuangan.app.data.Transaction
import com.catatkeuangan.app.data.TxType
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

class FinanceViewModel(app: Application) : AndroidViewModel(app) {
    private val dao = AppDatabase.get(app).dao()

    val transactions: StateFlow<List<Transaction>> =
        dao.allTransactions().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _scan = MutableStateFlow<ScanState>(ScanState.Idle)
    val scan: StateFlow<ScanState> = _scan.asStateFlow()

    fun itemsFor(txId: Long): Flow<List<ReceiptItem>> = dao.itemsFor(txId)

    fun addManual(type: TxType, amount: Long, category: String, note: String, date: Long) {
        viewModelScope.launch {
            dao.insert(Transaction(type = type, amount = amount, category = category, note = note, date = date))
        }
    }

    fun delete(tx: Transaction) = viewModelScope.launch { dao.delete(tx) }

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

    fun saveReceipt(merchant: String, category: String, dateText: String?, items: List<EditableItem>) {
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
                ),
                clean.map { ReceiptItem(transactionId = 0, name = it.name, qty = it.qty, unitPrice = if (it.qty > 0) it.total / it.qty else it.total, total = it.total) },
            )
            _scan.value = ScanState.Idle
        }
    }
}

data class EditableItem(val name: String, val qty: Int, val total: Long)
