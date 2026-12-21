# KB Semakan Keseluruhan Codebase (Ponytail Review)

> **Peraturan Pembetulan:** Jangan letak sebarang komen dalam kod semasa membuat pembetulan.

Beban jangkaan: 1 pengguna, 1 projek Supabase peribadi, beberapa ratus resit setahun.

---

## Must fix

- [x] **1. Sekat `jalankan_migrasi` selepas setup & dokumentasi keselamatan**
  - **Fail:** `supabase/kunci_selepas_setup.sql`, `README.md`
  - **Status:** Skrip `REVOKE EXECUTE` dan nota keselamatan telah ditambah.

- [x] **2. Reset versi migrasi bila tukar projek Supabase atau disconnect**
  - **Fail:** `core/.../credential/CredentialRepositoryImpl.kt`
  - **Status:** `saveCredentials()` dan `clearCredentials()` kini set `lastMigrationVersion = 0`.

- [x] **3. Hadkan `jumlahDiguna` kepada `hadMaksimum`**
  - **Fail:** `DapatkanRingkasanPelepasanUseCase.kt`, `DapatkanButiranPelepasanUseCase.kt`
  - **Status:** `.coerceAtMost(hadMaksimum)` telah ditambah di kedua-dua tempat.

- [x] **4. Baiki sunting acara & auto-refresh pemberitahuan**
  - **Fail:** `PemberitahuanRepositoryImpl.kt`, `AcaraViewModel.kt`, `TambahAcaraViewModel.kt`
  - **Status:** `refreshTrigger` ditambah, `muatAcara()` memuatkan data sebenar, `simpan()` memanggil `kemaskiniPemberitahuan` bila `editId != null`, dan panggilan `muatData()` berganda dalam `padamPemberitahuan` dibuang.

- [x] **5. Jangan simpan kelayakan salah bila login / tukar tetapan gagal**
  - **Fail:** `LoginUseCase.kt`, `TetapanSupabaseViewModel.kt`
  - **Status:** `LoginUseCase` kini semak `testConnection()` dan panggil `clearCredentials()` jika gagal; `TetapanSupabaseViewModel` pulihkan kelayakan lama jika migrasi gagal.

---

## Should fix

- [x] **6. Pindahkan kerja berat imej ke `Dispatchers.IO` & elak submit berganda**
  - **Fail:** `TambahResitViewModel.kt`, `TambahSlipGajiViewModel.kt`
  - **Status:** `readBytes()` dan `ImageUtils.compressImage()` dijalankan dalam `withContext(Dispatchers.IO)` dengan semakan `isSubmitting`.

- [x] **7. Dapatkan ID majikan terus dari `insert { select() }` & sanitasi path slip gaji**
  - **Fail:** `PekerjaanRepository.kt`, `PekerjaanRepositoryImpl.kt`, `SimpanSlipGajiUseCase.kt`, `SlipGajiRepository.kt`, `SlipGajiRepositoryImpl.kt`
  - **Status:** `tambah()` kini pulangkan `Pekerjaan`, `namaMajikan` disanitasi, dan `pekerjaanId` disertakan dalam path muat naik.

- [x] **8. Tapis resit di pelayan mengikut tahun / senarai kategori**
  - **Fail:** `ResitRepository.kt`, `ResitRepositoryImpl.kt`, `DapatkanRingkasanPelepasanUseCase.kt`, `JanaEksportAuditUseCase.kt`
  - **Status:** `dapatkanBagiKategoriDanRebat()` ditambah dan digunakan dalam ringkasan & eksport audit.

- [x] **9. Sahkan amaun `> 0` dalam borang & baiki kes tepi `hitungEkspresi()`**
  - **Fail:** `InputUtils.kt`, `TambahResitViewModel.kt`, `TambahSlipGajiViewModel.kt`
  - **Status:** `hitungEkspresi()` kini pulangkan `""` untuk nilai tidak terhingga (`5/0`) dan mengekalkan input asal untuk ekspresi tidak lengkap; borang sahkan amaun/gaji `> 0`.

