# Cufukaifai - Panduan Ejen AI

Dokumen ini menyediakan konteks teknikal dan hala tuju reka bentuk untuk ejen AI yang bekerja dalam
projek Cufukaifai.

## 🚀 Ringkasan Projek

Cufukaifai adalah aplikasi pengurusan cukai (Tax Management) yang membolehkan pengguna menguruskan *
*Tahun Taksiran**, **Kategori Pelepasan**, resit, dan slip gaji bagi memudahkan urusan pengiraan
cukai pendapatan (khususnya konteks Malaysia).

## 🛠️ Timbunan Teknologi (Tech Stack)

- **Bahasa:** Kotlin (100%)
- **UI Framework:** Jetpack Compose dengan **Navigation3**.
- **Reka Bentuk:** **Material 3 Expressive**.
- **Backend-as-a-Service:** Supabase (Postgrest, Storage, Functions).
- **Dependency Injection:** Koin (Koin Annotations & Compose).
- **Asynchronous:** Kotlin Coroutines & Flow.
- **Arkitek:** Multi-module (`:app` & `:core`) dengan pendekatan **Feature-based MVVM** (setiap
  skrin mempunyai folder sendiri yang mengandungi Screen, ViewModel, dan sub-folder components jika
  perlu).

## 🎨 Hala Tuju Reka Bentuk: Material 3 Expressive

Projek ini secara khusus menggunakan prinsip **Material 3 Expressive** untuk memberikan identiti
visual yang unik dan interaksi yang lebih hidup.

### Prinsip Utama:

1. **Shapes yang Dramatik:**
    - Guna `CufukaifaiShapes` yang mempunyai variasi `corner size` yang ketara (cth: `extraLarge`
      untuk FAB dan Card utama).
    - Elakkan bentuk yang terlalu kaku atau flat kecuali untuk elemen kecil seperti Chips.
2. **Typography Berkarakter:**
    - Menggunakan font yang bold dan mempunyai personaliti (disetup dalam `Type.kt`).
    - Gunakan `MaterialTheme.typography` secara konsisten.
3. **Motion Scheme Expressive:**
    - Tema dihubungkan dengan `MotionScheme.expressive()`.
    - Gunakan komponen yang menyokong gerakan dinamik seperti `LinearWavyProgressIndicator`.
4. **Komponen Khas:**
    - `AppLinearWavyProgressIndicator`: Gunakan ini untuk semua status loading di bahagian atas
      skrin atau dalam card untuk kesan 'wavy'.
    - `AppTopBar`: Komponen top bar seragam.
    - `LoadingIndicator`: Gunakan M3.5 `LoadingIndicator` untuk keadaan *full-screen*.
5. **Penciptaan Fungsi:**
    - Kalau ada buat fungsi baharu, buat gaya bercerita yang diterapkan oleh bahasa pemrograman
      Swift.
    - Jika boleh sahaja, tak semua fungsi sesuai buat macam tu.
    - Contoh: `isData(inBytes: ByteArray, isMoreThanMb: Int = 1)`

## 📂 Struktur Projek

- **`:app`**: Mengandungi UI logic, Screen, ViewModel, dan Navigation.
    - `feature/`: Folder mengikut modul fungsi (cth: `dashboard`, `tetapan`).
    - `ui/theme/`: Definisi warna, bentuk, dan tipografi Expressive.
- **`:core`**: Logik perniagaan dan data.
    - `data/remote/`: Implementasi Supabase Client dan Repository.
    - `domain/model/`: Data model dan Business rules.

## 🏷️ Tatacara Pengurusan Versi (Tagging)

Projek ini menggunakan Git Tags untuk mencetuskan binaan (build) automatik di GitHub Actions.

### Format Tag:

`v[versionName]([versionCode])`

### Contoh:

- `v1.0.0(1)`
- `v1.2.43(15)`

### Cara Pantas (Gunakan Skrip):

Anda boleh menggunakan skrip `tag.sh` yang disediakan:

```bash
./tag.sh 1.0.43 1
```

Skrip ini akan secara automatik membuat tag dan melakukan `git push` untuk anda.

1. **State Management:** Gunakan `StateFlow` dalam ViewModel dengan **explicit backing field** (
   `-Xexplicit-backing-fields`) dan `collectAsStateWithLifecycle()` dalam Composable.
   Contoh:
   ```kotlin
   val uiState: StateFlow<MyUiState>
       field = MutableStateFlow(MyUiState())
   ```
