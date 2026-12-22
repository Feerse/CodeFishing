package com.example.codefishing.core.notifikasi

import com.example.codefishing.core.data.BATAS_MAU_MAKAN
import com.example.codefishing.core.data.StatusIkan
import com.example.codefishing.core.data.kenyangSekarang
import com.example.codefishing.core.data.statusIkan
import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime

/** Jam pengingat pakan harian (waktu lokal perangkat). */
const val JAM_PENGINGAT_PAKAN = 9

/**
 * Jadwal pengingat berikutnya: pukul [JAM_PENGINGAT_PAKAN] hari ini bila belum lewat,
 * atau hari berikutnya bila sudah lewat.
 */
fun jadwalPengingatBerikutnya(
    now: Long = System.currentTimeMillis(),
    zona: ZoneId = ZoneId.systemDefault(),
): Long {
    val sekarang = Instant.ofEpochMilli(now).atZone(zona)
    val hariIni = sekarang.toLocalDate().atTime(JAM_PENGINGAT_PAKAN, 0).atZone(zona)
    val target: ZonedDateTime = if (hariIni.isAfter(sekarang)) hariIni else hariIni.plusDays(1)
    return target.toInstant().toEpochMilli()
}

/**
 * Jumlah ikan di akuarium yang perlu diingatkan untuk diberi makan: masih hidup dan tingkat
 * kenyangnya di bawah [BATAS_MAU_MAKAN] sehingga mau menerima pakan.
 */
fun jumlahIkanPerluDiingat(
    kenyangPerSlot: List<Pair<Int, Long>>,
    now: Long = System.currentTimeMillis(),
): Int = kenyangPerSlot.count { (poin, waktu) ->
    statusIkan(poin, waktu, now) != StatusIkan.Mati &&
        kenyangSekarang(poin, waktu, now) < BATAS_MAU_MAKAN
}
