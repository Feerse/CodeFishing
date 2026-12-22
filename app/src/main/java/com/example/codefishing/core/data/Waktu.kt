package com.example.codefishing.core.data

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private val FORMAT_WAKTU = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")

/** Waktu lokal singkat untuk keterangan ikan mati dan akhir karantina. */
fun formatWaktu(ms: Long, zona: ZoneId = ZoneId.systemDefault()): String =
    Instant.ofEpochMilli(ms).atZone(zona).format(FORMAT_WAKTU)
