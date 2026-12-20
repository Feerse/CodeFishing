#!/usr/bin/env python3
"""Membuat aset ekonomi Toko & pakan dengan gaya flat yang sama dengan ikon menu.

  assets-source/10_Pendukung_UI/ikon_toko.png            360x360  (lingkaran navy + cincin, glyph lapak)
  assets-source/10_Pendukung_UI/ikon_koin.png            256x256  (transparan, koin emas bergambar ikan)
  assets-source/10_Pendukung_UI/ikon_pakan_standar.png   256x256  (transparan, kantong cokelat)
  assets-source/10_Pendukung_UI/ikon_pakan_premium.png   256x256  (transparan, kantong teal + bintang emas)
  assets-source/10_Pendukung_UI/ilustrasi_pedagang.png   960x432  (lapak di dermaga senja)

Jalankan: python 2_Aset_dan_Konten/tools/buat_aset_ekonomi.py
Lalu generate_tema_terang.py (untuk ikon_toko_terang) dan sync_assets.py.
"""
from __future__ import annotations

import math
import os

from PIL import Image, ImageDraw

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.dirname(HERE)
UI = os.path.join(ROOT, "assets-source", "10_Pendukung_UI")

NAVY = (19, 60, 79, 255)        # #133C4F, sama dengan ikon menu lain (dipetakan ke terang)
RING = (36, 90, 112, 255)       # #245A70
CREAM = (232, 244, 242, 255)    # #E8F4F2
ORANGE = (242, 106, 46, 255)    # #F26A2E
GOLD = (242, 182, 50, 255)
TERTIARY = (95, 211, 160, 255)
TINTA = (12, 43, 58, 255)          # #0C2B3A garis tegas; tetap gelap di tema terang


def kanvas(w: int, h: int, s: int) -> tuple[Image.Image, ImageDraw.ImageDraw]:
    im = Image.new("RGBA", (w * s, h * s), (0, 0, 0, 0))
    return im, ImageDraw.Draw(im)


def simpan(im: Image.Image, w: int, h: int, nama: str) -> None:
    im.resize((w, h), Image.LANCZOS).save(os.path.join(UI, nama))


def elips(d: ImageDraw.ImageDraw, s: int, kotak, isi, garis=None, tebal=0):
    d.ellipse([v * s for v in kotak], fill=isi, outline=garis, width=tebal * s)


def kotak(d: ImageDraw.ImageDraw, s: int, kotak_, isi, radius: int = 0, garis=None, tebal=0):
    d.rounded_rectangle([v * s for v in kotak_], radius=radius * s, fill=isi, outline=garis, width=tebal * s)


def poligon(d: ImageDraw.ImageDraw, s: int, titik, isi, garis=None, tebal=0):
    pts = [(x * s, y * s) for x, y in titik]
    d.polygon(pts, fill=isi, outline=garis)
    if garis and tebal:
        d.line(pts + [pts[0]], fill=garis, width=tebal * s, joint="curve")


def ikan(d: ImageDraw.ImageDraw, s: int, cx: float, cy: float, skala: float, isi, mata=None):
    """Siluet ikan menghadap kanan: badan elips + ekor segitiga + sirip kecil."""
    # ekor
    poligon(d, s, [
        (cx - 0.55 * skala, cy),
        (cx - 1.05 * skala, cy - 0.50 * skala),
        (cx - 0.98 * skala, cy + 0.0 * skala),
        (cx - 1.05 * skala, cy + 0.50 * skala),
    ], isi)
    # badan
    elips(d, s, [cx - 0.68 * skala, cy - 0.42 * skala, cx + 0.82 * skala, cy + 0.42 * skala], isi)
    # sirip punggung
    poligon(d, s, [
        (cx - 0.18 * skala, cy - 0.36 * skala),
        (cx + 0.18 * skala, cy - 0.72 * skala),
        (cx + 0.42 * skala, cy - 0.32 * skala),
    ], isi)
    if mata is not None:
        elips(d, s, [cx + 0.38 * skala, cy - 0.18 * skala, cx + 0.58 * skala, cy + 0.02 * skala], mata)


