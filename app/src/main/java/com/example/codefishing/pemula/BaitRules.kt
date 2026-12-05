package com.example.codefishing.pemula

/**
 * TIM: Logika Mode Pemula. Aturan umpan (nyawa) Mode Belajar, murni Kotlin supaya mudah diuji.
 *
 * Semua angka di sini memakai satuan **setengah kail**. Satu kail penuh = 2 setengah kail,
 * sehingga tampilan 5 kail sebenarnya menyimpan 10 nyawa. Jawaban salah memotong 1 setengah
 * kail dan pemulihan berjalan 1 setengah kail per interval (7,5 menit pada setelan bawaan).
 */
data class BaitState(val jumlah: Int, val sejakMs: Long?)

object BaitRules {
    /** Terapkan pemulihan sesuai waktu yang sudah lewat. */
    fun pulihkan(s: BaitState, nowMs: Long, maxSetengah: Int, regenSetengahMs: Long): BaitState {
        if (s.jumlah >= maxSetengah) return BaitState(maxSetengah, null)
        val sejak = s.sejakMs ?: return BaitState(s.jumlah, nowMs)
        val dapat = ((nowMs - sejak) / regenSetengahMs).toInt().coerceAtLeast(0)
        val baru = minOf(maxSetengah, s.jumlah + dapat)
        return if (baru >= maxSetengah) {
            BaitState(maxSetengah, null)
        } else {
            BaitState(baru, sejak + dapat * regenSetengahMs)
        }
    }

    /** Kurangi setengah kail (setelah dipulihkan). Tidak turun di bawah 0. */
    fun pakaiSetengah(s: BaitState, nowMs: Long, maxSetengah: Int, regenSetengahMs: Long): BaitState {
        val p = pulihkan(s, nowMs, maxSetengah, regenSetengahMs)
        if (p.jumlah <= 0) return p
        return BaitState(p.jumlah - 1, p.sejakMs ?: nowMs)
    }

    /** Sisa milidetik sampai setengah kail berikutnya pulih, 0 bila penuh. */
    fun sisaMs(s: BaitState, nowMs: Long, maxSetengah: Int, regenSetengahMs: Long): Long {
        val p = pulihkan(s, nowMs, maxSetengah, regenSetengahMs)
        val sejak = p.sejakMs ?: return 0L
        return (regenSetengahMs - (nowMs - sejak)).coerceIn(0L, regenSetengahMs)
    }

    /**
     * Sisa milidetik sampai seluruh kail penuh. Timer yang sedang berjalan ikut dihitung,
     * jadi hasilnya bukan sekadar jumlah kekurangan dikali interval.
     */
    fun sisaMsPenuh(s: BaitState, nowMs: Long, maxSetengah: Int, regenSetengahMs: Long): Long {
        val p = pulihkan(s, nowMs, maxSetengah, regenSetengahMs)
        if (p.jumlah >= maxSetengah) return 0L
        val kurang = maxSetengah - p.jumlah
        val berikutnya = sisaMs(p, nowMs, maxSetengah, regenSetengahMs)
        return berikutnya + (kurang - 1).coerceAtLeast(0) * regenSetengahMs
    }
}
