package com.example.codefishing.frontend.panduan

import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned

/** Versi panduan maskot saat ini. Naikkan saat ada tips baru yang layak ditampilkan ulang. */
const val VERSI_PANDUAN = 1

/** Nilai [PanduanAnchorState] saat panduan tidak sedang tampil. */
const val PANDUAN_TIDAK_TAMPIL = -1

/** Kunci penanda tombol yang disorot panduan. */
object KunciPanduan {
    const val HAMBURGER = "panduan_hamburger"
    const val BAWAH = "panduan_bawah"
    const val LANJUT = "panduan_lanjut"
}

/**
 * Menyimpan kotak layar tombol-tombol yang disorot panduan.
 *
 * Posisi diukur saat runtime lewat [panduanAnchor], bukan dipatok dengan angka. Dengan begitu
 * sorotan tetap tepat di layar kecil, tablet, maupun perangkat dengan inset status bar berbeda.
 * Hanya hidup selama komposisi berjalan dan hanya disentuh di main thread.
 */
class PanduanAnchorState {
    private val kotak = mutableStateMapOf<String, Rect>()

    fun pasang(kunci: String, rect: Rect) {
        if (kotak[kunci] != rect) kotak[kunci] = rect
    }

    fun ambil(kunci: String): Rect? = kotak[kunci]
}

val LocalPanduanAnchor = staticCompositionLocalOf<PanduanAnchorState?> { null }

/**
 * Menandai sebuah komponen sebagai sasaran sorotan panduan.
 *
 * Bila panduan tidak aktif (composition local null), modifier ini tidak memasang apa pun,
 * jadi layar biasa tidak menanggung biaya pengukuran tambahan.
 */
@Composable
fun Modifier.panduanAnchor(kunci: String): Modifier {
    val state = LocalPanduanAnchor.current ?: return this
    return onGloballyPositioned { koordinat ->
        state.pasang(kunci, koordinat.boundsInRoot())
    }
}

/**
 * Logika perpindahan halaman panduan, dipisah dari UI supaya bisa diuji sebagai fungsi murni.
 * Halaman terakhir dianggap selesai saat tombol aksinya ditekan.
 */
object PanduanLangkah {
    fun berikutnya(langkah: Int, jumlah: Int): Int {
        if (jumlah <= 0) return 0
        return (langkah + 1).coerceAtMost(jumlah - 1)
    }

    fun selesai(langkah: Int, jumlah: Int): Boolean = jumlah <= 0 || langkah >= jumlah - 1
}
