---
description: "Langkah mendaftar akaun percuma Supabase dan mencipta projek pangkalan data baharu di rantau Singapore."
icon: user-plus
---

# 1. Daftar Akaun & Cipta Projek Supabase

Supabase ialah perkhidmatan pangkalan data awan (*cloud database*) yang menyediakan pelan percuma (**Free Plan**). Anda hanya perlu mendaftar **sekali sahaja**.

{% hint style="info" %}
**Tip:** Anda boleh melakukan langkah ini di komputer/komputer riba supaya lebih mudah menyalin skrip SQL dan kunci API, atau terus di pelayar telefon.
{% endhint %}

{% stepper %}
{% step %}
## Daftar Akaun Percuma

1. Layari [https://supabase.com](https://supabase.com).
2. Tekan butang **Start your project** atau **Sign Up**.
3. Pilih cara pendaftaran paling mudah — **Continue with GitHub** atau daftar menggunakan **e-mel dan kata laluan**.
4. Jika menggunakan e-mel, buka peti masuk dan tekan pautan pengesahan yang dihantar oleh Supabase.

![Halaman daftar akaun percuma Supabase](assets/01-supabase-daftar.png)

*(Gantikan fail `assets/01-supabase-daftar.png` dengan tangkapan skrin halaman pendaftaran Supabase.)*
{% endstep %}

{% step %}
## Cipta Organization & Projek Baharu

Selepas log masuk, Supabase akan meminta anda mencipta **Organization** (jika ini kali pertama) dan **Project**.

1. Untuk **Organization**:
   - **Name:** Letak nama bebas (contoh: `Peribadi`).
   - **Plan:** Pastikan memilih **Free - $0/month** (tiada kad kredit diperlukan).
2. Tekan **New project** untuk mencipta pangkalan data Cufukaifai anda:
   - **Project name:** `cufukaifai` (atau nama pilihan anda).
   - **Database Password:** Cipta kata laluan yang kuat dan simpan di pengurus kata laluan. *(Anda tidak perlu memasukkannya dalam aplikasi Cufukaifai, tetapi penting sebagai sandaran.)*
   - **Region:** Pilih **Southeast Asia (Singapore)** supaya sambungan dari Malaysia lebih laju.
3. Tekan **Create new project**.

![Borang cipta projek baharu di Supabase dengan rantau Singapore](assets/02-supabase-cipta-projek.png)

*(Gantikan fail `assets/02-supabase-cipta-projek.png` dengan tangkapan skrin borang New Project.)*
{% endstep %}

{% step %}
## Tunggu Projek Sedia

Supabase mengambil masa kira-kira **1 hingga 2 minit** untuk menyediakan pangkalan data anda.

Tunggu sehingga paparan papan pemuka (*dashboard*) projek anda siap dimuatkan dan penunjuk status bertukar kepada **Healthy** (hijau).

![Paparan papan pemuka projek Supabase yang telah sedia](assets/03-supabase-projek-sedia.png)

*(Gantikan fail `assets/03-supabase-projek-sedia.png` dengan tangkapan skrin status projek sedia.)*
{% endstep %}
{% endstepper %}

## Seterusnya

Teruskan ke [2. Jalankan Skrip SQL Gateway](02-skrip-sql-gateway.md).
