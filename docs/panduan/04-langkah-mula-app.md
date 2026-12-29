---
description: "Turutan penggunaan harian Cufukaifai: Tahun Taksiran, Kategori Pelepasan, Slip Gaji, Resit OCR, Anggaran Cukai, dan Eksport Audit 7 Tahun."
icon: list-check
---

# 4. Langkah Mula & Kegunaan Harian

Selepas berjaya menyambung ke Supabase, anda akan tiba di skrin **Utama (Dashboard)**. Pengguna baharu akan melihat kad senarai semak **Langkah Mula** yang menjejak 4 perkara pertama secara automatik.

![Skrin Utama dengan kad Langkah Mula dalam aplikasi Cufukaifai](assets/10-app-dashboard-langkah-mula.png)

*(Gantikan fail `assets/10-app-dashboard-langkah-mula.png` dengan tangkapan skrin Dashboard bersama kad Langkah Mula.)*

Ikut urutan di bawah supaya anggaran cukai dan rekod pelepasan anda tepat.

{% stepper %}
{% step %}
## Tambah Tahun Taksiran

1. Tekan langkah **Tambah Tahun Taksiran** pada kad Langkah Mula (atau pergi ke **Profil → Tetapan → Panel Admin → Urus Tahun**).
2. Tekan butang **Tambah Tahun** dan pilih tahun semasa (contoh: `2026`).
3. Tarikh **Mula** (`1 Jan`), **Akhir** (`31 Dis`), dan **Tempoh Simpanan Rekod / Expire** (7 tahun mengikut keperluan audit LHDN) akan dikira secara automatik.

{% hint style="info" %}
**Nota Status Tahun:**
- **Draf:** Tahun aktif yang boleh ditambah/diubah kategori dan resit.
- **Difinalisasi / Diarkibkan:** Rekod tahun yang telah selesai e-Filing (kategori dikunci; resit masih boleh ditambah sebagai sandaran).
- Bagi tahun akan datang, kategori boleh disediakan lebih awal tetapi muat naik resit hanya dibuka mulai **1 Januari** tahun tersebut.
{% endhint %}

![Skrin Urus Tahun Taksiran dan borang tambah tahun](assets/11-app-urus-tahun.png)

*(Gantikan fail `assets/11-app-urus-tahun.png` dengan tangkapan skrin Urus Tahun.)*
{% endstep %}

{% step %}
## Tambah Kategori Pelepasan & Rebat

1. Tekan langkah **Tambah Kategori Pelepasan** pada kad Langkah Mula (atau pergi ke **Profil → Tetapan → Panel Admin → Kategori & Pengecualian**).
2. Pada tab **Pelepasan**, tekan **Tambah Kategori**:
   - Gunakan **Pilihan Pantas** untuk mengisi kod pelepasan lazim dengan cepat (contoh: Gaya Hidup, Perubatan, Insurans & KWSP, PERKESO).
   - Aktifkan **Auto-claim** untuk kategori yang dikira secara automatik (contoh: `SOCSO` / PERKESO yang diambil terus daripada slip gaji).
3. Pada tab **Rebat**, tambah kategori rebat cukai jika perlu (contoh: Zakat / Fitrah).

{% hint style="info" %}
**Pelepasan Automatik Profil (Tidak Perlu Ditambah Manual):**
Sistem menjana pelepasan dinamik secara automatik berdasarkan profil tahun taksiran anda:
- **Individu & Saudara Tanggungan** (RM9,000)
- **Pasangan Tiada Pendapatan** (RM4,000, jika berkahwin & berkaitan)
- **Tanggungan Anak** (RM2,000 setiap anak)
- **Individu OKU** (RM7,000 bermula YA 2025; RM6,000 sebelum 2025)
{% endhint %}

{% hint style="success" %}
**Tip Tahun Baharu:** Apabila anda menambah tahun taksiran seterusnya, gunakan butang **Salin dari Tahun Lain** untuk menyalin kategori dan rebat terpilih tanpa menaip semula.
{% endhint %}

![Skrin Urus Kategori dengan tab Pelepasan dan Rebat](assets/12-app-urus-kategori.png)

*(Gantikan fail `assets/12-app-urus-kategori.png` dengan tangkapan skrin Urus Kategori.)*
{% endstep %}

{% step %}
## Tambah Pekerjaan & Muat Naik Slip Gaji

