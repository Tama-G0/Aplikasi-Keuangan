package com.catatkeuangan.app.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.catatkeuangan.app.data.Categories
import com.catatkeuangan.app.data.Wallet
import com.catatkeuangan.app.ocr.ParsedReceipt
import java.io.File
import java.text.NumberFormat
import java.util.Locale

@Composable
fun ScanScreen(vm: FinanceViewModel, onDone: () -> Unit) {
    val ctx = LocalContext.current
    val state by vm.scan.collectAsState()
    var pendingUri by rememberSaveable { mutableStateOf<Uri?>(null) }

    val takePhoto = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { ok ->
        if (ok) pendingUri?.let(vm::readReceipt)
    }
    val pickPhoto = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        uri?.let(vm::readReceipt)
    }
    val openCamera = {
        val dir = File(ctx.cacheDir, "struk").apply { mkdirs() }
        val file = File(dir, "struk_${System.currentTimeMillis()}.jpg")
        val uri = FileProvider.getUriForFile(ctx, "${ctx.packageName}.fileprovider", file)
        pendingUri = uri
        takePhoto.launch(uri)
    }
    val openGallery = { pickPhoto.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }
    val back = { vm.resetScan(); onDone() }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).statusBarsPadding()) {
        Row(Modifier.padding(4.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = back) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Kembali") }
            Text(if (state is ScanState.Done) "Hasil Scan" else "Scan Struk", style = MaterialTheme.typography.titleLarge)
        }
        when (val s = state) {
            ScanState.Idle -> PickSource(openCamera, openGallery, null)
            ScanState.Reading -> Reading()
            is ScanState.Failed -> PickSource(openCamera, openGallery, s.message)
            is ScanState.Done -> {
                val wallets by vm.wallets.collectAsState()
                val txs by vm.transactions.collectAsState()
                ReviewReceipt(
                    s.receipt, wallets, walletBalances(wallets, txs), vm.lastWalletId, onRetake = { vm.resetScan() },
                ) { merchant, cat, items, walletId ->
                    vm.saveReceipt(merchant, cat, s.receipt.dateText, items, walletId); onDone()
                }
            }
        }
    }
}

