-- ⚠️ AMARAN: SEMUA DATA AKAN DIPADAM!

-- 1. Buang jadual history migrasi (Penting supaya App run balik V1 & V2)
DROP TABLE IF EXISTS app_migrations CASCADE;

-- 2. Buang semua jadual aplikasi (Ikut turutan foreign key)
DROP TABLE IF EXISTS kategori_rebat CASCADE;
DROP TABLE IF EXISTS kategori_pengecualian CASCADE;
DROP TABLE IF EXISTS slip_gaji CASCADE;
DROP TABLE IF EXISTS pekerjaan CASCADE;
DROP TABLE IF EXISTS resit CASCADE;
DROP TABLE IF EXISTS kategori_pelepasan CASCADE;
DROP TABLE IF EXISTS pemberitahuan CASCADE;
DROP TABLE IF EXISTS tahun_taksiran CASCADE;

-- 3. Reset Storage (Optional: Kalau nak kosongkan rekod fail dalam storage)
-- DELETE FROM storage.objects WHERE bucket_id IN ('resit', 'slip_gaji');
