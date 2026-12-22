package com.example.codefishing.core.notifikasi

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.PowerManager
import android.provider.Settings

/**
 * Bantuan agar CodeFishing bisa dikecualikan dari optimasi baterai/mode hemat daya.
 * Tanpa pengecualian ini, alarm pengingat pakan bisa ditunda oleh sistem saat perangkat
 * menghemat daya; dengan pengecualian, alarm tetap dijalankan seperti biasa.
 */
object OptimasiBaterai {
    /** Apakah CodeFishing sudah masuk daftar pengecualian optimasi baterai sistem. */
    fun dikecualikan(context: Context): Boolean =
        context.applicationContext.getSystemService(PowerManager::class.java)
            ?.isIgnoringBatteryOptimizations(context.packageName) == true

    /** Apakah mode hemat daya perangkat sedang aktif saat ini. */
    fun modeHematDayaAktif(context: Context): Boolean =
        context.applicationContext.getSystemService(PowerManager::class.java)?.isPowerSaveMode == true

    /**
     * Minta pengecualian optimasi baterai lewat dialog sistem. Bila layar dialog tidak tersedia,
     * buka daftar optimasi baterai agar pemain bisa memilih CodeFishing secara manual.
     */
    @SuppressLint("BatteryLife")
    fun mintaPengecualian(context: Context) {
        val app = context.applicationContext
        val langsung = Intent(
            Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
            Uri.parse("package:${app.packageName}"),
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        try {
            app.startActivity(langsung)
        } catch (_: Exception) {
            bukaPengaturanBaterai(app)
        }
    }

    /** Buka daftar optimasi baterai di pengaturan sistem (untuk mengubah pengecualian). */
    fun bukaPengaturanBaterai(context: Context) {
        val app = context.applicationContext
        val daftar = Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        try {
            app.startActivity(daftar)
        } catch (_: Exception) {
            val detail = Intent(
                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.fromParts("package", app.packageName, null),
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            try {
                app.startActivity(detail)
            } catch (_: Exception) {
                // Tidak ada layar pengaturan baterai yang bisa dibuka; biarkan pemain menutup layar.
            }
        }
    }
}
