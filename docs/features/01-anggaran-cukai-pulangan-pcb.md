# 01 — Anggaran Cukai Pendapatan & Pulangan PCB

| Medan | Nilai |
| :--- | :--- |
| **Status** | Draft (Disahkan Requirement — Sedia untuk Pelaksanaan) |
| **Modul Terlibat** | `:core`, `:app` |
| **Tarikh Dokumen** | 2026-12-25 |
| **Rujukan ADR** | [ADR-0001](../adr/0001-fokus-simpanan-rekod-audit-tanpa-enjin-cukai.md) *(akan diganti/dipinda — lihat nota penting di bawah)*, [ADR-0003](../adr/0003-pengiraan-pelepasan-profil-secara-dinamik.md), [ADR-0004](../adr/0004-profil-pengguna-mengikut-tahun-taksiran.md) |

> **⚠️ PENTING — Konflik dengan ADR-0001:**
> [ADR-0001](../adr/0001-fokus-simpanan-rekod-audit-tanpa-enjin-cukai.md) menetapkan bahawa aplikasi ini tidak mempunyai enjin pengiraan kurungan kadar cukai atau simulasi bayaran balik (*refund*). Feature ini **secara sengaja meminda keputusan tersebut**.
>
> Ejen yang melaksanakan feature ini **wajib** mencipta ADR baharu (cth: `docs/adr/0005-anggaran-cukai-rujukan-dan-pulangan-pcb.md`) yang menjelaskan bahawa anggaran cukai ditambah sebagai **alat rujukan** (bukan nasihat cukai rasmi), disertakan penafian jelas dalam UI, dan jadual kadar cukai diasingkan dalam satu fail khusus (`JadualCukaiLhdn.kt`) supaya mudah diselenggara apabila Belanjawan tahunan dipinda.

---

## 1. Objektif & Konteks Semasa

### Jurang Semasa
Model `ProfilPengguna` (`core/src/main/java/com/zaie/cufukaifai/core/domain/model/ProfilPengguna.kt`) kini mengandungi:
- `statusPerkahwinan: StatusPerkahwinan` (`BUJANG` / `BERKAHWIN`)
- `pasanganTiadaPendapatan: Boolean`
- `bilanganAnak: Int`
- `isOku: Boolean`

Walaupun disimpan berasingan bagi setiap tahun taksiran dalam `UserPreferencesDataStore` (`core/src/main/java/com/zaie/cufukaifai/core/data/local/UserPreferencesDataStore.kt`), maklumat ini pada masa ini hanya digunakan secara pasif di dua tempat:
1. Menjana kategori pelepasan *auto-claim* dinamik dalam `PelepasanDinamikFactory` (`core/src/main/java/com/zaie/cufukaifai/core/domain/usecase/pelepasan/PelepasanDinamikFactory.kt`).
2. Mencetak satu baris ringkasan profil pada header PDF dalam `JanaEksportAuditUseCase` (`core/src/main/java/com/zaie/cufukaifai/core/domain/usecase/eksport/JanaEksportAuditUseCase.kt`).

Akibatnya, pengguna tidak nampak impak sebenar dalam nilai ringgit apabila mengubah tetapan di skrin **Maklumat Peribadi** (`KemaskiniProfilScreen`).

### Matlamat
Menjadikan **Maklumat Peribadi** memberi maklum balas nilai ringgit serta-merta melalui **Anggaran Cukai Pendapatan & Pulangan/Baki PCB** dengan menggabungkan data yang sudah wujud dalam aplikasi:
- `SlipGaji` (`gajiKasar`, `pcb`, `kwsp`, `socso`, `bulan`)
- `RingkasanPelepasan` (pelepasan profil dinamik + resit + SOCSO *auto-claim*)
- `KategoriRebat` (rebat zakat/fitrah/lain-lain)
- `ProfilPengguna` (status perkahwinan, pasangan tiada pendapatan, bilangan anak, status OKU)

---

