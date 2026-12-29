---
description: "Senarai 17 tangkapan skrin (shot list) untuk penyunting dan langkah menyambungkan repo ke Site GitBook melalui GitHub Git Sync."
icon: camera
---

# Senarai Tangkapan Skrin (Shot List) & Persediaan GitBook

Halaman ini ialah rujukan untuk penyunting memasukkan gambar sebenar ke dalam panduan. Semua placeholder gambar di halaman panduan sudah merujuk terus ke nama fail dalam folder `docs/panduan/assets/`.

{% hint style="info" %}
**Tip GitBook:** Jika panduan ini sudah diterbitkan ke pembaca awam di GitBook, anda boleh membuang baris *Rujukan Penyunting* daripada `SUMMARY.md` apabila semua gambar selesai dimasukkan.
{% endhint %}

---

## Senarai 17 Gambar Yang Diperlukan

Letakkan fail `.png` mengikut nama tepat di bawah dalam folder `docs/panduan/assets/`:

| No | Nama Fail | Halaman | Sumber | Perkara Perlu Dipapar | Anotasi / Privasi |
| --- | --- | --- | --- | --- | --- |
| 01 | `assets/01-supabase-daftar.png` | `01-daftar-supabase.md` | Supabase Web | Halaman pendaftaran akaun (`supabase.com` / Sign Up dengan GitHub & E-mel) | Bulatkan butang *Start your project* / *Continue with GitHub*. |
| 02 | `assets/02-supabase-cipta-projek.png` | `01-daftar-supabase.md` | Supabase Web | Borang *Create a new project* (nama projek, kata laluan, Region: Singapore) | Bulatkan pilihan **Southeast Asia (Singapore)** & butang **Create new project**. Kaburkan kata laluan. |
| 03 | `assets/03-supabase-projek-sedia.png` | `01-daftar-supabase.md` | Supabase Web | Papan pemuka projek baharu yang telah siap dimuatkan | Bulatkan penunjuk status **Healthy** (hijau). Kaburkan ID projek jika perlu. |
| 04 | `assets/04-supabase-sql-editor.png` | `02-skrip-sql-gateway.md` | Supabase Web | Menu kiri **SQL Editor** dengan butang **+ New query** terbuka | Anak panah ke menu *SQL Editor* dan butang *New query*. |
| 05 | `assets/05-supabase-sql-berjaya.png` | `02-skrip-sql-gateway.md` | Supabase Web | Skrip `jalankan_migrasi` dalam editor dengan keputusan **Success. No rows returned** | Bulatkan butang **Run** dan mesej *Success. No rows returned*. |
| 06 | `assets/06-supabase-project-url.png` | `03-sambung-aplikasi.md` | Supabase Web | **Project Settings → Data API** bahagian *Project URL* | Bulatkan butang *Copy*. **Kaburkan ID projek sebenar.** |
| 07 | `assets/07-supabase-publishable-key.png` | `03-sambung-aplikasi.md` | Supabase Web | **Project Settings → API Keys** bahagian *Publishable key* | Bulatkan *Publishable key* & butang *Copy*. **Kaburkan nilai kunci sebenar & secret key.** |
| 08 | `assets/08-app-welcome-suaikenal.png` | `03-sambung-aplikasi.md` | Aplikasi | Skrin *Selamat Datang* atau gabungan sisi-ke-sisi dengan *Suai Kenal* | Tunjukkan butang **Mula Sekarang** & **Log Masuk**. |
| 09 | `assets/09-app-sambung-supabase.png` | `03-sambung-aplikasi.md` | Aplikasi | Skrin *Sambung ke Supabase anda* (dengan kad *Panduan Setup Supabase* kelihatan) | Bulatkan kad *Panduan Setup Supabase*, medan URL, medan Publishable Key & butang **Sambung**. |
| 10 | `assets/10-app-dashboard-langkah-mula.png` | `04-langkah-mula-app.md` | Aplikasi | Skrin *Utama (Dashboard)* memaparkan kad **Langkah Mula** (0/4 atau 1/4) | Bulatkan kad *Langkah Mula* dan bar kemajuan. |
| 11 | `assets/11-app-urus-tahun.png` | `04-langkah-mula-app.md` | Aplikasi | Skrin *Urus Tahun* dengan lembaran *Tambah Tahun* | Bulatkan butang `+` / *Tambah Tahun* & pilihan tahun. |
| 12 | `assets/12-app-urus-kategori.png` | `04-langkah-mula-app.md` | Aplikasi | Skrin *Urus Kategori* memaparkan tab *Pelepasan* & *Rebat* | Bulatkan tab *Pelepasan / Rebat*, butang *Salin dari tahun lain*, dan *Tambah*. |
| 13 | `assets/13-app-tambah-slip-gaji.png` | `04-langkah-mula-app.md` | Aplikasi | Skrin *Tambah Slip Gaji* dengan dokumen dilampirkan | Gunakan slip gaji contoh/dummy. **Kaburkan maklumat peribadi sebenar.** |
| 14 | `assets/14-app-tambah-resit-ocr.png` | `04-langkah-mula-app.md` | Aplikasi | Skrin *Tambah Resit* atau dialog *Tag Maklumat Resit* | Gunakan resit contoh. Tunjukkan medan vendor/amaun/tarikh automatik. |
| 15 | `assets/15-app-anggaran-cukai.png` | `04-langkah-mula-app.md` | Aplikasi | Skrin *Anggaran Cukai* (kad Hero + Semakan PCB Majikan) | Gunakan angka contoh (bukan data gaji peribadi). |
| 16 | `assets/16-app-eksport-rekod.png` | `04-langkah-mula-app.md` | Aplikasi | Skrin *Eksport Rekod* menunjukkan pilihan PDF, CSV, dan ZIP + Resit | Bulatkan pilihan *ZIP + Resit* & butang Eksport. |
| 17 | `assets/17-supabase-kunci-sql.png` | `05-keselamatan-dan-faq.md` | Supabase Web | SQL Editor menjalankan `REVOKE EXECUTE ON FUNCTION jalankan_migrasi...` | Bulatkan mesej *Success. No rows returned*. |