# ---------------------------------------------------------------- ikon_toko
def ikon_toko() -> None:
    S = 4
    im, d = kanvas(360, 360, S)
    # bayangan lembut di bawah lingkaran (sama seperti ikon menu lain)
    elips(d, S, [22, 40, 338, 352], (0, 0, 0, 64))
    # lingkaran navy + cincin
    elips(d, S, [16, 16, 344, 344], NAVY, RING, 9)
    # tiang lapak
    kotak(d, S, [80, 168, 98, 282], CREAM, radius=4)
    kotak(d, S, [262, 168, 280, 282], CREAM, radius=4)
    # atap tenda bergaris (poligon miring) + tepi bergelombang
    atap = [(74, 104), (286, 104), (308, 164), (52, 164)]
    # potong garis vertikal dengan topeng poligon
    topeng = Image.new("L", im.size, 0)
    ImageDraw.Draw(topeng).polygon([(x * S, y * S) for x, y in atap], fill=255)
    lapis = Image.new("RGBA", im.size, (0, 0, 0, 0))
    dl = ImageDraw.Draw(lapis)
    jumlah = 6
    for i in range(jumlah):
        x0 = 52 + (308 - 52) * i / jumlah
        x1 = 52 + (308 - 52) * (i + 1) / jumlah
        warna = ORANGE if i % 2 == 0 else CREAM
        dl.rectangle([x0 * S, 100 * S, x1 * S, 170 * S], fill=warna)
    im.paste(lapis, (0, 0), topeng)
    d = ImageDraw.Draw(im)
    # garis atap tipis navy supaya bentuk tegas di tema terang
    d.line([(74 * S, 104 * S), (286 * S, 104 * S)], fill=TINTA, width=3 * S)
    d.line([(52 * S, 164 * S), (308 * S, 164 * S)], fill=TINTA, width=3 * S)
    # gelombang tepi atap (setengah lingkaran) senada garis atap
    for i in range(jumlah):
        x0 = 52 + (308 - 52) * i / jumlah
        x1 = 52 + (308 - 52) * (i + 1) / jumlah
        warna = ORANGE if i % 2 == 0 else CREAM
        elips(d, S, [x0 + 1, 152, x1 - 1, 180], warna, TINTA, 2)
    # meja lapak
    kotak(d, S, [70, 222, 290, 292], CREAM, radius=12, garis=TINTA, tebal=3)
    kotak(d, S, [70, 262, 290, 292], ORANGE, radius=12)
    kotak(d, S, [70, 258, 290, 274], ORANGE)
    # garis batas meja
    d.line([(78 * S, 258 * S), (282 * S, 258 * S)], fill=TINTA, width=3 * S)
    # ikan di atas meja (oranye di tema gelap, kontras di terang)
    ikan(d, S, 176, 240, 44, ORANGE, mata=TINTA)
    # papan nama kecil di puncak atap
    kotak(d, S, [146, 78, 214, 106], GOLD, radius=8, garis=TINTA, tebal=3)
    elips(d, S, [166, 86, 178, 98], TINTA)
    elips(d, S, [184, 86, 196, 98], TINTA)
    simpan(im, 360, 360, "ikon_toko.png")


# ---------------------------------------------------------------- ikon_koin
def ikon_koin() -> None:
    S = 4
    im, d = kanvas(256, 256, S)
    # bayangan tipis
    elips(d, S, [26, 38, 232, 236], (0, 0, 0, 50))
    # rim gelap & muka koin
    elips(d, S, [18, 18, 238, 238], (201, 138, 27, 255))
    elips(d, S, [28, 28, 228, 228], (255, 209, 102, 255))
    elips(d, S, [46, 46, 210, 210], (242, 182, 50, 255), (201, 138, 27, 255), 4)
    # kilau lengkung kiri atas
    d.arc([38 * S, 38 * S, 218 * S, 218 * S], start=196, end=260, fill=(255, 240, 190, 255), width=8 * S)
    # ikan timbul di tengah
    ikan(d, S, 130, 130, 54, (138, 90, 18, 255), mata=(255, 240, 190, 255))
    # titik kilau
    elips(d, S, [60, 60, 76, 76], (255, 244, 200, 235))
    simpan(im, 256, 256, "ikon_koin.png")


