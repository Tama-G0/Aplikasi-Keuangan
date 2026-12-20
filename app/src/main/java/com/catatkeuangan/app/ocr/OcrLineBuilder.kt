package com.catatkeuangan.app.ocr

import android.content.Context
import android.net.Uri
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.Text
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.tasks.await

/**
 * Menjalankan OCR (ML Kit, offline di HP) lalu menyusun ulang potongan teks
 * menjadi baris struk kiri-ke-kanan. ML Kit sering memisahkan kolom nama
 * barang dan kolom harga menjadi blok berbeda; di sini keduanya disatukan
 * berdasarkan posisi vertikal.
 */
object OcrLineBuilder {

    suspend fun readReceipt(context: Context, uri: Uri): ParsedReceipt {
        val image = InputImage.fromFilePath(context, uri)
        val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
        try {
            val result = recognizer.process(image).await()
            return ReceiptParser.parse(buildRows(result))
        } finally {
            recognizer.close()
        }
    }

    private data class Piece(val text: String, val left: Int, val top: Int, val bottom: Int) {
        val centerY get() = (top + bottom) / 2
        val height get() = (bottom - top).coerceAtLeast(1)
    }

    fun buildRows(result: Text): List<String> {
        val pieces = result.textBlocks.flatMap { b -> b.lines }.mapNotNull { l ->
            val box = l.boundingBox ?: return@mapNotNull null
            Piece(l.text, box.left, box.top, box.bottom)
        }.sortedBy { it.centerY }

        val rows = mutableListOf<MutableList<Piece>>()
        for (p in pieces) {
            val row = rows.lastOrNull()
            if (row != null) {
                val ref = row.first()
                val tolerance = minOf(ref.height, p.height) * 0.6
                if (kotlin.math.abs(ref.centerY - p.centerY) <= tolerance) {
                    row.add(p); continue
                }
            }
            rows.add(mutableListOf(p))
        }
        return rows.map { r -> r.sortedBy { it.left }.joinToString("  ") { it.text } }
    }
}
