package com.example.codefishing

import com.example.codefishing.pemula.BaitRules
import com.example.codefishing.pemula.BaitState
import org.junit.Assert.assertEquals
import org.junit.Test

class BaitRulesTest {
    private val max = 10
    private val regen = 450_000L

    @Test fun pakaiSetengahMengurangiDanMulaiHitungan() {
        val s = BaitRules.pakaiSetengah(BaitState(10, null), 1000L, max, regen)
        assertEquals(BaitState(9, 1000L), s)
    }

    @Test fun pulihSetengahSetelahTujuhSetengahMenit() {
        val s = BaitRules.pulihkan(BaitState(6, 0L), regen, max, regen)
        assertEquals(BaitState(7, regen), s)
    }

    @Test fun pulihPenuhMenghapusPenanda() {
        val s = BaitRules.pulihkan(BaitState(6, 0L), regen * 10, max, regen)
        assertEquals(BaitState(10, null), s)
    }

    @Test fun tidakTurunDiBawahNol() {
        val s = BaitRules.pakaiSetengah(BaitState(0, 0L), 10L, max, regen)
        assertEquals(0, s.jumlah)
    }

    @Test fun sisaWaktuBenar() {
        assertEquals(regen - 1000L, BaitRules.sisaMs(BaitState(8, 0L), 1000L, max, regen))
    }

    @Test fun sisaWaktuPenuhIkutMenghitungTimerBerjalan() {
        // Timer sudah berjalan 7,5 menit - 1 menit, jadi ½ kail berikutnya tinggal 1 menit.
        // Kekurangan 4 setengah kail berarti 1 menit + 3 × 7,5 menit.
        val s = BaitRules.sisaMsPenuh(BaitState(6, 0L), regen - 60_000L, max, regen)
        assertEquals(60_000L + 3 * regen, s)
    }

    @Test fun penuhTidakButuhWaktu() {
        assertEquals(0L, BaitRules.sisaMsPenuh(BaitState(10, null), 123L, max, regen))
    }
}
