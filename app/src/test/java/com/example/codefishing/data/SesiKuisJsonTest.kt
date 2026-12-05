package com.example.codefishing.data

import com.example.codefishing.core.data.SesiKuis
import com.example.codefishing.core.data.keJson
import com.example.codefishing.core.data.sesiKuisDariJson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SesiKuisJsonTest {
    @Test
    fun sesiKuisBertahanSetelahSerialisasi() {
        val sesi = SesiKuis(
            stageId = 4,
            soalIds = listOf(16, 17, 18, 19, 20),
            indeks = 2,
            benar = 2,
            salah = 0,
            combo = 2,
            comboMaks = 2,
            xp = 50,
            terpilih = 1,
            jawabanBenar = true,
            pilihanIds = listOf(
                listOf(64, 61, 62, 63),
                listOf(68, 65, 67, 66),
                listOf(72, 70, 71, 69),
                listOf(76, 75, 74, 73),
                listOf(80, 79, 78, 77),
            ),
        )
        assertEquals(sesi, sesiKuisDariJson(sesi.keJson()))
    }

    @Test
    fun sesiLamaTanpaPilihanIdsTetapTerbaca() {
        val json = """
            {"stage_id":1,"soal_ids":[1],"indeks":0,"benar":0,"salah":0,
             "combo":0,"combo_maks":0,"xp":0,"terpilih":-1,"jawaban_benar":false}
        """.trimIndent()
        val sesi = sesiKuisDariJson(json)
        assertEquals(emptyList<List<Int>>(), sesi?.pilihanIds)
    }

    @Test
    fun dataRusakDiabaikan() {
        assertNull(sesiKuisDariJson("bukan json"))
    }
}