## 2. Peraturan Perniagaan & Formula Pengiraan (LHDN Malaysia — Individu Bermastautin)

### A. Sumber Data & Mod Pengiraan (`ModPengiraanCukai`: `UNJURAN` vs `SEBENAR`)
Kira bilangan bulan unik daripada senarai slip gaji bagi tahun taksiran tersebut:

```kotlin
val bilBulanUnik = slips.map { it.bulan }.distinct().size
```

> Menggunakan bulan **unik** mengelakkan ralat unjuran jika pengguna mempunyai lebih daripada satu slip gaji dalam bulan yang sama (contoh: bertukar majikan atau dua sumber penggajian).

| Keadaan `bilBulanUnik` | Mod Lalai | Tingkah Laku |
| :--- | :--- | :--- |
| `0` | Tiada pengiraan | Jangan papar angka cukai. Tunjukkan *empty state* dengan CTA ke `MuatnaikSlip`. |
| `1..11` | `UNJURAN` | `gajiKasar`, `pcb`, dan `kwsp` diunjurkan ke 12 bulan: `(jumlah / bilBulanUnik) * 12.0`. Resit pelepasan, SOCSO & pelepasan profil kekal pada nilai direkodkan setakat ini. Pengguna boleh *toggle* ke `SEBENAR` (YTD tanpa darab 12). |
| `>= 12` | `SEBENAR` | Guna jumlah sebenar tahunan. Tiada *toggle* unjuran dipaparkan. |

### B. Jumlah Pelepasan & Auto-KWSP
1. **Asas Pelepasan:** Diambil daripada `RingkasanPelepasan.jumlahDigunaKeseluruhan` (`DapatkanRingkasanPelepasanUseCase`), yang sudah merangkumi pelepasan dinamik profil, resit pengguna, dan SOCSO *auto-claim*.
2. **Auto-KWSP:**
   - Semak sama ada dalam `RingkasanPelepasan` (atau senarai kategori aktif tahun tersebut) sudah wujud kategori yang mempunyai `kod` (tidak peka huruf besar/kecil) bernilai `"KWSP"` atau `"EPF"`.
   - **Jika tiada:** tambah `pelepasanKwspAuto = min(jumlahKwspEfektif, 4000.0)` ke dalam jumlah pelepasan, di mana `jumlahKwspEfektif` menggunakan nilai unjuran 12 bulan jika dalam mod `UNJURAN`, atau jumlah sebenar slip jika dalam mod `SEBENAR`.
   - **Jika sudah wujud:** `pelepasanKwspAuto = 0.0` bagi mengelakkan kiraan berganda (*double-count*).
3. **Had OKU Mengikut Tahun:**
   - Kemaskini `PelepasanDinamikFactory` supaya had pelepasan Individu OKU bergantung pada tahun taksiran:
     - `tahun >= 2025` → **`RM7,000.00`**
     - `tahun < 2025` → **`RM6,000.00`**
   - Guna parameter eksplisit `tahun: Int` (atau lalai `7000.0` apabila tahun tidak dibekalkan supaya pemanggil sedia ada tidak rosak).
   - Kemaskini juga teks subtitle suis OKU dalam `KemaskiniProfilScreen` supaya selari dengan `tahunDipilih` (cth: `"Pelepasan tambahan sehingga RM7,000"` bagi ≥ 2025 dan `"RM6,000"` bagi ≤ 2024).
4. **Pecahan Pelepasan untuk Paparan UI:**
   - `pelepasanProfil`: jumlah item yang dijana oleh `PelepasanDinamikFactory` / kod `PROFIL_INDIVIDU` & `PROFIL_KELUARGA` (Individu + Pasangan + Anak + OKU).
   - `pelepasanResitDanSocso`: `ringkasan.jumlahDigunaKeseluruhan - pelepasanProfil` (dikekang `>= 0.0`).
   - `pelepasanKwspAuto`: caruman KWSP automatik daripada slip gaji jika tiada kategori KWSP/EPF sedia ada.
   - `jumlahPelepasan = ringkasan.jumlahDigunaKeseluruhan + pelepasanKwspAuto`.

