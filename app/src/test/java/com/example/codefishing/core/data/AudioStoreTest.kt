package com.example.codefishing.core.data

import com.example.codefishing.core.audio.Bgm
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * Menguji logika murni AudioStore: pembacaan nilai lagu tersimpan dan penjepitan volume.
 * Bagian yang butuh Android Context (persistensi) diuji lewat emulator.
 */
class AudioStoreTest {

    @Test
    fun `nilai kosong memakai lagu bawaan laut`() {
        assertEquals(Bgm.Laut, bacaLaguDariNilai(null))
        assertEquals(Bgm.Laut, LAGU_BAWAAN)
    }

    @Test
    fun `tanda hubung berarti hening`() {
        assertNull(bacaLaguDariNilai("-"))
    }

    @Test
    fun `nama trek pilihan dikenali`() {
        assertEquals(Bgm.Jepang, bacaLaguDariNilai("Jepang"))
        assertEquals(Bgm.Piano, bacaLaguDariNilai("Piano"))
        assertEquals(Bgm.Klasik, bacaLaguDariNilai("Klasik"))
        assertEquals(Bgm.Laut, bacaLaguDariNilai("Laut"))
    }

    @Test
    fun `trek khusus layar tidak bisa dipulihkan sebagai pilihan`() {
        assertFalse(Bgm.Badai.pilihan)
        assertFalse(Bgm.Akuarium.pilihan)
        assertEquals(Bgm.Laut, bacaLaguDariNilai("Badai"))
        assertEquals(Bgm.Laut, bacaLaguDariNilai("Akuarium"))
    }

    @Test
    fun `nama tak dikenal jatuh ke lagu bawaan`() {
        assertEquals(Bgm.Laut, bacaLaguDariNilai("Diskotik"))
    }

    @Test
    fun `volume dijepit ke rentang nol sampai satu`() {
        assertEquals(0f, batasVolume(-0.5f), 0f)
        assertEquals(1f, batasVolume(2f), 0f)
        assertEquals(0.4f, batasVolume(0.4f), 0.0001f)
    }
}
