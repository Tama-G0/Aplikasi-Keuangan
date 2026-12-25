package com.catatkeuangan.app.ocr

/** Satu baris barang hasil baca struk. */
data class ParsedItem(
    val name: String,
    val qty: Int,
    val unitPrice: Long,
    val total: Long,
)

/** Hasil baca satu struk. */
data class ParsedReceipt(
    val merchant: String,
    val items: List<ParsedItem>,
    val total: Long,
    /** Tanggal dalam format dd/MM/yyyy bila terbaca, selain itu null. */
    val dateText: String?,
) {
    val itemsSum: Long get() = items.sumOf { it.total }
}

/**
 * Membaca teks OCR struk minimarket (Indomaret, Alfamart, Alfamidi, dll.)
 * dan mengubahnya menjadi daftar barang + total.
 *
 * Input adalah daftar baris yang sudah disusun kiri-ke-kanan per baris
 * (lihat [OcrLineBuilder]). Parser ini sengaja bebas dari Android supaya
 * bisa diuji dengan unit test biasa.
 */
object ReceiptParser {

    private val KNOWN_MERCHANTS = listOf(
        "INDOMARET POINT", "INDOMARET", "ALFAMIDI", "ALFAMART", "ALFA EXPRESS",
        "LAWSON", "FAMILYMART", "FAMILY MART", "CIRCLE K", "SUPERINDO",
        "HYPERMART", "TRANSMART", "GIANT", "HERO", "YOMART", "SAMPOERNA",
    )

    /** Baris yang menandai bagian total/pembayaran: berhenti baca barang. */
    private val FOOTER_KEYWORDS = listOf(
        "TOTAL", "SUBTOTAL", "SUB TOTAL", "HARGA JUAL", "TUNAI", "CASH",
        "KEMBALI", "KEMBALIAN", "BAYAR", "DEBIT", "KREDIT", "QRIS", "GOPAY",
        "OVO", "DANA", "SHOPEEPAY", "LINKAJA", "FLAZZ", "E-MONEY", "EMONEY",
        "PPN", "DPP", "NON TUNAI", "VOUCHER", "JUMLAH", "GRAND",
    )

    /** Baris kepala/informasi toko yang bukan barang. */
    private val HEADER_KEYWORDS = listOf(
        "JL.", "JL ", "JLN", "JALAN", "KEC", "KAB", "KEL", "KELURAHAN", "KECAMATAN", "KABUPATEN",
        "DESA", "PROV", "KM", "BLOK", "RUKO", "GG.", "GANG", "KODE POS", "KSR", "TELP", "TLP", "NPWP", "KASIR", "PT.",
        "PT ", "TBK", "RT.", "RW.", "KEC.", "KAB.", "KOTA ", "NO.", "STRUK",
        "TGL", "TANGGAL", "JAM", "MEMBER", "KARTU", "POIN", "BON",
        "LAYANAN", "KONSUMEN", "SMS", "WA ", "WHATSAPP", "KRITIK", "SARAN",
        "TERIMA KASIH", "TERIMAKASIH", "HEMAT ANDA", "ANDA HEMAT",
    )

    private val DISCOUNT_KEYWORDS = listOf("DISC", "DISKON", "POTONGAN", "POT.", "HEMAT", "PROMO")

    private val DATE_REGEX = Regex("""\b(\d{1,2})[./-](\d{1,2})[./-](\d{2,4})\b""")

    /** Angka gaya Indonesia: 10.900 / 10,900 / 1.250.000 / 900 / -2.000 */
    private val MONEY_REGEX = Regex("""-?\(?\d{1,3}(?:[.,]\d{3})+\)?|-?\(?\d+\)?""")

