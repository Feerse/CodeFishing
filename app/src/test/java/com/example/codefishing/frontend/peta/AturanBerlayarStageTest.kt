package com.example.codefishing.frontend.peta

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AturanBerlayarStageTest {
    @Test
    fun `stage tujuan yang berbeda memicu pelayaran`() {
        assertTrue(AturanBerlayarStage.perluBerlayar(3, 4))
        assertFalse(AturanBerlayarStage.perluBerlayar(3, 3))
        assertFalse(AturanBerlayarStage.perluBerlayar(3, null))
    }

    @Test
    fun `kapal maju ke kanan dan mundur ke kiri`() {
        assertTrue(AturanBerlayarStage.kekanan(3, 4))
        assertFalse(AturanBerlayarStage.kekanan(4, 3))
        assertTrue(AturanBerlayarStage.kekanan(10, 10))
    }

    @Test
    fun `zona pasifik memakai laut tropis dan antartika memakai laut es`() {
        assertEquals(SuasanaLaut.TROPIS, AturanBerlayarStage.suasana(1))
        assertEquals(SuasanaLaut.TROPIS, AturanBerlayarStage.suasana(10))
        assertEquals(SuasanaLaut.ES, AturanBerlayarStage.suasana(11))
        assertEquals(SuasanaLaut.ES, AturanBerlayarStage.suasana(20))
    }

    @Test
    fun `tujuan memakai nama stage dan nomor barunya`() {
        val t = AturanBerlayarStage.tujuan(3, 4, "List dan Loop", keBoss = false)
        assertEquals(4, t?.keNomor)
        assertEquals(3, t?.dariNomor)
        assertEquals("List dan Loop", t?.nama)
        assertFalse(t!!.keBoss)
    }

    @Test
    fun `tanpa nama memakai cadangan Stage N`() {
        val t = AturanBerlayarStage.tujuan(9, 10, "   ", keBoss = true)
        assertEquals("Stage 10", t?.nama)
        assertTrue(t!!.keBoss)
    }

    @Test
    fun `tanpa tujuan tidak membuat permintaan`() {
        assertNull(AturanBerlayarStage.tujuan(3, null, null, keBoss = false))
        assertNull(AturanBerlayarStage.tujuan(3, 3, "Sama", keBoss = false))
    }
}