### C. Pendapatan Bercukai
```kotlin
val pendapatanBercukai = (pendapatanTahunan - jumlahPelepasan).coerceAtLeast(0.0)
```

### D. Jadual Kadar Cukai Progresif LHDN (Individu Bermastautin, YA 2023–2026)

| Banjaran Pendapatan Bercukai (RM) | Kadar (%) | Cukai Maks. Banjaran (RM) | Cukai Kumulatif (RM) |
| :--- | :---: | :---: | :---: |
| 0 – 5,000 | 0% | 0.00 | 0.00 |
| 5,001 – 20,000 | 1% | 150.00 | 150.00 |
| 20,001 – 35,000 | 3% | 450.00 | 600.00 |
| 35,001 – 50,000 | 6% | 900.00 | 1,500.00 |
| 50,001 – 70,000 | 11% | 2,200.00 | 3,700.00 |
| 70,001 – 100,000 | 19% | 5,700.00 | 9,400.00 |
| 100,001 – 400,000 | 25% | 75,000.00 | 84,400.00 |
| 400,001 – 600,000 | 26% | 52,000.00 | 136,400.00 |
| 600,001 – 2,000,000 | 28% | 392,000.00 | 528,400.00 |
| Melebihi 2,000,000 | 30% | 30% atas lebihan | 528,400.00 + lebihan |

Formula kadar tambahan:
- **`kadarMarginal`**: kadar banjaran tempat `pendapatanBercukai` berada (`0.0` jika `pendapatanBercukai <= 5_000.0`).
- **`kadarEfektif`**: `if (pendapatanTahunan > 0.0) (cukaiBersih / pendapatanTahunan) * 100.0 else 0.0`.
- **`pecahanBanjaran`**: senarai baris untuk setiap banjaran yang mempunyai jumlah bercukai `> 0.0` (digunakan oleh UI bahagian *expandable* tangga progresif).

### E. Rebat Cukai (Seksyen 6A Akta Cukai Pendapatan 1967) & Cukai Bersih
```kotlin
val layakRebatStatutori = pendapatanBercukai > 0.0 && pendapatanBercukai <= 35_000.0
val rebatIndividu = if (layakRebatStatutori) 400.0 else 0.0
val rebatPasangan = if (
    layakRebatStatutori &&
    profil.statusPerkahwinan == StatusPerkahwinan.BERKAHWIN &&
    profil.pasanganTiadaPendapatan
) 400.0 else 0.0
val rebatZakatDanLain = ringkasan.jumlahRebatKeseluruhan

val jumlahRebatLayak = rebatIndividu + rebatPasangan + rebatZakatDanLain
val jumlahRebatDipakai = minOf(cukaiKasar, jumlahRebatLayak)
val cukaiBersih = (cukaiKasar - jumlahRebatDipakai).coerceAtLeast(0.0)
```
> Rebat hanya mengurangkan cukai sehingga **RM0.00**; lebihan rebat tidak menghasilkan pulangan tunai.

### F. Perbandingan PCB (`StatusBakiCukai`)
```kotlin
val bezaPcb = pcbTahunan - cukaiBersih
val status = when {
    bezaPcb > 0.005 -> StatusBakiCukai.PULANGAN
    bezaPcb < -0.005 -> StatusBakiCukai.BAKI_BAYAR
    else -> StatusBakiCukai.SEIMBANG
}
```
- `PULANGAN`: anggaran pulangan (*refund*) sebanyak `bezaPcb`.
- `BAKI_BAYAR`: anggaran baki perlu dibayar sebanyak `abs(bezaPcb)`.
- `SEIMBANG`: tiada baki/pulangan (RM0.00).

