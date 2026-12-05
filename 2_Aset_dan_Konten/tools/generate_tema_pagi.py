#!/usr/bin/env python3
"""Membuat varian pagi untuk ilustrasi studi kasus Mode Belajar.

Tema terang memakai suasana memancing pagi, tema gelap tetap malam. Varian pagi
dibuat dari ilustrasi malam yang sama supaya aktor, alat, dan titik jangkar tidak
bergeser: langit malam diganti gradasi sunrise, bulan/bintang/aurora dibuang,
air dihangatkan, dan pantulan matahari ditambahkan. Ilustrasi bawah laut cukup
dicerahkan dengan cahaya pagi.

Jalankan dari mana saja:
  python 2_Aset_dan_Konten/tools/generate_tema_pagi.py
Lalu:
  python 2_Aset_dan_Konten/tools/sync_assets.py
"""
from __future__ import annotations

import math
import os

import numpy as np
from PIL import Image

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.dirname(HERE)
SRC = os.path.join(ROOT, "assets-source", "03_Studi_Kasus")

HORIZON = 443
LEBAR, TINGGI = 1200, 907

# Posisi matahari per ilustrasi. Dermaga memakai sisi kanan supaya tiang lampu
# di kiri tidak tertutup; lubang es juga kanan agar area tenda tetap terang.
MATAHARI = {
    "adegan_kapal": (175, 300),
    "adegan_kapal_antartika": (175, 300),
    "adegan_bubu": (175, 300),
    "adegan_bubu_antartika": (175, 300),
    "adegan_perahu_cadik": (175, 300),
    "adegan_perahu_cadik_antartika": (175, 300),
    "adegan_kapal_pukat_badai": (175, 300),
    "adegan_kapal_pukat_badai_antartika": (175, 300),
    "adegan_dermaga": (930, 270),
    "adegan_dermaga_antartika": (930, 270),
    "adegan_lubang_es": (880, 300),
    "adegan_lubang_es_antartika": (880, 300),
}

BAWAH_LAUT = {"adegan_penyelam", "adegan_penyelam_antartika"}
BADAI = {"adegan_kapal_pukat_badai", "adegan_kapal_pukat_badai_antartika"}


def _lerp(a: tuple[int, int, int], b: tuple[int, int, int], t: float) -> tuple[int, int, int]:
    return tuple(int(round(a[i] + (b[i] - a[i]) * t)) for i in range(3))


def langit_pagi(lebar: int, tinggi: int, matahari: tuple[int, int]) -> np.ndarray:
    """Gradasi langit sunrise + glow + awan tipis, ukuran lebar x tinggi."""
    ys, xs = np.mgrid[0:tinggi, 0:lebar]
    t = ys / max(1, tinggi - 1)
    stops = [
        (0.0, (30, 42, 78)),
        (0.30, (68, 70, 112)),
        (0.52, (140, 98, 122)),
        (0.72, (218, 124, 100)),
        (0.88, (250, 162, 110)),
        (1.0, (255, 196, 138)),
    ]
    hasil = np.zeros((tinggi, lebar, 3), float)
    hasil[:] = stops[-1][1]
    for i in range(len(stops) - 1):
        a, ca = stops[i]
        b, cb = stops[i + 1]
        m = (t >= a) & (t <= b)
        tt = np.clip((t - a) / (b - a), 0, 1)
        for k in range(3):
            hasil[..., k] = np.where(m, ca[k] + (cb[k] - ca[k]) * tt, hasil[..., k])

    sx, sy = matahari
    d2 = (xs - sx) ** 2 + (ys - sy) ** 2
    glow = np.exp(-d2 / (2 * 132 * 132)) * 0.58
    for k, maks in enumerate((255, 232, 188)):
        hasil[..., k] = np.minimum(255, hasil[..., k] + glow * maks)

    # Awan pagi tipis; hanya terlihat di area langit karena penerapan masker.
    for y0, tebal, alpha, warna in (
        (300, 18, 0.16, (255, 226, 204)),
        (365, 12, 0.13, (255, 206, 176)),
    ):
        band = np.exp(-((ys - y0) / tebal) ** 2) * (0.65 + 0.35 * np.sin(xs / 95.0 + y0))
        for k in range(3):
            hasil[..., k] = hasil[..., k] * (1 - alpha * band) + warna[k] * (alpha * band)

    d = np.sqrt(d2)
    inti = np.array([255, 246, 205], float)
    disk = d < 46
    ring = (d >= 46) & (d < 51)
    for k in range(3):
        hasil[..., k] = np.where(disk, inti[k], hasil[..., k])
        kk = np.clip((d - 46) / 5, 0, 1)
        hasil[..., k] = np.where(ring, inti[k] * (1 - kk) + hasil[..., k] * kk, hasil[..., k])
    return np.clip(hasil, 0, 255).astype(np.uint8)


