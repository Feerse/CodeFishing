package com.example.codefishing.frontend.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.codefishing.core.i18n.t
import com.example.codefishing.ui.theme.CodeFont
import com.example.codefishing.ui.theme.LocalWarna

/*
 * Penyorot teks materi.
 *
 * Materi ditulis sebagai kalimat biasa yang di dalamnya ada potongan kode dan istilah teknis
 * ("Tanda = memasukkan nilai di kanan", "range(n) menghasilkan angka 0 sampai n-1"). Tanpa
 * penanda, mata pemain harus membaca ulang kalimat untuk menemukan bagian yang penting.
 *
 * Hanya SATU tingkat penekanan: warna. Awalnya istilah diberi latar stabilo sementara kode diberi
 * warna, sehingga dalam satu paragraf ada tiga rupa teks (biasa, berlatar, berwarna) dan pemain
 * harus menebak apa bedanya. Sekarang semua penekanan memakai warna aksen yang sama; huruf mono
 * hanya dipakai untuk potongan kode karena itu membantu mata mengenali `print()` sebagai kode,
 * bukan sebagai kata Indonesia.
 *
 * Penyorotan hanya berlaku pada teks penjelasan. Isi blok kode sudah punya warnanya sendiri di
 * KodeBlok, jadi tidak disorot lagi di sini.
 */

/** Potongan kode: panggilan fungsi beserta argumennya, mis. `print()`, `range(10, 0, -2)`. */
private val POLA_PANGGILAN = Regex("""[A-Za-z_][A-Za-z0-9_]*\s*\([^()\n]*\)""")

/** Kata kunci Python yang muncul di materi sebagai kata lepas. */
private val POLA_KATA_KUNCI = Regex(
    "(?<![\\w])(True|False|None|if|elif|else|while|for|in|def|return|try|except|finally" +
        "|and|or|not|str|int|float|bool|list|dict|len|range)(?![\\w])",
)

/** Operator yang layak ditandai. Tanda minus sengaja tidak ikut: terlalu sering muncul sebagai
 *  penghubung kata ("key-value", "n-1"). */
private val POLA_OPERATOR = Regex("""(==|!=|>=|<=|\*\*|[=%+*/])""")

/** Angka, termasuk desimal dan negatif sederhana. */
private val POLA_ANGKA = Regex("""(?<![\w.])\d+(\.\d+)?(?![\w.])""")

/**
 * Istilah pelajaran yang layak disorot.
 *
 * Diambil dari kosakata yang benar-benar dipakai materi (stage 1-19), bukan daftar istilah umum:
 * menyorot kata yang tidak pernah muncul hanya menambah kebisingan. Urutan terpanjang dulu supaya
 * "bilangan bulat" menang atas "bilangan".
 */
private val ISTILAH = listOf(
    "bilangan bulat", "blok kode", "nilai default", "sisa bagi", "list comprehension",
    "variabel", "nilai", "tipe", "operator", "kondisi", "perulangan", "putaran", "loop",
    "elemen", "indeks", "method", "fungsi", "parameter", "keyword", "error", "sintaks",
    "komentar", "indentasi", "perbandingan", "desimal", "genap", "ganjil", "teks", "angka",
)

private val POLA_ISTILAH = Regex(
    "(?<![\\w])(" + ISTILAH.joinToString("|") { Regex.escape(it) } + ")(?![\\w])",
    RegexOption.IGNORE_CASE,
)

/** Satu rentang teks yang akan diberi gaya. */
private class Rentang(
    val awal: Int,
    val akhir: Int,
    val gaya: SpanStyle,
    /** Kecil = didahulukan saat rentang bertumpuk. */
    val prioritas: Int,
)

private fun kumpulkan(teks: String, pola: Regex, prioritas: Int, gaya: (MatchResult) -> SpanStyle) =
    pola.findAll(teks).map {
        Rentang(it.range.first, it.range.last + 1, gaya(it), prioritas)
    }.toList()

/**
 * Menyusun teks materi menjadi [AnnotatedString] yang sudah disorot.
 *
 * Fungsi murni (tanpa Compose) supaya aturan penyorotan bisa diuji tanpa merender layar.
 * Rentang yang bertumpuk disaring: kode menang atas istilah, jadi "range" di dalam `range(n)`
 * tetap satu warna, bukan dua.
 */
