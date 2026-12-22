package com.example.codefishing.core.notifikasi

import android.Manifest
import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.codefishing.MainActivity
import com.example.codefishing.R
import com.example.codefishing.core.data.NotifikasiStore
import com.example.codefishing.core.i18n.Bahasa
import com.example.codefishing.core.i18n.BahasaStore
import com.example.codefishing.core.i18n.Teks

/**
 * Penjadwal dan pengirim pengingat pakan harian tanpa dependensi tambahan:
 * AlarmManager satu kali per hari (dijadwalkan ulang oleh receiver) + notifikasi Android.
 */
object PengingatPakan {
    const val AKSI_PENGINGAT = "com.example.codefishing.action.PENGINGAT_PAKAN"
    const val ID_KANAL = "pengingat_pakan"
    const val ID_NOTIFIKASI = 2001
    private const val REQUEST_ALARM = 9101

    /** Teks sesuai bahasa aplikasi, bukan locale perangkat. */
    fun teksAktif(context: Context): Teks =
        if (BahasaStore(context).pilihan.value == Bahasa.Inggris) Teks.Inggris else Teks.Indonesia

    fun pastikanKanal(context: Context) {
        val app = context.applicationContext
        val teks = teksAktif(app)
        val kanal = NotificationChannel(
            ID_KANAL,
            teks("Pengingat pakan"),
            NotificationManager.IMPORTANCE_DEFAULT,
        ).apply {
            description = teks("Pengingat untuk memberi makan ikan di akuarium.")
        }
        app.getSystemService(NotificationManager::class.java)?.createNotificationChannel(kanal)
    }

    /** Jadwalkan pengingat berikutnya (sekitar pukul 09.00 waktu lokal). */
    fun jadwalkan(context: Context) {
        val app = context.applicationContext
        val alarm = app.getSystemService(AlarmManager::class.java) ?: return
        val intent = Intent(app, PengingatPakanReceiver::class.java).setAction(AKSI_PENGINGAT)
        val pending = PendingIntent.getBroadcast(
            app,
            REQUEST_ALARM,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        alarm.setAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            jadwalPengingatBerikutnya(System.currentTimeMillis(), java.time.ZoneId.systemDefault()),
            pending,
        )
    }

    /** Batalkan alarm dan hapus notifikasi pengingat yang masih tampil. */
    fun batalkan(context: Context) {
        val app = context.applicationContext
        app.getSystemService(AlarmManager::class.java)?.let { alarm ->
            val intent = Intent(app, PengingatPakanReceiver::class.java).setAction(AKSI_PENGINGAT)
            val pending = PendingIntent.getBroadcast(
                app,
                REQUEST_ALARM,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
            alarm.cancel(pending)
            pending.cancel()
        }
        NotificationManagerCompat.from(app).cancel(ID_NOTIFIKASI)
    }

    /** Samakan alarm dengan preferensi pemain; dipanggil saat app dibuka, boot, dan ubah saklar. */
    fun sinkronkan(context: Context) {
        val app = context.applicationContext
        if (NotifikasiStore(app).pengingatAktif) {
            pastikanKanal(app)
            jadwalkan(app)
        } else {
            batalkan(app)
        }
    }

    /** Apakah izin runtime notifikasi (Android 13+) sudah diberikan. */
    fun izinDiberikan(context: Context): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED

    /** Izin runtime sudah ada dan notifikasi aplikasi tidak dimatikan di pengaturan sistem. */
    fun notifikasiAktif(context: Context): Boolean =
        izinDiberikan(context) && NotificationManagerCompat.from(context).areNotificationsEnabled()

    @SuppressLint("MissingPermission")
    fun tampilkanPengingat(context: Context, jumlahLapar: Int) {
        val app = context.applicationContext
        if (jumlahLapar <= 0 || !notifikasiAktif(app)) return
        val teks = teksAktif(app)
        pastikanKanal(app)
        val isi = if (jumlahLapar == 1) {
            teks("Seekor ikan di akuarium lapar. Buka CodeFishing untuk memberi makan.")
        } else {
            teks.format(
                "{} ikan di akuarium lapar. Buka CodeFishing untuk memberi makan.",
                jumlahLapar,
            )
        }
        val buka = Intent(app, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val pending = PendingIntent.getActivity(
            app,
            0,
            buka,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val notifikasi = NotificationCompat.Builder(app, ID_KANAL)
            .setSmallIcon(R.drawable.ic_notifikasi_pakan)
            .setContentTitle(teks("Waktunya memberi makan ikan"))
            .setContentText(isi)
            .setStyle(NotificationCompat.BigTextStyle().bigText(isi))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setAutoCancel(true)
            .setContentIntent(pending)
            .build()
        try {
            NotificationManagerCompat.from(app).notify(ID_NOTIFIKASI, notifikasi)
        } catch (_: SecurityException) {
            // Izin dicabut tepat sebelum notifikasi dikirim: abaikan tanpa menghentikan app.
        }
    }
}
