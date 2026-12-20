package com.catatkeuangan.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.catatkeuangan.app.data.Categories
import com.catatkeuangan.app.data.TxType
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddTransactionScreen(
    type: TxType,
    onSave: (TxType, Long, String, String, Long) -> Unit,
    onBack: () -> Unit,
) {
    val income = type == TxType.PEMASUKAN
    val cats = if (income) Categories.pemasukan else Categories.pengeluaran
    val accent = if (income) Hijau else Merah
    var amountText by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable { mutableStateOf(cats.first()) }
    var note by rememberSaveable { mutableStateOf("") }
    var date by rememberSaveable { mutableLongStateOf(System.currentTimeMillis()) }
    var showDate by rememberSaveable { mutableStateOf(false) }
    val amount = parseRupiah(amountText)
    val pretty = amount?.let { NumberFormat.getNumberInstance(Locale("in", "ID")).format(it) } ?: "0"

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        // Header bergradasi + input nominal besar
        Box(
            Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
                .background(if (income) GradasiUtama else GradasiMerah)
                .statusBarsPadding()
                .padding(bottom = 28.dp),
        ) {
            Column {
                Row(Modifier.padding(horizontal = 4.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Kembali", tint = Color.White) }
                    Text(
                        if (income) "Tambah Pemasukan" else "Tambah Pengeluaran",
                        color = Color.White, style = MaterialTheme.typography.titleLarge,
                    )
                }
                Text(
                    "Jumlah", color = Color.White.copy(alpha = 0.8f), style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.fillMaxWidth().padding(top = 12.dp), textAlign = TextAlign.Center,
                )
                Box(Modifier.fillMaxWidth().padding(horizontal = 24.dp), contentAlignment = Alignment.Center) {
                    BasicTextField(
                        value = amountText,
                        onValueChange = { amountText = it.filter(Char::isDigit).take(12) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        cursorBrush = SolidColor(Color.White),
                        textStyle = MaterialTheme.typography.headlineLarge.copy(color = Color.Transparent, fontSize = 1.sp),
                        decorationBox = { inner ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Rp ", color = Color.White.copy(alpha = 0.8f), fontSize = 26.sp, fontWeight = FontWeight.Bold)
                                Text(pretty, color = if (amount == null) Color.White.copy(alpha = 0.5f) else Color.White, fontSize = 42.sp, fontWeight = FontWeight.ExtraBold)
                                Box(Modifier.width(1.dp)) { inner() }
                            }
                        },
                    )
                }
            }
        }

        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text("Kategori", style = MaterialTheme.typography.titleMedium)
            FlowRow(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                maxItemsInEachRow = 4,
            ) {
                cats.forEach { c ->
                    val sel = c == category
                    val s = catStyle(c)
                    Column(
                        Modifier.weight(1f)
                            .clip(RoundedCornerShape(18.dp))
                            .background(if (sel) s.color.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceContainerLowest)
                            .border(2.dp, if (sel) s.color else Color.Transparent, RoundedCornerShape(18.dp))
                            .clickable { category = c }
                            .padding(vertical = 12.dp, horizontal = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        CategoryIcon(c, 40.dp)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            c.replace(" & ", " &\n"), style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center,
                            fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium, maxLines = 2, minLines = 2,
                        )
                    }
                }
                // isi sisa kolom agar ukuran kotak seragam
                repeat((4 - cats.size % 4) % 4) { Spacer(Modifier.weight(1f)) }
            }

            Surface(shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.surfaceContainerLowest) {
                Column {
                    TextField(
                        value = note, onValueChange = { note = it },
                        placeholder = { Text("Tulis catatan (opsional)") },
                        leadingIcon = { Icon(Icons.Filled.EditNote, null, tint = accent) },
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent, unfocusedContainerColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent,
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant)
                    Row(
                        Modifier.fillMaxWidth().clickable { showDate = true }.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Filled.CalendarMonth, null, tint = accent)
                        Spacer(Modifier.width(12.dp))
                        Text(tanggal(date), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                        Text("Ubah", color = accent, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        Button(
            onClick = { onSave(type, amount ?: 0, category, note.trim(), date) },
            enabled = amount != null && amount > 0,
            colors = ButtonDefaults.buttonColors(containerColor = accent),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(20.dp).height(56.dp),
        ) {
            Icon(Icons.Filled.Check, null); Spacer(Modifier.width(8.dp))
            Text("Simpan", style = MaterialTheme.typography.titleMedium)
        }
    }

    if (showDate) {
        val state = rememberDatePickerState(initialSelectedDateMillis = date)
        DatePickerDialog(
            onDismissRequest = { showDate = false },
            confirmButton = {
                TextButton(onClick = { state.selectedDateMillis?.let { date = it }; showDate = false }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { showDate = false }) { Text("Batal") } },
        ) { DatePicker(state) }
    }
}
