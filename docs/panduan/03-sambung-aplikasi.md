---
description: "Dapatkan Project URL dan Publishable Key di Supabase kemudian sambungkan ke aplikasi Cufukaifai."
icon: plug
---

# 3. Sambungkan Cufukaifai ke Supabase

Sekarang kita akan mendapatkan **2 maklumat** daripada Supabase dan memasukkannya ke dalam aplikasi Cufukaifai:

1. **Supabase URL** (format: `https://xxxx.supabase.co`)
2. **Publishable Key** (format: `sb_publishable_xxxx`, atau *anon public* key jika menggunakan paparan kunci legasi)

{% hint style="danger" %}
**Amaran Keselamatan:**
- **JANGAN** guna *Secret key* atau *service_role key* dalam aplikasi.
- **JANGAN** kongsi Project URL atau kunci API anda kepada sesiapa.
{% endhint %}

{% stepper %}
{% step %}
## Salin Project URL

1. Di menu kiri Supabase Dashboard, tekan **Project Settings** (ikon gear di bahagian bawah).
2. Buka tab **Data API** *(pada sesetengah versi paparan lama, ia berada di bawah tab **API**)*.
3. Cari bahagian **Project URL** (bermula dengan `https://` dan berakhir dengan `.supabase.co`).
4. Tekan butang **Copy** untuk menyalin URL tersebut.

![Lokasi Project URL di Project Settings Supabase](assets/06-supabase-project-url.png)

*(Gantikan fail `assets/06-supabase-project-url.png` dengan tangkapan skrin Project URL. Pastikan ID projek sebenar dikaburkan.)*
{% endstep %}

{% step %}
## Salin Publishable Key

1. Masih di bawah **Project Settings**, buka tab **API Keys**.
2. Cari bahagian **Publishable key** (bermula dengan `sb_publishable_...`).
   - *Nota:* Jika projek anda menggunakan paparan legasi (*Legacy anon, service_role API keys*), anda boleh menyalin kunci **anon** / **public**.
3. Tekan butang **Copy**.

![Lokasi Publishable Key di tab API Keys Supabase](assets/07-supabase-publishable-key.png)

*(Gantikan fail `assets/07-supabase-publishable-key.png` dengan tangkapan skrin Publishable Key. Pastikan nilai kunci sebenar dikaburkan.)*
{% endstep %}

{% step %}
## Lengkapkan Skrin Selamat Datang & Suai Kenal

Buka aplikasi **Cufukaifai** pada telefon Android anda:

1. Pada skrin **Selamat Datang**, tekan **Mula Sekarang** (pengguna baharu) atau **Log Masuk** (jika ingin terus sambung ke Supabase).
2. Jika memilih **Mula Sekarang**, lengkapkan langkah ringkas **Suai Kenal**:
   - Status perkahwinan (*Bujang / Berkahwin*)
   - Tanggungan anak (*Tiada / Bilangan anak*)
   - Status OKU (*Bukan OKU / Saya OKU*)
3. Selepas selesai, anda akan dibawa ke skrin **Sambung ke Supabase anda**.

![Skrin Selamat Datang dan langkah Suai Kenal dalam aplikasi](assets/08-app-welcome-suaikenal.png)

*(Gantikan fail `assets/08-app-welcome-suaikenal.png` dengan tangkapan skrin Welcome / Suai Kenal.)*
{% endstep %}

{% step %}
## Tampal URL & Publishable Key dalam Aplikasi

1. Pada skrin **Sambung ke Supabase anda**:
   - Tampal **Supabase URL** ke medan pertama (pastikan bermula dengan `https://`).
   - Tampal **Publishable Key** ke medan kedua.
2. Tekan butang **Sambung**.
3. Tunggu beberapa saat sementara aplikasi menjalankan migrasi automatik.

![Skrin Sambung ke Supabase anda dalam aplikasi Cufukaifai](assets/09-app-sambung-supabase.png)

*(Gantikan fail `assets/09-app-sambung-supabase.png` dengan tangkapan skrin LoginScreen.)*
{% endstep %}
{% endstepper %}

## Apa Yang Berlaku Secara Automatik?

Semasa sambungan pertama, aplikasi menjalankan migrasi skema (v1–v4) dan membina:

- **Jadual Database:** `tahun_taksiran`, `kategori_pelepasan`, `kategori_rebat`, `resit`, `pekerjaan`, `slip_gaji`, `pemberitahuan`
- **Storage Buckets:** `resit` dan `slip_gaji` (untuk menyimpan gambar/PDF dokumen anda)

Jika ingin mengesahkan, anda boleh buka **Table Editor** di Supabase Dashboard dan lihat semua jadual di atas telah tersedia.

{% hint style="info" %}
**Tip:** Jika anda ingin mengubah URL/kunci pada masa hadapan atau memutuskan sambungan, pergi ke **Profil → Tetapan → Supabase**.
{% endhint %}

## Seterusnya

Teruskan ke [4. Langkah Mula & Kegunaan Harian](04-langkah-mula-app.md).
