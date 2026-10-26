# Penyimpanan Profil Pengguna Mengikut Tahun Taksiran

Bagi memastikan integriti data sejarah percukaian apabila pengguna menyemak atau menjana pakej audit
tahun-tahun terdahulu, kami memutuskan untuk menyimpan status profil pengguna (status perkahwinan,
bilangan anak, dan status OKU) secara berasingan mengikut setiap Tahun Taksiran (`tahun_id`), dan
bukannya sebagai satu profil global statik. Keputusan ini membolehkan perubahan kitaran hidup
sebenar (seperti perkahwinan atau pertambahan anak pada tahun tertentu) tidak merosakkan atau
mengubah rekod kelayakan pelepasan cukai bagi tahun taksiran sebelumnya.

## Considered Options

- **Profil Global Tunggal**: Menyimpan satu profil sahaja untuk keseluruhan aplikasi. Ditolak kerana
  mengubah profil untuk tahun 2024 akan secara tidak sengaja mengubah data sejarah pelepasan tahun
  2022/2023.
- **Profil Bersandarkan Tahun Taksiran (Dipilih)**: Menyimpan profil mengikut kunci `tahun_id`.
  Apabila tahun taksiran baru dibuka, sistem menyalin nilai terkini sebagai nilai lalai dan
  membenarkan kemas kini bebas bagi setiap tahun.
