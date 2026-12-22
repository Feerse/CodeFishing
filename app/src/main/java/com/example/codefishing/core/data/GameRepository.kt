package com.example.codefishing.core.data

import android.content.Context
import androidx.room.withTransaction
import com.example.codefishing.core.db.AkurasiRow
import com.example.codefishing.core.db.CodeFishingDatabase
import com.example.codefishing.core.db.HasilProgramEntity
import com.example.codefishing.core.db.HasilRingkasRow
import com.example.codefishing.core.db.HasilTangkapanEntity
import com.example.codefishing.core.db.IkanAkuariumEntity
import com.example.codefishing.core.db.IkanEntity
import com.example.codefishing.core.db.IkanMatiEntity
import com.example.codefishing.core.db.KoleksiIkanEntity
import com.example.codefishing.core.db.KoleksiLengkapView
import com.example.codefishing.core.db.MisiEntity
import com.example.codefishing.core.db.PemainEntity
import com.example.codefishing.core.db.PengaturanEntity
import com.example.codefishing.core.db.ProgresStageEntity
import com.example.codefishing.core.db.RiwayatJawabanEntity
import com.example.codefishing.core.db.StageEntity
import com.example.codefishing.core.db.StageStatusRow
import com.example.codefishing.core.db.StatistikPemainView
import com.example.codefishing.core.db.TantanganHarianEntity
import com.example.codefishing.core.db.UmpanEntity
import com.example.codefishing.pemula.BaitRules
import com.example.codefishing.pemula.BaitState
import com.example.codefishing.pemula.FishRules
import com.example.codefishing.pemula.LevelRules
import com.example.codefishing.pemula.MODE_BELAJAR
import com.example.codefishing.pemula.MODE_EXPERT
import com.example.codefishing.pemula.PilihanKuis
import com.example.codefishing.pemula.ProgresPeta
import com.example.codefishing.pemula.SoalKuis
import com.example.codefishing.pemula.TangkapanSampingan
import com.example.codefishing.pemula.urutanSoal
import com.example.codefishing.pemula.xpJawabanBenar
import com.example.codefishing.expert.Scoring
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import java.time.Instant
import java.time.ZoneId
import kotlin.random.Random

data class UmpanUi(
    /** Sisa umpan dalam satuan setengah kail (0..maks*2). */
    val sisaSetengah: Int,
    /** Jumlah kail penuh yang ditampilkan. */
    val maks: Int,
    /** Interval pemulihan satu kail penuh, dalam menit. */
    val intervalMenit: Int,
    /** Sisa waktu sampai setengah kail berikutnya pulih. */
    val sisaMs: Long,
    /** Sisa waktu sampai seluruh kail penuh. */
    val sisaMsPenuh: Long,
)

data class QuizData(
    val stage: StageEntity,
    val soal: List<SoalKuis>,
    val skorLulus: Int,
)

data class TangkapanData(
    val ikan: IkanEntity,
    val tier: String,
    val bobot: Double,
    val jumlah: Int,
    val baru: Boolean = false,
    val xpDidapat: Int = 0,
)

data class HasilStageData(
    val stage: StageEntity,
    val benar: Int,
    val total: Int,
    val skor: Int,
    val lulus: Boolean,
    val sempurna: Boolean,
    val xpDidapat: Int,
    val tangkapan: TangkapanData?,
    val bonus: List<TangkapanData>,
    val rekorBaru: Boolean,
    val naikTier: Boolean,
    val stageBerikut: Int?,
    /** Stage berikutnya adalah boss, sehingga layar hasil membuka layar Boss. */
    val stageBerikutBoss: Boolean,
    /** Data stage tujuan; dipakai animasi berlayar untuk nama dan nomor stage. */
    val stageBerikutData: StageEntity? = null,
    /** Total setengah kail yang terpotong selama kuis (0 bila tidak ada jawaban salah). */
    val umpanTerpakaiSetengah: Int = 0,
    /** Ikan tanpa stage yang ikut tertangkap pada stage ini (0 atau 1 ekor). */
    val sampingan: List<TangkapanData> = emptyList(),
    /** Hadiah pakan standar yang ditambahkan ke inventaris (hanya saat pertama kali lulus). */
    val pakanStandar: Int = 0,
    /** Hadiah pakan premium yang ditambahkan ke inventaris (boss, pertama kali lulus). */
    val pakanPremium: Int = 0,
)

data class TantanganData(
    val row: TantanganHarianEntity,
    val ikan: IkanEntity,
)

data class TangkapanMasuk(
    val nama: String,
    val bobot: Double,
    val jumlah: Int = 1,
)

data class HasilProgramData(
    val hasil: HasilProgramEntity,
    val tangkapan: List<TangkapanData>,
    /** Hadiah pakan standar yang ditambahkan ke inventaris (hanya saat pertama kali misi sukses). */
    val pakanStandar: Int = 0,
)

/** Hasil penjualan ikan di Toko. */
data class HasilJual(
    val terjual: Int,
    val koin: Int,
)

enum class HasilBeli { Berhasil, KoinKurang, TidakAda }

enum class HasilMakan { Berhasil, SudahKenyang, PakanHabis, TidakAda }

data class HasilMakanSemua(
    val diberi: Int,
    val sudahKenyang: Int,
    /** Masih ada ikan yang mau makan tetapi stok pakan tidak cukup. */
    val kurangPakan: Boolean,
)

/** Satu ekor ikan yang mati kelaparan dan sudah dihapus dari akuarium. */
data class IkanMati(
    val id: Long = 0,
    val ikanId: Int,
    val nama: String,
    val spesies: String,
    val gambar: String? = null,
    /** Waktu sebenarnya ikan mati, dipakai untuk keterangan dan awal karantina. */
    val matiPada: Long,
    /** Spesies ini boleh ditambahkan lagi ke akuarium setelah waktu ini. */
    val karantinaSampai: Long,
)

/** Ringkasan hasil alat pengembang "Buka semua progres" (hanya untuk build debug). */
data class RingkasanBukaProgres(
    val jumlahStage: Int,
    val jumlahIkanBaru: Int,
    val tambahanXp: Int,
)

