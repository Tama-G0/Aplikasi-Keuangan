package com.catatkeuangan.app.ui

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val ID = Locale("in", "ID")

fun rupiah(v: Long): String {
    val f = NumberFormat.getNumberInstance(ID)
    return (if (v < 0) "-Rp " else "Rp ") + f.format(kotlin.math.abs(v))
}

fun tanggal(millis: Long): String = SimpleDateFormat("EEE, d MMM yyyy", ID).format(Date(millis))
fun bulanIni(millis: Long): String = SimpleDateFormat("MMMM yyyy", ID).format(Date(millis))

/** "15.000" / "15000" / "Rp 15,000" -> 15000 */
fun parseRupiah(s: String): Long? = s.filter { it.isDigit() }.takeIf { it.isNotEmpty() && it.length <= 12 }?.toLong()
