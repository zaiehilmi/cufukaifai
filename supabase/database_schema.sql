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

-- Nota: Skema penuh kini diuruskan secara automatik oleh App melalui MigrationManager.
-- Sila rujuk folder 'app/src/main/assets/migrations' untuk sejarah skema SQL.