### G. Impak Profil & Kadar Marginal
- **Penjimatan daripada Profil (`penjimatanProfil`):**
  - Kira `cukaiBersihAsas` menggunakan profil asas `ProfilPengguna()` (Bujang, `pasanganTiadaPendapatan = false`, `bilanganAnak = 0`, `isOku = false` — hanya pelepasan asas Individu RM9,000 dan rebat individu RM400 jika layak) dengan nilai pendapatan, resit, KWSP, SOCSO, dan zakat yang sama.
  - `penjimatanProfil = (cukaiBersihAsas - cukaiBersih).coerceAtLeast(0.0)`.
  - Ini secara automatik menangkap penjimatan daripada pelepasan pasangan, anak, OKU, **dan** rebat pasangan RM400 jika pendapatan bercukai ≤ RM35,000.
- **Mesej Penjimatan bagi Setiap RM100 Resit Baharu:**
  - Jika `cukaiBersih > 0.0`: *"Pada tangga cukai {kadarMarginal}%, setiap RM100 pelepasan baharu menjimatkan sehingga ~RM{kadarMarginal} cukai."*
  - Jika `cukaiBersih == 0.0`: *"Anggaran cukai anda sudah RM0 — pelepasan tambahan tidak lagi mengurangkan cukai tahun ini."*

---

## 3. Keperluan UI & Aliran Navigasi

### 1) Kad Ringkas di Dashboard (`AnggaranCukaiCard`)
- Fail baharu: `app/src/main/java/com/zaie/cufukaifai/feature/dashboard/components/AnggaranCukaiCard.kt`
- Lokasi: dalam `DashboardScreen.kt`, tepat di bawah `KesimpulanPelepasanCard`.
- **Keadaan ada slip gaji (`bilBulanUnik > 0`):**
  - Papar status (**Anggaran Pulangan** / **Baki Perlu Dibayar** / **Seimbang**) & amaun utama.
  - Lencana mod (`Unjuran 12 bln` jika `UNJURAN`, atau `Sebenar X/12 bln` jika `SEBENAR` dengan `bilBulanUnik < 12`, atau tiada lencana unjuran jika 12 bulan penuh).
  - Lencana kadar cukai semasa (`Tangga X%`).
  - Petunjuk boleh tekan (cth: ikon chevron) yang membawa ke skrin `AnggaranCukai`.
- **Keadaan tiada slip gaji (`bilBulanUnik == 0`):**
  - Kad padat menerangkan pengguna perlu memuat naik slip gaji untuk melihat anggaran cukai & pulangan PCB.
  - Butang CTA **"Muat Naik Slip"** → `MuatnaikSlip(fromOnboarding = false, tahunId = tahunAktif.id)`.

### 2) Skrin Perincian (`AnggaranCukaiScreen` + Route `AnggaranCukai`)
- Route Navigation3 baharu dalam `app/src/main/java/com/zaie/cufukaifai/navigation/AppRoute.kt`:
  ```kotlin
  @Serializable
  data class AnggaranCukai(
      val tahunId: String,
      val tahun: Int,
  ) : CufukaifaiNavKey
  ```
