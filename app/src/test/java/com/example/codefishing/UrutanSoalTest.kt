package com.example.codefishing

import com.example.codefishing.pemula.PilihanKuis
import com.example.codefishing.pemula.SoalKuis
import com.example.codefishing.pemula.urutanSoal
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test
import kotlin.random.Random

class UrutanSoalTest {
    private fun soal(n: Int) = SoalKuis(
        id = n,
        teks = "Soal $n",
        kode = "",
        pembahasan = "",
        poin = 25,
        pilihan = listOf(PilihanKuis(n, "Benar", true)),
    )

    @Test
    fun percobaanPertamaJugaDiacak() {
        val daftar = (1..10).map(::soal)
        val hasil = urutanSoal(daftar, random = Random(42))
        assertEquals(daftar.map { it.id }.toSet(), hasil.map { it.id }.toSet())
        assertNotEquals(daftar.map { it.id }, hasil.map { it.id })
    }

    @Test
    fun ukuranDanIsiTidakBerubah() {
        val daftar = (1..5).map(::soal)
        val hasil = urutanSoal(daftar, random = Random(11))
        assertEquals(daftar.size, hasil.size)
        assertEquals(daftar.map { it.id }.toSet(), hasil.map { it.id }.toSet())
    }

    @Test
    fun satuSoalTidakPerluDiacak() {
        val daftar = listOf(soal(1))
        assertEquals(daftar, urutanSoal(daftar))
    }
}
