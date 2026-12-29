# Strategi Pangkalan Data Supabase dan Alternatif Self-Hosted

Cufukaifai mengekalkan falsafah *Bring Your Own Database* (BYO-DB) **tanpa mod offline-first**
supaya semua rekod cukai, resit, dan slip gaji bagi simpanan audit 7 tahun sentiasa berada dalam
pangkalan data awan atau pelayan milik pengguna sendiri.

Buat masa ini, kami mengekalkan **Supabase** sebagai satu-satunya backend yang disokong secara
rasmi — sama ada **Supabase Cloud** (pilihan lalai paling mudah untuk pengguna baharu) atau
**Self-Hosted Supabase** (Docker Compose / Coolify / Dokploy bagi pengguna yang mempunyai VPS
sendiri). Kedua-duanya terus berfungsi tanpa sebarang perubahan kod pada `SupabaseClientManager`,
`Postgrest`, `Storage` (bucket `resit` dan `slip_gaji`), serta `MigrationManager`.

Sambungan terus ke PostgreSQL mentah (Neon, Railway, RDS, atau VPS Postgres biasa) tidak disokong
dari aplikasi Android kerana tiga sebab utama:
1. Aplikasi berkomunikasi melalui HTTPS (`supabase-kt`), manakala sambungan TCP/JDBC terus ke
   port `5432` tidak selamat dan tidak stabil pada rangkaian mudah alih.
2. PostgreSQL tidak menyediakan *object storage* terbina untuk gambar resit dan dokumen PDF slip
   gaji.
3. Skrip migrasi semasa (`app/src/main/assets/migrations/`) bergantung pada RPC `jalankan_migrasi`
   serta jadual `storage.buckets` dan `storage.objects`.

Sekiranya kelak wujud permintaan kukuh untuk PostgreSQL generik atau pelayan berspesifikasi rendah
(<1GB RAM seperti NAS atau VPS kecil), modul `:core` sudah mengasingkan kontrak `Repository`.
Sokongan tersebut boleh ditambah kemudian melalui satu kontena API ringan (`cufukaifai-server`) di
hadapan PostgreSQL beserta implementasi `RestRepository` menggunakan Ktor Client tanpa mengubah UI
atau `ViewModel`.

## Considered Options

- **Mod Offline-First / Lokal (Room/SQLite)**: Ditolak kerana tidak memenuhi keperluan pemilikan
  pangkalan data awan/pelayan sendiri untuk rekod jangka panjang 7 tahun.
- **Sambungan terus PostgreSQL (TCP/JDBC)**: Ditolak kerana risiko keselamatan, ketiadaan storan
  fail objek, dan isu kestabilan rangkaian mudah alih.
- **PostgreSQL generik melalui API ringan (`cufukaifai-server`)**: Ditangguhkan buat masa ini
  kerana menggandakan beban penyelenggaraan pembangun solo (dua kod asas dan dua implementasi
  repository serta migrasi).
- **Supabase Cloud + Self-Hosted Supabase (Dipilih)**: Mengekalkan satu kod asas yang ringkas,
  menyediakan laluan mudah untuk pengguna baharu, dan tetap memberi kebebasan *self-hosting* penuh
  (termasuk mengelakkan had *pause* 7 hari pelan percuma) tanpa perubahan kod.