def _komponen(mask: np.ndarray) -> list[tuple[int, int, int, int, int]]:
    """Bounding box dan luas tiap komponen 4-terhubung pada mask boolean."""
    h, w = mask.shape
    dilihat = np.zeros_like(mask, bool)
    hasil = []
    for y in range(h):
        for x in np.where(mask[y] & ~dilihat[y])[0]:
            if dilihat[y, x]:
                continue
            tumpuk = [(y, x)]
            dilihat[y, x] = True
            titik = []
            while tumpuk:
                cy, cx = tumpuk.pop()
                titik.append((cy, cx))
                for dy, dx in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                    ny, nx = cy + dy, cx + dx
                    if 0 <= ny < h and 0 <= nx < w and mask[ny, nx] and not dilihat[ny, nx]:
                        dilihat[ny, nx] = True
                        tumpuk.append((ny, nx))
            ys = [p[0] for p in titik]
            xs = [p[1] for p in titik]
            hasil.append((min(ys), max(ys), min(xs), max(xs), len(titik)))
    return hasil


def ganti_langit(im: Image.Image, matahari: tuple[int, int], badai: bool) -> Image.Image:
    a = np.asarray(im.convert("RGB")).astype(np.int16)
    r, g, b = a[..., 0], a[..., 1], a[..., 2]
    mx = a.max(axis=2)
    sat = mx - a.min(axis=2)
    yy = np.arange(a.shape[0])[:, None]
    atas = yy < HORIZON

    if badai:
        # Langit badai berwarna maroon. Ganti semua di atas horizon kecuali objek
        # hangat (petir, bendera, tiang); bulan pink dibuang lewat kotak posisinya.
        hangat = (r > 90) & ((r - b) > 25)
        mask = atas & ~hangat
        mask[95:245, 95:225] = True
    else:
        # Langit malam dan aurora gelap. Ambang mx < 125 dengan selisih biru-hijau
        # kecil menangkap aurora, tetapi tidak menyentuh sisi gunung es yang lebih biru.
        gelap = atas & ((mx < 80) | ((mx < 125) & ((b - g) < 15)))
        terang = atas & (mx > 108) & (sat < 35)
        mask = gelap.copy()
        for y0, y1, x0, x1, luas in _komponen(terang):
            bw = x1 - x0 + 1
            bh = y1 - y0 + 1
            bulan = bw > 70 and bh > 70 and abs(bw - bh) < 30
            bintang = luas < 100 and bw < 13 and bh < 13
            if bulan or bintang:
                mask[y0:y1 + 1, x0:x1 + 1] |= terang[y0:y1 + 1, x0:x1 + 1]

    # Tutup celah anti-alias satu piksel agar tidak ada garis malam di tepi objek.
    tepi = mask.copy()
    tepi[1:, :] |= mask[:-1, :]
    tepi[:-1, :] |= mask[1:, :]
    tepi[:, 1:] |= mask[:, :-1]
    tepi[:, :-1] |= mask[:, 1:]

    langit = langit_pagi(a.shape[1], HORIZON, matahari)
    hasil = a.copy()
    hasil[:HORIZON][tepi[:HORIZON]] = langit[tepi[:HORIZON]]
    return Image.fromarray(hasil.astype(np.uint8))