2. **Naming Convention:** Gunakan Bahasa Melayu untuk terma perniagaan (cth: `TahunTaksiran`,
   `KategoriPelepasan`) tetapi kekalkan Bahasa Inggeris untuk terma teknikal (cth: `repository`,
   `viewModel`).
3. **Event Callbacks:** Gunakan `onPress` berbanding `onClick` untuk semua parameter callback klik
   dalam Composable (cth: `onPress: () -> Unit`).
4. **Supabase:** Gunakan `SupabaseClientManager.safeCall` untuk semua panggilan API bagi memastikan
   pengendalian ralat yang seragam.
5. **Navigation:** Menggunakan **Navigation3**. Pastikan setiap route didefinisikan dalam
   `AppRoute`.
6. **Flat Code & Minimal Nesting:** Utamakan penulisan kod yang "flat" dan kurangkan penggunaan "
   nested blocks" yang dalam. Gunakan "guard clauses" atau pecahkan komponen besar kepada bahagian
   kecil yang lebih fokus untuk meningkatkan kebolehbacaan.
7. **Clock:** Gunakan dari `kotlin.time.Clock` bila nak panggil `Clock.System.now()` tapi gunakan
   `sekarang()`
8. **Destructuring (Kotlin 2.5+):** Gunakan kurungan segi empat (`[...]`) untuk *position-based
   destructuring* (`Pair`, `Triple`, `Map.Entry`, koleksi) — jangan guna kurungan bulat `(...)`
   yang mencetuskan amaran *"Position-based destructuring should use square brackets"*.
   Contoh:
   ```kotlin
   val [nama, amaun] = pair
   senarai.forEach { [kunci, nilai] -> ... }
   for ([kunci, nilai] in peta) { ... }
   ```
   Gunakan kurungan bulat dengan `val`/`var` di dalam hanya untuk *name-based destructuring*
   mengikut nama properti (cth: `(val nama, val amaun) = objek`).

## 🤖 Arahan untuk AI

- Gunakan struktur **Feature-based MVVM**. Setiap skrin baru mestilah berada dalam foldernya
  sendiri (cth: `feature/profil/senaraiSlip/`) yang mengandungi `SenaraiSlipScreen.kt` dan
  `SenaraiSlipViewModel.kt`.
- Pastikan setiap skrin baru yang dibina mematuhi tema **Expressive**.
- Gunakan `ExtendedFloatingActionButton` berbanding FAB biasa jika ada ruang.
- Gunakan `Wavy` progress indicator untuk menunjukkan aktiviti rangkaian.
- Sentiasa rujuk `:core` untuk model data sebelum membuat perubahan UI.
- **Penyetempatan (Localization) & KMP-Ready:**
  - Utamakan **Bahasa Melayu** dalam `app/src/main/res/values/strings.xml` sebagai bahasa utama.
    Terjemahan **Bahasa Inggeris** (`values-en/strings.xml`) bersifat *best effort* sahaja.
  - Jangan *hardcode* teks menghadap pengguna dalam fail Kotlin — sentiasa letakkan dalam
    `strings.xml` dan panggil melalui `R.string.kunci()` (`ui/Extensions.kt`) atau `UiText`
    (`ui/UiText.kt` / `ui/DomainTextMapper.kt`).
  - Pastikan `strings.xml` serasi dengan Compose Multiplatform Resources: guna placeholder berindeks
    (`%1$s`, `%1$d`) dan elak sintaks Android-only seperti `<xliff:g>` atau `formatted="false"`.
  - Kekalkan `:core` bebas daripada `R.string` dan `Context` (pulangkan subjenis bertip
    `DataError` / enum Kotlin tulen dan petakan ke `UiText` di `:app`).
- **Compose Preview untuk setiap UI:** Setiap skrin atau komponen UI yang dibina mestilah
  disertakan dengan `@Preview` (dibalut dengan `CufukaifaiTheme`) yang merangkumi pelbagai
  keadaan (*cases*) yang relevan dengan UI tersebut — contohnya keadaan normal/ada data, kosong
  (*empty*), *loading*, ralat (*error*), variasi status/data, serta mod *Light* & *Dark* (atau
  saiz skrin kecil jika relevan). Pisahkan kandungan UI daripada `ViewModel` (*stateless content
  composable*) supaya skrin mudah dipratonton.