    fun parse(lines: List<String>): ParsedReceipt {
        val clean = lines.map { normalize(it) }.filter { it.isNotBlank() }
        val merchant = detectMerchant(clean)
        val date = detectDate(clean)

        val merged = mergeWrappedNames(clean)

        val items = mutableListOf<ParsedItem>()
        var total: Long? = null
        var inFooter = false
        val start = itemsStartIndex(merged)

        for ((index, line) in merged.withIndex()) {
            if (index < start) continue
            val upper = line.uppercase()

            if (isTotalLine(upper)) {
                val amount = trailingNumbers(line).lastOrNull()
                if (amount != null && amount > 0 && total == null) total = amount
                inFooter = true
                continue
            }
            if (isFooterLine(upper)) {
                inFooter = true
                continue
            }
            if (inFooter) continue
            if (isHeaderLine(upper) || DATE_REGEX.containsMatchIn(line) || isSeparator(line)) continue
            if (merchant.isNotEmpty() && upper.contains(merchant.uppercase())) continue

            if (isDiscountLine(upper)) {
                val amount = trailingNumbers(line).lastOrNull() ?: continue
                val disc = -kotlin.math.abs(amount)
                if (items.isNotEmpty()) {
                    val last = items.removeAt(items.lastIndex)
                    items.add(last.copy(total = last.total + disc))
                }
                continue
            }

            parseItem(line)?.let { items.add(it) }
        }

        // Baris yang nilainya melebihi total struk pasti bukan barang (mis. NPWP / kode pos / telepon).
        val sane = items.filter { it.total <= MAX_ITEM_PRICE && (total == null || it.total <= total) }
        val finalTotal = total ?: sane.sumOf { it.total }
        return ParsedReceipt(merchant, sane, finalTotal, date)
    }

    private const val MAX_ITEM_PRICE = 50_000_000L

    /**
     * Struk minimarket diawali kepala toko (nama, alamat, NPWP) lalu baris tanggal/kasir,
     * baru setelah itu daftar barang. Cari penanda terakhir sebelum baris TOTAL yang
     * masih diikuti barang, dan mulai membaca barang setelahnya.
     */
    private fun itemsStartIndex(lines: List<String>): Int {
        val totalIdx = lines.indexOfFirst { isTotalLine(it.uppercase()) }.let { if (it < 0) lines.size else it }
        var start = 0
        for (i in 0 until totalIdx) {
            val l = lines[i]
            val u = l.uppercase()
            val marker = DATE_REGEX.containsMatchIn(l) || (isSeparator(l) && l.length >= 5) ||
                Regex("(^|[^A-Z])(KASIR|KSR|NPWP|BON|STRUK|TGL)([^A-Z]|$)").containsMatchIn(u)
            if (!marker) continue
            val hasItemAfter = (i + 1 until totalIdx).any { j ->
                val lu = lines[j].uppercase()
                !isHeaderLine(lu) && !isFooterLine(lu) && parseItem(lines[j]) != null
            }
            if (hasItemAfter) start = i + 1
        }
        return start
    }

    fun parse(text: String): ParsedReceipt = parse(text.lines())

    // ---------------------------------------------------------------------

    internal fun parseItem(line: String): ParsedItem? {
        // Pisahkan bagian nama (teks di depan) dan deretan angka di belakang.
        val tokens = line.split(Regex("\\s+")).filter { it.isNotEmpty() }
        val numbers = mutableListOf<Long>()
        var idx = tokens.size - 1
        while (idx >= 0 && numbers.size < 4) {
            val v = parseNumber(tokens[idx]) ?: break
            numbers.add(0, v)
            idx--
        }
        if (numbers.isEmpty() || idx < 0) return null
        val name = tokens.subList(0, idx + 1).joinToString(" ").trim().trimEnd('x', 'X', '@', ':').trim()
        if (name.count { it.isLetter() } < 2) return null

        // Interpretasi angka:
        //  [qty, harga, total]  |  [qty, total]  |  [total]
        //  Ada struk yang menulis qty dengan 'x' (2x) — sudah ikut terbaca sebagai angka.
        val nums = numbers.takeLast(3)
        val item = when (nums.size) {
            3 -> {
                val (q, p, t) = nums
                if (q in 1..999 && p > 0) ParsedItem(name, q.toInt(), p, t) else ParsedItem(name, 1, t, t)
            }
            2 -> {
                val (a, b) = nums
                when {
                    a in 1..999 && b >= 100 && b % a == 0L -> ParsedItem(name, a.toInt(), b / a, b)
                    a in 1..999 && b >= 100 -> ParsedItem(name, a.toInt(), b, b * a)
                    else -> ParsedItem(name, 1, b, b)
                }
            }
            else -> ParsedItem(name, 1, nums[0], nums[0])
        }
        // Harga barang yang masuk akal (min Rp100).
        if (item.total < 100 && item.total >= 0) return null
        // Nama yang mayoritas angka (mis. kode barang saja) diabaikan.
        if (name.replace(" ", "").all { it.isDigit() }) return null
        return item
    }