@Composable
private fun Reading() {
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Box(contentAlignment = Alignment.Center) {
            CircularProgressIndicator(Modifier.size(96.dp), strokeWidth = 6.dp, color = MaterialTheme.colorScheme.primary, trackColor = MaterialTheme.colorScheme.primaryContainer)
            Icon(Icons.Filled.Receipt, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(40.dp))
        }
        Spacer(Modifier.height(20.dp))
        Text("Membaca struk…", style = MaterialTheme.typography.titleMedium)
        Text("Sebentar ya, sedang mengenali barang dan harga", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
internal fun PickSource(onCamera: () -> Unit, onGallery: () -> Unit, error: String?) {
    val x = AppColors.extra
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Ilustrasi: struk di dalam bingkai pemindai
        Box(
            Modifier.padding(top = 8.dp).size(220.dp)
                .shadow(20.dp, RoundedCornerShape(40.dp), ambientColor = x.shadow, spotColor = x.shadow)
                .clip(RoundedCornerShape(40.dp)).background(x.gradientMain),
            contentAlignment = Alignment.Center,
        ) {
            ScanFrame(Modifier.size(150.dp))
            Column(
                Modifier.width(92.dp).clip(RoundedCornerShape(8.dp)).background(Color.White).padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Box(Modifier.fillMaxWidth(0.6f).height(6.dp).clip(CircleShape).background(HijauTua).align(Alignment.CenterHorizontally))
                repeat(4) { i ->
                    Row {
                        Box(Modifier.weight(1f).height(4.dp).clip(CircleShape).background(Color(0xFFCBD5D0)))
                        Spacer(Modifier.width(6.dp))
                        Box(Modifier.width(if (i % 2 == 0) 14.dp else 18.dp).height(4.dp).clip(CircleShape).background(Color(0xFFCBD5D0)))
                    }
                }
                Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0xFFCBD5D0)))
                Row {
                    Box(Modifier.width(26.dp).height(6.dp).clip(CircleShape).background(HijauTua))
                    Spacer(Modifier.weight(1f))
                    Box(Modifier.width(22.dp).height(6.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary))
                }
            }
        }
        Spacer(Modifier.height(24.dp))
        Text("Foto struk, langsung tercatat", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)
        Text(
            "Indomaret, Alfamart, atau toko lain. Barang, harga, dan total dibaca otomatis langsung di HP-mu.",
            style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center, modifier = Modifier.padding(top = 6.dp),
        )
        if (error != null) {
            Surface(color = x.expense.copy(alpha = 0.1f), shape = RoundedCornerShape(16.dp), modifier = Modifier.padding(top = 16.dp)) {
                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.ErrorOutline, null, tint = x.expense); Spacer(Modifier.width(8.dp))
                    Text(error, color = x.expense, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
        Spacer(Modifier.height(20.dp))
        Surface(shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.surfaceContainerLowest) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Tip(Icons.Filled.CropFree, "Seluruh struk masuk ke dalam foto")
                Tip(Icons.Filled.LightMode, "Cahaya terang, hindari bayangan & pantulan")
                Tip(Icons.Filled.Straighten, "Letakkan di permukaan rata, foto lurus dari atas")
            }
        }
        Spacer(Modifier.height(24.dp))
        Button(
            onClick = onCamera, shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(containerColor = x.strongButton, contentColor = Color.White),
            modifier = Modifier.fillMaxWidth().height(56.dp),
        ) {
            Icon(Icons.Filled.CameraAlt, null); Spacer(Modifier.width(10.dp)); Text("Ambil Foto", style = MaterialTheme.typography.titleMedium)
        }
        Spacer(Modifier.height(10.dp))
        OutlinedButton(
            onClick = onGallery, shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
            modifier = Modifier.fillMaxWidth().height(56.dp),
        ) {
            Icon(Icons.Filled.PhotoLibrary, null, tint = MaterialTheme.colorScheme.primary); Spacer(Modifier.width(10.dp))
            Text("Pilih dari Galeri", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun ScanFrame(modifier: Modifier) {
    Canvas(modifier) {
        val c = Color.White
        val l = size.minDimension * 0.22f
        val w = 5.dp.toPx()
        val e = size.width
        fun corner(x: Float, y: Float, dx: Float, dy: Float) {
            drawLine(c, Offset(x, y), Offset(x + dx * l, y), w, StrokeCap.Round)
            drawLine(c, Offset(x, y), Offset(x, y + dy * l), w, StrokeCap.Round)
        }
        corner(0f, 0f, 1f, 1f); corner(e, 0f, -1f, 1f); corner(0f, e, 1f, -1f); corner(e, e, -1f, -1f)
    }
}

@Composable
private fun Tip(icon: ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        CircleIcon(icon, MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.primary, 36.dp)
        Spacer(Modifier.width(12.dp))
        Text(text, style = MaterialTheme.typography.bodyMedium)
    }
}

private fun angka(v: Long) = NumberFormat.getNumberInstance(Locale("in", "ID")).format(v)

@Composable
internal fun ReviewReceipt(
    receipt: ParsedReceipt,
    wallets: List<Wallet>,
    balances: Map<Long, Long>,
    initialWalletId: Long,
    onRetake: () -> Unit,
    onSave: (String, String, List<EditableItem>, Long) -> Unit,
) {
    var walletId by remember(receipt) { mutableLongStateOf(initialWalletId) }
    if (wallets.isNotEmpty() && wallets.none { it.id == walletId }) walletId = wallets.first().id
    var merchant by remember(receipt) { mutableStateOf(receipt.merchant) }
    var category by remember(receipt) { mutableStateOf(Categories.pengeluaran[1]) }
    val items = remember(receipt) {
        mutableStateListOf<EditableItem>().apply { addAll(receipt.items.map { EditableItem(it.name, it.qty, it.total) }) }
    }
    var editing by remember { mutableStateOf<Int?>(null) } // -1 = barang baru
    val sum = items.sumOf { it.total }
    val x = AppColors.extra
    val paper = x.paper
    val ink = x.ink
    val mono = Mono.merge(MaterialTheme.typography.bodyMedium).copy(color = ink)

    Column(Modifier.fillMaxSize()) {
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)) {
            Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.AutoAwesome, null, tint = MaterialTheme.colorScheme.primary); Spacer(Modifier.width(8.dp))
                    Text(
                        "${items.size} barang terbaca. Ketuk barang untuk mengubah.",
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                }
            }
            Spacer(Modifier.height(16.dp))

            // Kertas struk
            Column(Modifier.shadow(6.dp, RoundedCornerShape(4.dp))) {
                ZigZagEdge(paper, top = true)
                Column(Modifier.fillMaxWidth().background(paper).padding(horizontal = 18.dp, vertical = 8.dp)) {
                    androidx.compose.foundation.text.BasicTextField(
                        value = merchant, onValueChange = { merchant = it }, singleLine = true,
                        textStyle = MaterialTheme.typography.titleLarge.copy(color = ink, textAlign = TextAlign.Center, fontWeight = FontWeight.ExtraBold),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Text(
                        receipt.dateText ?: "Tanggal hari ini", style = mono.copy(fontSize = MaterialTheme.typography.bodySmall.fontSize),
                        textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
                    )
                    DashedDivider(x.dash, Modifier.padding(vertical = 12.dp))
                    items.forEachIndexed { i, it ->
                        Row(
                            Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).clickable { editing = i }.padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(it.name, style = mono.copy(fontWeight = FontWeight.Bold), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(
                                    "${it.qty} x ${angka(if (it.qty > 0) it.total / it.qty else it.total)}",
                                    style = mono.copy(color = x.inkSoft, fontSize = MaterialTheme.typography.bodySmall.fontSize),
                                )
                            }
                            Text(angka(it.total), style = mono)
                            Icon(Icons.Filled.Edit, null, Modifier.padding(start = 8.dp).size(16.dp), tint = x.inkSoft)
                        }
                    }
                    TextButton(onClick = { editing = -1 }, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                        Icon(Icons.Filled.Add, null, tint = MaterialTheme.colorScheme.primary); Spacer(Modifier.width(4.dp)); Text("Tambah barang", color = MaterialTheme.colorScheme.primary)
                    }
                    DashedDivider(x.dash, Modifier.padding(vertical = 8.dp))
                    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("TOTAL", style = mono.copy(fontWeight = FontWeight.ExtraBold), modifier = Modifier.weight(1f))
                        Text(rupiah(sum), style = MaterialTheme.typography.titleLarge.copy(color = ink, fontWeight = FontWeight.ExtraBold))
                    }
                    if (receipt.total > 0) {
                        val match = receipt.total == sum
                        Row(
                            Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 8.dp).clip(RoundedCornerShape(10.dp))
                                .background(if (match) MaterialTheme.colorScheme.primary.copy(alpha = 0.1f) else x.expense.copy(alpha = 0.1f)).padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(if (match) Icons.Filled.CheckCircle else Icons.Filled.Warning, null, tint = if (match) MaterialTheme.colorScheme.primary else x.expense, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                if (match) "Cocok dengan total di struk"
                                else "Total di struk ${rupiah(receipt.total)}. Selisih ${rupiah(kotlin.math.abs(receipt.total - sum))}, cek lagi barangnya.",
                                style = MaterialTheme.typography.bodySmall, color = if (match) x.income else x.expense,
                            )
                        }
                    }
                }
                ZigZagEdge(paper, top = false)
            }

            Spacer(Modifier.height(20.dp))
            Text("Bayar pakai", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            WalletPicker(wallets, walletId, balances, { walletId = it })
            Spacer(Modifier.height(16.dp))
            Text("Kategori", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(Categories.pengeluaran) { c ->
                    val sel = c == category
                    val s = catStyle(c)
                    FilterChip(
                        selected = sel, onClick = { category = c }, label = { Text(c) },
                        leadingIcon = { Icon(s.icon, null, tint = s.color, modifier = Modifier.size(18.dp)) },
                        shape = RoundedCornerShape(14.dp),
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = s.color.copy(alpha = 0.16f)),
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
        }

        Row(
            Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceContainerLowest).navigationBarsPadding().padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedButton(onClick = onRetake, shape = RoundedCornerShape(16.dp), modifier = Modifier.weight(1f).height(52.dp)) {
                Icon(Icons.Filled.Replay, null); Spacer(Modifier.width(6.dp)); Text("Foto Ulang")
            }
            Button(
                onClick = { onSave(merchant.trim(), category, items.toList(), walletId) },
                enabled = items.any { it.name.isNotBlank() && it.total != 0L },
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = x.strongButton, contentColor = Color.White),
                modifier = Modifier.weight(1.4f).height(52.dp),
            ) { Icon(Icons.Filled.Check, null); Spacer(Modifier.width(6.dp)); Text("Simpan", style = MaterialTheme.typography.titleMedium) }
        }
    }

    editing?.let { idx ->
        val start = if (idx >= 0) items[idx] else EditableItem("", 1, 0)
        ItemEditor(
            start,
            canDelete = idx >= 0,
            onDismiss = { editing = null },
            onDelete = { items.removeAt(idx); editing = null },
            onSave = { v -> if (idx >= 0) items[idx] = v else items.add(v); editing = null },
        )
    }
}

