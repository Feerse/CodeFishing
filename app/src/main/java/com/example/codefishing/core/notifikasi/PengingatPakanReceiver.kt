package com.example.codefishing.core.notifikasi

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.codefishing.core.data.NotifikasiStore
import com.example.codefishing.core.db.CodeFishingDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Penerima alarm pengingat pakan sekaligus jadwal ulang setelah boot/pembaruan aplikasi.
 * Setelah alarm berbunyi, alarm berikutnya dijadwalkan lagi untuk hari berikutnya.
 */
class PengingatPakanReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val app = context.applicationContext
        when (intent.action) {
            Intent.ACTION_BOOT_COMPLETED, Intent.ACTION_MY_PACKAGE_REPLACED -> {
                PengingatPakan.sinkronkan(app)
            }
            PengingatPakan.AKSI_PENGINGAT -> {
                val store = NotifikasiStore(app)
                if (!store.pengingatAktif) return
                val selesai = goAsync()
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        val now = System.currentTimeMillis()
                        val slots = CodeFishingDatabase.get(app).akuariumDao().semua()
                        val jumlah = jumlahIkanPerluDiingat(
                            kenyangPerSlot = slots.map { it.kenyang to it.kenyang_waktu },
                            now = now,
                        )
                        if (jumlah > 0 && store.pengingatAktif) {
                            PengingatPakan.tampilkanPengingat(app, jumlah)
                        }
                    } catch (_: Exception) {
                        // Database belum siap atau gangguan lain: jangan buat receiver crash.
                    } finally {
                        PengingatPakan.sinkronkan(app)
                        selesai.finish()
                    }
                }
            }
        }
    }
}