- **Nota Keluaran & Mesej Komit (Berfokus Pengguna):** Nota keluaran dijana automatik daripada
  mesej komit oleh `.github/scripts/jana_nota_keluaran.py` (dan apabila menulis nota keluaran
  secara manual). Perubahan dalaman yang pengguna akhir tidak nampak atau tidak perlu tahu —
  seperti penambahan `@Preview` Compose, ujian unit, dokumentasi, skrip CI/build, atau kerja
  pembangunan dalaman — **tidak perlu ditulis dalam nota keluaran**. Gunakan jenis komit yang
  dikecualikan (`docs:`, `test:`, `ci:`, `chore(dev):`, `chore(preview):`, `chore(internal):`,
  atau `chore(apm):`) dan jangan gunakan `feat:`/`fix:` untuk perkara pembangun sahaja. Bagi
  perubahan yang menghadap pengguna (`feat:`, `fix:`, `perf:`), tulis mesej yang ringkas dan
  mudah difahami pengguna.
- **Pengendalian Papan Kekunci (IME) pada Borang:**
  - Kekalkan `android:windowSoftInputMode="adjustResize"` pada `MainActivity` bersama
    `enableEdgeToEdge()`.
  - Untuk skrin borang di dalam `Scaffold`, guna `Column` dengan
    `verticalScroll(rememberScrollState())` (elakkan `LazyColumn` bagi borang statik). Letakkan
    `.imeViewportPadding()` **sebelum** `.verticalScroll(...)`, dan letakkan padding atas & bawah
    (`top = innerPadding.calculateTopPadding() + ...`, `bottom = innerPadding.calculateBottomPadding()
    + 24.dp`) **selepas** `.verticalScroll(...)` supaya kandungan boleh skrol lancar di belakang
    `AppTopBar` lutsinar serta papan kekunci tetap mengecutkan viewport dengan tepat.
  - Untuk borang dalam `ModalBottomSheet`, letakkan `.imePadding()` **sebelum**
    `.verticalScroll(rememberScrollState())` dan padding bawah **selepas** `.verticalScroll(...)`.
  - Pasangkan `.autoScrollOnImeFocus()` (daripada `ui/theme/ModifierExt.kt`) pada setiap
    `OutlinedTextField` / `TextField` / komponen input (termasuk `AppAmountField`) supaya medan
    yang difokuskan sentiasa auto-skrol di atas papan kekunci mengikut perubahan
    `WindowInsets.ime` dan saiz komponen tanpa `delay(...)` tetap.
- **AppTopBar Seragam (`transparentOnScroll = true`):**
  - `AppTopBar` menggunakan `transparentOnScroll = true` secara lalai (bar kekal lutsinar dengan
    butang pil terapung semasa skrol). Pastikan setiap skrin yang menggunakan `AppTopBar` memasang
    `val topAppBarScrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()`, meletakkan
    `.nestedScroll(topAppBarScrollBehavior.nestedScrollConnection)` pada `Scaffold`, menghantar
    `scrollBehavior = topAppBarScrollBehavior` ke `AppTopBar`, dan meletakkan
    `innerPadding.calculateTopPadding()` di dalam padding skrol (`contentPadding` / selepas
    `.verticalScroll(...)`). Tetapkan `transparentOnScroll = false` hanya untuk dialog bukan skrol.
- **Tatacara Pantas `build release`:** Apabila pengguna meminta `build release` (atau keluaran
  baharu):
  1. Semak perubahan tertunda (lalui `ponytail-review` jika ada perubahan belum dikomit) dan
     jalankan `./gradlew testDebugUnitTest` supaya binaan CI terjamin lulus.
  2. Commit secara berperingkat & `git push origin main` bagi sebarang perubahan tertunda
     (jangan stage folder cache seperti `.kotlin/` atau `.github/scripts/__pycache__/`).
  3. Tentukan versi semantik seterusnya berdasarkan tag `v*` terkini dan komit sejak tag
     tersebut (naik minor jika ada `feat:`, naik patch jika `fix:` sahaja), sahkan tag belum
     wujud, kemudian jalankan `./tag.sh <versionName> <versionCode>`.
  4. Jana pratonton nota keluaran menggunakan
     `python3 .github/scripts/jana_nota_keluaran.py "<tag>"` dan sertakan isi nota keluaran
     tersebut dalam jawapan akhir bersama ringkasan komit, tag, dan status workflow GitHub
     Actions **Binaan Android**.
