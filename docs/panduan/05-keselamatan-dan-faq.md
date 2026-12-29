---
description: "Amalan keselamatan selepas persediaan Supabase, pemulihan projek dijeda, dan jawapan ralat lazim."
icon: shield-halved
---

# 5. Keselamatan, Kemas Kini & FAQ

Halaman ini menerangkan amalan keselamatan penting selepas persediaan pertama, cara mengendalikan projek Supabase percuma, dan jawapan kepada ralat yang kerap berlaku.

---

## 5.1 Kunci Skrip Migrasi (Disyorkan Selepas Setup)

Fungsi `jalankan_migrasi` menggunakan `security definer` supaya aplikasi boleh membina jadual menggunakan Publishable Key / Anon Key. Sesiapa yang memiliki URL dan kunci projek anda boleh memanggil fungsi tersebut jika ia dibiarkan terbuka.

Selepas sambungan pertama berjaya dan semua jadual telah dicipta, jalankan skrip di bawah di **Supabase → SQL Editor** (rujuk fail `supabase/kunci_selepas_setup.sql`):

```sql
REVOKE EXECUTE ON FUNCTION jalankan_migrasi(int, text) FROM anon, public;
```

![Menjalankan skrip kunci fungsi jalankan_migrasi di SQL Editor Supabase](assets/17-supabase-kunci-sql.png)

*(Gantikan fail `assets/17-supabase-kunci-sql.png` dengan tangkapan skrin pelaksanaan skrip kunci di SQL Editor.)*

### Bila Perlu Buka Semula?

Apabila anda mengemas kini Cufukaifai ke versi baharu yang membawa **migrasi pangkalan data baharu**, jalankan semula kebenaran ini di SQL Editor sebelum membuka versi baharu tersebut:

```sql
GRANT EXECUTE ON FUNCTION jalankan_migrasi(int, text) TO anon;
```

Selepas kemas kini selesai, anda boleh menjalankan semula perintah `REVOKE` di atas.

{% hint style="warning" %}
**Nota Privasi & Keselamatan Tambahan:**
- Buat masa ini, Cufukaifai belum menggunakan sistem log masuk pengguna individu (*Supabase Auth*). Polisi jadual dan *storage bucket* `resit` / `slip_gaji` membenarkan akses terus menggunakan kunci projek anda.
- Oleh itu, **jangan kongsi** Project URL, Publishable Key, atau pautan fail gambar resit/slip gaji anda secara terbuka.
{% endhint %}

---

## 5.2 Projek Supabase Percuma Dijeda (*Paused*)

Pada pelan percuma Supabase, projek yang **tidak aktif selama 7 hari** akan dijeda (*paused*) secara automatik. Data anda **tidak hilang**.

Cara mengaktifkannya semula:
1. Log masuk ke [https://supabase.com/dashboard](https://supabase.com/dashboard).
2. Buka projek Cufukaifai anda.
3. Tekan butang **Restore project** dan tunggu 1–2 minit sehingga status kembali **Healthy**.

---

## 5.3 Soalan Lazim & Penyelesaian Ralat

<details>
<summary><code>URL mesti bermula dengan https://</code></summary>

Pastikan anda menyalin **Project URL** penuh daripada **Project Settings → Data API** (contoh: `https://abcd1234.supabase.co`) tanpa ruang kosong di awal atau akhir.
</details>

<details>
<summary><code>Fungsi SQL 'jalankan_migrasi' tidak dijumpai</code></summary>

Skrip gateway pada Langkah 2 belum dijalankan atau dijalankan pada projek yang salah. Semak semula [2. Jalankan Skrip SQL Gateway](02-skrip-sql-gateway.md) dan pastikan anda menjalankan skrip pada projek yang sama dengan Project URL anda.
</details>

<details>
<summary><code>Tidak dapat menyambung. Semak URL dan Publishable Key Supabase anda.</code></summary>

Perkara yang perlu disemak:
- Sambungan internet telefon aktif.
- Status projek di Supabase Dashboard adalah **Healthy** (bukan *Paused*).
- Project URL dan Publishable Key disalin daripada projek yang betul dan tidak tersilap menyalin *Secret key*.
</details>

<details>
<summary><code>Ralat Kebenaran: Sila pastikan bucket storage 'resit' &amp; 'slip_gaji' wujud...</code></summary>

Buka **Storage** di Supabase Dashboard dan pastikan bucket `resit` dan `slip_gaji` wujud. Jika tiada, buka semula kebenaran `GRANT EXECUTE` (jika dikunci) dan sambung semula dalam aplikasi supaya migrasi dapat dijalankan.
</details>

<details>
<summary>Bagaimana Jika Saya Tukar Telefon atau Pasang Semula Aplikasi?</summary>

Pasang Cufukaifai pada telefon baharu, kemudian sambung menggunakan **Supabase URL** dan **Publishable Key** projek yang sama. Semua rekod tahun taksiran, kategori, resit, dan slip gaji akan muncul semula. *(Maklumat profil tempatan seperti status perkahwinan/anak/OKU perlu disemak semula di **Profil → Maklumat Peribadi**.)*
</details>
