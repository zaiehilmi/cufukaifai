-- Jalankan SEKALI di Supabase SQL Editor selepas migrasi pertama berjaya
-- dan jika anda tidak akan kemas kini app lagi.
-- Tanpa ini, sesiapa yang ada anon key boleh menjalankan SQL sesuka hati
-- melalui jalankan_migrasi (security definer).
-- Sebelum kemas kini app yang ada migrasi baharu, jalankan semula GRANT di bawah.

REVOKE EXECUTE ON FUNCTION jalankan_migrasi(int, text) FROM anon, public;

-- Untuk kemas kini app kemudian:
-- GRANT EXECUTE ON FUNCTION jalankan_migrasi(int, text) TO anon;
