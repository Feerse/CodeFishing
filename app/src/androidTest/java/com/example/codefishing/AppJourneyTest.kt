package com.example.codefishing

import android.content.Context
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.codefishing.core.TagUji
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.rules.TestRule
import org.junit.runner.Description
import org.junit.runner.RunWith
import org.junit.runners.model.Statement

/**
 * Uji perjalanan pemain dari beranda sampai soal pertama.
 *
 * Berjalan di perangkat/emulator lewat `connectedAndroidTest`, memakai kerangka Espresso untuk
 * menekan dan memeriksa antarmuka.
 *
 * Catatan penting soal pendekatan: panduan Espresso pada umumnya memakai `onView(withId(R.id.xxx))`
 * karena layout XML punya id. Aplikasi ini seluruhnya Jetpack Compose dan tidak punya `android:id`
 * sama sekali, jadi pencarian dilakukan lewat semantik Compose (`onNodeWithTag`) dengan penanda
 * dari [TagUji]. Mekanismenya tetap Espresso: `AndroidJUnitRunner` menjalankan instrumentasi yang
 * sama, dan `performClick()` di sini menekan layar sungguhan seperti uji Espresso biasa.
 *
 * Penanda dipakai alih-alih teks karena antarmuka bisa berganti bahasa (Indonesia/Inggris) —
 * uji yang bergantung pada teks akan gagal hanya karena bahasa perangkat berubah.
 *
 * Uji ini sengaja TIDAK menghapus progres pemain. Karena itu stage yang dipakai bukan "stage 1"
 * melainkan stage bernomor terkecil pada peta yang sedang tampil: peta Pasifik membuka stage 1,
 * peta Antartika membuka stage 11, dan keduanya selalu sudah terbuka saat petanya tampil.
 */
@RunWith(AndroidJUnit4::class)
class AppJourneyTest {

    private val compose = createAndroidComposeRule<MainActivity>()

    @get:Rule
    val aturan: RuleChain = RuleChain
        // Profil disiapkan lebih dulu supaya pengenalan (onboarding) tidak muncul dan setiap uji
        // mulai dari beranda. Tanpa ini uji harus menebak berapa kali menekan "Lanjut".
        .outerRule(SiapkanProfil())
        .around(compose)

    // --- Pembantu -------------------------------------------------------------------------

    private fun ada(tag: String): Boolean =
        compose.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()

    /**
     * Menunggu layar pembuka selesai.
     *
     * Layar pembuka memuat seluruh katalog aset lalu menyemai database. Di emulator lambat ini
     * bisa puluhan detik, jadi batasnya jauh lebih longgar daripada uji UI biasa.
     */
    private fun bukaBeranda() {
        compose.waitUntil(120_000) { ada(TagUji.LAYAR_HOME) }
    }

    private fun bukaPeta() {
        bukaBeranda()
        compose.onNodeWithTag(TagUji.NAV_PETA).performClick()
        compose.waitUntil(20_000) { ada(TagUji.LAYAR_PETA) }
    }

    /** Nomor stage yang nodonya ada di peta yang sedang tampil, urut dari kecil. */
    private fun nomorNodeTersedia(): List<Int> =
        compose.onAllNodes(
            SemanticsMatcher("tag node stage") { node ->
                node.config.getOrNull(SemanticsProperties.TestTag)
                    ?.startsWith(TagUji.NODE_STAGE_PREFIX) == true
            },
        ).fetchSemanticsNodes()
            .mapNotNull { it.config.getOrNull(SemanticsProperties.TestTag) }
            .mapNotNull { it.removePrefix(TagUji.NODE_STAGE_PREFIX).toIntOrNull() }
            .sorted()

    /**
     * Menekan node stage pertama pada peta, lalu tombol "Berlayar" pada lembar detailnya,
     * sampai layar materi terbuka.
     */
    private fun berlayarKeStagePertama(): Int {
        val nomor = nomorNodeTersedia().firstOrNull()
            ?: error("Tidak ada node stage di peta — layar peta tidak termuat sempurna")
        compose.onNodeWithTag(TagUji.nodeStage(nomor)).performScrollTo().performClick()
        compose.waitUntil(10_000) { ada(TagUji.TOMBOL_BERLAYAR) }
        compose.onNodeWithTag(TagUji.TOMBOL_BERLAYAR).performClick()
        compose.waitUntil(30_000) { ada(TagUji.LAYAR_MATERI) }
        return nomor
    }

    private fun mulaiKuis() {
        compose.onNodeWithTag(TagUji.TOMBOL_MULAI_KUIS).performScrollTo().performClick()
    }

    // --- Uji ------------------------------------------------------------------------------

    @Test
    fun beranda_tampil_setelah_pembuka_selesai() {
        bukaBeranda()
        compose.onNodeWithTag(TagUji.TOMBOL_MULAI_MAIN).assertIsDisplayed()
        compose.onNodeWithTag(TagUji.NAV_PETA).assertIsDisplayed()
    }

    @Test
    fun navigasi_bawah_membuka_peta_berisi_node_stage() {
        bukaPeta()
        assertTrue(
            "Peta tidak memuat satu pun node stage",
            nomorNodeTersedia().isNotEmpty(),
        )
    }

    @Test
    fun kartu_judul_stage_muncul_sebelum_soal_pertama() {
        bukaPeta()
        berlayarKeStagePertama()
        mulaiKuis()

        // Layar hitam berisi "STAGE n / nama stage" harus tampil lebih dulu.
        compose.waitUntil(15_000) { ada(TagUji.JUDUL_STAGE) }
        // Lalu hilang sendiri, dan yang tersisa adalah layar kuis.
        compose.waitUntil(15_000) { !ada(TagUji.JUDUL_STAGE) }
        compose.onNodeWithTag(TagUji.LAYAR_KUIS).assertExists()
    }

    @Test
    fun kartu_judul_stage_bisa_dilewati_dengan_ketukan() {
        bukaPeta()
        berlayarKeStagePertama()
        mulaiKuis()

        compose.waitUntil(15_000) { ada(TagUji.JUDUL_STAGE) }
        compose.onNodeWithTag(TagUji.JUDUL_STAGE).performClick()
        // Ketukan harus menutupnya jauh lebih cepat daripada durasi normal (±1,7 detik).
        compose.waitUntil(2_000) { !ada(TagUji.JUDUL_STAGE) }
        compose.onNodeWithTag(TagUji.LAYAR_KUIS).assertExists()
    }
}

/**
 * Menyiapkan profil pemain sebelum activity dijalankan: pengenalan dianggap sudah dilihat dan
 * pengalaman Python diisi, sehingga aplikasi langsung membuka beranda.
 *
 * Nilai kuncinya sengaja ditulis apa adanya (bukan lewat `ProgressRepository`) karena rule ini
 * berjalan sebelum `MainActivity` dan container dibuat.
 */
private class SiapkanProfil : TestRule {
    override fun apply(base: Statement, description: Description): Statement = object : Statement() {
        override fun evaluate() {
            val context = InstrumentationRegistry.getInstrumentation().targetContext
            context.getSharedPreferences("codefishing_progress", Context.MODE_PRIVATE)
                .edit()
                .putBoolean("onboarding_seen", true)
                .putString("pengalaman_python", "mahir")
                // Panduan maskot sudah dianggap dilihat supaya overlay Home tidak menutupi
                // tombol yang ditekan uji perjalanan.
                .putInt("panduan_versi", 1)
                .commit()
            base.evaluate()
        }
    }
}
