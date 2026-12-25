package com.catatkeuangan.app.ocr

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class ReceiptParserTest {

    @Test
    fun indomaret() {
        val text = """
            INDOMARET
            PT. INDOMARCO PRISMATAMA
            NPWP : 01.337.994.6-092.000
            JL. MERDEKA NO. 12 BANDUNG
            19.12.26-14:22  2RF1/203/KASIR01
            AQUA 600ML        2    3.500    7.000
            CHITATO SAPI PGG 68G   1   10.900   10.900
            JAMUR ENOKI   1  8.500  8.500
            OVOMALTINE CRUNCHY   1  32.000  32.000
            DISC   -2.000
            HARGA JUAL :            56.400
            TOTAL              56.400
            TUNAI              60.000
            KEMBALI             3.600
            PPN  5.589
            LAYANAN KONSUMEN SMS/WA 0811 1500 280
        """.trimIndent()
        val r = ReceiptParser.parse(text)
        assertEquals("Indomaret", r.merchant)
        assertEquals(4, r.items.size)
        assertEquals(ParsedItem("AQUA 600ML", 2, 3500, 7000), r.items[0])
        assertEquals("CHITATO SAPI PGG 68G", r.items[1].name)
        assertEquals("JAMUR ENOKI", r.items[2].name)
        assertEquals(30000, r.items[3].total) // 32.000 - diskon 2.000
        assertEquals(56400, r.total)
        assertEquals(r.total, r.itemsSum)
        assertEquals("19/12/2026", r.dateText)
    }

    @Test
    fun alfamart() {
        val text = """
            ALFAMART
            PT.SUMBER ALFARIA TRIJAYA, TBK
            ALFA TOWER LT.12, ALAM SUTERA, TANGERANG
            NPWP : 01.336.238.9-054.000
            Bon 1AB2-123-45 Kasir : ANDI
            INDOMIE GORENG 85G   2   3,100   6,200
            TEH PUCUK HARUM 350ML
                  1   3,500   3,500
            SILVERQUEEN 62G   1   15,900   15,900
            Total Item  4
            Total Belanja        25,600
            Tunai               50,000
            Kembalian            24,400
            Tgl. 19-12-2026 14:30:21 V.2023.11.0
        """.trimIndent()
        val r = ReceiptParser.parse(text)
        assertEquals("Alfamart", r.merchant)
        assertEquals(3, r.items.size)
        assertEquals(ParsedItem("INDOMIE GORENG 85G", 2, 3100, 6200), r.items[0])
        assertEquals(ParsedItem("TEH PUCUK HARUM 350ML", 1, 3500, 3500), r.items[1])
        assertEquals(25600, r.total)
        assertNotNull(r.dateText)
    }

    /** Dari foto struk asli: alamat toko sempat terbaca sebagai barang. */
    @Test
    fun indomaretAddressNotItems() {
        val text = """
            INDOMARET
            PT. INDOMARCO PRISMATAMA
            TJILIK RIWUT KM 0 SUKAMARA  8.115.002.998
            KEC SUKAMARA KAB SUKAMARA,  74.172
            NPWP 01.337.994.6-092.000
            21.12.26-07:45  1.2.33  3RT2/021/KSR02
            P/C ICED PALM S LATT  1  25.000  25.000
            HARGA JUAL :  25.000
            TOTAL  25.000
            NON TUNAI  25.000
        """.trimIndent()
        val r = ReceiptParser.parse(text)
        assertEquals("Indomaret", r.merchant)
        assertEquals(listOf(ParsedItem("P/C ICED PALM S LATT", 1, 25000, 25000)), r.items)
        assertEquals(25000, r.total)
    }

    /** Tanpa baris tanggal pun, barang yang lebih mahal dari total struk dibuang. */
    @Test
    fun itemsAboveReceiptTotalDropped() {
        val text = """
            INDOMARET
            JALAN RAYA SUKAMARA KM 3  8.115.002.998
            KEC SUKAMARA KAB SUKAMARA  74.172
            AQUA 600ML  1  3.500  3.500
            TOTAL  3.500
        """.trimIndent()
        val r = ReceiptParser.parse(text)
        assertEquals(listOf(ParsedItem("AQUA 600ML", 1, 3500, 3500)), r.items)
    }

    @Test
    fun withoutTotalFallsBackToSum() {
        val r = ReceiptParser.parse(listOf("WARUNG BU SITI", "NASI GORENG  1  15.000  15.000", "ES TEH  2  4.000"))
        assertEquals(2, r.items.size)
        assertEquals(ParsedItem("ES TEH", 2, 2000, 4000), r.items[1])
        assertEquals(19000, r.total)
    }

    @Test
    fun numbers() {
        assertEquals(10900L, ReceiptParser.parseNumber("10.900"))
        assertEquals(10900L, ReceiptParser.parseNumber("10,900"))
        assertEquals(1250000L, ReceiptParser.parseNumber("Rp1.250.000"))
        assertEquals(-2000L, ReceiptParser.parseNumber("-2.000"))
        assertEquals(2L, ReceiptParser.parseNumber("2x"))
        assertEquals(null, ReceiptParser.parseNumber("600ML"))
    }
}