def hangatkan_air(im: Image.Image, matahari: tuple[int, int], bawah_laut: bool) -> Image.Image:
    a = np.asarray(im.convert("RGB")).astype(np.float32)
    h, w, _ = a.shape
    r, g, b = a[..., 0], a[..., 1], a[..., 2]
    yy = np.arange(h)[:, None]
    area = np.ones((h, w), bool) if bawah_laut else (yy >= HORIZON)
    sejuk = area & (b >= r - 6) & (g >= r - 16)

    v = a.max(axis=2) / 255.0
    gamma = 0.70 if bawah_laut else 0.56
    angkat = np.power(np.clip(v, 0, 1), gamma) / np.maximum(v, 1e-6)
    hasil = a.copy()
    for k in range(3):
        hasil[..., k] = np.where(sejuk, a[..., k] * angkat, a[..., k])
    tint = np.array([255, 208, 150], np.float32)
    hasil = np.where(sejuk[..., None], hasil * (1 - 0.12) + tint * 0.12, hasil)

    if bawah_laut:
        ys, xs = np.mgrid[0:h, 0:w]
        d2 = (xs - w * 0.62) ** 2 + (ys + 80) ** 2
        glow = np.exp(-d2 / (2 * 430 * 430)) * 0.30
        hangat = np.array([255, 232, 180], np.float32)
        hasil = hasil * (1 - glow[..., None]) + hangat * glow[..., None]
    else:
        # Pantulan matahari di air.
        ys, xs = np.mgrid[0:h, 0:w]
        kolom = np.exp(-((xs - matahari[0]) / 78.0) ** 2)
        turun = np.exp(-np.maximum(0, ys - HORIZON) / 190.0) * (ys >= HORIZON)
        riak = 0.72 + 0.28 * np.sin(ys / 16.0 + xs / 70.0)
        refleksi = (kolom * turun * riak * 0.32)[..., None]
        hangat = np.array([255, 214, 158], np.float32)
        hasil = hasil * (1 - refleksi) + hangat * refleksi
    return Image.fromarray(np.clip(hasil, 0, 255).astype(np.uint8))


def buat_satu(nama: str) -> None:
    asal = os.path.join(SRC, nama + ".png")
    tujuan = os.path.join(SRC, nama + "_pagi.png")
    im = Image.open(asal).convert("RGB")
    if im.size != (LEBAR, TINGGI):
        raise ValueError(f"{nama}: ukuran {im.size}, harus {(LEBAR, TINGGI)}")

    if nama in BAWAH_LAUT:
        hasil = hangatkan_air(im, (0, 0), bawah_laut=True)
    else:
        matahari = MATAHARI[nama]
        hasil = ganti_langit(im, matahari, badai=nama in BADAI)
        hasil = hangatkan_air(hasil, matahari, bawah_laut=False)
        if nama.startswith("adegan_dermaga"):
            # Sisa bola lampu malam tampak seperti matahari kecil; ganti dengan langit
            # di posisi yang sama supaya tiang lampu pagi tetap bersih.
            langit = Image.fromarray(langit_pagi(hasil.width, HORIZON, matahari))
            hasil.paste(langit.crop((55, 300, 175, 395)), (55, 300))

    hasil.save(tujuan, optimize=True)
    print(f"pagi  {os.path.relpath(tujuan, ROOT)}")


def main() -> None:
    for f in sorted(os.listdir(SRC)):
        if f.startswith("adegan_") and f.endswith(".png") and not f.endswith("_pagi.png"):
            buat_satu(f[:-4])


if __name__ == "__main__":
    main()
