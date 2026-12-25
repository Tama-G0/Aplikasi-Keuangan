package com.catatkeuangan.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun TransferScreen(vm: FinanceViewModel, onDone: () -> Unit) {
    val x = AppColors.extra
    val wallets by vm.wallets.collectAsState()
    val txs by vm.transactions.collectAsState()
    val balances = walletBalances(wallets, txs)
    var amountText by rememberSaveable { mutableStateOf("") }
    var note by rememberSaveable { mutableStateOf("") }
    var date by rememberSaveable { mutableLongStateOf(System.currentTimeMillis()) }
    var fromId by rememberSaveable { mutableLongStateOf(vm.lastWalletId) }
    var toId by rememberSaveable { mutableLongStateOf(-1L) }
    if (wallets.isNotEmpty()) {
        if (wallets.none { it.id == fromId }) fromId = wallets.first().id
        if (toId == fromId || wallets.none { it.id == toId }) toId = wallets.firstOrNull { it.id != fromId }?.id ?: -1L
    }
    val amount = parseRupiah(amountText)
    val canTransfer = wallets.size >= 2

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        AmountHeader("Transfer Antar Dompet", x.gradientTransfer, amountText, { amountText = it }, onDone)
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (!canTransfer) {
                Surface(color = MaterialTheme.colorScheme.secondaryContainer, shape = MaterialTheme.shapes.medium, modifier = Modifier.padding(horizontal = 20.dp)) {
                    Text(
                        "Butuh minimal dua dompet untuk transfer. Tambahkan dompet lain lewat menu Dompet di Beranda.",
                        Modifier.padding(14.dp), style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
            Text("Dari", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(horizontal = 20.dp))
            WalletPicker(wallets, fromId, balances, { fromId = it }, contentPadding = PaddingValues(horizontal = 20.dp))
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                FilledTonalIconButton(
                    onClick = { if (toId > 0) { val t = fromId; fromId = toId; toId = t } },
                    shape = CircleShape,
                ) { Icon(Icons.Filled.SwapVert, "Tukar", tint = x.transfer) }
            }
            Text("Ke", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(horizontal = 20.dp))
            WalletPicker(wallets, toId, balances, { toId = it }, excludeId = fromId, contentPadding = PaddingValues(horizontal = 20.dp))
            Spacer(Modifier.height(4.dp))
            Box(Modifier.padding(horizontal = 20.dp)) { NoteAndDate(note, { note = it }, date, { date = it }, x.transfer) }
        }
        BigButton("Transfer", x.transfer, canTransfer && amount != null && amount > 0 && toId > 0 && toId != fromId) {
            vm.addTransfer(fromId, toId, amount ?: 0, note.trim(), date); onDone()
        }
    }
}
