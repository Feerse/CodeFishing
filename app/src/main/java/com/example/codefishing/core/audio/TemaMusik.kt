package com.example.codefishing.core.audio

import com.example.codefishing.core.nav.Screen
import com.example.codefishing.pemula.ProgresPeta

/**
 * Memilih trek musik untuk sebuah layar.
 *
 * Aturan disimpan di satu tempat supaya layar tidak menulis ulang logika yang sama:
 * - Layar non-peta (Home, Koleksi, Sandbox, ...) memakai lagu utama pilihan pemain di Pengaturan.
 * - Peta dan layar stage memakai tema petanya: Pasifik = Jepang, Antartika = Piano.
 * - Boss selalu Badai sebagai klimaks; Akuarium selalu ambience-nya sendiri.
 *
 * [untuk] mengembalikan `null` untuk "pakai lagu utama". Trek tetap (tema peta, Boss, Akuarium)
 * dikembalikan sebagai [Bgm] dan menang atas lagu utama.
 *
 * Khusus [Screen.Peta], pemanggilnya adalah `PetaScreen` sendiri karena hanya layar itu yang bisa
 * berganti peta tanpa berpindah layar. Layar lain memanggil [untuk] dari `App`.
 */
object TemaMusik {

    fun untuk(
        layar: Screen,
        nomorStage: Int? = null,
        antartika: Boolean = false,
    ): Bgm? = when (layar) {
        Screen.Boss -> Bgm.Badai
        Screen.Akuarium -> Bgm.Akuarium
        Screen.Peta -> temaPeta(antartika)
        Screen.Materi, Screen.Kuis, Screen.HasilStage, Screen.UmpanHabis -> when {
            nomorStage == null -> null
            ProgresPeta.diAntartika(nomorStage) -> Bgm.Piano
            else -> Bgm.Jepang
        }
        else -> null
    }

    /** Tema peta berdasarkan peta yang sedang tampil. */
    fun temaPeta(antartika: Boolean): Bgm = if (antartika) Bgm.Piano else Bgm.Jepang
}