# ----------------------------------------------------------- kantong pakan
def kantong_pakan(nama: str, isi: tuple, gelap: tuple, terang: tuple, premium: bool) -> None:
    S = 4
    im, d = kanvas(256, 256, S)
    # bayangan
    elips(d, S, [30, 222, 226, 250], (0, 0, 0, 45))
    # leher kantong terlipat
    poligon(d, S, [(88, 36), (168, 36), (178, 78), (78, 78)], terang)
    kotak(d, S, [78, 70, 178, 92], gelap, radius=8)
    # ikatan
    kotak(d, S, [76, 86, 180, 102], (110, 68, 35, 255) if not premium else (214, 162, 48, 255), radius=6)
    if premium:
        kotak(d, S, [112, 84, 144, 104], (255, 209, 102, 255), radius=5)
    # badan kantong
    poligon(d, S, [(82, 96), (174, 96), (208, 148), (204, 228), (52, 228), (48, 148)], isi, gelap, 5)
    # lipatan samping
    poligon(d, S, [(174, 100), (204, 148), (200, 222), (176, 222)], gelap)
    # label
    kotak(d, S, [74, 128, 182, 198], (245, 233, 200, 255), radius=14, garis=gelap, tebal=4)
    if premium:
        # bintang emas + kilau
        bintang(d, S, 128, 162, 34, 15, (242, 182, 50, 255), (138, 90, 18, 255))
        elips(d, S, [88, 142, 98, 152], (242, 182, 50, 255))
        elips(d, S, [160, 142, 170, 152], (242, 182, 50, 255))
    else:
        ikan(d, S, 128, 164, 40, (150, 86, 36, 255), mata=(245, 233, 200, 255))
        elips(d, S, [88, 146, 96, 154], (150, 86, 36, 200))
        elips(d, S, [162, 146, 170, 154], (150, 86, 36, 200))
    # refleksi vertikal halus di sisi kiri
    d.line([(66 * S, 120 * S), (64 * S, 210 * S)], fill=terang, width=6 * S)
    simpan(im, 256, 256, nama)


def bintang(d: ImageDraw.ImageDraw, s: int, cx: float, cy: float, r_luar: float, r_dalam: float, isi, garis=None, tebal=0):
    titik = []
    for i in range(10):
        sudut = -math.pi / 2 + i * math.pi / 5
        r = r_luar if i % 2 == 0 else r_dalam
        titik.append((cx + r * math.cos(sudut), cy + r * math.sin(sudut)))
    poligon(d, s, titik, isi, garis, tebal)