- Daftarkan dalam `AppNavigation.kt` dan sambung navigasi daripada `BottomNavHost.kt` (pastikan `showNavBar = false`).
- Struktur skrin:
  1. `AppTopBar` dengan tajuk `"Anggaran Cukai {tahun}"` dan navigasi kembali.
  2. **Hero Card**: Status (`Pulangan` / `Baki Perlu Dibayar` / `Seimbang`), amaun besar, `kadarMarginal`, dan `kadarEfektif`.
  3. **Penukar Mod** *(hanya dipaparkan bila `bilBulanUnik in 1..11`)*: `FilterChip` / segmented toggle antara **Unjuran 12 Bulan** dan **Sebenar (X/12 bln)**.
  4. **Kad Pecahan Pengiraan (8 Langkah)**:
     1. Jumlah Gaji Kasar *(label unjuran jika mod `UNJURAN`)*
     2. `(−)` Jumlah Pelepasan *(dengan sub-baris boleh lihat: Profil Peribadi, Resit & SOCSO, dan KWSP Auto jika `> 0`)*
     3. `(=)` **Pendapatan Bercukai**
     4. Cukai Kasar *(bahagian boleh kembang/`expandable` untuk melihat pecahan mengikut setiap tangga LHDN)*
     5. `(−)` Rebat Cukai *(pecahan: Rebat Individu RM400, Rebat Pasangan RM400, Zakat/Rebat)*
     6. `(=)` **Cukai Bersih Kena Bayar**
     7. `(−)` Jumlah PCB Dipotong
     8. `(=)` **Anggaran Pulangan / Baki Perlu Dibayar**
  5. **Kad Impak Maklumat Peribadi & Tip Penjimatan**:
     - Ringkasan profil aktif tahun ini (status kahwin, pasangan tiada pendapatan, bilangan anak, OKU).
     - Jumlah penjimatan cukai daripada profil (`penjimatanProfil`).
     - Tip kadar marginal (penjimatan bagi setiap RM100 resit baharu).
     - Butang **"Ubah Maklumat Peribadi"** → `KemaskiniProfil`. Apabila pengguna kembali, angka dikemas kini secara reaktif melalui `Flow`.
  6. **Nota Penafian Ringkas**: Nyatakan angka ialah anggaran rujukan berdasarkan jadual cukai individu bermastautin LHDN, bukan nasihat cukai rasmi.

### 3) Pratonton Langsung di `KemaskiniProfilScreen`
- Tambah kad ringkasan dinamik dalam `KemaskiniProfilScreen.kt` yang dikemas kini serta-merta setiap kali pengguna menukar pilihan (sebelum tekan **Simpan**):
  - Sentiasa papar **Jumlah Pelepasan Profil** beserta pecahan item aktif (Individu + Pasangan + Anak + OKU).
  - Jika tahun dipilih mempunyai slip gaji (`bilBulanUnik > 0`), papar juga **Anggaran Cukai & Penjimatan Profil** secara langsung menggunakan `KiraAnggaranCukaiUseCase`.
- Kemaskini subtitle suis OKU supaya memaparkan had mengikut `tahunDipilih` (`RM7,000` bagi ≥ 2025, `RM6,000` bagi ≤ 2024).

---

## 4. Pelan Seni Bina & Peta Fail untuk Ejen

### Modul `:core`
| Tindakan | Fail | Tanggungjawab |
| :--- | :--- | :--- |
| Baharu | `core/src/main/java/com/zaie/cufukaifai/core/domain/model/AnggaranCukai.kt` | Model domain: `ModPengiraanCukai`, `StatusBakiCukai`, `PecahanBanjaranCukai`, `AnggaranCukai`. |
| Baharu | `core/src/main/java/com/zaie/cufukaifai/core/domain/usecase/cukai/JadualCukaiLhdn.kt` | Sumber tunggal jadual kadar cukai progresif LHDN (YA 2023–2026), had rebat RM400 / RM35,000, had KWSP RM4,000, dan fungsi kiraan tulen (*pure functions*) untuk `cukaiKasar`, `pecahanBanjaran`, dan `kadarMarginal`. |
| Baharu | `core/src/main/java/com/zaie/cufukaifai/core/domain/usecase/cukai/KiraAnggaranCukaiUseCase.kt` | `@Factory` use case yang menggabungkan `RingkasanPelepasan`, `List<SlipGaji>`, `ProfilPengguna`, `tahun: Int`, dan `mod: ModPengiraanCukai?` (lalai `UNJURAN` jika `1..11` bulan) untuk menghasilkan `AnggaranCukai?` (`null` jika tiada slip). Sediakan fungsi tulen dalam `companion object` (`kira(...)`) supaya mudah diuji unit & digunakan semula untuk pratonton langsung di `KemaskiniProfilViewModel`. |
| Kemaskini | `core/src/main/java/com/zaie/cufukaifai/core/domain/usecase/pelepasan/PelepasanDinamikFactory.kt` | Tambah had OKU mengikut tahun (`hadOkuBagi(tahun: Int): Double` — `7000.0` bagi `>= 2025`, `6000.0` bagi `< 2025`) dan parameter pilihan `tahun: Int` pada `janaKategori` / `dapatkanKategori`. |
| Kemaskini | `core/src/main/java/com/zaie/cufukaifai/core/domain/usecase/pelepasan/DapatkanRingkasanPelepasanUseCase.kt` | Hantar `tahun` ke `PelepasanDinamikFactory.janaKategori(...)` jika tersedia (pastikan tanda tangan sedia ada kekal serasi atau kemaskini semua pemanggil termasuk `JanaEksportAuditUseCase`). |
| Kemaskini | `core/src/main/java/com/zaie/cufukaifai/core/domain/usecase/pelepasan/DapatkanButiranPelepasanUseCase.kt` | Hantar `tahun` ke `PelepasanDinamikFactory.dapatkanKategori(...)` jika perlu supaya had OKU konsisten antara Dashboard dan skrin Butiran Pelepasan. |