@Composable
private fun ItemEditor(
    start: EditableItem, canDelete: Boolean,
    onDismiss: () -> Unit, onDelete: () -> Unit, onSave: (EditableItem) -> Unit,
) {
    val x = AppColors.extra
    var name by remember { mutableStateOf(start.name) }
    var qty by remember { mutableStateOf(start.qty.toString()) }
    var total by remember { mutableStateOf(if (start.total == 0L) "" else start.total.toString()) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (canDelete) "Ubah barang" else "Tambah barang") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text("Nama barang") }, singleLine = true, shape = RoundedCornerShape(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        qty, { qty = it.filter(Char::isDigit) }, label = { Text("Qty") }, singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(0.4f),
                    )
                    OutlinedTextField(
                        total, { total = it.filter(Char::isDigit) }, label = { Text("Subtotal") }, singleLine = true,
                        prefix = { Text("Rp ") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(0.6f),
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(EditableItem(name.trim(), qty.toIntOrNull() ?: 1, parseRupiah(total) ?: 0)) }, enabled = name.isNotBlank()) { Text("Simpan") }
        },
        dismissButton = {
            Row {
                if (canDelete) TextButton(onClick = onDelete) { Text("Hapus", color = x.expense) }
                TextButton(onClick = onDismiss) { Text("Batal") }
            }
        },
    )
}
