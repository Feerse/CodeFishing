package com.example.codefishing.core.data

import android.content.Context
import androidx.core.content.edit
import com.example.codefishing.core.audio.Bgm
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Pengaturan audio aplikasi: saklar efek suara, saklar musik, volume musik, dan lagu utama.
 *
 * Disimpan di SharedPreferences (bukan Room) karena dibaca sebelum database siap dan dipakai oleh
 * [com.example.codefishing.core.audio.AudioManager] sejak aplikasi dibuka. Sebelumnya pengaturan
 * suara terpecah antara tabel `pengaturan` (Room) dan SharedPreferences progres, sehingga saklar
 * bisa menampilkan nilai yang berbeda dari yang benar-benar dipakai pemutar audio. Sekarang hanya
 * ada satu sumber kebenaran: kelas ini.
 */
class AudioStore(context: Context) {
    private val appContext = context.applicationContext
    private val sp = appContext.getSharedPreferences("codefishing_audio", Context.MODE_PRIVATE)

    // Migrasi harus berjalan sebelum nilai awal dibaca di bawah.
    init {
        migrasiSekali()
    }

    private val _musikOn = MutableStateFlow(sp.getBoolean(KUNCI_MUSIK, true))
    val musikOn: StateFlow<Boolean> = _musikOn.asStateFlow()

    private val _sfxOn = MutableStateFlow(sp.getBoolean(KUNCI_SFX, true))
    val sfxOn: StateFlow<Boolean> = _sfxOn.asStateFlow()

    private val _volume = MutableStateFlow(batasVolume(sp.getFloat(KUNCI_VOLUME, VOLUME_BAWAAN)))
    val volume: StateFlow<Float> = _volume.asStateFlow()

    private val _lagu = MutableStateFlow(bacaLaguDariNilai(sp.getString(KUNCI_LAGU, null)))
    /** Lagu utama untuk layar non-peta. Selalu ada; hening diatur lewat saklar musik. */
    val lagu: StateFlow<Bgm> = _lagu.asStateFlow()

    // Pembacaan langsung untuk AudioManager (tanpa collect).
    val musikAktif: Boolean get() = _musikOn.value
    val sfxAktif: Boolean get() = _sfxOn.value
    val volumeSekarang: Float get() = _volume.value
    val laguSekarang: Bgm get() = _lagu.value

    fun setMusik(on: Boolean) {
        _musikOn.value = on
        sp.edit { putBoolean(KUNCI_MUSIK, on) }
    }

    fun setSfx(on: Boolean) {
        _sfxOn.value = on
        sp.edit { putBoolean(KUNCI_SFX, on) }
    }

    fun setVolume(nilai: Float) {
        val v = batasVolume(nilai)
        _volume.value = v
        sp.edit { putFloat(KUNCI_VOLUME, v) }
    }

    fun setLagu(track: Bgm) {
        _lagu.value = track
        sp.edit { putString(KUNCI_LAGU, track.name) }
    }

    /**
     * Menyalin pengaturan versi lama (saklar di `codefishing_progress`, lagu per-area di
     * `codefishing_musik`) ke berkas baru satu kali. Pilihan area yang dipakai adalah "Peta",
     * lalu "Beranda", karena itu dua layar yang paling sering dibuka.
     */
    private fun migrasiSekali() {
        if (sp.getBoolean(KUNCI_MIGRASI, false)) return
        val lamaProgress = appContext.getSharedPreferences("codefishing_progress", Context.MODE_PRIVATE)
        val lamaMusik = appContext.getSharedPreferences("codefishing_musik", Context.MODE_PRIVATE)
        sp.edit {
            if (!sp.contains(KUNCI_MUSIK)) {
                putBoolean(KUNCI_MUSIK, lamaProgress.getBoolean("music_on", true))
            }
            if (!sp.contains(KUNCI_SFX)) {
                putBoolean(KUNCI_SFX, lamaProgress.getBoolean("sfx_on", true))
            }
            if (!sp.contains(KUNCI_LAGU)) {
                val nilai = lamaMusik.getString("musik_peta", null)
                    ?: lamaMusik.getString("musik_beranda", null)
                putString(KUNCI_LAGU, bacaLaguDariNilai(nilai).name)
            }
            putBoolean(KUNCI_MIGRASI, true)
        }
    }

    private companion object {
        const val KUNCI_MUSIK = "musik_on"
        const val KUNCI_SFX = "sfx_on"
        const val KUNCI_VOLUME = "volume_musik"
        const val KUNCI_LAGU = "lagu"
        const val KUNCI_MIGRASI = "migrasi_v1"
        const val VOLUME_BAWAAN = 0.38f
    }
}

/**
 * Lagu bawaan aplikasi: trek asli yang dulu dipakai di semua layar. Dipakai saat pemain belum
 * pernah memilih lagu.
 */
internal val LAGU_BAWAAN: Bgm = Bgm.Laut

/**
 * Nilai lagu tersimpan: `null` (belum pernah diatur) = [LAGU_BAWAAN].
 *
 * Hanya trek dengan [Bgm.pilihan] yang boleh dipulihkan dari penyimpanan. Trek yang terikat layar
 * (Badai, Akuarium) tidak pernah jadi pilihan pemain, jadi nilai lama seperti itu jatuh ke bawaan.
 * Nilai hening lama (`"-"`) juga jatuh ke bawaan karena sekarang hening diatur lewat saklar musik.
 */
internal fun bacaLaguDariNilai(nilai: String?): Bgm = when (nilai) {
    null -> LAGU_BAWAAN
    else -> Bgm.entries.firstOrNull { it.name == nilai && it.pilihan } ?: LAGU_BAWAAN
}

/** Menjaga volume tetap di rentang 0..1. */
internal fun batasVolume(nilai: Float): Float = nilai.coerceIn(0f, 1f)