### Modul `:app`
| Tindakan | Fail | Tanggungjawab |
| :--- | :--- | :--- |
| Baharu | `app/src/main/java/com/zaie/cufukaifai/feature/dashboard/components/AnggaranCukaiCard.kt` | Kad ringkas Anggaran Cukai di Dashboard (mod ada slip & *empty state* 0 slip). |
| Baharu | `app/src/main/java/com/zaie/cufukaifai/feature/cukai/AnggaranCukaiViewModel.kt` | Urus `StateFlow<AnggaranCukaiUiState>`, pilihan `modPengiraan`, dan pemerhatian reaktif data `RingkasanPelepasan`, `SlipGaji`, dan `ProfilPengguna`. |
| Baharu | `app/src/main/java/com/zaie/cufukaifai/feature/cukai/AnggaranCukaiScreen.kt` | Skrin perincian penuh Material 3 Expressive. |
| Baharu | `app/src/main/java/com/zaie/cufukaifai/feature/cukai/components/...` | Pecahan komponen kecil (`HeroAnggaranCukaiCard`, `PecahanCukaiCard`, `ImpakProfilCard`, dll.) agar kod kekal *flat*. |
| Kemaskini | `app/src/main/java/com/zaie/cufukaifai/navigation/AppRoute.kt` | Tambah `data class AnggaranCukai(val tahunId: String, val tahun: Int) : CufukaifaiNavKey`. |
| Kemaskini | `app/src/main/java/com/zaie/cufukaifai/navigation/AppNavigation.kt` | Daftarkan `entry<AnggaranCukai>`. |
| Kemaskini | `app/src/main/java/com/zaie/cufukaifai/navigation/BottomNavHost.kt` | Sambung callback `onTapAnggaranCukai` dan `onMuatNaikSlip` daripada `DashboardScreen` (set `showNavBar = false`). |
| Kemaskini | `app/src/main/java/com/zaie/cufukaifai/feature/dashboard/DashboardViewModel.kt` | Tambah `anggaranCukai: AnggaranCukai?` dan `adaSlipGaji: Boolean` ke `DashboardUiState`, dikira reaktif bersama `dapatkanRingkasanPelepasanUseCase`. |
| Kemaskini | `app/src/main/java/com/zaie/cufukaifai/feature/dashboard/DashboardScreen.kt` | Papar `AnggaranCukaiCard` tepat di bawah `KesimpulanPelepasanCard`. |
| Kemaskini | `app/src/main/java/com/zaie/cufukaifai/feature/profil/KemaskiniProfilViewModel.kt` | Muat data ringkasan & slip gaji bagi `tahunDipilih` untuk kiraan pratonton langsung setiap kali `uiState.profil` berubah. |
| Kemaskini | `app/src/main/java/com/zaie/cufukaifai/feature/profil/KemaskiniProfilScreen.kt` | Papar kad pratonton impak langsung + kemaskini label had OKU mengikut `tahunDipilih`. |