    /** Gabungkan nama barang panjang yang terpotong ke baris berikutnya berisi angka saja. */
    private fun mergeWrappedNames(lines: List<String>): List<String> {
        val out = mutableListOf<String>()
        var i = 0
        while (i < lines.size) {
            val cur = lines[i]
            val next = lines.getOrNull(i + 1)
            if (next != null && hasNoNumbers(cur) && isNumbersOnly(next) &&
                !isFooterLine(cur.uppercase()) && !isHeaderLine(cur.uppercase())
            ) {
                out.add("$cur $next")
                i += 2
            } else {
                out.add(cur)
                i++
            }
        }
        return out
    }

    private fun hasNoNumbers(s: String): Boolean {
        val last = s.split(Regex("\\s+")).lastOrNull { it.isNotEmpty() } ?: return false
        return parseNumber(last) == null && s.count { it.isLetter() } >= 3
    }
    private fun isNumbersOnly(s: String) =
        s.split(Regex("\\s+")).filter { it.isNotEmpty() }.let { t -> t.isNotEmpty() && t.all { parseNumber(it) != null } }

    private fun trailingNumbers(line: String): List<Long> =
        line.split(Regex("\\s+")).mapNotNull { parseNumber(it) }

    internal fun parseNumber(raw: String): Long? {
        var t = raw.trim().removePrefix("Rp").removePrefix("RP").removePrefix("rp").trim()
        t = t.trimEnd('x', 'X').trimStart('x', 'X', '@')
        // Kesalahan OCR umum: huruf O dibaca sebagai 0, l/I sebagai 1 di dalam angka
        if (t.any { it.isDigit() }) t = t.replace('O', '0').replace('o', '0')
        if (!MONEY_REGEX.matches(t)) return null
        val negative = t.startsWith("-") || t.startsWith("(")
        val digits = t.filter { it.isDigit() }
        if (digits.isEmpty() || digits.length > 12) return null
        val v = digits.toLong()
        return if (negative) -v else v
    }

    private fun isTotalLine(upper: String): Boolean {
        val u = upper.replace(" ", "")
        if (u.startsWith("TOTALITEM") || u.startsWith("TOTALQTY") || u.startsWith("TOTALDISC") ||
            u.startsWith("TOTALHEMAT") || u.startsWith("TOTALPPN")
        ) return false
        return u.startsWith("TOTAL") || u.startsWith("HARGAJUAL") || u.startsWith("TOTALBELANJA") ||
            u.startsWith("GRANDTOTAL") || u.startsWith("JUMLAHBAYAR")
    }

    private fun wordRegex(kw: String) = Regex("(^|[^A-Z0-9])" + Regex.escape(kw.trim()) + "([^A-Z0-9]|$)")
    private val footerRegexes by lazy { FOOTER_KEYWORDS.map { Regex("^" + Regex.escape(it) + "([^A-Z0-9]|$)") } }
    private val headerRegexes by lazy { HEADER_KEYWORDS.map { wordRegex(it) } }
    private val discountRegexes by lazy { DISCOUNT_KEYWORDS.map { wordRegex(it) } }

    private fun isFooterLine(upper: String): Boolean = footerRegexes.any { it.containsMatchIn(upper) }

    private fun isHeaderLine(upper: String): Boolean = headerRegexes.any { it.containsMatchIn(upper) }

    private fun isDiscountLine(upper: String): Boolean = discountRegexes.any { it.containsMatchIn(upper) }

    private fun isSeparator(line: String): Boolean = line.all { it == '-' || it == '=' || it == '*' || it == ' ' || it == '_' }

    private fun normalize(s: String): String = s.replace('\t', ' ').replace(Regex(" {2,}"), "  ").trim()

    private fun detectMerchant(lines: List<String>): String {
        val head = lines.take(8).joinToString(" ").uppercase()
        KNOWN_MERCHANTS.firstOrNull { head.contains(it) }?.let { name ->
            return name.split(" ").joinToString(" ") { w -> w.lowercase().replaceFirstChar { it.uppercase() } }
        }
        return lines.firstOrNull { it.count(Char::isLetter) >= 3 }?.take(40) ?: ""
    }

    private fun detectDate(lines: List<String>): String? {
        for (line in lines) {
            val m = DATE_REGEX.find(line) ?: continue
            val d = m.groupValues[1].toInt()
            val mo = m.groupValues[2].toInt()
            var y = m.groupValues[3].toInt()
            if (y < 100) y += 2000
            if (d in 1..31 && mo in 1..12 && y in 2000..2100) {
                return "%02d/%02d/%04d".format(d, mo, y)
            }
        }
        return null
    }
}
