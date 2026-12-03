package com.example.codefishing.core.audio

import com.example.codefishing.core.nav.Screen
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * Menguji aturan pemilihan trek per layar tanpa Android: lagu utama untuk layar non-peta,
 * tema peta untuk stage, Badai untuk Boss, dan ambience untuk Akuarium.
 */
class TemaMusikTest {

    @Test
    fun `layar non-peta memakai lagu utama`() {
        assertNull(TemaMusik.untuk(Screen.Home))
        assertNull(TemaMusik.untuk(Screen.Koleksi))
        assertNull(TemaMusik.untuk(Screen.Sandbox))
        assertNull(TemaMusik.untuk(Screen.Pengaturan))
    }

    @Test
    fun `stage pasifik memakai jepang`() {
        assertEquals(Bgm.Jepang, TemaMusik.untuk(Screen.Materi, nomorStage = 1))
        assertEquals(Bgm.Jepang, TemaMusik.untuk(Screen.Kuis, nomorStage = 10))
    }

    @Test
    fun `stage antartika memakai piano`() {
        assertEquals(Bgm.Piano, TemaMusik.untuk(Screen.Kuis, nomorStage = 11))
        assertEquals(Bgm.Piano, TemaMusik.untuk(Screen.HasilStage, nomorStage = 19))
    }

    @Test
    fun `boss memakai badai`() {
        assertEquals(Bgm.Badai, TemaMusik.untuk(Screen.Boss, nomorStage = 20))
    }

    @Test
    fun `akuarium memakai ambience`() {
        assertEquals(Bgm.Akuarium, TemaMusik.untuk(Screen.Akuarium))
    }

    @Test
    fun `peta mengikuti peta yang tampil`() {
        assertEquals(Bgm.Jepang, TemaMusik.untuk(Screen.Peta, antartika = false))
        assertEquals(Bgm.Piano, TemaMusik.untuk(Screen.Peta, antartika = true))
    }
}
