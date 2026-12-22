package com.example.codefishing.data

import com.example.codefishing.core.data.BATAS_KENYANG
import com.example.codefishing.core.data.BATAS_LAPAR
import com.example.codefishing.core.data.BATAS_MAU_MAKAN
import com.example.codefishing.core.data.JAM_KARANTINA_MATI
import com.example.codefishing.core.data.JAM_PENUH_KE_KOSONG
import com.example.codefishing.core.data.JAM_TENGGANG
import com.example.codefishing.core.data.KENYANG_MAKS
import com.example.codefishing.core.data.MS_KARANTINA_MATI
import com.example.codefishing.core.data.MS_PER_POIN_KENYANG
import com.example.codefishing.core.data.StatusIkan
import com.example.codefishing.core.data.bolehMakan
import com.example.codefishing.core.data.kenyangSekarang
import com.example.codefishing.core.data.poinSetelahMakan
import com.example.codefishing.core.data.rencanaMakanSemua
import com.example.codefishing.core.data.sedangKarantina
import com.example.codefishing.core.data.sisaHidupMs
import com.example.codefishing.core.data.statusIkan
import com.example.codefishing.core.data.waktuKenyangHabis
import com.example.codefishing.core.data.waktuMati
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class KelaparanTest {
    private val jam = 3_600_000L
    private val t0 = 1_000_000_000L

    @Test
    fun kenyangPenuhHabisDalam72Jam() {
        assertEquals(KENYANG_MAKS, kenyangSekarang(100, t0, t0))
        assertEquals(0, kenyangSekarang(100, t0, t0 + JAM_PENUH_KE_KOSONG * jam))
        assertEquals(0, kenyangSekarang(100, t0, t0 + 1000 * jam))
        val tengah = kenyangSekarang(100, t0, t0 + JAM_PENUH_KE_KOSONG * jam / 2)
        assertTrue("tengah=$tengah", tengah in 49..51)
    }

    @Test
    fun waktuMundurTidakMenaikkanKenyang() {
        assertEquals(60, kenyangSekarang(60, t0, t0 - 5 * jam))
    }

    @Test
    fun statusBerjenjangDanIkanMatiSetelahTenggang() {
        val habis = waktuKenyangHabis(100, t0)
        assertEquals(StatusIkan.Kenyang, statusIkan(100, t0, t0))
        assertEquals(StatusIkan.Lapar, statusIkan(100, t0, t0 + (JAM_PENUH_KE_KOSONG * jam * 70 / 100)))
        assertEquals(StatusIkan.Kelaparan, statusIkan(100, t0, t0 + (JAM_PENUH_KE_KOSONG * jam * 90 / 100)))
        assertEquals(StatusIkan.Sekarat, statusIkan(100, t0, habis))
        assertEquals(StatusIkan.Sekarat, statusIkan(100, t0, habis + (JAM_TENGGANG - 1) * jam))
        assertEquals(StatusIkan.Mati, statusIkan(100, t0, habis + JAM_TENGGANG * jam))
        assertEquals(waktuMati(100, t0), habis + JAM_TENGGANG * jam)
    }

    @Test
    fun ikanPalingCepatMatiEmpatHariSetelahKenyangPenuh() {
        val hari4 = t0 + 4 * 24 * jam
        assertEquals(StatusIkan.Mati, statusIkan(100, t0, hari4))
        assertTrue(statusIkan(100, t0, hari4 - jam) != StatusIkan.Mati)
    }

    @Test
    fun sisaHidupMenurunDanBerhentiDiNol() {
        val awal = sisaHidupMs(100, t0, t0)
        val kemudian = sisaHidupMs(100, t0, t0 + 10 * jam)
        assertEquals(awal - 10 * jam, kemudian)
        assertEquals(0L, sisaHidupMs(100, t0, t0 + 500 * jam))
    }

    @Test
    fun urutanBatasMasukAkal() {
        assertTrue(BATAS_KENYANG > BATAS_LAPAR && BATAS_LAPAR > 0 && BATAS_MAU_MAKAN > BATAS_KENYANG)
        assertTrue(MS_PER_POIN_KENYANG > 0)
    }

    @Test
    fun ikanKenyangMenolakMakanSupayaPakanTidakTerbuang() {
        assertFalse(bolehMakan(100))
        assertFalse(bolehMakan(BATAS_MAU_MAKAN))
        assertTrue(bolehMakan(BATAS_MAU_MAKAN - 1))
        assertTrue(bolehMakan(0))
    }

    @Test
    fun makanTidakMelebihiPenuhDanMenyelamatkanIkanSekarat() {
        assertEquals(100, poinSetelahMakan(80, 50))
        assertEquals(50, poinSetelahMakan(0, 50))
        val habis = waktuKenyangHabis(100, t0) + 5 * jam
        assertEquals(StatusIkan.Sekarat, statusIkan(100, t0, habis))
        val baru = poinSetelahMakan(kenyangSekarang(100, t0, habis), 50)
        assertEquals(StatusIkan.Kenyang, statusIkan(baru, habis, habis))
    }

    @Test
    fun karantinaIkanMatiBerlakuSatuHariSetelahMati() {
        val mati = waktuMati(100, t0)
        val selesai = mati + JAM_KARANTINA_MATI * jam
        assertEquals(MS_KARANTINA_MATI, JAM_KARANTINA_MATI * jam)
        assertTrue(sedangKarantina(selesai, mati))
        assertTrue(sedangKarantina(selesai, selesai - 1))
        assertFalse(sedangKarantina(selesai, selesai))
        assertFalse(sedangKarantina(null, mati))
    }

    @Test
    fun rencanaMakanSemuaMendahulukanYangPalingLaparDanTidakMelebihiStok() {
        val data = listOf(1L to 30, 2L to 95, 3L to 5, 4L to 60, 5L to 0)
        assertEquals(listOf(5L, 3L, 1L), rencanaMakanSemua(data, stok = 3))
        assertEquals(listOf(5L, 3L, 1L, 4L), rencanaMakanSemua(data, stok = 10))
        assertEquals(emptyList<Long>(), rencanaMakanSemua(data, stok = 0))
        assertEquals(emptyList<Long>(), rencanaMakanSemua(data, stok = -2))
    }
}
