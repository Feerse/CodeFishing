package com.example.codefishing.data

import com.example.codefishing.core.art.Art
import com.example.codefishing.pemula.TangkapanSampingan
import com.example.codefishing.pemula.WilayahIkan
import com.example.codefishing.pemula.WilayahIkanAturan
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class SeedValidationTest {
    private val dir = listOf(
        File("src/main/assets/seed"),
        File("app/src/main/assets/seed"),
        File("../app/src/main/assets/seed"),
    ).first { it.exists() }

    private fun baca(nama: String): JSONArray = JSONArray(File(dir, nama).readText())

    private fun List<JSONObject>.ids(): Set<Int> = map { it.getInt("id") }.toSet()

    private fun JSONArray.objects(): List<JSONObject> = (0 until length()).map { getJSONObject(it) }

    @Test
    fun jumlahKontenSesuaiDfd() {
        assertEquals(20, baca("stage.json").length())
        assertEquals(18, baca("materi.json").length())
        assertEquals(251, baca("soal.json").length())
        assertEquals(310, baca("komposisi_kuis.json").length())
        assertEquals(58, baca("ikan.json").length())
        assertEquals(11, baca("misi.json").length())
    }

    @Test
    fun setiapStagePunyaSoalSesuaiTipe() {
        val soal = baca("soal.json").objects()
        assertTrue(soal.ids().size == soal.size)
        val komposisi = baca("komposisi_kuis.json").objects()
        val perStage = komposisi.groupBy { it.getInt("stage_id") }
        // Stage normal 1-9 dan 11-19: 15 soal.
        (1..20).filter { it !in setOf(10, 20) }.forEach { stage ->
            assertEquals("Stage $stage harus 15 soal", 15, perStage[stage]?.size)
            assertEquals(15, perStage[stage]!!.map { it.getInt("soal_id") }.toSet().size)
            assertTrue(perStage[stage]!!.all { it.getInt("soal_id") in soal.ids() })
        }
        // Boss stage 10 dan 20: 20 soal.
        listOf(10, 20).forEach { stage ->
            assertEquals("Stage $stage (boss) harus 20 soal", 20, perStage[stage]?.size)
            assertEquals(20, perStage[stage]!!.map { it.getInt("soal_id") }.toSet().size)
            assertTrue(perStage[stage]!!.all { it.getInt("soal_id") in soal.ids() })
        }
        // Jumlah soal di stage.json dan ambang lulus harus sejalan.
        baca("stage.json").objects().forEach { s ->
            val boss = s.getString("tipe") == "boss"
            assertEquals("jumlah_soal stage ${s.getInt("nomor")}", if (boss) 20 else 15, s.getInt("jumlah_soal"))
            assertEquals("skor_lulus stage ${s.getInt("nomor")}", if (boss) 80 else 75, s.getInt("skor_lulus"))
        }
    }

    @Test
    fun tidakAdaTeksSoalGanda() {
        val teks = baca("soal.json").objects().map { it.getString("teks") }
        val ganda = teks.groupingBy { it }.eachCount().filterValues { it > 1 }
        assertEquals("Teks soal ganda: $ganda", emptyMap<String, Int>(), ganda)
    }

    @Test
    fun setiapSoalPunyaEmpatPilihanDanSatuJawabanBenar() {
        baca("soal.json").objects().forEach { s ->
            val pilihan = s.getJSONArray("pilihan").objects()
            assertEquals("Soal ${s.getInt("id")}", 4, pilihan.size)
            assertEquals("Soal ${s.getInt("id")} benar", 1, pilihan.count { it.getInt("benar") == 1 })
            assertTrue(s.getString("teks").isNotBlank())
            assertTrue(s.getString("pembahasan").isNotBlank())
        }
    }

    @Test
    fun katalogIkanPunyaIlustrasiLengkap() {
        val ikan = baca("ikan.json").objects()
        assertEquals(58, ikan.ids().size)
        assertEquals(58, ikan.map { it.getString("nama") }.toSet().size)
        assertEquals(0, ikan.count { it.getString("gambar") == "tanda_tanya_ikan" })
        assertEquals(0, ikan.count { it.getString("syarat_unlock").contains("Segera hadir") })

        // Seluruh 58 ikan sudah punya ilustrasi berwarna dan siluet terkunci.
        val bergambar = ikan.filter { Art.byName(it.getString("gambar")) != null }
        assertEquals(58, bergambar.size)
        bergambar.forEach { i ->
            val kunci = "ikan_terkunci_" + i.getString("gambar").removePrefix("ikan_")
            assertNotNull("Siluet terkunci hilang: $kunci", Art.byName(kunci))
        }

        val belumBergambar = ikan.filter { Art.byName(it.getString("gambar")) == null }
            .map { it.getString("nama") }
        assertEquals(emptyList<String>(), belumBergambar)
    }

    @Test
    fun setiapIkanMasukTepatSatuWilayah() {
        val stage = baca("stage.json").objects()
        val nomorStage = stage.associate { it.getInt("id") to it.getInt("nomor") }
        val ikan = baca("ikan.json").objects()
        val perWilayah = ikan.groupingBy {
            WilayahIkanAturan.dari(
                nomorStage[it.optInt("asal_stage_id", 0).takeIf { id -> !it.isNull("asal_stage_id") }],
                it.getString("tier"),
                it.optString("syarat_unlock", ""),
            )
        }.eachCount()

        // 31 Pasifik (10 stage + 21 sampingan Biasa/Langka), 22 Antartika (10 stage + 12 laut
        // dalam), 5 hadiah khusus. Jumlahnya harus tetap 58.
        assertEquals(31, perWilayah[WilayahIkan.PASIFIK])
        assertEquals(22, perWilayah[WilayahIkan.ANTARTIKA])
        assertEquals(5, perWilayah[WilayahIkan.KHUSUS])
        assertEquals(ikan.size, perWilayah.values.sum())
    }

    @Test
    fun tangkapanLautDalamTidakMunculDiPasifik() {
        // Hanya untuk ikan tanpa stage: ikan hadiah stage tetap boleh bertier tinggi di Pasifik
        // (mis. hadiah boss stage 10), sedangkan tangkapan sampingan Epik ke atas khusus Antartika.
        baca("ikan.json").objects().forEach { i ->
            if (!i.isNull("asal_stage_id")) return@forEach
            val tier = i.getString("tier")
            if (tier !in setOf("epik", "legenda", "mitos")) return@forEach
            val wilayah = WilayahIkanAturan.dari(null, tier, i.optString("syarat_unlock", ""))
            assertTrue("${i.getString("nama")} ($tier) tidak boleh di Pasifik", wilayah != WilayahIkan.PASIFIK)
        }
    }

    @Test
    fun ikanSampinganCocokDenganWilayahnya() {
        val semua = baca("ikan.json").objects()
        val sampingan = semua.filter {
            it.isNull("asal_stage_id") && it.getString("syarat_unlock") != TangkapanSampingan.SYARAT_KHUSUS
        }
        assertEquals(33, sampingan.size)
        val pasifik = sampingan.filter { it.getString("tier") in setOf("biasa", "langka") }
        val lautDalam = sampingan.filter { it.getString("tier") in setOf("epik", "legenda", "mitos") }
        assertEquals(21, pasifik.size)
        assertEquals(12, lautDalam.size)
        assertTrue(pasifik.all { it.getString("syarat_unlock").contains("Pasifik") })
        assertTrue(lautDalam.all { it.getString("syarat_unlock").contains("laut dalam") })
    }

    @Test
    fun targetStageMenunjukIkanYangAda() {
        val ikanIds = baca("ikan.json").objects().ids()
        baca("stage.json").objects().forEach { s ->
            val target = s.optInt("ikan_target_id", -1)
            assertTrue("Stage ${s.getInt("id")} target $target", target in ikanIds)
        }
    }

    @Test
    fun poinSoalSesuaiWilayahnya() {
        // XP jawaban benar diambil dari poin soal; seluruh soal bernilai 10.
        baca("soal.json").objects().forEach { s ->
            assertEquals("Poin soal #${s.getInt("id")}", 10, s.getInt("poin"))
        }
    }

    @Test
    fun misiMempunyaiGridDanParTickPositif() {
        baca("misi.json").objects().forEach { m ->
            assertEquals(
                "Grid ${m.getString("kode")}",
                m.getInt("grid") * m.getInt("grid"),
                m.getJSONArray("cells").length(),
            )
            assertTrue(m.getInt("par_tick") > 0)
            assertTrue(m.getString("kode_awal").isNotBlank())
        }
    }
}
