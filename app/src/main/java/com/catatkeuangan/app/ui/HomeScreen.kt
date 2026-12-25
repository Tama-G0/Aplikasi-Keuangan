package com.catatkeuangan.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.catatkeuangan.app.data.Transaction
import com.catatkeuangan.app.data.TxType
import com.catatkeuangan.app.data.Wallet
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
fun HomeScreen(
    vm: FinanceViewModel,
    onAdd: (TxType) -> Unit,
    onScan: () -> Unit,
    onTransfer: () -> Unit,
    onWallets: () -> Unit,
) {
    val txs by vm.transactions.collectAsState()
    val wallets by vm.wallets.collectAsState()
    val mode by vm.theme.collectAsState()
    var selected by remember { mutableStateOf<Transaction?>(null) }
    var showTheme by remember { mutableStateOf(false) }
    val x = AppColors.extra

    val now = System.currentTimeMillis()
    val monthStart = Calendar.getInstance().apply {
        set(Calendar.DAY_OF_MONTH, 1); set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
    }.timeInMillis
    val thisMonth = txs.filter { it.date >= monthStart }
    val masuk = thisMonth.filter { it.type == TxType.PEMASUKAN }.sumOf { it.amount }
    val keluar = thisMonth.filter { it.type == TxType.PENGELUARAN }.sumOf { it.amount }
    val balances = walletBalances(wallets, txs)
    val saldo = wallets.sumOf { balances[it.id] ?: 0 }
    val walletById = wallets.associateBy { it.id }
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
                containerColor = x.strongButton,
                contentColor = Color.White,
                shape = RoundedCornerShape(20.dp),
                icon = { Icon(Icons.Filled.DocumentScanner, null) },
                text = { Text("Scan Struk", fontWeight = FontWeight.Bold) },
            )
        },
    ) { pad ->
        LazyColumn(
            Modifier.fillMaxSize().padding(top = pad.calculateTopPadding()),
            contentPadding = PaddingValues(top = 12.dp, bottom = 110.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Row(Modifier.padding(horizontal = 20.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("${sapaan()} 👋", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("Catat Uang", style = MaterialTheme.typography.headlineMedium)
                    }
                    HeaderButton(if (isAppDark(mode)) Icons.Filled.DarkMode else Icons.Filled.LightMode, "Tema") { showTheme = true }
                    Spacer(Modifier.width(8.dp))
                    HeaderButton(Icons.Filled.AccountBalanceWallet, "Dompet", onWallets)
                }
            }
            item { Box(Modifier.padding(horizontal = 20.dp)) { SaldoCard(saldo, masuk, keluar, bulanIni(now), wallets.size) } }
            item {
                Row(Modifier.padding(horizontal = 20.dp).padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("Dompet Saya", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                    Text("Kelola", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable(onClick = onWallets).padding(6.dp))
                }
            }
            item {
                LazyRow(contentPadding = PaddingValues(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(wallets, key = { it.id }) { w -> WalletCard(w, balances[w.id] ?: 0, onWallets) }
                    item { AddWalletCard(onWallets) }
                }
            }
            item {
                Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    QuickAction("Pemasukan", Icons.Filled.SouthWest, x.income, Modifier.weight(1f)) { onAdd(TxType.PEMASUKAN) }
                    QuickAction("Pengeluaran", Icons.Filled.NorthEast, x.expense, Modifier.weight(1f)) { onAdd(TxType.PENGELUARAN) }
                    QuickAction("Transfer", Icons.Filled.SwapHoriz, x.transfer, Modifier.weight(1f), onTransfer)
                    QuickAction("Scan", Icons.Filled.Receipt, Color(0xFF8E6CFF), Modifier.weight(1f), onScan)
                }
            }
            if (perKategori.isNotEmpty()) item { Box(Modifier.padding(horizontal = 20.dp)) { SpendingBreakdown(perKategori, keluar) } }

            if (txs.isEmpty()) {
                item { EmptyState() }
            } else {
                item {
                    Text("Riwayat Transaksi", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(start = 20.dp, top = 4.dp))
                }
                grouped.forEach { (day, list) ->
                    item(key = "h$day") {
                        val label = when (day) {
                            today -> "Hari ini"
                            today - 86_400_000L -> "Kemarin"
                            else -> tanggal(day)
                        }
                        Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(top = 4.dp)) {
                            Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
                            val net = list.sumOf {
                                when (it.type) { TxType.PEMASUKAN -> it.amount; TxType.PENGELUARAN -> -it.amount; TxType.TRANSFER -> 0 }
                            }
                            Text(rupiah(net), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    items(list, key = { it.id }) { tx ->
                        Box(Modifier.padding(horizontal = 20.dp)) { TxRow(tx, walletById) { selected = tx } }
                    }
                }
            }
        }
    }

    selected?.let { tx ->
        TxDetailDialog(vm, tx, walletById, onDismiss = { selected = null }, onDelete = { vm.delete(tx); selected = null })
    }
    if (showTheme) ThemeDialog(mode, onPick = { vm.setTheme(it); showTheme = false }, onDismiss = { showTheme = false })
}

@Composable
private fun HeaderButton(icon: ImageVector, desc: String, onClick: () -> Unit) {
    Surface(onClick = onClick, shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer, modifier = Modifier.size(46.dp)) {
        Box(contentAlignment = Alignment.Center) { Icon(icon, desc, tint = MaterialTheme.colorScheme.primary) }
    }
}

@Composable
private fun ThemeDialog(current: ThemeMode, onPick: (ThemeMode) -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Filled.Palette, null) },
        title = { Text("Tema Aplikasi") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ThemeMode.entries.forEach { m ->
                    val sel = m == current
                    Row(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
                            .background(if (sel) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
                            .clickable { onPick(m) }.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            when (m) { ThemeMode.SYSTEM -> Icons.Filled.BrightnessAuto; ThemeMode.LIGHT -> Icons.Filled.LightMode; ThemeMode.DARK -> Icons.Filled.DarkMode },
                            null, tint = MaterialTheme.colorScheme.primary,
                        )
                        Spacer(Modifier.width(12.dp))
                        Text(m.label, modifier = Modifier.weight(1f), fontWeight = if (sel) FontWeight.Bold else FontWeight.Normal)
                        if (sel) Icon(Icons.Filled.Check, null, tint = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Tutup") } },
    )
}

@Composable
private fun SaldoCard(saldo: Long, masuk: Long, keluar: Long, bulan: String, walletCount: Int) {
    val x = AppColors.extra
    Box(
        Modifier.fillMaxWidth()
            .shadow(16.dp, RoundedCornerShape(28.dp), ambientColor = x.shadow, spotColor = x.shadow)
            .clip(RoundedCornerShape(28.dp))
            .background(x.gradientMain),
    ) {
        Box(Modifier.size(180.dp).offset(x = 220.dp, y = (-60).dp).clip(CircleShape).background(Color.White.copy(alpha = 0.08f)))
        Box(Modifier.size(120.dp).offset(x = 260.dp, y = 110.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.07f)))
        Column(Modifier.padding(22.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Total Saldo · $walletCount dompet", color = Color.White.copy(alpha = 0.85f), style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f))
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
private fun WalletCard(w: Wallet, balance: Long, onClick: () -> Unit) {
    val c = w.uiColor()
    Box(
        Modifier.width(168.dp).height(104.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(Brush.linearGradient(listOf(c, c.copy(alpha = 0.78f))))
            .clickable(onClick = onClick),
    ) {
        Box(Modifier.size(90.dp).offset(x = 110.dp, y = 40.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.12f)))
        Column(Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(walletKindIcon(w.kind), null, tint = Color.White, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(w.name, color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Text(w.kind.label, color = Color.White.copy(alpha = 0.75f), style = MaterialTheme.typography.labelSmall)
            Spacer(Modifier.weight(1f))
            Text(rupiah(balance), color = Color.White, style = MaterialTheme.typography.titleMedium, maxLines = 1)
        }
    }
}

@Composable
private fun AddWalletCard(onClick: () -> Unit) {
    Column(
        Modifier.width(104.dp).height(104.dp).clip(RoundedCornerShape(22.dp))
            .border(2.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(22.dp))
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center,
    ) {
        Icon(Icons.Filled.Add, null, tint = MaterialTheme.colorScheme.primary)
        Text("Dompet", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
    }
}

@Composable
private fun QuickAction(label: String, icon: ImageVector, color: Color, modifier: Modifier, onClick: () -> Unit) {
    Surface(
        onClick = onClick, modifier = modifier, shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest, shadowElevation = 2.dp,
    ) {
        Column(Modifier.padding(vertical = 12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            CircleIcon(icon, color.copy(alpha = 0.16f), color, 40.dp)
            Spacer(Modifier.height(6.dp))
            Text(label, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, maxLines = 1)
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
        CircleIcon(Icons.Filled.Savings, MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.primary, 88.dp)
        Spacer(Modifier.height(12.dp))
        Text("Belum ada catatan", style = MaterialTheme.typography.titleMedium)
        Text(
            "Tambahkan pemasukan atau pengeluaran,\natau foto struk belanjaanmu.",
            style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun TxRow(tx: Transaction, wallets: Map<Long, Wallet>, onClick: () -> Unit) {
    val x = AppColors.extra
    val from = wallets[tx.walletId]
    Surface(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.surfaceContainerLowest,
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            CategoryIcon(tx.category)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                val title = when {
                    tx.type == TxType.TRANSFER -> "${from?.name ?: "?"} → ${wallets[tx.toWalletId]?.name ?: "?"}"
                    else -> tx.merchant.ifBlank { tx.note.ifBlank { tx.category } }
                }
                Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.SemiBold)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (from != null) {
                        Box(Modifier.size(8.dp).clip(CircleShape).background(from.uiColor()))
                        Spacer(Modifier.width(5.dp))
                    }
                    Text(
                        if (tx.type == TxType.TRANSFER) tx.note.ifBlank { "Transfer" } else "${tx.category} · ${from?.name ?: "-"}",
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1, overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            val (sign, color) = when (tx.type) {
                TxType.PEMASUKAN -> "+" to x.income
                TxType.PENGELUARAN -> "-" to x.expense
                TxType.TRANSFER -> "" to x.transfer
            }
            Text(sign + rupiah(tx.amount), color = color, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun TxDetailDialog(
    vm: FinanceViewModel, tx: Transaction, wallets: Map<Long, Wallet>,
    onDismiss: () -> Unit, onDelete: () -> Unit,
) {
    val items by remember(tx.id) { vm.itemsFor(tx.id) }.collectAsState(initial = emptyList())
    var confirm by remember { mutableStateOf(false) }
    val x = AppColors.extra
    val color = when (tx.type) { TxType.PEMASUKAN -> x.income; TxType.PENGELUARAN -> x.expense; TxType.TRANSFER -> x.transfer }
    val sign = when (tx.type) { TxType.PEMASUKAN -> "+"; TxType.PENGELUARAN -> "-"; TxType.TRANSFER -> "" }
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { CategoryIcon(tx.category, 56.dp) },
        title = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    if (tx.type == TxType.TRANSFER) "Transfer" else tx.merchant.ifBlank { tx.category },
                    style = MaterialTheme.typography.titleLarge,
                )
                Text(sign + rupiah(tx.amount), color = color, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    WalletBadge(wallets[tx.walletId], 24.dp)
                    Spacer(Modifier.width(8.dp))
                    Text(wallets[tx.walletId]?.name ?: "-", fontWeight = FontWeight.SemiBold)
                    if (tx.type == TxType.TRANSFER) {
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, null, Modifier.padding(horizontal = 8.dp).size(18.dp))
                        WalletBadge(wallets[tx.toWalletId], 24.dp)
                        Spacer(Modifier.width(8.dp))
                        Text(wallets[tx.toWalletId]?.name ?: "-", fontWeight = FontWeight.SemiBold)
                    }
                }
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
                Icon(Icons.Filled.DeleteOutline, null, tint = x.expense); Spacer(Modifier.width(4.dp))
                Text(if (confirm) "Yakin hapus?" else "Hapus", color = x.expense)
            }
        },
    )
}