- [x] **10. Kuatkuasakan status `FINALIZED` / `ARCHIVED` & padam fail storage yatim**
  - **Fail:** `UrusKategoriViewModel.kt`, `UrusTahunViewModel.kt`
  - **Status:** Edit/padam kategori & rebat disekat bila `status != DRAFT`; fail storan resit & slip gaji dipadam sebelum rekod dipadam.

- [x] **11. Kecualikan kelayakan & keyset Tink daripada Android Auto Backup**
  - **Fail:** `app/src/main/res/xml/backup_rules.xml`, `app/src/main/res/xml/data_extraction_rules.xml`
  - **Status:** `cufukaifai_tink_prefs.xml` dan `datastore/cufukaifai_credentials.preferences_pb` dikecualikan.

- [x] **12. Buang kod mati & `ktor-client-logging` tidak digunakan**
  - **Fail:** `ringkasanTahunan/*`, `RingkasanTahunan.kt`, `RingkasanTahunanRepository.kt`, `CheckStartupUseCase.kt`, `CoreModule.kt`, `Room.kt`, `PelepasanUtamaFab.kt`, `TambahAcaraDatePicker.kt`, `PilihTarikhCard.kt`, `TambahResitDatePicker.kt`, `SlipDashboardCard.kt`, `AppRoute.kt`, `databaseClient.kt`, `core/build.gradle.kts`, `gradle/libs.versions.toml`
  - **Status:** Semua kod mati dan dependensi `ktor-client-logging` telah dibuang.

- [x] **13. Tambah ujian unit untuk logik wang & jalankan ujian dalam CI**
  - **Fail:** `DapatkanRingkasanPelepasanUseCaseTest.kt`, `InputUtilsTest.kt`, `.github/workflows/android.yml`
  - **Status:** Ujian unit ditambah dan langkah `./gradlew testDebugUnitTest` dimasukkan ke CI.

---

## Nice to have

- [x] **14. Kurangkan duplikasi komponen & muat turun fail**
  - **Fail:** `AppSection.kt`, `DashboardScreen.kt`, `RebatGroupSection.kt`, `TextHeaderSection.kt` (dipadam), `databaseClient.kt`, `ResitRepositoryImpl.kt`, `SlipGajiRepositoryImpl.kt`
  - **Status:** `TextHeaderSection` disatukan ke `AppSectionLabel`, dan `muatTurunFailDenganProgress` disatukan ke `downloadWithProgress`.

- [x] **15. Elak kata kunci `"EPF"` dalam OCR mengambil caruman majikan**
  - **Fail:** `EkstrakTeksImejUseCase.kt`
  - **Status:** Baris mengandungi `"EMPLOYER"` atau `"MAJIKAN"` dilangkau semasa mengekstrak KWSP pekerja.

- [x] **16. Elak formula injection dalam eksport CSV (`=`, `+`, `-`, `@`)**
  - **Fail:** `JanaEksportAuditUseCase.kt`
  - **Status:** Nilai bermula dengan `=`, `+`, `-`, `@` diawali dengan `'`.

- [x] **17. Hadkan julat gelung titik kalendar dalam `DapatkanKalendarAcaraUseCase`**
  - **Fail:** `DapatkanKalendarAcaraUseCase.kt`
  - **Status:** Gelung dihadkan maksimum 366 hari bagi setiap notifikasi.

- [x] **18. Kebersihan repo & log kecil**
  - **Fail:** `.idea/dataSources.xml` & `.idea/dataSources.local.xml` (dinyahjejak), `.gitignore`, `supabase/drop_semua_table.sql`, `MigrationManager.kt`
  - **Status:** Fail datasource IDE dinyahjejak & diabaikan, `kategori_rebat` ditambah dalam skrip drop, dan log `${migration.fileName}` dibaiki.

---

## Verifikasi Akhir

- [x] Jalankan `./gradlew testDebugUnitTest` — **BUILD SUCCESSFUL** (`:core:testDebugUnitTest` dan `:app:testDebugUnitTest` lulus).
