package com.example.codefishing.frontend.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Uji aturan penyorotan materi.
 *
 * Yang diuji adalah fungsi murni [sorotMateri] — bukan tampilannya — karena kesalahan yang paling
 * mudah terjadi di sini adalah regex yang meleset atau rentang yang bertumpuk, dan itu tidak
 * terlihat dari tangkapan layar.
 */
class SorotMateriTest {

    private fun sorot(teks: String): AnnotatedString =
        sorotMateri(teks, aksen = Color.Red)

    /** Ada gaya yang menutupi seluruh [potongan] pada [teks]? */
    private fun tersorot(anotasi: AnnotatedString, potongan: String): Boolean {
        val mulai = anotasi.text.indexOf(potongan)
        if (mulai < 0) return false
        val akhir = mulai + potongan.length
        return anotasi.spanStyles.any { it.start <= mulai && it.end >= akhir }
    }

    @Test
    fun `panggilan fungsi disorot termasuk kurungnya`() {
        assertTrue(tersorot(sorot("print() menampilkan teks ke layar."), "print()"))
    }

    @Test
    fun `panggilan fungsi dengan argumen disorot utuh`() {
        val teks = "range(10, 0, -2) melompat sebesar step."
        assertTrue(tersorot(sorot(teks), "range(10, 0, -2)"))
    }

    @Test
    fun `operator pembanding dan penugasan sama-sama disorot`() {
        val teks = "Tanda = memasukkan nilai, == membandingkan apakah sama."
        val anotasi = sorot(teks)
        assertTrue(tersorot(anotasi, "="))
        assertTrue(tersorot(anotasi, "=="))
    }

    @Test
    fun `kata kunci python disorot`() {
        assertTrue(tersorot(sorot("while mengulang blok kode selama kondisinya benar."), "while"))
    }

    @Test
    fun `istilah pelajaran disorot tanpa peduli huruf besar kecil`() {
        val anotasi = sorot("Variabel menyimpan nilai.")
        assertTrue(tersorot(anotasi, "Variabel"))
        assertTrue(tersorot(anotasi, "nilai"))
    }

    @Test
    fun `istilah dua kata menang atas potongan katanya`() {
        // "bilangan bulat" harus jadi satu sorotan, bukan dua.
        val anotasi = sorot("int adalah bilangan bulat.")
        assertTrue(tersorot(anotasi, "bilangan bulat"))
    }

    @Test
    fun `tanda minus pada kata gabung tidak disorot sebagai operator`() {
        val anotasi = sorot("Dictionary menyimpan pasangan key-value.")
        val minus = anotasi.text.indexOf('-')
        assertTrue(minus > 0)
        assertFalse(anotasi.spanStyles.any { it.start <= minus && it.end > minus })
    }

    @Test
    fun `rentang sorotan tidak pernah bertumpuk`() {
        val contoh = listOf(
            "print() menampilkan teks ke layar. Teks ditulis di dalam tanda kutip.",
            "if bisa berada di dalam while, dan kondisinya dicek tiap putaran. Operator % memberi sisa bagi, jadi n % 2 == 0 berarti n genap.",
            "for dapat mengiterasi setiap elemen dalam list. Gunakan for item in list atau for i in range(len(list)).",
            "String punya banyak method seperti upper(), lower(), split(), replace(), dan strip(). F-string format output dengan {}.",
        )
        for (teks in contoh) {
            val gaya = sorot(teks).spanStyles.sortedBy { it.start }
            for (i in 1 until gaya.size) {
                assertTrue(
                    "Rentang bertumpuk pada: $teks",
                    gaya[i - 1].end <= gaya[i].start,
                )
            }
        }
    }

    @Test
    fun `tidak ada sorotan berlatar - penekanan hanya lewat warna`() {
        val contoh = listOf(
            "Variabel menyimpan nilai.",
            "if bisa berada di dalam while, dan kondisinya dicek tiap putaran.",
            "range(n) menghasilkan angka 0 sampai n-1.",
        )
        for (teks in contoh) {
            val gaya = sorot(teks).spanStyles
            assertTrue(
                "Masih ada sorotan berlatar pada: $teks",
                gaya.none { it.item.background != Color.Unspecified },
            )
        }
    }

    @Test
    fun `teks tanpa penanda tetap utuh`() {
        val asli = "Siapkan dirimu untuk ujian akhir perairan."
        val anotasi = sorot(asli)
        assertEquals(asli, anotasi.text)
    }

    @Test
    fun `isi teks tidak pernah berubah oleh penyorotan`() {
        val asli = "Variabel menyimpan nilai. Tanda = memasukkan nilai di kanan ke nama di kiri."
        assertEquals(asli, sorot(asli).text)
    }
}