1. Tekan langkah **Muat Naik Slip Gaji** pada kad Langkah Mula (atau **Profil → Slip Gaji → Tambah Slip**).
2. Pilih tahun taksiran dan pilih/tambah **Majikan / Pekerjaan** (nama majikan & no. pendaftaran SSM).
3. Lampirkan dokumen slip gaji (**Kamera**, **Galeri**, atau **PDF**).
4. Enjin imbasan teks dalam peranti (*on-device OCR*) akan cuba mengesan **bulan, gaji kasar, KWSP, SOCSO/EIS, dan PCB**. Anda boleh tekan teks pada pratonton dokumen untuk membetulkan atau menanda nilai secara tepat.
5. Semak di skrin pratonton dan tekan **Simpan Slip**.

![Skrin Tambah Slip Gaji dengan imbasan dokumen](assets/13-app-tambah-slip-gaji.png)

*(Gantikan fail `assets/13-app-tambah-slip-gaji.png` dengan tangkapan skrin Tambah Slip Gaji.)*
{% endstep %}

{% step %}
## Rekod Resit Pelepasan & Rebat

1. Buka tab **Pelepasan** di bar navigasi bawah, pilih kategori yang berkenaan, dan tekan **Tambah Resit**. *(Atau tekan terus langkah **Rekod Resit Pertama** pada kad Langkah Mula.)*
2. Ambil gambar resit menggunakan **Kamera** atau pilih dari **Galeri**.
3. Enjin OCR akan cuba mengisi **Nama Kedai / Vendor**, **Amaun**, dan **Tarikh Resit** secara automatik. Gunakan butang **Semak & Tag Gambar** jika perlu melaraskan nilai.
4. Jika saiz gambar besar, aplikasi akan menawarkan pilihan untuk mengecilkan saiz gambar bagi menjimatkan ruang storan Supabase.
5. Tekan **Simpan Resit**.

![Skrin Tambah Resit dan pratonton imbasan teks OCR](assets/14-app-tambah-resit-ocr.png)

*(Gantikan fail `assets/14-app-tambah-resit-ocr.png` dengan tangkapan skrin Tambah Resit & OCR.)*
{% endstep %}

{% step %}
## Semak Anggaran Cukai & Pulangan PCB

Selepas sekurang-kurangnya satu slip gaji direkodkan, kad **Anggaran Cukai** akan aktif di skrin **Utama**:

- **Mod Unjuran 12 Bulan:** Mengunjurkan gaji kasar, PCB, dan KWSP Auto berdasarkan purata slip gaji yang telah direkodkan.
- **Mod Sebenar (YTD):** Menggunakan jumlah sebenar daripada slip gaji yang ada sahaja.
- **Semakan PCB Majikan:** Memberi petunjuk sama ada potongan PCB bulanan terlebih, terkurang, atau selaras.

{% hint style="warning" %}
**Penafian:** Angka ini ialah anggaran rujukan sahaja (jadual kadar cukai LHDN YA 2023–2026) dan bukan nasihat cukai rasmi. Sila sahkan pada portal MyTax / e-Filing.
{% endhint %}

![Skrin Anggaran Cukai dan Semakan PCB Majikan](assets/15-app-anggaran-cukai.png)

*(Gantikan fail `assets/15-app-anggaran-cukai.png` dengan tangkapan skrin Anggaran Cukai.)*
{% endstep %}

{% step %}
## Kemas Kini Profil & Eksport Pakej Audit 7 Tahun

- **Profil Mengikut Tahun:** Pergi ke **Profil → Maklumat Peribadi** untuk mengemas kini status perkahwinan, bilangan anak, atau OKU. Maklumat ini disimpan berasingan bagi setiap tahun taksiran untuk ketepatan sejarah audit.
- **Eksport Rekod:** Pergi ke **Profil → Tetapan → Eksport Rekod** dan pilih salah satu format:
  - **PDF:** Laporan ringkasan e-Filing LHDN.
  - **CSV:** Data mentah dalam format hamparan (*spreadsheet*).
  - **ZIP + Resit:** Pakej audit lengkap mengandungi PDF ringkasan serta semua gambar resit tersusun mengikut kategori untuk simpanan **7 tahun**.

![Skrin Eksport Rekod dengan pilihan PDF, CSV, dan ZIP + Resit](assets/16-app-eksport-rekod.png)

*(Gantikan fail `assets/16-app-eksport-rekod.png` dengan tangkapan skrin Eksport Rekod.)*
{% endstep %}
{% endstepper %}

## Seterusnya

Baca [5. Keselamatan, Kemas Kini & FAQ](05-keselamatan-dan-faq.md) untuk mengunci fungsi migrasi dan menyelesaikan ralat lazim.
