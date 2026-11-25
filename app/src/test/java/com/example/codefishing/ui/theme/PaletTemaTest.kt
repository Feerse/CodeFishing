package com.example.codefishing.ui.theme

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.pow

/**
 * Penjaga palet: setiap pasangan teks/latar yang dipakai di layar harus lolos ambang kontras
 * WCAG AA 4,5:1. Tema gelap sejak awal sudah dirancang, tema terang dulu hanya inversi sehingga
 * beberapa label (mis. stage terkunci di peta) jatuh ke ~2,3:1. Tes ini mengunci nilai hasil
 * penyetelan ulang agar tidak mundur saat warna diubah lagi.
 */
class PaletTemaTest {

    private fun kanal(c: Float): Double {
        val v = c.toDouble()
        return if (v <= 0.04045) v / 12.92 else ((v + 0.055) / 1.055).pow(2.4)
    }

    private fun luminansi(c: Color): Double =
        0.2126 * kanal(c.red) + 0.7152 * kanal(c.green) + 0.0722 * kanal(c.blue)

    private fun kontras(a: Color, b: Color): Double {
        val x = luminansi(a)
        val y = luminansi(b)
        val terang = maxOf(x, y)
        val gelap = minOf(x, y)
        return (terang + 0.05) / (gelap + 0.05)
    }

    private fun cek(nama: String, depan: Color, belakang: Color) {
        val rasio = kontras(depan, belakang)
        assertTrue(
            "$nama hanya ${"%.2f".format(rasio)}:1, minimal 4,5:1",
            rasio >= 4.5,
        )
    }

    @Test
    fun temaTerangTeksUtamaLolosKontras() {
        val w = WarnaTerang
        cek("teks utama di kartu", OnLight, w.kartu)
        cek("teks redup di kartu", OnLightMuted, w.kartu)
        cek("teks utama di latar atas", OnLight, w.latarAtas)
        cek("teks utama di latar bawah", OnLight, w.latarBawah)
        cek("koral tinta di kartu", PrimaryLight, w.kartu)
        cek("teks tombol utama", w.diAksi, w.aksi)
    }

    @Test
    fun temaTerangLabelPetaLolosKontras() {
        val w = WarnaTerang
        // Label stage terkunci dulu diredupkan di atas label putih -> 2,3:1 dan tak terbaca.
        cek("label stage terkunci", w.petaTeksTerkunci, Color(0xFFFFFFFF))
        cek("label stage terbuka", w.petaTeks, Color(0xFFFFFFFF))
        cek("teks peta di laut", w.petaTeks, w.petaLatar)
        cek("teks redup peta di laut", w.petaTeksRedup, w.petaLatar)
    }

    @Test
    fun temaTerangBlokKodeDanStatusLolosKontras() {
        val w = WarnaTerang
        cek("teks kode", w.kodeTeks, w.kodeLatar)
        cek("kata kunci kode", w.kodeKataKunci, w.kodeLatar)
        cek("komentar kode", w.kodeKomentar, w.kodeLatar)
        cek("teks sukses", w.suksesTeks, w.suksesLatar)
        cek("teks peringatan", w.peringatanTeks, w.peringatanLatar)
        cek("teks bahaya", w.bahayaTeks, w.bahayaLatar)
    }

    @Test
    fun chipKelangkaanTerbacaDiTemaTerang() {
        val w = WarnaTerang
        val kartu = w.kartu
        cek("chip biasa", w.rarityBiasa, kartu)
        cek("chip langka", w.rarityLangka, kartu)
        cek("chip epik", w.rarityEpik, kartu)
        cek("chip legenda", w.rarityLegenda, kartu)
        cek("chip mitos", w.rarityMitos, kartu)
    }

    @Test
    fun temaGelapTetapLolosKontras() {
        val w = WarnaGelap
        cek("teks utama di kartu", OnDark, w.kartu)
        cek("teks redup di kartu", OnDarkMuted, w.kartu)
        cek("teks utama di latar", OnDark, w.latarAtas)
        cek("koral di latar", Primary, w.latarAtas)
        cek("teks tombol utama", w.diAksi, w.aksi)
        cek("teks kode", w.kodeTeks, w.kodeLatar)
        cek("komentar kode", w.kodeKomentar, w.kodeLatar)
    }

    @Test
    fun keduaTemaMemakaiWarnaAksiYangSama() {
        // Koral adalah identitas aplikasi: isi tombol tidak berubah antar tema, hanya warna
        // teks di atasnya yang menyesuaikan kontras.
        assertTrue(kontras(WarnaTerang.aksi, WarnaGelap.aksi) < 1.01)
    }
}