### Dokumentasi
| Tindakan | Fail | Tanggungjawab |
| :--- | :--- | :--- |
| Baharu | `docs/adr/0005-anggaran-cukai-rujukan-dan-pulangan-pcb.md` | Merekodkan pindaan kepada ADR-0001 beserta pertimbangan penyelenggaraan & penafian rujukan. |

---

## 5. Kes Pinggiran (*Edge Cases*) & Perangkap Lazim

1. **0 slip gaji:** Return `null` daripada `KiraAnggaranCukaiUseCase.kira(...)`. Jangan bahagi dengan `0`.
2. **Multi-majikan dalam bulan sama:** Jika ada 2 slip untuk bulan 3 (Mac), `bilBulanUnik` dikira sebagai `1`, bukan `2`, manakala `gajiKasar`, `pcb`, dan `kwsp` tetap dijumlahkan kedua-duanya sebelum dibahagi `bilBulanUnik` dan didarab `12`.
3. **`gajiKasar == 0.0` (walaupun ada slip):** `kadarEfektif` mesti `0.0` (elak `NaN` / `Infinity`).
4. **`pendapatanBercukai == 0.0` dengan `pcbTahunan > 0.0`:** `cukaiKasar = 0.0`, `rebatIndividu = 0.0`, `cukaiBersih = 0.0`, `status = PULANGAN` (100% pulangan PCB).
5. **Sempadan Rebat RM400 (`35,000.00` vs `35,000.01`):**
   - `pendapatanBercukai == 35_000.0` → **layak** rebat RM400 (dan +RM400 pasangan jika memenuhi syarat).
   - `pendapatanBercukai == 35_000.01` → **tidak layak** rebat statutori (rebat zakat/fitrah masih terpakai).
6. **Jumlah Rebat > Cukai Kasar:** `cukaiBersih` dikekang kepada `0.0` (`coerceAtLeast(0.0)`), tidak boleh negatif.
7. **Elak kiraan berganda KWSP/EPF & kategori profil:**
   - Auto-KWSP hanya ditambah jika tiada kategori aktif dengan `kod.uppercase() in setOf("KWSP", "EPF")`.
   - `PelepasanDinamikFactory` sudah melangkau `INDIVIDU` / `PASANGAN` / `ANAK` / `OKU` jika wujud dalam `kodSediaAda`.
   - Semasa mengira `pelepasanProfil` dan `cukaiBersihAsas` (untuk `penjimatanProfil`), pastikan asas perbandingan tidak terbuang kategori non-profil secara tidak sengaja.
8. **Floating-point epsilon:** Gunakan ambang `0.005` untuk menentukan `StatusBakiCukai.SEIMBANG` supaya ralat pembundaran seperti `0.0000001` tidak memaparkan `"Pulangan RM0.00"`.
9. **Reaktiviti `Flow`:** Apabila pengguna mengubah profil di `KemaskiniProfil` dan menekan **Simpan** lalu kembali ke `AnggaranCukaiScreen` atau `DashboardScreen`, nilai mesti terus dikemas kini secara automatik melalui `Flow` tanpa perlu muat semula manual.
10. **Pengiraan `jumlahPelepasan` bagi `penjimatanProfil`:** Jika profil semasa ialah `BERKAHWIN + pasanganTiadaPendapatan + anak + OKU`, perbezaan antara `cukaiBersihAsas` dan `cukaiBersih` perlu mengira semula pelepasan dinamik dengan `ProfilPengguna()` **dan** mengekalkan nilai resit, SOCSO, Auto-KWSP, serta zakat yang sama.

---

## 6. Konvensyen Kod Wajib (`AGENTS.md`)

