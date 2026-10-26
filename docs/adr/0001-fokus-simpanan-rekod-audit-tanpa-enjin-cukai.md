# Hadkan Skop Aplikasi Sebagai Pengurus Rekod Audit Tanpa Enjin Pengiraan Kadar Cukai

Memandangkan pengiraan cukai pendapatan sebenar tertakluk kepada perubahan kurungan kadar
berperingkat (progressive tax brackets) tahunan yang kerap dipinda oleh Belanjawan LHDN, kami
memutuskan untuk memfokuskan Cufukaifai secara eksklusif sebagai sistem pengurusan resit, slip gaji,
dan penjejakan had pelepasan/rebat cukai tanpa membina kalkulator pengiraan kurungan kadar cukai
atau simulasi bayaran balik (refund). Keputusan ini mengurangkan risiko liabiliti nasihat cukai yang
salah, mengekalkan kerumitan logik perniagaan pada tahap optimum, dan membolehkan tumpuan penuh
diberikan kepada persediaan bukti sokongan dan ringkasan pemfailan e-Filing LHDN (termasuk keperluan
simpanan audit 7 tahun).

## Considered Options

- **Enjin Pengiraan Cukai Penuh**: Membina pengiraan kurungan cukai LHDN (0% - 30%) dan simulasi PCB
  vs Cukai Kena Bayar. Ditolak kerana memerlukan penyelenggaraan undang-undang statutori tahunan
  yang tinggi dan membebankan skop aplikasi peribadi.
- **Penyimpan Rekod Audit dan Penjejak Pelepasan (Dipilih)**: Menyimpan slip gaji, resit, mengira
  baki had pelepasan/rebat, serta menjana laporan e-Filing dan arkib audit.
