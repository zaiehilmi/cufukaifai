# Pengiraan Pelepasan Profil Statutori Secara Dinamik dalam Domain

Bagi pelepasan cukai yang bergantung secara langsung kepada latar belakang peribadi (pelepasan asas
individu RM9,000, pasangan tanpa pendapatan RM4,000, tanggungan anak RM2,000 setiap seorang, dan
status OKU RM6,000), kami memutuskan untuk mengira dan menggabungkan nilai-nilai ini secara dinamik
dalam lapisan domain (`:core`) berpandukan profil pengguna di DataStore tempatan, berbanding menjana
rekod baris fizikal ke dalam jadual `kategori_pelepasan` di Supabase. Pendekatan ini mengelakkan
percanggahan data (out-of-sync) apabila profil dikemas kini pada bila-bila masa serta memastikan
skema pangkalan data kekal bersih daripada rekod pendua bagi setiap tahun taksiran.

## Considered Options

- **Cipta Baris Fizikal di Supabase**: Menghasilkan rekod individu/anak/pasangan ke dalam jadual
  `kategori_pelepasan` untuk setiap tahun taksiran. Ditolak kerana sukar disegerakkan apabila profil
  pengguna berubah (cth: anak baru lahir atau status perkahwinan bertukar).
- **Pengiraan Dinamik Berasaskan Profil di `:core` (Dipilih)**: Menjadikan profil pengguna sumber
  kebenaran tunggal (single source of truth), di mana pelepasan statutori relevan disuntik ke dalam
  ringkasan pelepasan secara automatik semasa pengiraan agregat.