/**
 * Fasad semua proses DFD. Menyimpan state permainan di Room dan
 * menyediakan operasi transaksi untuk layar Compose.
 */
class GameRepository(
    private val context: Context,
    private val db: CodeFishingDatabase,
) {
    /** Hasil attempt terakhir, dipakai layar Hasil Stage tanpa menyimpan state di navigasi. */
    @Volatile
    var hasilStageTerakhir: HasilStageData? = null
        private set

    private val playerDao = db.playerDao()
    private val stageDao = db.stageDao()
    private val contentDao = db.contentDao()
    private val baitDao = db.baitDao()
    private val collectionDao = db.collectionDao()
    private val akuariumDao = db.akuariumDao()
    private val resultDao = db.resultDao()
    private val settingsDao = db.settingsDao()
    private val historyDao = db.historyDao()
    private val dailyDao = db.dailyDao()
    private val inventarisDao = db.inventarisDao()
    private val ikanMatiDao = db.ikanMatiDao()

    // ---------- Profil, stage, pengaturan ----------

    fun observePlayer(): Flow<PemainEntity?> = playerDao.observe()
    fun observeStatistik(): Flow<StatistikPemainView?> = playerDao.observeStatistik()
    fun observeStages(): Flow<List<StageStatusRow>> = stageDao.observeStatus()
    fun observeStageList(): Flow<List<StageEntity>> = stageDao.observeSemua()
    fun observeSettings(): Flow<PengaturanEntity?> = settingsDao.observe()
    fun observeAkurasi(): Flow<AkurasiRow> = historyDao.observeAkurasi()
    fun observeKoin(): Flow<Int> = playerDao.observe().map { it?.koin ?: 0 }
    fun observeInventaris(): Flow<Map<String, Int>> =
        inventarisDao.observeSemua().map { rows -> rows.associate { it.item to it.jumlah } }

    suspend fun player(): PemainEntity = playerDao.get() ?: PemainEntity()
    suspend fun statistik(): StatistikPemainView? = playerDao.statistik()
    suspend fun stage(nomor: Int): StageEntity? = stageDao.berdasarkanNomor(nomor)
    suspend fun stageById(id: Int): StageEntity? = stageDao.berdasarkanId(id)

    suspend fun stageStatus(id: Int): StageStatusRow? = stageDao.status(id)

    /** Stage Pasifik (1-10) sudah selesai semua: syarat membuka peta Antartika. */
    suspend fun antartikaTerbuka(): Boolean =
        ProgresPeta.antartikaTerbuka(
            stageDao.jumlahStageSelesaiSampai(ProgresPeta.STAGE_PASIFIK_TERAKHIR),
        )

    suspend fun simpanPosisi(stageId: Int?, mode: String?) {
        playerDao.simpanPosisi(stageId, mode, System.currentTimeMillis())
    }

    /**
     * Masuk mode Belajar/Expert tanpa menghapus posisi terakhir.
     *
     * Sebelumnya Pilih Mode memanggil [simpanPosisi] dengan `stageId = null`, sehingga tombol
     * "Lanjutkan" di Home kehilangan tujuan dan ikut membuka Pilih Mode — sama seperti
     * "Mulai Main". Bila posisi memang belum ada, isi dengan stage yang sedang aktif.
     */
    suspend fun masukMode(mode: String) {
        val posisi = player().stage_terakhir_id ?: stageAktifId()
        playerDao.simpanPosisi(posisi, mode, System.currentTimeMillis())
    }

    /**
     * Mencatat stage yang sedang dibuka tanpa mengubah mode terakhir.
     *
     * Dipakai saat kuis dimulai: `stage_terakhir_id` jadi selalu menunjuk stage yang benar-benar
     * sedang dimainkan, bukan stage terakhir yang lulus. Tanpa ini, pemain yang baru membuka
     * stage 11 di Antartika masih terlihat "di Pasifik" sampai stage itu selesai.
     */
    suspend fun tandaiStageDibuka(stageId: Int) {
        val mode = player().mode_terakhir ?: MODE_BELAJAR
        playerDao.simpanPosisi(stageId, mode, System.currentTimeMillis())
    }

    /** Stage yang akan dilanjutkan: yang belum selesai dan terbuka, atau stage terakhir. */
    private suspend fun stageAktifId(): Int? =
        ProgresPeta.stageAktif(
            stageDao.statusSemua(),
            { it.status },
            { it.terbuka == 1 },
        )?.id

    suspend fun mulaiStage(stageId: Int) {
        val p = stageDao.progres(stageId)
        if (p == null) {
            stageDao.simpanProgres(
                ProgresStageEntity(stage_id = stageId, status = "aktif", percobaan = 0),
            )
        } else if (p.status == "terkunci") {
            stageDao.simpanProgres(p.copy(status = "aktif"))
        }
    }

    suspend fun pengaturan(): PengaturanEntity = settingsDao.get() ?: PengaturanEntity()
    suspend fun simpanPengaturan(p: PengaturanEntity) = settingsDao.simpan(p)

    suspend fun tambahXp(n: Int) {
        if (n <= 0) return
        val p = player()
        val xp = p.xp + n
        playerDao.tambahXp(n, LevelRules.levelUntukXp(xp))
    }

    suspend fun tambahUmpanEmas(n: Int) = playerDao.tambahUmpanEmas(n)

    // ---------- Umpan ----------

    fun observeUmpan() = baitDao.observe()

    suspend fun muatUmpan(now: Long = System.currentTimeMillis()): UmpanUi {
        var u = baitDao.get()
        if (u == null) {
            u = UmpanEntity(pemain_id = 1, sisa = 10, maks = 5, interval_menit = 15)
            baitDao.simpan(u)
        }
        val maxSetengah = u.maks * 2
        val regenSetengahMs = u.interval_menit * 30_000L
        val state = BaitRules.pulihkan(
            BaitState(u.sisa, u.regen_at),
            now,
            maxSetengah,
            regenSetengahMs,
        )
        if (state.jumlah != u.sisa || state.sejakMs != u.regen_at) {
            baitDao.set(state.jumlah, state.sejakMs)
        }
        return umpanUi(u, state, now)
    }

    /** Potong setengah kail setelah jawaban salah dikunci. */
    suspend fun pakaiSetengahUmpan(now: Long = System.currentTimeMillis()): UmpanUi {
        val ui = muatUmpan(now)
        val u = baitDao.get() ?: return ui
        val maxSetengah = u.maks * 2
        val regenSetengahMs = u.interval_menit * 30_000L
        val state = BaitRules.pakaiSetengah(
            BaitState(u.sisa, u.regen_at),
            now,
            maxSetengah,
            regenSetengahMs,
        )
        baitDao.set(state.jumlah, state.sejakMs)
        return umpanUi(u, state, now)
    }

    suspend fun tukarUmpanEmas(now: Long = System.currentTimeMillis()): Boolean {
        val p = player()
        if (p.umpan_emas <= 0) return false
        val ui = muatUmpan(now)
        val maxSetengah = ui.maks * 2
        if (ui.sisaSetengah >= maxSetengah) return false
        playerDao.pakaiUmpanEmas(1)
        val u = baitDao.get() ?: return false
        val regenSetengahMs = u.interval_menit * 30_000L
        val state = BaitRules.pulihkan(
            BaitState(u.sisa, u.regen_at),
            now,
            maxSetengah,
            regenSetengahMs,
        )
        val jumlahBaru = minOf(maxSetengah, state.jumlah + 2)
        val sejakBaru = if (jumlahBaru >= maxSetengah) null else state.sejakMs ?: now
        baitDao.set(jumlahBaru, sejakBaru)
        return true
    }

    private fun umpanUi(u: UmpanEntity, state: BaitState, now: Long): UmpanUi {
        val maxSetengah = u.maks * 2
        val regenSetengahMs = u.interval_menit * 30_000L
        return UmpanUi(
            sisaSetengah = state.jumlah,
            maks = u.maks,
            intervalMenit = u.interval_menit,
            sisaMs = BaitRules.sisaMs(state, now, maxSetengah, regenSetengahMs),
            sisaMsPenuh = BaitRules.sisaMsPenuh(state, now, maxSetengah, regenSetengahMs),
        )
    }

    // ---------- Kuis ----------

    suspend fun materi(stageId: Int) = contentDao.materi(stageId)

    suspend fun jumlahSoal(stageId: Int) = contentDao.jumlahSoalStage(stageId)

    suspend fun quiz(stageId: Int): QuizData? {
        val stage = stageDao.berdasarkanId(stageId) ?: return null
        val rows = contentDao.soalStage(stageId)
        if (rows.isEmpty()) return null
        val boss = stage.tipe == "boss"
        val soal = urutanSoal(
            rows.map { s ->
                SoalKuis(
                    id = s.id,
                    teks = s.teks,
                    kode = s.kode_template ?: "",
                    pembahasan = s.pembahasan,
                    poin = s.poin,
                    // Urutan opsi diacak per sesi di layar kuis lalu disimpan di SesiKuis.
                    pilihan = contentDao.pilihan(s.id).map { p ->
                        PilihanKuis(p.id, p.teks, p.benar == 1, p.penjelasan)
                    },
                )
            },
        )
        val lulus = if (boss) 80 else stage.skor_lulus
        return QuizData(stage, soal, lulus)
    }

    suspend fun catatJawaban(
        soalId: Int,
        pilihanId: Int?,
        benar: Boolean,
        combo: Int,
        poin: Int,
        now: Long = System.currentTimeMillis(),
    ) {
        historyDao.catat(
            RiwayatJawabanEntity(
                soal_id = soalId,
                pilihan_id = pilihanId,
                benar = if (benar) 1 else 0,
                combo_setelah = combo,
                waktu = now,
            ),
        )
        if (benar) tambahXp(xpJawabanBenar(poin))
    }

    suspend fun selesaikanStage(
        stageId: Int,
        benar: Int,
        total: Int,
        comboMaks: Int,
        sempurna: Boolean,
        umpanTerpakaiSetengah: Int = 0,
        now: Long = System.currentTimeMillis(),
    ): HasilStageData? {
        val stage = stageDao.berdasarkanId(stageId) ?: return null
        val skor = if (total == 0) 0 else (benar * 100) / total
        val lulus = skor >= (if (stage.tipe == "boss") 80 else stage.skor_lulus)
        val lama = stageDao.progres(stageId)
        /** Lulus pertama kali untuk stage ini: satu-satunya saat XP stage dan hadiah pakan diberikan. */
        val pertamaKali = lulus && lama?.status != "selesai"
        val rekorBaru = lulus && (lama == null || skor > lama.skor_terbaik)
        val status = if (lulus || lama?.status == "selesai") "selesai" else "aktif"
        stageDao.simpanProgres(
            (lama ?: ProgresStageEntity(stage_id = stageId)).copy(
                status = status,
                skor_terbaik = maxOf(lama?.skor_terbaik ?: 0, skor),
                combo_tertinggi = maxOf(lama?.combo_tertinggi ?: 0, comboMaks),
                percobaan = (lama?.percobaan ?: 0) + 1,
                lulus_pada = if (lulus && lama?.lulus_pada == null) now else lama?.lulus_pada,
            ),
        )
        var xp = 0
        if (pertamaKali) xp += stage.xp_reward
        if (rekorBaru && lulus) xp += 10
        tambahXp(xp)

        val hadiah = Ekonomi.hadiahStage(boss = stage.tipe == "boss", pertamaKali = pertamaKali)
        if (!hadiah.kosong) {
            db.withTransaction {
                if (hadiah.standar > 0) {
                    inventarisDao.pastikanBaris(Ekonomi.ITEM_PAKAN_STANDAR)
                    inventarisDao.tambahRaw(Ekonomi.ITEM_PAKAN_STANDAR, hadiah.standar)
                }
                if (hadiah.premium > 0) {
                    inventarisDao.pastikanBaris(Ekonomi.ITEM_PAKAN_PREMIUM)
                    inventarisDao.tambahRaw(Ekonomi.ITEM_PAKAN_PREMIUM, hadiah.premium)
                }
            }
        }

        var tangkapan: TangkapanData? = null
        var naikTier = false
        val target = stage.ikan_target_id?.let { contentDao.ikan(it) }
        if (lulus && target != null) {
            val tier = if (stage.tipe == "boss" && sempurna) {
                val tierNaik = FishRules.naikTier(target.tier)
                val lamaTier = collectionDao.koleksi(target.id)?.tier_didapat
                naikTier = lamaTier == null || FishRules.lebihTinggi(tierNaik, lamaTier)
                tierNaik
            } else target.tier
            tangkapan = beriIkan(target, tier, now)
        }

        val bonus = mutableListOf<TangkapanData>()
        FishRules.bonusCombo(comboMaks).forEach { namaBonus ->
            contentDao.ikanByNama(namaBonus)?.let { b ->
                if (collectionDao.koleksi(b.id) == null) bonus.add(beriIkan(b, b.tier, now))
            }
        }

        val selesaiPasifik = stageDao.jumlahStageSelesaiSampai(ProgresPeta.STAGE_PASIFIK_TERAKHIR)
        if (lulus && selesaiPasifik >= ProgresPeta.STAGE_PASIFIK_TERAKHIR) {
            contentDao.ikanByNama("Arwana")?.let { b ->
                if (collectionDao.koleksi(b.id) == null) bonus.add(beriIkan(b, b.tier, now))
            }
        }
        if (
            lulus &&
            stageDao.jumlahStageSempurnaSampai(ProgresPeta.STAGE_PASIFIK_TERAKHIR) >=
            ProgresPeta.STAGE_PASIFIK_TERAKHIR
        ) {
            contentDao.ikanByNama("Hiu Merah")?.let { b ->
                if (collectionDao.koleksi(b.id) == null) bonus.add(beriIkan(b, b.tier, now))
            }
        }

        val sampingan = mutableListOf<TangkapanData>()
        if (lulus && Random.nextDouble() < TangkapanSampingan.PELUANG) {
            val dalam = TangkapanSampingan.lautDalam(stage.nomor)
            val kandidat = contentDao.semuaIkan().filter {
                TangkapanSampingan.kandidat(
                    asalStageId = it.asal_stage_id,
                    tier = it.tier,
                    syaratUnlock = it.syarat_unlock,
                    gambar = it.gambar,
                    lautDalam = dalam,
                )
            }
            if (kandidat.isNotEmpty()) {
                val totalBobot = kandidat.sumOf { TangkapanSampingan.bobot(it.tier) }
                TangkapanSampingan.pilih(
                    kandidat,
                    { TangkapanSampingan.bobot(it.tier) },
                    Random.nextInt(totalBobot),
                )?.let { ikan -> sampingan.add(beriIkan(ikan, ikan.tier, now)) }
            }
        }

        val jumlahStage = contentDao.jumlahStage()
        val nomorBerikut = if (lulus) ProgresPeta.nomorLanjut(stage.nomor, jumlahStage) else null
        val stageBerikut = nomorBerikut?.let { stageDao.berdasarkanNomor(it) }
        val stageLanjut = stageBerikut?.id
        simpanPosisi(stageLanjut ?: stageId, MODE_BELAJAR)
        val data = HasilStageData(
            stage = stage,
            benar = benar,
            total = total,
            skor = skor,
            lulus = lulus,
            sempurna = sempurna,
            xpDidapat = xp,
            tangkapan = tangkapan,
            bonus = bonus,
            rekorBaru = rekorBaru,
            naikTier = naikTier,
            stageBerikut = stageBerikut?.nomor,
            stageBerikutBoss = stageBerikut?.tipe == "boss",
            stageBerikutData = stageBerikut,
            umpanTerpakaiSetengah = umpanTerpakaiSetengah,
            sampingan = sampingan,
            pakanStandar = hadiah.standar,
            pakanPremium = hadiah.premium,
        )
        hasilStageTerakhir = data
        return data
    }

    /**
     * Catat percobaan yang gagal karena kail habis. Tidak memberi XP, ikan, atau bonus, dan
     * tidak membuka stage berikutnya. Status "selesai" yang sudah dimiliki tetap dipertahankan.
     */
    suspend fun gagalkanStage(
        stageId: Int,
        benar: Int,
        total: Int,
        comboMaks: Int,
        now: Long = System.currentTimeMillis(),
    ) {
        stageDao.berdasarkanId(stageId) ?: return
        val skor = if (total == 0) 0 else (benar * 100) / total
        val lama = stageDao.progres(stageId)
        stageDao.simpanProgres(
            (lama ?: ProgresStageEntity(stage_id = stageId)).copy(
                status = if (lama?.status == "selesai") "selesai" else "aktif",
                skor_terbaik = maxOf(lama?.skor_terbaik ?: 0, skor),
                combo_tertinggi = maxOf(lama?.combo_tertinggi ?: 0, comboMaks),
                percobaan = (lama?.percobaan ?: 0) + 1,
            ),
        )
        simpanPosisi(stageId, MODE_BELAJAR)
    }

    // ---------- Koleksi dan akuarium ----------

    fun observeKoleksi(tier: String? = null): Flow<List<KoleksiLengkapView>> =
        if (tier == null) collectionDao.observeSemua() else collectionDao.observeTier(tier)

    fun observeAkuarium(): Flow<List<IkanAkuarium>> =
        combine(akuariumDao.observe(), collectionDao.observeDimiliki()) { slots, dimiliki ->
            val peta = dimiliki.associateBy { it.ikan_id }
            slots.mapNotNull { slot ->
                peta[slot.ikan_id]?.let { ikan ->
                    IkanAkuarium(
                        slotId = slot.id,
                        ikan = ikan,
                        nama = slot.nama,
                        kenyangPoin = slot.kenyang,
                        kenyangWaktu = slot.kenyang_waktu,
                    )
                }
            }
        }

    fun observeJumlahAkuarium(): Flow<Map<Int, Int>> =
        akuariumDao.observeJumlahSpesies().map { rows ->
            rows.associate { it.ikan_id to it.jumlah }
        }

    /** Laporan ikan mati yang belum dibaca; ditampilkan sebagai dialog saat masuk Akuarium. */
    fun observeLaporanMati(): Flow<List<IkanMati>> =
        ikanMatiDao.observeBelumDilaporkan().map { rows ->
            rows.map {
                IkanMati(
                    id = it.id,
                    ikanId = it.ikan_id,
                    nama = it.nama,
                    spesies = it.spesies,
                    gambar = it.gambar,
                    matiPada = it.mati_pada,
                    karantinaSampai = it.karantina_sampai,
                )
            }
        }

    /** Batas akhir karantina per spesies (epoch ms); abaikan bila sudah lewat waktu sekarang. */
    fun observeKarantina(): Flow<Map<Int, Long>> =
        ikanMatiDao.observeKarantina().map { rows ->
            rows.associate { it.ikan_id to it.karantina_sampai }
        }

    /** Tandai semua laporan ikan mati sudah dibaca, lalu buang baris yang karantinanya selesai. */
    suspend fun tandaiLaporanMatiDibaca(now: Long = System.currentTimeMillis()) {
        db.withTransaction {
            ikanMatiDao.tandaiDilaporkan(now)
            ikanMatiDao.bersihkanKadaluarsa(now)
        }
    }

    suspend fun tambahIkanKeAkuarium(
        ikanId: Int,
        now: Long = System.currentTimeMillis(),
    ): HasilTambahAkuarium = db.withTransaction {
        val koleksi = collectionDao.koleksi(ikanId)
            ?: return@withTransaction HasilTambahAkuarium.TidakDimiliki
        val total = akuariumDao.jumlah()
        val diAkuarium = akuariumDao.jumlahSpesies(ikanId)
        val karantinaSampai = ikanMatiDao.karantinaSampai(ikanId, now)
        when (
            val cek = cekTambahAkuarium(
                jumlahDiAkuarium = diAkuarium,
                stokKoleksi = koleksi.jumlah,
                totalDiAkuarium = total,
                karantinaSampai = karantinaSampai,
                sekarang = now,
            )
        ) {
            HasilTambahAkuarium.Berhasil -> {
                akuariumDao.tambah(
                    IkanAkuariumEntity(
                        ikan_id = ikanId,
                        ditambahkan_pada = now,
                        // Ikan baru masuk akuarium dalam keadaan kenyang penuh sejak saat ini;
                        // tanpa kenyang_waktu ia akan terbaca sudah lama kelaparan.
                        kenyang = KENYANG_MAKS,
                        kenyang_waktu = now,
                    ),
                )
                HasilTambahAkuarium.Berhasil
            }
            else -> cek
        }
    }

    /** Kurangi satu ekor dari akuarium; yang dihapus adalah baris terbaru spesies itu. */
    suspend fun kurangiIkanDariAkuarium(ikanId: Int) {
        db.withTransaction {
            akuariumDao.slotTerbaru(ikanId)?.let { akuariumDao.hapus(it) }
        }
    }

    suspend fun keluarkanDariAkuarium(slotId: Long) {
        akuariumDao.hapus(slotId)
    }

    suspend fun gantiNamaAkuarium(slotId: Long, teks: String) {
        akuariumDao.gantiNama(slotId, normalisasiNamaAkuarium(teks))
    }

    suspend fun ikan(id: Int): IkanEntity? = contentDao.ikan(id)
    suspend fun semuaIkan(): List<IkanEntity> = contentDao.semuaIkan()

    /** Jumlah katalog dan stage dari seed, agar layar tidak menulis angka tetap. */
    suspend fun jumlahIkan(): Int = contentDao.jumlahIkan()
    suspend fun jumlahStage(): Int = contentDao.jumlahStage()

    suspend fun beriIkan(
        ikan: IkanEntity,
        tier: String,
        now: Long = System.currentTimeMillis(),
        bobotPaksa: Double? = null,
        jumlah: Int = 1,
        xpPerEkor: Boolean = false,
    ): TangkapanData {
        val n = jumlah.coerceAtLeast(1)
        val bobot = bobotPaksa ?: FishRules.bobotAcak(ikan.bobot_kg, Random)
        val lama = collectionDao.koleksi(ikan.id)
        val baru = lama == null
        val tierBaru = if (lama != null && FishRules.lebihTinggi(lama.tier_didapat, tier)) lama.tier_didapat else tier
        val xpDidapat = when {
            xpPerEkor -> ikan.nilai_xp * n
            baru -> ikan.nilai_xp
            else -> 0
        }
        if (baru) {
            collectionDao.simpan(
                KoleksiIkanEntity(
                    ikan_id = ikan.id,
                    jumlah = n,
                    bobot_terbesar = bobot,
                    tier_didapat = tierBaru,
                    xp = xpDidapat,
                    kenyang = 100,
                    diperbarui_pada = now,
                    pertama_didapat = now,
                ),
            )
        } else {
            collectionDao.simpan(
                lama.copy(
                    jumlah = lama.jumlah + n,
                    bobot_terbesar = maxOf(lama.bobot_terbesar, bobot),
                    tier_didapat = tierBaru,
                    xp = if (xpPerEkor) lama.xp + xpDidapat else lama.xp,
                    diperbarui_pada = now,
                ),
            )
        }
        tambahXp(xpDidapat)
        tandaiHarianSelesai(ikan.id, now)
        return TangkapanData(
            ikan = ikan,
            tier = tierBaru,
            bobot = bobot,
            jumlah = (lama?.jumlah ?: 0) + n,
            baru = baru,
            xpDidapat = xpDidapat,
        )
    }

    // ---------- Pakan, kelaparan, dan Toko ----------

    suspend fun jumlahPakan(item: String): Int = inventarisDao.jumlah(item) ?: 0

    /** Tambah stok pakan (hadiah stage/misi/harian). */
    suspend fun tambahPakan(item: String, n: Int) {
        if (n <= 0) return
        db.withTransaction {
            inventarisDao.pastikanBaris(item)
            inventarisDao.tambahRaw(item, n)
        }
    }

    /** Beli pakan di Toko dengan koin; semua-atau-tidak-sama-sekali dalam satu transaksi. */
    suspend fun beliPakan(item: String, jumlah: Int = 1): HasilBeli {
        val pakan = Ekonomi.pakan(item) ?: return HasilBeli.TidakAda
        if (jumlah <= 0) return HasilBeli.TidakAda
        return db.withTransaction {
            val biaya = pakan.harga * jumlah
            if (playerDao.kurangiKoin(biaya) == 0) return@withTransaction HasilBeli.KoinKurang
            inventarisDao.pastikanBaris(item)
            inventarisDao.tambahRaw(item, jumlah)
            HasilBeli.Berhasil
        }
    }

    private fun hariPasar(now: Long): Long =
        Instant.ofEpochMilli(now).atZone(ZoneId.systemDefault()).toLocalDate().toEpochDay()

    /**
     * Jual [jumlah] ekor ikan ke pedagang. Ikan yang sedang dipajang di akuarium tidak ikut
     * terjual; bila [jumlah] melebihi yang bisa dijual, hanya sisanya yang terjual.
     * Baris koleksi tetap ada (stok bisa menjadi 0).
     */
    suspend fun jualIkan(
        ikanId: Int,
        jumlah: Int,
        now: Long = System.currentTimeMillis(),
    ): HasilJual {
        if (jumlah <= 0) return HasilJual(0, 0)
        return db.withTransaction {
            val koleksi = collectionDao.koleksi(ikanId) ?: return@withTransaction HasilJual(0, 0)
            val ikan = contentDao.ikan(ikanId) ?: return@withTransaction HasilJual(0, 0)
            val diAkuarium = akuariumDao.jumlahSpesies(ikanId)
            val n = minOf(jumlah, Ekonomi.bisaDijual(koleksi.jumlah, diAkuarium))
            if (n <= 0) return@withTransaction HasilJual(0, 0)
            if (collectionDao.kurangiStokJual(ikanId, n, now) == 0) return@withTransaction HasilJual(0, 0)
            val tier = koleksi.tier_didapat.ifBlank { ikan.tier }
            val koin = Ekonomi.hargaJual(tier, hariPasar(now)) * n
            playerDao.tambahKoin(koin)
            HasilJual(terjual = n, koin = koin)
        }
    }

    /** Jual semua duplikat: sisakan satu ekor per spesies (atau yang dipajang bila lebih banyak). */
    suspend fun jualSemuaDuplikat(now: Long = System.currentTimeMillis()): HasilJual =
        db.withTransaction {
            val hari = hariPasar(now)
            var terjual = 0
            var koin = 0
            for (koleksi in collectionDao.semuaKoleksi()) {
                val diAkuarium = akuariumDao.jumlahSpesies(koleksi.ikan_id)
                val n = Ekonomi.duplikatDijual(koleksi.jumlah, diAkuarium)
                if (n <= 0) continue
                val ikan = contentDao.ikan(koleksi.ikan_id) ?: continue
                if (collectionDao.kurangiStokJual(koleksi.ikan_id, n, now) == 0) continue
                val tier = koleksi.tier_didapat.ifBlank { ikan.tier }
                koin += Ekonomi.hargaJual(tier, hari) * n
                terjual += n
            }
            if (koin > 0) playerDao.tambahKoin(koin)
            HasilJual(terjual = terjual, koin = koin)
        }

    /** Beri makan satu ekor ikan di akuarium memakai 1 pakan dari inventaris. */
    suspend fun beriMakanIkan(
        slotId: Long,
        item: String,
        now: Long = System.currentTimeMillis(),
    ): HasilMakan {
        val pakan = Ekonomi.pakan(item) ?: return HasilMakan.TidakAda
        return db.withTransaction {
            val slot = akuariumDao.satu(slotId) ?: return@withTransaction HasilMakan.TidakAda
            if (statusIkan(slot.kenyang, slot.kenyang_waktu, now) == StatusIkan.Mati) {
                return@withTransaction HasilMakan.TidakAda
            }
            val kenyang = kenyangSekarang(slot.kenyang, slot.kenyang_waktu, now)
            if (!bolehMakan(kenyang)) return@withTransaction HasilMakan.SudahKenyang
            if (inventarisDao.kurangi(item, 1) == 0) return@withTransaction HasilMakan.PakanHabis
            akuariumDao.setKenyang(slotId, poinSetelahMakan(kenyang, pakan.poinKenyang), now)
            HasilMakan.Berhasil
        }
    }

    /** Beri makan semua ikan yang mau makan, paling lapar dulu, 1 pakan per ekor sampai stok habis. */
    suspend fun beriMakanSemua(
        item: String,
        now: Long = System.currentTimeMillis(),
    ): HasilMakanSemua {
        val pakan = Ekonomi.pakan(item) ?: return HasilMakanSemua(0, 0, false)
        return db.withTransaction {
            val slotHidup = akuariumDao.semua()
                .filter { statusIkan(it.kenyang, it.kenyang_waktu, now) != StatusIkan.Mati }
            val perSlot = slotHidup.map { it.id to kenyangSekarang(it.kenyang, it.kenyang_waktu, now) }
            val sudahKenyang = perSlot.count { !bolehMakan(it.second) }
            val stok = inventarisDao.jumlah(item) ?: 0
            val rencana = rencanaMakanSemua(perSlot, stok)
            var diberi = 0
            for (slotId in rencana) {
                val slot = slotHidup.firstOrNull { it.id == slotId } ?: continue
                if (inventarisDao.kurangi(item, 1) == 0) break
                val kenyang = kenyangSekarang(slot.kenyang, slot.kenyang_waktu, now)
                akuariumDao.setKenyang(slotId, poinSetelahMakan(kenyang, pakan.poinKenyang), now)
                diberi++
            }
            HasilMakanSemua(
                diberi = diberi,
                sudahKenyang = sudahKenyang,
                kurangPakan = diberi < perSlot.size - sudahKenyang,
            )
        }
    }

    /**
     * Hapus ikan yang sudah mati kelaparan dari akuarium tanpa mengurangi stok koleksi, lalu
     * catat laporannya dan mulai masa karantina spesies selama [MS_KARANTINA_MATI].
     * Mengembalikan daftar ikan yang baru mati agar bisa diberitahukan.
     */
    suspend fun perbaruiKelaparan(now: Long = System.currentTimeMillis()): List<IkanMati> =
        db.withTransaction {
            ikanMatiDao.bersihkanKadaluarsa(now)
            val mati = mutableListOf<IkanMati>()
            for (slot in akuariumDao.semua()) {
                if (statusIkan(slot.kenyang, slot.kenyang_waktu, now) != StatusIkan.Mati) continue
                val ikan = contentDao.ikan(slot.ikan_id)
                val spesies = ikan?.nama ?: "ikan"
                val nama = slot.nama?.trim()?.takeIf { it.isNotEmpty() } ?: spesies
                val matiPada = waktuMati(slot.kenyang, slot.kenyang_waktu)
                val karantinaSampai = matiPada + MS_KARANTINA_MATI
                val id = ikanMatiDao.catat(
                    IkanMatiEntity(
                        ikan_id = slot.ikan_id,
                        nama = nama,
                        spesies = spesies,
                        gambar = ikan?.gambar,
                        mati_pada = matiPada,
                        karantina_sampai = karantinaSampai,
                    ),
                )
                akuariumDao.hapus(slot.id)
                mati.add(
                    IkanMati(
                        id = id,
                        ikanId = slot.ikan_id,
                        nama = nama,
                        spesies = spesies,
                        gambar = ikan?.gambar,
                        matiPada = matiPada,
                        karantinaSampai = karantinaSampai,
                    ),
                )
            }
            mati
        }

    // ---------- Tantangan harian ----------

    suspend fun pastikanHarian(now: Long = System.currentTimeMillis()): TantanganData? {
        val hariIni = Instant.ofEpochMilli(now).atZone(ZoneId.systemDefault()).toLocalDate()
        val tanggal = hariIni.toString()
        val ada = dailyDao.get(tanggal)
        if (ada != null) {
            val ikan = contentDao.ikan(ada.target_ikan_id) ?: return null
            return TantanganData(ada, ikan)
        }
        val selesai = stageDao.stageSelesai()
        val semua = contentDao.semuaIkan()
        val calon = semua.filter { it.asal_stage_id != null && it.asal_stage_id in selesai }
            .ifEmpty { semua.filter { it.asal_stage_id == 1 } }
            .ifEmpty { semua.take(1) }
        if (calon.isEmpty()) return null
        val target = calon[Random.nextInt(calon.size)]
        val expires = hariIni.plusDays(1)
            .atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
        val row = TantanganHarianEntity(
            pemain_id = 1,
            tanggal = tanggal,
            target_ikan_id = target.id,
            reward_umpan_emas = 1,
            status = "tersedia",
            expires_at = expires,
            reward_pakan = Ekonomi.HADIAH_HARIAN_PAKAN,
        )
        val id = dailyDao.simpan(row)
        return TantanganData(row.copy(id = id), target)
    }

    private suspend fun tandaiHarianSelesai(ikanId: Int, now: Long) {
        val tanggal = Instant.ofEpochMilli(now).atZone(ZoneId.systemDefault()).toLocalDate().toString()
        val t = dailyDao.get(tanggal) ?: return
        if (t.target_ikan_id == ikanId && t.status == "tersedia") {
            dailyDao.setStatus(t.id, "selesai")
        }
    }

    suspend fun klaimHarian(now: Long = System.currentTimeMillis()): Boolean {
        val t = pastikanHarian(now) ?: return false
        if (t.row.status != "selesai") return false
        db.withTransaction {
            dailyDao.setStatus(t.row.id, "diklaim")
            playerDao.tambahUmpanEmas(t.row.reward_umpan_emas)
            inventarisDao.pastikanBaris(Ekonomi.ITEM_PAKAN_STANDAR)
            inventarisDao.tambahRaw(Ekonomi.ITEM_PAKAN_STANDAR, Ekonomi.HADIAH_HARIAN_PAKAN)
        }
        return true
    }

    // ---------- Sandbox ----------

    suspend fun misi(): List<MisiEntity> = contentDao.semuaMisi()
    suspend fun misiByNomor(nomor: Int): MisiEntity? = contentDao.misi(nomor)
    fun observeMisi(): Flow<List<MisiEntity>> = contentDao.observeMisi()
    fun observeBintangMisi() = resultDao.observeBintang()
    fun observeRiwayat(): Flow<List<HasilRingkasRow>> = resultDao.observeRiwayat()

    suspend fun simpanHasilProgram(
        misiId: Int?,
        kode: String,
        output: String,
        error: String?,
        ticks: Int,
        status: String,
        tangkapan: List<TangkapanMasuk>,
        now: Long = System.currentTimeMillis(),
    ): HasilProgramData? {
        val misi = misiId?.let { id -> contentDao.semuaMisi().firstOrNull { it.id == id } }
        val sukses = status == "sukses"
        val bintang = if (sukses) Scoring.bintang(ticks, Scoring.parEfektif(misi?.par_tick)) else 0
        val sebelum = misiId?.let { resultDao.bintangTerbaik(it) } ?: 0
        val xpMisi = if (sukses && sebelum == 0) (misi?.xp_reward ?: 0) else 0
        val hadiahMisi = Ekonomi.hadiahMisi(pertamaKali = sukses && sebelum == 0)
        val bonus = Scoring.bonusTigaBintang(sukses, bintang, sebelum)
        val xp = xpMisi + bonus
        // Dibaca SEBELUM run ini disimpan: spesies yang sudah pernah membayar XP di misi ini.
        val sudahXp = misiId?.let { resultDao.ikanSudahXp(it).toSet() } ?: emptySet()
        val hasilId = resultDao.simpanHasil(
            HasilProgramEntity(
                pemain_id = 1,
                misi_id = misiId,
                kode = kode,
                output = output,
                error = error,
                ticks = ticks,
                waktu_jalan_ms = 0,
                bintang = bintang,
                xp = xp,
                status = status,
                dibuat_pada = now,
            ),
        )
        val rows = mutableListOf<HasilTangkapanEntity>()
        val data = mutableListOf<TangkapanData>()
        for (t in tangkapan) {
            val ikan = contentDao.ikanByNama(t.nama) ?: continue
            rows.add(HasilTangkapanEntity(hasil_id = hasilId, ikan_id = ikan.id, jumlah = t.jumlah, bobot_kg = t.bobot))
            data.add(
                beriIkan(
                    ikan,
                    ikan.tier,
                    now,
                    t.bobot,
                    jumlah = t.jumlah,
                    // XP per ekor hanya dibayar sekali untuk setiap pasangan misi + spesies, dan
                    // hanya bila misinya berhasil. Mengulang misi tetap mengisi koleksi dan
                    // akuarium, tetapi tidak lagi menambah XP — kalau tidak, satu misi 16 ikan
                    // bisa dipanen ratusan XP tanpa batas.
                    xpPerEkor = Scoring.xpPerEkorBoleh(sukses, sudahXp, ikan.id),
                ),
            )
        }
        if (rows.isNotEmpty()) resultDao.simpanTangkapan(rows)
        if (xp > 0) tambahXp(xp)
        if (!hadiahMisi.kosong) {
            db.withTransaction {
                inventarisDao.pastikanBaris(Ekonomi.ITEM_PAKAN_STANDAR)
                inventarisDao.tambahRaw(Ekonomi.ITEM_PAKAN_STANDAR, hadiahMisi.standar)
            }
        }
        // Selesai Sandbox: kembali ke mode Expert tanpa menghapus posisi belajar terakhir.
        masukMode(MODE_EXPERT)
        val hasil = resultDao.hasil(hasilId) ?: return null
        return HasilProgramData(hasil, data, pakanStandar = hadiahMisi.standar)
    }

    suspend fun hasilProgram(id: Long): HasilProgramData? {
        val h = resultDao.hasil(id) ?: return null
        val rows = resultDao.tangkapan(id)
        val tangkapan = rows.mapNotNull { row ->
            contentDao.ikan(row.ikan_id)?.let {
                val tier = collectionDao.koleksi(it.id)?.tier_didapat ?: it.tier
                TangkapanData(
                    ikan = it,
                    tier = tier,
                    bobot = row.bobot_kg,
                    jumlah = row.jumlah,
                    xpDidapat = it.nilai_xp * row.jumlah,
                )
            }
        }
        return HasilProgramData(h, tangkapan)
    }

    suspend fun bintangTerbaik(misiId: Int): Int = resultDao.bintangTerbaik(misiId) ?: 0

    // ---------- Reset ----------

    suspend fun resetProgres() {
        db.withTransaction {
            stageDao.resetProgres()
            collectionDao.reset()
            akuariumDao.reset()
            ikanMatiDao.reset()
            resultDao.reset()
            dailyDao.reset()
            historyDao.reset()
            inventarisDao.reset()
            inventarisDao.isiAwal(Ekonomi.ITEM_PAKAN_STANDAR, Ekonomi.PAKAN_AWAL)
            playerDao.resetProfil()
            baitDao.isiPenuh()
            val stages = stageDao.semua()
            stages.forEachIndexed { i, s ->
                stageDao.simpanProgres(
                    ProgresStageEntity(
                        stage_id = s.id,
                        status = if (i == 0) "aktif" else "terkunci",
                    ),
                )
            }
        }
    }

    // ---------- Alat pengembang ----------

    /**
     * Membuka seluruh progres untuk pengembangan/demo tanpa menghapus data yang sudah ada:
     * semua stage ditandai selesai (skor terbaik minimal batas lulus) sehingga peta Antartika
     * dan pratinjau Bermuda terbuka, seluruh ikan katalog masuk koleksi, umpan diisi penuh,
     * dan XP stage/ikan yang belum pernah didapat ditambahkan. Skor terbaik yang sudah lebih
     * tinggi tidak diturunkan.
     */
    suspend fun bukaSemuaProgres(now: Long = System.currentTimeMillis()): RingkasanBukaProgres {
        var tambahanXp = 0
        var ikanBaru = 0
        var jumlahStage = 0
        db.withTransaction {
            val stages = stageDao.semua()
            jumlahStage = stages.size
            stages.forEach { stage ->
                val lama = stageDao.progres(stage.id)
                val sudahSelesai = lama?.status == "selesai"
                stageDao.simpanProgres(
                    (lama ?: ProgresStageEntity(stage_id = stage.id)).copy(
                        status = "selesai",
                        skor_terbaik = maxOf(lama?.skor_terbaik ?: 0, stage.skor_lulus),
                        percobaan = maxOf(lama?.percobaan ?: 0, 1),
                        lulus_pada = lama?.lulus_pada ?: now,
                    ),
                )
                if (!sudahSelesai) tambahanXp += stage.xp_reward
            }
            contentDao.semuaIkan().forEach { ikan ->
                if (collectionDao.koleksi(ikan.id) != null) return@forEach
                collectionDao.simpan(
                    KoleksiIkanEntity(
                        ikan_id = ikan.id,
                        jumlah = 1,
                        bobot_terbesar = ikan.bobot_kg,
                        tier_didapat = ikan.tier,
                        xp = ikan.nilai_xp,
                        kenyang = 100,
                        diperbarui_pada = now,
                        pertama_didapat = now,
                    ),
                )
                tambahanXp += ikan.nilai_xp
                ikanBaru++
            }
            stages.lastOrNull()?.let { playerDao.simpanPosisi(it.id, MODE_BELAJAR, now) }
            baitDao.isiPenuh()
            tambahXp(tambahanXp)
        }
        return RingkasanBukaProgres(
            jumlahStage = jumlahStage,
            jumlahIkanBaru = ikanBaru,
            tambahanXp = tambahanXp,
        )
    }

    /**
     * Tambah koin dari panel cheat build debug. Tidak dipakai alur permainan normal: koin
     * sesungguhnya hanya didapat dengan menjual ikan di Toko.
     */
    suspend fun tambahKoinCheat(n: Int) {
        if (n > 0) playerDao.tambahKoin(n)
    }

    /** Isi umpan sampai penuh dari panel cheat build debug. */
    suspend fun isiUmpanPenuhCheat(now: Long = System.currentTimeMillis()) {
        muatUmpan(now)
        baitDao.isiPenuh()
    }

    suspend fun seedIfNeeded(loader: com.example.codefishing.core.db.SeedLoader) {
        loader.seedIfNeeded()
    }
}
