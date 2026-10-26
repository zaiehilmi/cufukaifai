# Cufukaifai

Aplikasi pengurusan percukaian peribadi Malaysia yang menumpukan kepada penyimpanan resit berstoran,
rekod slip gaji, serta penjejakan had pelepasan dan rebat cukai untuk persediaan e-Filing LHDN.

## Language

**Tahun Taksiran**:
Tempoh satu tahun kalendar percukaian di Malaysia (1 Januari sehingga 31 Disember) bagi tujuan
pelaporan dan pemfailan e-Filing LHDN. _Avoid_: Tahun Kewangan, Tax Year

**Pelepasan Cukai**:
Potongan statutori rasmi daripada jumlah pendapatan tahunan yang boleh dituntut berdasarkan
kelayakan profil individu atau perbelanjaan yang disokong resit. _Avoid_: Pengecualian, Diskaun
Cukai, Tax Deduction

**Rebat Cukai**:
Pengurangan amaun secara langsung ke atas jumlah cukai yang dikenakan (seperti Zakat dan Fitrah).
_Avoid_: Pengecualian Cukai, Potongan Cukai

**Auto-claim Pelepasan**:
Pelepasan cukai statutori yang layak secara automatik berdasarkan maklumat profil pengguna (cth:
Pelepasan Individu, Pasangan, Tanggungan Anak, OKU) atau caruman slip gaji (SOCSO) tanpa memerlukan
simpanan resit fizikal/manual. _Avoid_: Pelepasan Statik, Pelepasan Percuma

**Slip Gaji**:
Penyata pendapatan bulanan rasmi daripada majikan yang mengandungi perincian gaji kasar serta
potongan statutori berkanun (KWSP, SOCSO, PCB). _Avoid_: Penyata Gaji, Payslip, Baucar Gaji

**Resit**:
Dokumen bukti perbelanjaan atau bayaran bercetak/digital yang disimpan bersama metadata amaun,
vendor, dan tarikh bagi menyokong tuntutan pelepasan cukai. _Avoid_: Invois, Bil, Bukti Bayaran

**Profil Pengguna Tahunan**:
Snapshot maklumat peribadi pengguna (status perkahwinan, bilangan tanggungan anak, dan status OKU)
yang direkodkan khusus bagi sesuatu Tahun Taksiran untuk memastikan ketepatan sejarah pelepasan
cukai. _Avoid_: Profil Global, Tetapan Akaun

**Pelepasan Dinamik**:
Nilai pelepasan cukai statutori berasaskan maklumat profil pengguna (Individu, Pasangan, Tanggungan
Anak, OKU) yang dihitung secara langsung dalam domain `:core` tanpa menyimpan rekod pendua ke dalam
jadual pangkalan data Supabase. _Avoid_: Pelepasan Maya, Pelepasan Statik

**Pengekstrakan Imej ("Diambil dari gambar")**:
Proses membaca teks visual pada resit atau slip gaji secara automatik menggunakan teknologi
pemprosesan imej tempatan bagi mengisi borang tanpa penglibatan pelayan luaran. _Avoid_: Imbasan
OCR, Pengecaman AI, Auto-populate

**Pakej Audit e-Filing**:
Arkib digital yang mengandungi ringkasan tuntutan pelepasan (format PDF) berserta lampiran fail imej
resit yang disusun kemas mengikut kategori untuk tujuan pematuhan simpanan rekod 7 tahun LHDN.
_Avoid_: Eksport Data, Backup Fail
