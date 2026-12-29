---
description: "Pasang fungsi SQL jalankan_migrasi sekali sahaja supaya aplikasi membina jadual dan storage bucket secara automatik."
icon: database
---

# 2. Jalankan Skrip SQL Gateway

Aplikasi Cufukaifai dilengkapi sistem migrasi automatik. Anda **tidak perlu** mencipta jadual pangkalan data satu demi satu secara manual.

Anda hanya perlu memasang **satu fungsi SQL** (`jalankan_migrasi`) di Supabase **sekali sahaja**. Selepas itu, aplikasi akan mencipta semua jadual dan ruang simpanan (*storage bucket*) resit serta slip gaji secara automatik semasa sambungan pertama.

{% hint style="info" %}
**Tip Pantas:** Anda boleh menyalin skrip SQL ini terus di dalam aplikasi Cufukaifai melalui **Panduan Setup Supabase** pada skrin **Sambung ke Supabase anda**.
{% endhint %}

{% stepper %}
{% step %}
## Buka SQL Editor

1. Pada papan pemuka projek Supabase anda, lihat menu di sebelah kiri.
2. Tekan ikon **SQL Editor**.
3. Tekan butang **+ New query** untuk membuka tetingkap pertanyaan baharu.

![Menu SQL Editor dan butang New query di Supabase](assets/04-supabase-sql-editor.png)

*(Gantikan fail `assets/04-supabase-sql-editor.png` dengan tangkapan skrin SQL Editor.)*
{% endstep %}

{% step %}
## Tampal & Jalankan Skrip SQL

Salin keseluruhan skrip di bawah (tepat seperti dalam `supabase/database_schema.sql`), tampal ke dalam SQL Editor, kemudian tekan butang **Run**.

```sql
-- Gateway RPC (Mesti dijalankan sekali secara manual di Supabase SQL Editor)
create or replace function jalankan_migrasi(p_version int, p_sql text)
returns void as $$
begin
    create extension if not exists "uuid-ossp";

    create table if not exists app_migrations (
        version int primary key,
        applied_at timestamptz default now()
    );

    alter table app_migrations enable row level security;

    if not exists (select 1 from app_migrations where version = p_version) then
        execute p_sql;
        insert into app_migrations (version) values (p_version);
    end if;
end;
$$ language plpgsql security definer;
```
{% endstep %}

{% step %}
## Sahkan Skrip Berjaya

Lihat ruangan keputusan (*Results*) di bahagian bawah SQL Editor. Pastikan tertera mesej:

> `Success. No rows returned`

![Hasil SQL Editor menunjukkan Success. No rows returned](assets/05-supabase-sql-berjaya.png)

*(Gantikan fail `assets/05-supabase-sql-berjaya.png` dengan tangkapan skrin hasil berjaya.)*

Jika keluar ralat sintaks, pastikan anda menyalin semua baris bermula daripada `create or replace function` hingga `$$ language plpgsql security definer;`.
{% endstep %}
{% endstepper %}

## Seterusnya

Teruskan ke [3. Sambungkan Cufukaifai ke Supabase](03-sambung-aplikasi.md).