internal fun sorotMateri(teks: String, aksen: Color): AnnotatedString {
    val gayaKode = SpanStyle(fontFamily = CodeFont, color = aksen, fontWeight = FontWeight.Medium)
    val gayaOperator = SpanStyle(fontFamily = CodeFont, color = aksen, fontWeight = FontWeight.Bold)
    // Istilah memakai warna yang sama dengan kode, tanpa latar: satu tingkat penekanan saja.
    val gayaIstilah = SpanStyle(fontWeight = FontWeight.SemiBold, color = aksen)

    val kandidat = buildList {
        addAll(kumpulkan(teks, POLA_PANGGILAN, 0) { gayaKode })
        addAll(kumpulkan(teks, POLA_KATA_KUNCI, 1) { gayaKode })
        addAll(kumpulkan(teks, POLA_OPERATOR, 2) { gayaOperator })
        addAll(kumpulkan(teks, POLA_ANGKA, 3) { gayaKode })
        addAll(kumpulkan(teks, POLA_ISTILAH, 4) { gayaIstilah })
    }

    // Rentang terpanjang didahulukan pada prioritas yang sama, lalu yang bertumpuk dibuang.
    val diterima = mutableListOf<Rentang>()
    for (r in kandidat.sortedWith(compareBy({ it.prioritas }, { it.awal - it.akhir }))) {
        if (diterima.none { it.awal < r.akhir && r.awal < it.akhir }) diterima += r
    }

    return buildAnnotatedString {
        append(teks)
        diterima.sortedBy { it.awal }.forEach { addStyle(it.gaya, it.awal, it.akhir) }
    }
}

/**
 * Teks materi dengan sorotan kode dan istilah. Gaya dasar tetap mengikuti [gaya] supaya ukuran
 * dan tinggi barisnya konsisten dengan isi kartu lainnya.
 */
@Composable
fun TeksMateri(
    teks: String,
    modifier: Modifier = Modifier,
    gaya: TextStyle = MaterialTheme.typography.bodyLarge,
) {
    val warna = LocalWarna.current
    // Di tema gelap koral mentah (F26A2E) hanya sekitar 3,8:1 di atas kartu biru laut — di bawah
    // ambang 4,5:1 untuk teks isi. Diterangkan sedikit supaya tetap terbaca sebagai penekanan.
    val aksen = if (warna.gelap) {
        lerp(MaterialTheme.colorScheme.primary, Color.White, 0.35f)
    } else {
        MaterialTheme.colorScheme.primary
    }
    val anotasi = remember(teks, aksen) { sorotMateri(teks, aksen) }
    Text(anotasi, modifier = modifier, style = gaya)
}

/**
 * Blok keluaran program bergaya terminal.
 *
 * Sebelumnya keluaran ditulis sebagai satu baris kecil "Output: Hello, World!" di dalam teks
 * penjelasan, sehingga sulit dibedakan dari kalimat materi dan baris barunya tidak terlihat.
 * Di sini keluaran punya bidang sendiri: latar kode, judul kecil, dan tanda `›` di tiap baris
 * — bentuk yang sama dengan yang dipakai editor dan sandbox, jadi pemain belajar membaca
 * "keluaran" sebagai hal yang berbeda dari "penjelasan".
 */
@Composable
fun BlokKeluaran(
    teks: String,
    modifier: Modifier = Modifier,
    judul: String = "KELUARAN",
) {
    val warna = LocalWarna.current
    val aksen = MaterialTheme.colorScheme.tertiary
    val bentuk = RoundedCornerShape(14.dp)
    val baris = remember(teks) { teks.trimEnd().lines() }

    Column(
        modifier
            .fillMaxWidth()
            .clip(bentuk)
            .background(warna.kodeLatar)
            .border(1.dp, aksen.copy(alpha = 0.32f), bentuk),
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .background(aksen.copy(alpha = 0.10f))
                .padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            Box(Modifier.size(6.dp).background(aksen, CircleShape))
            Text(
                t(judul),
                color = aksen,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp,
            )
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(warna.garis))
        Column(Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            baris.forEach { isi ->
                Row {
                    Text(
                        "›",
                        fontFamily = CodeFont,
                        fontSize = 13.sp,
                        lineHeight = 19.sp,
                        color = aksen.copy(alpha = 0.75f),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        isi,
                        fontFamily = CodeFont,
                        fontSize = 13.sp,
                        lineHeight = 19.sp,
                        color = warna.kodeTeks,
                    )
                }
            }
        }
    }
}