- **Arkitektur:** Feature-based MVVM (`feature/cukai/AnggaranCukaiScreen.kt`, `AnggaranCukaiViewModel.kt`, `components/`).
- **State Management:** `StateFlow` dengan explicit backing field (`field = MutableStateFlow(...)`) dan `collectAsStateWithLifecycle()`.
- **Event Callbacks:** Gunakan `onPress` (bukan `onClick`) untuk semua parameter callback klik dalam Composable baharu.
- **UI & Tema:** Material 3 Expressive (`CufukaifaiShapes`, `MaterialTheme.typography`, `MotionScheme.expressive()`, `AppTopBar`, `AppLinearWavyProgressIndicator`, `LoadingIndicator` untuk *full-screen loading*).
- **DI:** Koin Annotations (`@Factory` untuk use case, `@KoinViewModel` untuk ViewModel).
- **Penamaan:** Terma perniagaan dalam Bahasa Melayu (`AnggaranCukai`, `StatusBakiCukai`, `pendapatanBercukai`, `cukaiBersih`), terma teknikal dalam Bahasa Inggeris (`repository`, `viewModel`, `uiState`).
- **Kod *Flat*:** Utamakan *guard clauses* dan pecahkan komponen UI besar kepada bahagian kecil yang fokus.
- **Masa:** Gunakan `sekarang()` daripada utiliti projek jika memerlukan `Instant` semasa.

---

## 7. Kriteria Penerimaan & Pelan Pengujian

### Ujian Unit Wajib (`:core`)
1. **`JadualCukaiLhdnTest`**
   - Setiap sempadan banjaran (`0`, `5_000`, `5_001`, `20_000`, `35_000`, `35_001`, `50_000`, `70_000`, `100_000`, `400_000`, `600_000`, `2_000_000`, `2_500_000`).
   - Ketepatan `kadarMarginal` dan `pecahanBanjaran`.
2. **`KiraAnggaranCukaiUseCaseTest`**
   - `0` slip menghasilkan `null`.
   - `1..11` bulan unik: mod `UNJURAN` mendarab `gajiKasar`, `pcb`, dan `kwsp` ke 12 bulan manakala resit/SOCSO/profil kekal. Mod `SEBENAR` tidak mendarab.
   - Multi-majikan dalam bulan yang sama dikira sebagai 1 bulan unik.
   - `12` bulan unik guna jumlah sebenar.
   - Auto-KWSP ditambah (had RM4,000) apabila tiada kategori `KWSP`/`EPF`, dan `0.0` apabila kategori `KWSP` atau `EPF` sudah wujud.
   - Rebat individu RM400 & rebat pasangan RM400 diuji pada sempadan `35_000.0` vs `35_000.01`.
   - Zakat/rebat melebihi cukai kasar mengekang `cukaiBersih` pada `0.0`.
   - `StatusBakiCukai`: `PULANGAN`, `BAKI_BAYAR`, dan `SEIMBANG` (termasuk ambang `0.005`).
   - `penjimatanProfil` tepat untuk profil bujang (`0.0`), berkahwin pasangan tiada pendapatan (termasuk kesan rebat RM400), anak, dan OKU.
   - `gajiKasar == 0.0` tidak menghasilkan `NaN`.
3. **Kemaskini `PelepasanDinamikFactoryTest`**
   - Had OKU `RM6,000` untuk `tahun = 2024` dan `RM7,000` untuk `tahun = 2025` / `2026`.

### Arahan Pengesahan
```bash
./gradlew :core:testDebugUnitTest :app:compileDebugKotlin
```

> Sebelum menjalankan `git commit`, ejen **wajib** melalui semakan `ponytail-review` mengikut `.agents/rules/ponytail_commit.md`.

---

## 8. Di Luar Skop Fasa Ini

- Penapisan/sorok kategori pelepasan mengikut profil pengguna (Feature #2).
- Pecahan kategori anak IPT 18+, anak OKU, tuntutan 50%/100%, dan pasangan OKU (Feature #3).
- Segerak `ProfilPengguna` ke Supabase.
- Kemaskini format eksport PDF/CSV/ZIP dalam `JanaEksportAuditUseCase`.
