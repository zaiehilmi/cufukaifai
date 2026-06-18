# Ringkasan Penambahan Alert Pengesahan & Transaksi Berbahaya

Saya telah menambah pelbagai lapisan pengesahan untuk memastikan tindakan yang boleh menyebabkan kehilangan data atau penguncian data dilakukan dengan sengaja oleh pengguna.

## Perubahan Utama

### 1. Pengesahan 2-Langkah (Double Confirmation) - Pemadaman Tahun
Memadam **Tahun Taksiran** adalah tindakan paling kritikal kerana ia memadamkan semua kategori dan resit berkaitan secara kekal.
- **Langkah 1**: Amaran tentang kesan "cascade" pemadaman.
- **Langkah 2**: Pengesahan muktamad dengan butang berwarna merah yang lebih menonjol.

### 2. Amaran Finalisasi Tahun
Tindakan **Finalisasi** akan mengunci kategori pelepasan.
- Ditambah dialog amaran yang mengandungi petak amaran (Surface) berwarna merah jambu/merah untuk menekankan bahawa data tidak boleh diubah selepas ini.

### 3. Pengesahan Pemadaman Rekod Individu
Dialog pengesahan ringkas telah ditambah pada skrin:
- **Butiran Resit**
- **Butiran Slip Gaji**
- **Kalendar & Notifikasi**

## Reka Bentuk (Material 3 Expressive)
Dialog yang digunakan mematuhi prinsip **Expressive** dengan `extraLarge shapes` dan penggunaan warna yang bermakna (primary untuk kunci, error untuk padam).

## Pengesahan Visual

````carousel
![Langkah 1 Padam Tahun](file:///Users/zaiehilmi/Documents/kotak_pasir/auzaie/cufukaifai_2/.artifacts/20260618-213426-19846ee2-c9a7-467f-96d7-3c2e27afbc12/delete_step_1.png)
<!-- slide -->
![Langkah 2 Padam Tahun](file:///Users/zaiehilmi/Documents/kotak_pasir/auzaie/cufukaifai_2/.artifacts/20260618-213426-19846ee2-c9a7-467f-96d7-3c2e27afbc12/delete_step_2.png)
<!-- slide -->
![Amaran Finalisasi](file:///Users/zaiehilmi/Documents/kotak_pasir/auzaie/cufukaifai_2/.artifacts/20260618-213426-19846ee2-c9a7-467f-96d7-3c2e27afbc12/finalize_dialog.png)
````
