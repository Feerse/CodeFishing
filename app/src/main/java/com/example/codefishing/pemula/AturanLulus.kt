package com.example.codefishing.pemula

/**
 * Jumlah jawaban benar minimal agar skor `benar * 100 / total` (pembulatan
 * ke bawah) mencapai [ambangPersen]. Misalnya 15 soal dengan ambang 75%
 * membutuhkan 12 jawaban benar, dan 20 soal dengan ambang 80% membutuhkan 16.
 */
fun minimalBenar(total: Int, ambangPersen: Int): Int {
    if (total <= 0) return 0
    if (ambangPersen <= 0) return 0
    return ((total * ambangPersen) + 99) / 100
}