# ------------------------------------------------------ ilustrasi pedagang
def ilustrasi_pedagang() -> None:
    W, H, S = 960, 432, 2
    im = Image.new("RGBA", (W * S, H * S), (0, 0, 0, 0))
    d = ImageDraw.Draw(im)

    def r(x, y, w, h):
        return [x * S, y * S, (x + w) * S, (y + h) * S]

    def rr(x, y, w, h, isi, radius=0, garis=None, tebal=0):
        d.rounded_rectangle(r(x, y, w, h), radius=radius * S, fill=isi, outline=garis, width=tebal * S)

    def ee(cx, cy, rx, ry, isi, garis=None, tebal=0):
        d.ellipse(r(cx - rx, cy - ry, rx * 2, ry * 2), fill=isi, outline=garis, width=tebal * S)

    def pp(titik, isi, garis=None, tebal=0):
        pts = [(x * S, y * S) for x, y in titik]
        d.polygon(pts, fill=isi, outline=garis)
        if garis and tebal:
            d.line(pts + [pts[0]], fill=garis, width=tebal * S, joint="curve")

    # Langit senja: pita vertikal hangat -> biru tua
    langit = [(0, (14, 40, 60)), (0.35, (30, 74, 100)), (0.62, (126, 92, 104)),
              (0.80, (232, 132, 88)), (0.94, (255, 190, 120)), (1.0, (255, 214, 150))]
    for y in range(0, 310):
        t = y / 310
        for i in range(len(langit) - 1):
            t0, c0 = langit[i]
            t1, c1 = langit[i + 1]
            if t0 <= t <= t1:
                k = (t - t0) / (t1 - t0)
                c = tuple(int(c0[j] + (c1[j] - c0[j]) * k) for j in range(3)) + (255,)
                d.line([(0, y * S), (W * S, y * S)], fill=c)
                break

    # Matahari rendah di kanan
    ee(735, 262, 58, 58, (255, 228, 168, 255))
    ee(735, 262, 84, 84, None, (255, 210, 150, 90), 6)

    # Awan tipis
    for cx, cy, w in ((170, 92, 140), (390, 68, 100), (640, 108, 120)):
        rr(cx - w / 2, cy, w, 12, (255, 216, 186, 90), radius=6)
        rr(cx - w / 3, cy - 12, w * 0.62, 12, (255, 226, 200, 80), radius=6)

    # Laut
    pp([(0, 300), (W, 300), (W, H), (0, H)], (11, 54, 70, 255))
    for y, warna, geser in ((316, (22, 82, 100, 255), 0), (334, (17, 68, 86, 255), 40),
                            (354, (13, 58, 76, 255), 10)):
        for x in range(-60 + geser, W, 120):
            ee(x + 60, y, 62, 5, warna)
    # Pantulan matahari di air
    for i, (yy, ww) in enumerate(((306, 86), (320, 64), (336, 92), (352, 50), (368, 72))):
        rr(735 - ww / 2 + (i % 2) * 8, yy, ww, 5, (255, 208, 140, 170), radius=3)

    # Dermaga kayu di bawah
    pp([(0, 384), (W, 384), (W, H), (0, H)], (92, 58, 36, 255))
    pp([(0, 384), (W, 384), (W, 396), (0, 396)], (134, 90, 56, 255))
    for x in range(0, W, 96):
        d.line([(x * S, 398 * S), ((x - 10) * S, H * S)], fill=(70, 43, 27, 255), width=3 * S)
    # Tiang dermaga kecil
    for x in (70, 250, 470, 690, 890):
        rr(x, 372, 16, 60, (64, 40, 26, 255), radius=4)
        rr(x, 372, 16, 10, (152, 104, 64, 255), radius=4)

    # ---------------- Lapak ikan (kiri-tengah) ----------------
    # tiang lapak
    rr(126, 150, 16, 234, (104, 66, 38, 255), radius=4)
    rr(430, 150, 16, 234, (104, 66, 38, 255), radius=4)
    # papan nama lapak
    rr(196, 86, 190, 48, (245, 226, 190, 255), radius=10, garis=(92, 58, 36, 255), tebal=4)
    # tulisan simbolik: tiga garis + ikan kecil
    ikan(d, S, 250, 110, 13, (196, 78, 36, 255), mata=(245, 226, 190, 255))
    for i, w in enumerate((54, 44, 50)):
        rr(282, 100 + i * 8, w, 4, (110, 70, 44, 255), radius=2)

    # atap tenda bergaris oranye/krem (miring)
    atap = [(84, 136), (470, 136), (504, 214), (58, 214)]
    topeng = Image.new("L", im.size, 0)
    ImageDraw.Draw(topeng).polygon([(x * S, y * S) for x, y in atap], fill=255)
    lapis = Image.new("RGBA", im.size, (0, 0, 0, 0))
    dl = ImageDraw.Draw(lapis)
    for i in range(8):
        x0 = 58 + (504 - 58) * i / 8
        x1 = 58 + (504 - 58) * (i + 1) / 8
        dl.rectangle([x0 * S, 130 * S, x1 * S, 220 * S], fill=(242, 106, 46, 255) if i % 2 == 0 else (244, 232, 212, 255))
    im.paste(lapis, (0, 0), topeng)
    d = ImageDraw.Draw(im)
    # tepi bawah atap bergelombang
    for i in range(8):
        x0 = 58 + (504 - 58) * i / 8
        x1 = 58 + (504 - 58) * (i + 1) / 8
        warna = (242, 106, 46, 255) if i % 2 == 0 else (244, 232, 212, 255)
        ee((x0 + x1) / 2, 214, (x1 - x0) / 2, 16, warna)
    # garis atap
    d.line([(84 * S, 136 * S), (470 * S, 136 * S)], fill=(92, 58, 36, 255), width=4 * S)

    # Meja lapak kayu + alas putih
    rr(96, 288, 404, 96, (122, 80, 46, 255), radius=10)
    rr(96, 276, 404, 22, (166, 112, 66, 255), radius=8)
    rr(108, 300, 380, 18, (232, 214, 186, 255), radius=6)
    for x in (136, 236, 336, 436):
        rr(x, 320, 12, 54, (92, 58, 36, 255), radius=4)

    # Ikan-ikan di atas meja (ditata dalam kotak)
    rr(120, 248, 172, 40, (74, 48, 30, 255), radius=8)
    for i, (cx, warna, skala) in enumerate((
        (154, (122, 190, 214, 255), 26),
        (196, (236, 140, 88, 255), 24),
        (238, (156, 220, 196, 255), 25),
    )):
        ikan(d, S, cx, 258 - (i % 2) * 4, skala, warna, mata=(20, 40, 52, 255))
    rr(120, 262, 172, 18, (92, 60, 38, 255), radius=6)

    # Keranjang / peti ikan di kanan depan
    rr(548, 292, 150, 94, (134, 90, 54, 255), radius=10)
    rr(548, 292, 150, 18, (176, 122, 74, 255), radius=8)
    for x in (572, 548 + 75, 548 + 150 - 12):
        rr(x, 310, 12, 76, (104, 68, 40, 255), radius=4)
    # ikan menonjol dari peti
    ikan(d, S, 598, 286, 34, (126, 196, 220, 255), mata=(20, 40, 52, 255))
    ikan(d, S, 654, 280, 38, (240, 150, 98, 255), mata=(20, 40, 52, 255))

    # ---------------- Pedagang (kanan) ----------------
    # badan/apron teal di belakang peti
    rr(752, 222, 118, 180, (24, 116, 122, 255), radius=34)
    # lengan kiri menjulur menyodorkan koin ke arah pembeli
    pp([(770, 252), (748, 286), (672, 300), (668, 326), (762, 322), (802, 288)], (240, 196, 150, 255))
    # lengan baju
    pp([(764, 230), (806, 236), (804, 292), (752, 284)], (18, 96, 104, 255))
    # kepala
    ee(812, 184, 40, 42, (240, 196, 150, 255))
    # rambut / topi pelaut
    ee(810, 162, 46, 24, (26, 62, 82, 255))
    rr(770, 150, 80, 22, (26, 62, 82, 255), radius=10)
    # mata, kumis, senyum
    ee(800, 186, 5, 5, (24, 40, 52, 255))
    ee(826, 186, 5, 5, (24, 40, 52, 255))
    ee(802, 202, 9, 4, (80, 52, 38, 255))
    ee(830, 202, 9, 4, (80, 52, 38, 255))
    d.arc(r(806, 198, 38, 22), start=16, end=164, fill=(122, 64, 48, 255), width=4 * S)

    # koin emas di tangan yang terjulur
    kx, ky = 646, 312
    ee(kx, ky, 34, 34, (201, 138, 27, 255))
    ee(kx, ky, 27, 27, (255, 209, 102, 255))
    ee(kx, ky, 17, 17, None, (201, 138, 27, 255), 4)
    # simbol ikan kecil di koin
    ikan(d, S, kx + 2, ky, 11, (138, 90, 18, 255))
    # kilau koin
    d.arc(r(kx - 24, ky - 24, 48, 48), start=195, end=255, fill=(255, 244, 200, 255), width=5 * S)
    # tangan menggenggam tepi koin
    ee(672, 318, 15, 13, (240, 196, 150, 255))

    # Lentera gantung hangat di kiri atas lapak
    d.line([(70 * S, 136 * S), (70 * S, 186 * S)], fill=(60, 40, 30, 255), width=4 * S)
    rr(56, 186, 28, 40, (255, 196, 98, 255), radius=9, garis=(92, 58, 36, 255), tebal=3)
    rr(62, 180, 16, 8, (92, 58, 36, 255), radius=3)
    ee(70, 206, 44, 44, None, (255, 214, 140, 60), 10)

    # Burung camar kecil di langit
    for cx, cy, uk in ((560, 96, 12), (600, 82, 9), (300, 70, 8)):
        d.arc(r(cx - uk, cy - uk / 2, uk, uk), start=200, end=340, fill=(28, 48, 62, 220), width=3 * S)
        d.arc(r(cx, cy - uk / 2, uk, uk), start=200, end=340, fill=(28, 48, 62, 220), width=3 * S)

    im.resize((W, H), Image.LANCZOS).save(os.path.join(UI, "ilustrasi_pedagang.png"))


def main() -> None:
    os.makedirs(UI, exist_ok=True)
    ikon_toko()
    ikon_koin()
    kantong_pakan("ikon_pakan_standar.png", (181, 122, 69, 255), (122, 78, 40, 255), (206, 150, 92, 255), False)
    kantong_pakan("ikon_pakan_premium.png", (31, 127, 140, 255), (18, 86, 98, 255), (64, 164, 176, 255), True)
    ilustrasi_pedagang()
    print("Aset ekonomi dibuat di", UI)


if __name__ == "__main__":
    main()
