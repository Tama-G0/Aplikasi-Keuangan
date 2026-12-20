package com.catatkeuangan.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.catatkeuangan.app.data.Transaction
import com.catatkeuangan.app.data.TxType
import java.util.Calendar

private fun startOfDay(millis: Long) = Calendar.getInstance().apply {
    timeInMillis = millis; set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
    set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
}.timeInMillis

private fun sapaan(): String = when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
    in 4..10 -> "Selamat pagi"
    in 11..14 -> "Selamat siang"
    in 15..17 -> "Selamat sore"
    else -> "Selamat malam"
}

@Composable
fun HomeScreen(vm: FinanceViewModel, onAdd: (TxType) -> Unit, onScan: () -> Unit) {
    val txs by vm.transactions.collectAsState()
    var selected by remember { mutableStateOf<Transaction?>(null) }

    val now = System.currentTimeMillis()
    val monthStart = Calendar.getInstance().apply {
        set(Calendar.DAY_OF_MONTH, 1); set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
    }.timeInMillis
    val thisMonth = txs.filter { it.date >= monthStart }
    val masuk = thisMonth.filter { it.type == TxType.PEMASUKAN }.sumOf { it.amount }
    val keluar = thisMonth.filter { it.type == TxType.PENGELUARAN }.sumOf { it.amount }
    val saldo = txs.sumOf { if (it.type == TxType.PEMASUKAN) it.amount else -it.amount }
    val perKategori = thisMonth.filter { it.type == TxType.PENGELUARAN }
        .groupBy { it.category }.mapValues { e -> e.value.sumOf { it.amount } }
        .toList().sortedByDescending { it.second }

    val today = startOfDay(now)
    val grouped = txs.groupBy { startOfDay(it.date) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onScan,
                containerColor = HijauTua,
                contentColor = Color.White,
                shape = RoundedCornerShape(20.dp),
                icon = { Icon(Icons.Filled.DocumentScanner, null) },
                text = { Text("Scan Struk", fontWeight = FontWeight.Bold) },
            )
        },
    ) { pad ->
        LazyColumn(
            Modifier.fillMaxSize().padding(top = pad.calculateTopPadding()),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 110.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("${sapaan()} 👋", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("Catat Uang", style = MaterialTheme.typography.headlineMedium)
                    }
                    CircleIcon(Icons.Filled.AccountBalanceWallet, MaterialTheme.colorScheme.primaryContainer, Hijau, 48.dp)
                }
            }
            item { SaldoCard(saldo, masuk, keluar, bulanIni(now)) }
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    QuickAction("Pemasukan", Icons.Filled.SouthWest, Hijau, Modifier.weight(1f)) { onAdd(TxType.PEMASUKAN) }
                    QuickAction("Pengeluaran", Icons.Filled.NorthEast, Merah, Modifier.weight(1f)) { onAdd(TxType.PENGELUARAN) }
                    QuickAction("Scan Struk", Icons.Filled.Receipt, Color(0xFF7C5CFF), Modifier.weight(1f), onScan)
                }
            }
            if (perKategori.isNotEmpty()) item { SpendingBreakdown(perKategori, keluar) }

            if (txs.isEmpty()) {
                item { EmptyState() }
            } else {
                item {
                    Text("Riwayat Transaksi", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 4.dp))
                }
                grouped.forEach { (day, list) ->
                    item(key = "h$day") {
                        val label = when (day) {
                            today -> "Hari ini"
                            today - 86_400_000L -> "Kemarin"
                            else -> tanggal(day)
                        }
                        Row(Modifier.fillMaxWidth().padding(top = 4.dp)) {
                            Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
                            val net = list.sumOf { if (it.type == TxType.PEMASUKAN) it.amount else -it.amount }
                            Text(rupiah(net), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    items(list, key = { it.id }) { tx -> TxRow(tx) { selected = tx } }
                }
            }
        }
    }

    selected?.let { tx -> TxDetailDialog(vm, tx, onDismiss = { selected = null }, onDelete = { vm.delete(tx); selected = null }) }
}

