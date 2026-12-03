package com.example.codefishing.core.perf

import android.app.Activity
import android.os.Handler
import android.os.HandlerThread
import android.view.FrameMetrics
import android.view.Window
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Pengukur kelancaran dari frame yang benar-benar digambar sistem.
 *
 * `FrameMetrics` memberi durasi tiap frame apa adanya (CPU + GPU), termasuk frame yang terlewat.
 * Angka ini dipakai untuk memutuskan apakah efek visual perlu diturunkan, jadi keputusannya
 * berdasarkan kenyataan perangkat, bukan tebakan dari RAM atau jumlah inti CPU.
 *
 * Pengukuran dijalankan di thread sendiri: pembacaan metrik terjadi di dalam callback sistem yang
 * dipanggil setelah tiap frame, dan tidak boleh menambah pekerjaan ke thread utama.
 */
class PemantauFrame(
    /** Frame di atas ambang ini dianggap terlewat (60 fps = 16,7 ms; diberi kelonggaran). */
    private val ambangMs: Double = 22.0,
    /** Jumlah frame per jendela pengukuran; 90 frame ≈ 1,5 detik pada 60 fps. */
    private val ukuranJendela: Int = 90,
    /** Frame awal (pembukaan layar, dekode aset) tidak mewakili pemakaian normal. */
    private val abaikanAwal: Int = 60,
) {
    /** Hasil satu jendela pengukuran. */
    data class Jendela(val rasioTerlambat: Float, val jumlahFrame: Int)

    private val _jendela = MutableStateFlow(Jendela(0f, 0))
    val jendela: StateFlow<Jendela> = _jendela.asStateFlow()

    private var thread: HandlerThread? = null
    private var handler: Handler? = null
    private var jendelaAktif: Window? = null
    private var pendengar: Window.OnFrameMetricsAvailableListener? = null

    private var dihitung = 0
    private var terlambat = 0
    private var sisaAbaikan = abaikanAwal

    /** Mulai memantau jendela milik [activity]. Aman dipanggil berulang. */
    fun pasang(activity: Activity) {
        lepas()
        val t = HandlerThread("pantau-frame").apply { start() }
        val h = Handler(t.looper)
        val w = activity.window
        val l = Window.OnFrameMetricsAvailableListener { _, metrik, _ ->
            val ms = metrik.getMetric(FrameMetrics.TOTAL_DURATION) / 1_000_000.0
            catat(ms)
        }
        thread = t
        handler = h
        jendelaAktif = w
        pendengar = l
        dihitung = 0
        terlambat = 0
        sisaAbaikan = abaikanAwal
        runCatching { w.addOnFrameMetricsAvailableListener(l, h) }
    }

    /** Berhenti memantau dan tutup thread pengukuran. */
    fun lepas() {
        val w = jendelaAktif
        val l = pendengar
        if (w != null && l != null) runCatching { w.removeOnFrameMetricsAvailableListener(l) }
        jendelaAktif = null
        pendengar = null
        handler = null
        thread?.quitSafely()
        thread = null
    }

    private fun catat(ms: Double) {
        if (sisaAbaikan > 0) {
            sisaAbaikan--
            return
        }
        dihitung++
        if (ms > ambangMs) terlambat++
        if (dihitung >= ukuranJendela) {
            _jendela.value = Jendela(terlambat.toFloat() / dihitung, dihitung)
            dihitung = 0
            terlambat = 0
        }
    }
}
