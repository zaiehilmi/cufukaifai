# Idea Manfaat `ProfilPengguna` (Nota Ejen)

Dokumen rujukan dalaman untuk ejen AI — senarai penambahbaikan berimpak tinggi berasaskan data **Maklumat Peribadi** (`ProfilPengguna`). Bukan spesifikasi muktamad; sahkan skop & kadar Belanjawan LHDN terkini dengan pengguna sebelum laksana.

## Baseline Semasa

- **Model:** `core/src/main/java/com/zaie/cufukaifai/core/domain/model/ProfilPengguna.kt`
  - Medan: `statusPerkahwinan` (`BUJANG`/`BERKAHWIN`), `pasanganTiadaPendapatan`, `bilanganAnak`, `isOku`
  - Simpanan: per tahun taksiran (JSON) dalam `UserPreferencesDataStore` (rujuk ADR-0004).
- **Kegunaan sedia ada:**
  1. Pelepasan auto-claim dinamik (`PelepasanDinamikFactory.kt` — Individu RM9,000, Pasangan RM4,000, Anak × RM2,000, OKU RM6,000/RM7,000 ikut tahun).
  2. Anggaran cukai, rebat RM400/pasangan, pulangan PCB & pratonton langsung (`KiraAnggaranCukaiUseCase.kt`, `AnggaranCukaiScreen.kt`, `KemaskiniProfilScreen.kt`).
  3. Header profil dalam PDF audit (`JanaEksportAuditUseCase.kt`).

---

## A. Guna Data Profil Sedia Ada (Tiada Medan Baharu)

1. **Tapis kategori tidak relevan & had maksimum realistik** *(Keutamaan tinggi)*
   - **Masalah:** Pengguna Bujang / Tiada Anak / Bukan OKU masih melihat kategori anak/OKU (cth: Taska, Penyusuan, SSPN, Peralatan OKU) dan `hadMaksimumKeseluruhan` di Dashboard/Pelepasan terherot.
   - **Tindakan:** Asingkan/lipat kategori tidak berkaitan profil (tetap boleh dibuka jika perlu), dan kira peratusan progres Dashboard berdasarkan kategori relevan sahaja.
   - **Fail berkaitan:** `DapatkanRingkasanPelepasanUseCase.kt`, `DashboardViewModel.kt`, `PelepasanViewModel.kt`, `KesimpulanPelepasanCard.kt`.

2. **Cadangan optimum baki pelepasan hujung tahun**
   - **Logik:** Gabung `ProfilPengguna` + baki kategori relevan + `AnggaranCukai.kadarMarginal` / `cukaiBersih`.
   - Jika `cukaiBersih == 0.0`, maklumkan pengguna tidak perlu kejar resit tambahan; jika `> 0.0`, tunjuk baki kategori relevan dengan anggaran penjimatan (`baki * kadarMarginal%`).
   - **Fail berkaitan:** `AnggaranCukaiScreen.kt`, `DashboardScreen.kt`, `KiraAnggaranCukaiUseCase.kt`.

3. **Amaran ketidakselarasan PCB majikan (HR / Borang TP1)**
   - **Logik:** Jika profil menunjukkan tanggungan keluarga/OKU tetapi unjuran PCB tahunan jauh melebihi `cukaiBersih` (terlebih potong ketara), beri tip kemas kini status cukai dengan HR untuk aliran tunai bulanan lebih baik.
   - **Fail berkaitan:** `AnggaranCukaiScreen.kt`, `ImpakProfilCard.kt`.

4. **Senarai semak bukti audit khusus profil + ringkasan cukai dalam eksport**
   - **Logik:** Dalam PDF/ZIP audit, jana senarai semak dokumen wajib simpan 7 tahun ikut profil aktif (Kad OKU JKM, sijil nikah/taksiran bersama, sijil lahir/surat IPT anak) serta blok ringkasan Anggaran Cukai & Pulangan PCB.
   - **Fail berkaitan:** `JanaEksportAuditUseCase.kt`, `EksportScreen.kt`.

5. **Penapisan cadangan auto-tag OCR resit**
   - **Logik:** Turunkan keutamaan atau kecualikan kategori anak/OKU semasa cadangan kategori automatik jika profil tidak memenuhi syarat.
   - **Fail berkaitan:** `TambahResitViewModel.kt`.

---

## B. Tambahan Kecil Pada `ProfilPengguna` (LHDN Malaysia)

> **Nota keserasian:** Semua medan baharu pada `ProfilPengguna` (`@Serializable`) **mesti** mempunyai nilai lalai (*default value*) supaya rekod JSON tahun terdahulu dalam `UserPreferencesDataStore` tidak gagal dinyahserialisasi.

1. **Pecahan kategori anak** *(Keutamaan tinggi)*
   - Ganti atau lanjutkan `bilanganAnak` rata (RM2,000) kepada pecahan LHDN:
     - Anak `< 18 tahun` (RM2,000)
     - Anak `>= 18 tahun` di IPT sepenuh masa (RM8,000)
     - Anak OKU (+ tambahan jika di IPT — semak kadar rasmi mengikut tahun taksiran)
   - Penanda ringkas umur (cth: `adaAnakBawah6Tahun`, `adaAnakBawah2Tahun`) untuk kelayakan *Taska/Tadika* dan *Peralatan Penyusuan Ibu*.
   - **Fail berkaitan:** `ProfilPengguna.kt`, `PelepasanDinamikFactory.kt`, `KemaskiniProfilScreen.kt`, `KemaskiniProfilViewModel.kt`.

2. **Suis `pasanganOku: Boolean = false`** (hanya papar bila `BERKAHWIN`)
   - Tambah pelepasan dinamik Pasangan OKU berasingan daripada OKU individu (semak kadar rasmi mengikut tahun taksiran).
   - **Fail berkaitan:** `ProfilPengguna.kt`, `PelepasanDinamikFactory.kt`, `KemaskiniProfilScreen.kt`, `KemaskiniProfilViewModel.kt`.

3. **Salin profil dari tahun taksiran sebelumnya (UX)**
   - Bila pengguna membuka/mencipta Tahun Taksiran baharu tanpa profil disimpan, tawarkan salinan daripada tahun sebelumnya supaya hanya perlu kemas kini perubahan hidup.
   - **Fail berkaitan:** `KemaskiniProfilViewModel.kt`, `UserPreferencesDataStore.kt`, `UrusTahunViewModel.kt`.
