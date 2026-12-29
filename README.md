# Cufukaifai - Setup Database Automatik

> 📘 **Pengguna baharu?** Baca [Panduan Onboarding Pengguna Baharu](docs/panduan/README.md) untuk langkah bergambar dari daftar akaun Supabase hingga guna aplikasi.

Repo ni dah ada sistem migrasi automatik. Jadi kau tak payah pening kepala nak `import` SQL
satu-satu masuk dalam Supabase. Biar App yang buatkan semua table untuk kau.

## 🛠️ Langkah Inisialisasi

Ikut step ni kalau kau baru nak sambungkan projek Supabase baru dengan App ni:

### 1. Masukkan "Pintu" (Gateway RPC) kat Supabase

App ni perlukan kebenaran untuk ubah skema database kau. Kau kena masukkan satu function khas kat
SQL Editor Supabase kau.

1. Pergi kat **Supabase Dashboard** -> **SQL Editor**.
2. Tampal skrip kat bawah ni pastu tekan **Run**:

```sql
create or replace function jalankan_migrasi(p_version int, p_sql text)
returns void as $$
begin
    -- Aktifkan fungsi UUID
    create extension if not exists "uuid-ossp";

    -- Buat table history kalau belum ada
    create table if not exists app_migrations (
        version int primary key,
        applied_at timestamptz default now()
    );

    -- Hidupkan RLS (Best Practice)
    alter table app_migrations enable row level security;

    -- Jalankan SQL kalau versi ni belum pernah run
    if not exists (select 1 from app_migrations where version = p_version) then
        execute p_sql;
        insert into app_migrations (version) values (p_version);
    end if;
end;
$$ language plpgsql security definer;
```

### 2. Masukkan Kelayakan (Credential) dalam App

Sekarang buka App Cufukaifai kat phone/emulator:

1. Pergi kat **Profil** -> **Tetapan** -> **Supabase**.
2. Masukkan **Supabase URL** dengan **Publishable Key (atau Anon Key)** (boleh cari kat *Project Settings > API*).
3. Tekan **Simpan Perubahan**.
4. App akan automatik buatkan semua table (macam `tahun_taksiran`, `resit`, dll). Kau boleh check
   kat Table Editor kat Supabase, semua dah ada kat situ.

---

## 🚀 Upgrade App di Masa Depan

Kalau ada update baru yang tambah table atau lajur (column) baru:

- Kau cuma perlu update App ke version baru.
- Masa App tengah *loading* (Splash Screen), dia akan check secara automatik kalau ada migrasi baru
  yang perlu dijalankan.
- Tak payah dah nak buka SQL Editor lagi dah lepas ni.

## 💡 Info Tambahan

- **Local Tracking:** App simpan versi database secara lokal guna `DataStore` supaya dia tak buat
  network call membabi-buta setiap kali buka app.
- **Security Definer:** Function `jalankan_migrasi` tu guna `security definer` supaya dia ada kuasa
  nak buat table walaupun guna *anon key*.

## 🔒 Keselamatan

- Anon key tertanam dalam app, jadi sesiapa yang memilikinya boleh memanggil `jalankan_migrasi`
  (menjalankan SQL dengan kuasa pemilik). Selepas migrasi pertama siap, jalankan
  `supabase/kunci_selepas_setup.sql` untuk menarik balik kebenaran itu. Jalankan semula `GRANT`
  di dalamnya sebelum anda kemas kini app yang ada migrasi baharu.
- Polisi RLS `Allow all for anon` dan bucket `resit` / `slip_gaji` adalah awam kerana app tiada
  login pengguna. Jangan kongsi URL atau key Supabase anda. Penutupan penuh memerlukan
  Supabase Auth (belum ada).
