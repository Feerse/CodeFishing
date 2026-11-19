package com.example.codefishing.frontend.peta

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.codefishing.core.i18n.t
import com.example.codefishing.pemula.ProgresPeta

/**
 * Permintaan berpindah stage lewat animasi berlayar.
 *
 * Disimpan di tingkat aplikasi (bukan di layar hasil) supaya layar hasil boleh dibuang
 * tepat di tengah animasi tanpa ikut menghapus tirai laut yang sedang berjalan.
 */
data class PermintaanBerlayar(
    val dariNomor: Int,
    val keNomor: Int,
    val nama: String,
    val keBoss: Boolean,
)

/** Aturan murni transisi stage, dipisah agar bisa diuji tanpa Compose. */
object AturanBerlayarStage {
    /**
     * Pelayaran hanya masuk akal bila ada stage tujuan yang berbeda. Nomor yang sama
     * (mis. mengulang stage yang lulus) tidak perlu animasi.
     */
    fun perluBerlayar(dariNomor: Int, keNomor: Int?): Boolean =
        keNomor != null && keNomor != dariNomor

    /** Arah kapal: maju selalu ke kanan, kembali ke stage lama ke kiri. */
    fun kekanan(dariNomor: Int, keNomor: Int): Boolean = keNomor >= dariNomor

    /** Palet laut mengikuti zona stage: Pasifik hangat, Antartika dingin. */
    fun suasana(nomor: Int): SuasanaLaut =
        if (ProgresPeta.diAntartika(nomor)) SuasanaLaut.ES else SuasanaLaut.TROPIS

    /**
     * Bangun permintaan pelayaran, atau null bila tidak ada tujuan.
     * Nama kosong diberi cadangan "Stage N" supaya judul di tirai tidak pernah kosong.
     */
    fun tujuan(
        dariNomor: Int,
        keNomor: Int?,
        keNama: String?,
        keBoss: Boolean,
    ): PermintaanBerlayar? {
        if (!perluBerlayar(dariNomor, keNomor)) return null
        requireNotNull(keNomor)
        return PermintaanBerlayar(
            dariNomor = dariNomor,
            keNomor = keNomor,
            nama = keNama?.takeIf { it.isNotBlank() } ?: "Stage $keNomor",
            keBoss = keBoss,
        )
    }
}

/**
 * Tirai berlayar antar-stage. Menutup seluruh layar, termasuk toolbar dan bottom nav,
 * karena dipasang di atas `AppScaffold`.
 */
@Composable
fun TransisiStage(
    permintaan: PermintaanBerlayar,
    onGanti: () -> Unit,
    onSelesai: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // Selama berlayar, tombol Back tidak boleh memotong animasi di tengah jalan.
    BackHandler(enabled = true) { }
    TransisiBerlayar(
        tujuan = permintaan.nama,
        suasana = AturanBerlayarStage.suasana(permintaan.keNomor),
        kekanan = AturanBerlayarStage.kekanan(permintaan.dariNomor, permintaan.keNomor),
        onGanti = onGanti,
        onSelesai = onSelesai,
        modifier = modifier.fillMaxSize(),
        labelAtas = t("MENUJU STAGE BERIKUTNYA"),
        keterangan = t("Siapkan kailmu, petualangan baru menanti…"),
        durasiMs = DURASI_STAGE_MS,
    )
}

/** Sedikit lebih singkat dari pindah peta: pemain baru saja menyelesaikan stage. */
const val DURASI_STAGE_MS = 2200
