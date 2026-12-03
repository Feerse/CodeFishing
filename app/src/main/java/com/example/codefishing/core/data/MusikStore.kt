package com.example.codefishing.core.data

import android.content.Context
import androidx.core.content.edit
import com.example.codefishing.core.audio.Bgm
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Kelompok layar yang punya satu pilihan musik sendiri.
 *
 * Dipisah per suasana, bukan per layar satu-satu: pemain tidak perlu mengatur ulang setiap kali
 * layar baru ditambahkan, dan pilihan yang terlalu banyak justru membingungkan. Layar yang butuh
 * konsentrasi (kuis, sandbox, materi baca) sengaja tidak masuk kelompok mana pun — di sana musik
 * dimatikan supaya pemain tidak dipaksa mendengar trek yang sama selama belajar.
 */
enum class AreaMusik(val label: String, val bawaan: Bgm?) {
    Beranda("Beranda", Bgm.Piano),
    Peta("Peta & belajar", Bgm.Jepang),
    Expert("Mode expert", Bgm.Jepang),
    Akuarium("Akuarium & koleksi", Bgm.Akuarium),
    Boss("Stage boss", Bgm.Badai),
}

/**
 * Menyimpan pilihan musik latar per kelompok layar.
 *
 * Disimpan di SharedPreferences, bukan di tabel `pengaturan` Room, karena musik dibaca sebelum
 * database siap (sama seperti tema dan kepadatan efek).
 *
 * Nilai `null` berarti hening. Pilihan ini hanya berlaku bila saklar Musik di Pengaturan menyala;
 * mematikan saklar menghentikan musik tanpa menghapus pilihan pemain.
 */
class MusikStore(context: Context) {
    private val sp = context.applicationContext
        .getSharedPreferences("codefishing_musik", Context.MODE_PRIVATE)

    private val _peta = MutableStateFlow(baca())
    val peta: StateFlow<Map<AreaMusik, Bgm?>> = _peta.asStateFlow()

    /** Trek yang dipakai untuk [area]; null berarti hening. */
    fun untuk(area: AreaMusik): Bgm? = _peta.value[area] ?: area.bawaan

    fun pilih(area: AreaMusik, track: Bgm?) {
        _peta.update { it + (area to track) }
        sp.edit { putString(kunci(area), track?.name ?: HENING) }
    }

    fun kembalikanBawaan() {
        _peta.value = AreaMusik.entries.associateWith { it.bawaan }
        sp.edit { clear() }
    }

    private fun baca(): Map<AreaMusik, Bgm?> = AreaMusik.entries.associateWith { area ->
        when (val nilai = sp.getString(kunci(area), null)) {
            null -> area.bawaan
            HENING -> null
            else -> Bgm.entries.firstOrNull { it.name == nilai } ?: area.bawaan
        }
    }

    private fun kunci(area: AreaMusik) = "musik_${area.name.lowercase()}"

    private companion object {
        const val HENING = "-"
    }
}
