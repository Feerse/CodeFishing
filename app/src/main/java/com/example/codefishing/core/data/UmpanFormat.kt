package com.example.codefishing.core.data

/** "3" untuk kail penuh, "3½" untuk kail setengah. Angka selalu dalam satuan kail. */
fun formatKailSetengah(setengah: Int): String {
    val penuh = setengah / 2
    return if (setengah % 2 == 0) penuh.toString() else "$penuh½"
}

/** Hitung mundur ringkas: "04:12", atau "1:04:12" bila lebih dari satu jam. */
fun formatHitungMundur(ms: Long): String {
    val totalDetik = (ms / 1000).coerceAtLeast(0)
    val jam = totalDetik / 3600
    val menit = (totalDetik % 3600) / 60
    val detik = totalDetik % 60
    return if (jam > 0) {
        "%d:%02d:%02d".format(jam, menit, detik)
    } else {
        "%02d:%02d".format(menit, detik)
    }
}

/** Durasi ramah dibaca: "45 dtk", "15 mnt", "1 j 15 mnt". */
fun formatDurasi(ms: Long): String {
    val totalDetik = (ms / 1000).coerceAtLeast(0)
    val jam = totalDetik / 3600
    val menit = (totalDetik % 3600) / 60
    val detik = totalDetik % 60
    return when {
        jam > 0 -> if (menit > 0) "$jam j $menit mnt" else "$jam j"
        menit > 0 -> if (detik > 0) "$menit mnt $detik dtk" else "$menit mnt"
        else -> "$detik dtk"
    }
}