@Composable
private fun SaldoCard(saldo: Long, masuk: Long, keluar: Long, bulan: String) {
    Box(
        Modifier.fillMaxWidth()
            .shadow(16.dp, RoundedCornerShape(28.dp), ambientColor = Hijau, spotColor = Hijau)
            .clip(RoundedCornerShape(28.dp))
            .background(GradasiUtama),
    ) {
        // Lingkaran dekoratif
        Box(Modifier.size(180.dp).offset(x = 220.dp, y = (-60).dp).clip(CircleShape).background(Color.White.copy(alpha = 0.08f)))
        Box(Modifier.size(120.dp).offset(x = 260.dp, y = 110.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.07f)))
        Column(Modifier.padding(22.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Total Saldo", color = Color.White.copy(alpha = 0.85f), style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f))
                Box(
                    Modifier.clip(RoundedCornerShape(50)).background(Color.White.copy(alpha = 0.18f)).padding(horizontal = 10.dp, vertical = 4.dp),
                ) { Text(bulan, color = Color.White, style = MaterialTheme.typography.labelMedium) }
            }
            Text(rupiah(saldo), color = Color.White, style = MaterialTheme.typography.headlineLarge, modifier = Modifier.padding(top = 4.dp, bottom = 18.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatPill("Pemasukan", masuk, Icons.Filled.SouthWest, Color(0xFFB9F6D7), Modifier.weight(1f))
                StatPill("Pengeluaran", keluar, Icons.Filled.NorthEast, Color(0xFFFFC4C0), Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun StatPill(label: String, amount: Long, icon: ImageVector, accent: Color, modifier: Modifier) {
    Row(
        modifier.clip(RoundedCornerShape(18.dp)).background(Color.White.copy(alpha = 0.16f)).padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CircleIcon(icon, Color.White.copy(alpha = 0.9f), HijauTua, 30.dp)
        Spacer(Modifier.width(8.dp))
        Column {
            Text(label, color = Color.White.copy(alpha = 0.8f), style = MaterialTheme.typography.labelSmall)
            Text(rupiah(amount), color = accent, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium, maxLines = 1)
        }
    }
}

@Composable
private fun QuickAction(label: String, icon: ImageVector, color: Color, modifier: Modifier, onClick: () -> Unit) {
    Surface(
        onClick = onClick, modifier = modifier, shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest, shadowElevation = 2.dp,
    ) {
        Column(Modifier.padding(vertical = 14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            CircleIcon(icon, color.copy(alpha = 0.14f), color, 42.dp)
            Spacer(Modifier.height(6.dp))
            Text(label, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun SpendingBreakdown(data: List<Pair<String, Long>>, total: Long) {
    Surface(shape = RoundedCornerShape(22.dp), color = MaterialTheme.colorScheme.surfaceContainerLowest, shadowElevation = 2.dp) {
        Column(Modifier.fillMaxWidth().padding(18.dp)) {
            Text("Pengeluaran bulan ini", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth().height(12.dp).clip(RoundedCornerShape(6.dp))) {
                data.forEachIndexed { i, (cat, v) ->
                    Box(Modifier.weight(v.toFloat().coerceAtLeast(1f)).fillMaxHeight().background(catStyle(cat).color))
                    if (i < data.lastIndex) Spacer(Modifier.width(2.dp))
                }
            }
            Spacer(Modifier.height(12.dp))
            data.take(4).forEach { (cat, v) ->
                Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(10.dp).clip(CircleShape).background(catStyle(cat).color))
                    Spacer(Modifier.width(8.dp))
                    Text(cat, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                    Text("${(v * 100 / total.coerceAtLeast(1))}%", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.width(10.dp))
                    Text(rupiah(v), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun EmptyState() {
    Column(Modifier.fillMaxWidth().padding(top = 32.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        CircleIcon(Icons.Filled.Savings, MaterialTheme.colorScheme.primaryContainer, Hijau, 88.dp)
        Spacer(Modifier.height(12.dp))
        Text("Belum ada catatan", style = MaterialTheme.typography.titleMedium)
        Text(
            "Tambahkan pemasukan atau pengeluaran,\natau foto struk belanjaanmu.",
            style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        )
    }
}

@Composable
private fun TxRow(tx: Transaction, onClick: () -> Unit) {
    Surface(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.surfaceContainerLowest,
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            CategoryIcon(tx.category)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(tx.merchant.ifBlank { tx.note.ifBlank { tx.category } }, maxLines = 1, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.SemiBold)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (tx.merchant.isNotBlank()) {
                        Icon(Icons.Filled.Receipt, null, Modifier.size(13.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.width(3.dp))
                    }
                    Text(tx.category, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            val masuk = tx.type == TxType.PEMASUKAN
            Text(
                (if (masuk) "+" else "-") + rupiah(tx.amount),
                color = if (masuk) Hijau else Merah, fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
private fun TxDetailDialog(vm: FinanceViewModel, tx: Transaction, onDismiss: () -> Unit, onDelete: () -> Unit) {
    val items by remember(tx.id) { vm.itemsFor(tx.id) }.collectAsState(initial = emptyList())
    var confirm by remember { mutableStateOf(false) }
    val masuk = tx.type == TxType.PEMASUKAN
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { CategoryIcon(tx.category, 56.dp) },
        title = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(tx.merchant.ifBlank { tx.category }, style = MaterialTheme.typography.titleLarge)
                Text(
                    (if (masuk) "+" else "-") + rupiah(tx.amount),
                    color = if (masuk) Hijau else Merah, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold,
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("${tx.category} · ${tanggal(tx.date)}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (tx.note.isNotBlank()) Text(tx.note)
                if (items.isNotEmpty()) {
                    DashedDivider(MaterialTheme.colorScheme.outline, Modifier.padding(vertical = 4.dp))
                    items.forEach {
                        Row(Modifier.fillMaxWidth()) {
                            Text("${it.qty}× ${it.name}", Modifier.weight(1f), style = Mono.merge(MaterialTheme.typography.bodySmall))
                            Text(rupiah(it.total), style = Mono.merge(MaterialTheme.typography.bodySmall))
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Tutup") } },
        dismissButton = {
            TextButton(onClick = { if (confirm) onDelete() else confirm = true }) {
                Icon(Icons.Filled.DeleteOutline, null, tint = Merah); Spacer(Modifier.width(4.dp))
                Text(if (confirm) "Yakin hapus?" else "Hapus", color = Merah)
            }
        },
    )
}
