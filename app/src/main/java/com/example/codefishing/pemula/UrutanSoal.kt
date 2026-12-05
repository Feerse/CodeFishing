package com.example.codefishing.pemula

import kotlin.random.Random

/**
 * Urutan soal untuk satu sesi kuis Mode Pemula.
 *
 * Seluruh soal selalu diacak, termasuk percobaan pertama, supaya pemain tidak bisa menghafal
 * pola urutan. Urutan yang terpilih disimpan di sesi agar soal yang sedang dikerjakan tidak
 * berpindah saat layar dibuka kembali.
 */
fun urutanSoal(
    soal: List<SoalKuis>,
    random: Random = Random.Default,
): List<SoalKuis> {
    if (soal.size <= 1) return soal
    return soal.shuffled(random)
}
