package com.example.codefishing

import com.example.codefishing.pemula.AksesSandbox
import com.example.codefishing.pemula.PengalamanPython
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Gerbang Mode Sandbox: pemain baru menunggu beberapa stage, pemain yang sudah bisa Python
 * (atau membuka sendiri dari layar gerbang) langsung masuk.
 */
class AksesSandboxTest {
    @Test
    fun pemainBaruTerkunciSebelumSyarat() {
        for (selesai in 0 until AksesSandbox.SYARAT_STAGE) {
            assertFalse(
                "selesai=$selesai seharusnya masih terkunci",
                AksesSandbox.terbuka(PengalamanPython.BARU, selesai, dibukaManual = false),
            )
        }
    }

    @Test
    fun pemainBaruTerbukaTepatDiSyarat() {
        assertTrue(
            AksesSandbox.terbuka(
                PengalamanPython.BARU,
                AksesSandbox.SYARAT_STAGE,
                dibukaManual = false,
            ),
        )
        assertTrue(
            AksesSandbox.terbuka(
                PengalamanPython.BARU,
                AksesSandbox.SYARAT_STAGE + 4,
                dibukaManual = false,
            ),
        )
    }

    @Test
    fun sudahBisaPythonLangsungTerbuka() {
        assertTrue(AksesSandbox.terbuka(PengalamanPython.MAHIR, 0, dibukaManual = false))
    }

    @Test
    fun dibukaManualMengabaikanProgres() {
        assertTrue(AksesSandbox.terbuka(PengalamanPython.BARU, 0, dibukaManual = true))
        assertTrue(AksesSandbox.terbuka(null, 0, dibukaManual = true))
    }

    @Test
    fun belumMenjawabIkutProgres() {
        assertFalse(AksesSandbox.terbuka(null, 0, dibukaManual = false))
        assertTrue(
            AksesSandbox.terbuka(
                null,
                AksesSandbox.SYARAT_STAGE,
                dibukaManual = false,
            ),
        )
    }

    @Test
    fun sisaDanProgres() {
        assertEquals(AksesSandbox.SYARAT_STAGE, AksesSandbox.sisaStage(0))
        assertEquals(1, AksesSandbox.sisaStage(AksesSandbox.SYARAT_STAGE - 1))
        assertEquals(0, AksesSandbox.sisaStage(AksesSandbox.SYARAT_STAGE))
        assertEquals(0, AksesSandbox.sisaStage(AksesSandbox.SYARAT_STAGE + 3))
        assertEquals(0f, AksesSandbox.progres(0))
        assertEquals(1f, AksesSandbox.progres(AksesSandbox.SYARAT_STAGE))
        assertEquals(1f, AksesSandbox.progres(AksesSandbox.SYARAT_STAGE + 3))
    }
}
