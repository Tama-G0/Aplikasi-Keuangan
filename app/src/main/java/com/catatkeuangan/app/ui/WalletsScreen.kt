package com.catatkeuangan.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.catatkeuangan.app.data.Wallet
import com.catatkeuangan.app.data.WalletKind
import com.catatkeuangan.app.data.WalletPresets

@Composable
fun WalletsScreen(vm: FinanceViewModel, onBack: () -> Unit) {
    val wallets by vm.wallets.collectAsState()
    val txs by vm.transactions.collectAsState()
    val balances = walletBalances(wallets, txs)
    var editing by remember { mutableStateOf<Wallet?>(null) }
    var creating by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).statusBarsPadding()) {
        Row(Modifier.padding(4.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Kembali") }
            Text("Dompet Saya", style = MaterialTheme.typography.titleLarge)
        }
        LazyColumn(
            Modifier.weight(1f),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item {
                Surface(shape = RoundedCornerShape(22.dp), color = Color.Transparent) {
                    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(AppColors.extra.gradientMain).padding(18.dp)) {
                        Text("Total semua dompet", color = Color.White.copy(alpha = 0.85f), style = MaterialTheme.typography.labelLarge)
                        Text(rupiah(wallets.sumOf { balances[it.id] ?: 0 }), color = Color.White, style = MaterialTheme.typography.headlineMedium)
                    }
                }
            }
            items(wallets, key = { it.id }) { w ->
                Surface(
                    onClick = { editing = w }, shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                ) {
                    Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        WalletBadge(w, 44.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(w.name, fontWeight = FontWeight.Bold)
                            Text(
                                "${w.kind.label} · ${txs.count { it.walletId == w.id || it.toWalletId == w.id }} transaksi",
                                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Text(rupiah(balances[w.id] ?: 0), fontWeight = FontWeight.Bold)
                        Icon(Icons.Filled.ChevronRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            item {
                OutlinedButton(
                    onClick = { creating = true }, shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                ) { Icon(Icons.Filled.Add, null); Spacer(Modifier.width(8.dp)); Text("Tambah Dompet") }
            }
            item {
                Text(
                    "Nama bank dan e-wallet hanya sebagai label. Saldo dihitung dari catatanmu sendiri, aplikasi tidak terhubung ke rekening.",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
        }
    }

    if (creating || editing != null) {
        WalletEditor(
            start = editing,
            onDismiss = { creating = false; editing = null },
            onSave = { vm.saveWallet(it); creating = false; editing = null },
            onDelete = { w, report -> vm.deleteWallet(w) { msg -> if (msg == null) { editing = null } ; report(msg) } },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WalletEditor(
    start: Wallet?,
    onDismiss: () -> Unit,
    onSave: (Wallet) -> Unit,
    onDelete: (Wallet, (String?) -> Unit) -> Unit,
) {
    var name by remember { mutableStateOf(start?.name ?: "") }
    var kind by remember { mutableStateOf(start?.kind ?: WalletKind.BANK) }
    var color by remember { mutableLongStateOf(start?.color ?: WalletPresets.colors[1]) }
    var initial by remember { mutableStateOf(start?.initialBalance?.takeIf { it != 0L }?.toString() ?: "") }
    var error by remember { mutableStateOf<String?>(null) }
    var confirmDelete by remember { mutableStateOf(false) }
    val preview = Wallet(id = start?.id ?: 0, name = name.ifBlank { "Dompet" }, kind = kind, color = color, initialBalance = parseRupiah(initial) ?: 0)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (start == null) "Dompet Baru" else "Ubah Dompet") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (start == null) {
                    Text("Pilih cepat", style = MaterialTheme.typography.labelLarge)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(WalletPresets.all) { p ->
                            AssistChip(
                                onClick = { name = p.name; kind = p.kind; color = p.color },
                                label = { Text(p.name) },
                                leadingIcon = { Box(Modifier.size(12.dp).clip(CircleShape).background(Color(p.color))) },
                            )
                        }
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    WalletBadge(preview, 44.dp)
                    Spacer(Modifier.width(12.dp))
                    OutlinedTextField(name, { name = it }, label = { Text("Nama dompet") }, singleLine = true, shape = RoundedCornerShape(14.dp))
                }
                Text("Jenis", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    WalletKind.entries.forEach { k ->
                        FilterChip(
                            selected = k == kind, onClick = { kind = k }, label = { Text(k.label) },
                            leadingIcon = { Icon(walletKindIcon(k), null, Modifier.size(18.dp)) },
                        )
                    }
                }
                Text("Warna", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    WalletPresets.colors.forEach { c ->
                        Box(
                            Modifier.size(34.dp).clip(CircleShape).background(Color(c))
                                .border(3.dp, if (c == color) MaterialTheme.colorScheme.onSurface else Color.Transparent, CircleShape)
                                .clickable { color = c },
                            contentAlignment = Alignment.Center,
                        ) { if (c == color) Icon(Icons.Filled.Check, null, tint = Color.White, modifier = Modifier.size(18.dp)) }
                    }
                }
                OutlinedTextField(
                    initial, { initial = it.filter(Char::isDigit).take(12) },
                    label = { Text("Saldo awal") }, prefix = { Text("Rp ") }, singleLine = true,
                    supportingText = { Text("Saldo dompet ini sebelum mulai dicatat") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), shape = RoundedCornerShape(14.dp),
                )
                error?.let { Text(it, color = AppColors.extra.expense, style = MaterialTheme.typography.bodySmall) }
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(preview.copy(name = name.trim())) }, enabled = name.isNotBlank()) { Text("Simpan") }
        },
        dismissButton = {
            Row {
                if (start != null) TextButton(onClick = {
                    if (confirmDelete) onDelete(start) { error = it; confirmDelete = false } else confirmDelete = true
                }) { Text(if (confirmDelete) "Yakin hapus?" else "Hapus", color = AppColors.extra.expense) }
                TextButton(onClick = onDismiss) { Text("Batal") }
            }
        },
    )
}