---

## Cara Menyambung Repo Ini ke Site GitBook (Site-Wide Git Sync)

Site **Panduan Cufukaifai** (`site_RfK5u`, pelan `basic_2027`) telah dicipta dan dijenamakan dengan warna Teal Cufukaifai (`#00696B` / `#80D5D7`).

1. Pastikan semua perubahan tempatan sudah dikomit dan ditolak (`git push origin main`) ke GitHub.
2. Buka papan pemuka Site: [https://app.gitbook.com/o/jiDkPrRL5nmTvWSf7sgq/sites/site_RfK5u](https://app.gitbook.com/o/jiDkPrRL5nmTvWSf7sgq/sites/site_RfK5u).
3. Pergi ke **Git Sync** di menu sisi dan sambungkan **GitHub**.
4. Pilih repositori **`zaiehilmi/cufukaifai`** dan cabang (*branch*) **`main`**.
5. Pilih arah sinkronisasi awal: **GitHub → GitBook** *(pastikan repo menjadi sumber kebenaran; JANGAN pilih GitBook → GitHub)*.
6. Pada tetapan lanjutan, biarkan **Project directory** kosong (akar repo, lokasi `gitbook-docs.yaml`).
7. Pada **Content mapping**, pastikan dipetakan:
   - **`Panduan Cufukaifai`** → **`./docs/panduan`**
8. Tekan **Sync** dan tunggu sehingga import selesai.
9. Tekan **Publish** untuk menerbitkan Site ke URL awam `*.gitbook.io`, kemudian tukar `PanduanOnboarding.PANDUAN_URL` dalam `app/src/main/java/com/zaie/cufukaifai/util/PanduanOnboarding.kt` kepada URL awam rasmi tersebut.
