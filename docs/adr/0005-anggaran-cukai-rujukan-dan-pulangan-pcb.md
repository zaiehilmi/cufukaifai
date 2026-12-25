# Anggaran Cukai Pendapatan Rujukan dan Simulasi Pulangan PCB

Memandangkan pengguna mahu **Maklumat Peribadi** (`ProfilPengguna`) memberi maklum balas nilai ringgit
serta-merta dalam aplikasi, kami meminda keputusan [ADR-0001](0001-fokus-simpanan-rekod-audit-tanpa-enjin-cukai.md)
untuk menambah ciri **Anggaran Cukai Pendapatan & Pulangan/Baki PCB** sebagai **alat rujukan**
(bukan nasihat cukai rasmi). Ciri ini menggabungkan data sedia ada (`SlipGaji`, `RingkasanPelepasan`,
`KategoriRebat`, dan `ProfilPengguna`) supaya pengguna boleh melihat anggaran cukai, rebat statutori
Seksyen 6A, kadar cukai marginal, serta pulangan atau baki PCB secara langsung.

Untuk mengurangkan risiko penyelenggaraan dan kekeliruan liabiliti yang digariskan dalam ADR-0001:
1. Semua jadual banjaran kadar cukai progresif LHDN, had rebat RM400/RM35,000, had Auto-KWSP RM4,000,
   dan ambang pembundaran diasingkan dalam satu objek tulen (`JadualCukaiLhdn.kt`) agar mudah dikemas
   kini setiap kali Belanjawan tahunan dipinda.
2. Antara muka memaparkan penafian rujukan yang jelas supaya pengguna tetap merujuk MyTax / e-Filing
   LHDN bagi pengiraan rasmi.

## Considered Options

- **Kekalkan ADR-0001 tanpa pengiraan cukai**: Memastikan penyelenggaraan minimum, tetapi
  menjadikan data `ProfilPengguna` dan `SlipGaji` kurang memberi nilai praktikal kepada pengguna.
- **Anggaran Cukai Rujukan dengan Jadual Statutori Terasing (Dipilih)**: Menyediakan simulasi
  anggaran cukai dan pulangan PCB secara reaktif dalam `:core`, dengan pengasingan jadual kadar dan
  penafian jelas dalam UI.
