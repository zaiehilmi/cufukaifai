## Table `tahun_taksiran`

### Columns

| Name                    | Type           | Constraints |
|-------------------------|----------------|-------------|
| `tarikh_akhir_tuntutan` | `date`         | Nullable    |
| `tahun`                 | `int4`         | Unique      |
| `tarikh_mula`           | `date`         |             |
| `tarikh_akhir`          | `date`         |             |
| `tarikh_expire`         | `date`         |             |
| `id`                    | `uuid`         | Primary     |
| `status`                | `tahun_status` |             |
| `created_at`            | `timestamptz`  | Nullable    |

## Table `pekerjaan`

### Columns

| Name             | Type          | Constraints |
|------------------|---------------|-------------|
| `tahun_id`       | `uuid`        |             |
| `nama_majikan`   | `text`        |             |
| `no_pendaftaran` | `text`        | Nullable    |
| `tarikh_mula`    | `date`        | Nullable    |
| `tarikh_tamat`   | `date`        | Nullable    |
| `id`             | `uuid`        | Primary     |
| `created_at`     | `timestamptz` | Nullable    |

## Table `slip_gaji`

### Columns

| Name           | Type          | Constraints |
|----------------|---------------|-------------|
| `pekerjaan_id` | `uuid`        |             |
| `bulan`        | `int4`        |             |
| `dokumen_url`  | `text`        | Nullable    |
| `id`           | `uuid`        | Primary     |
| `gaji_kasar`   | `numeric`     | Nullable    |
| `pcb`          | `numeric`     | Nullable    |
| `kwsp`         | `numeric`     | Nullable    |
| `socso`        | `numeric`     | Nullable    |
| `created_at`   | `timestamptz` | Nullable    |

## Table `kategori_pelepasan`

### Columns

| Name                | Type          | Constraints |
|---------------------|---------------|-------------|
| `is_auto_claim`     | `bool`        |             |
| `tahun_id`          | `uuid`        |             |
| `kod`               | `text`        |             |
| `nama`              | `text`        |             |
| `id`                | `uuid`        | Primary     |
| `had_maksimum`      | `numeric`     | Nullable    |
| `aktif`             | `bool`        | Nullable    |
| `is_custom`         | `bool`        | Nullable    |
| `susunan`           | `int4`        | Nullable    |
| `created_at`        | `timestamptz` | Nullable    |
| `deskripsi_ringkas` | `text`        | Nullable    |
| `contoh_item`       | `_text`       | Nullable    |

## Table `resit`

### Columns

| Name          | Type          | Constraints |
|---------------|---------------|-------------|
| `kategori_id` | `uuid`        |             |
| `tarikh`      | `date`        |             |
| `vendor`      | `text`        | Nullable    |
| `nota`        | `text`        | Nullable    |
| `gambar_url`  | `text`        | Nullable    |
| `id`          | `uuid`        | Primary     |
| `amaun`       | `numeric`     | Nullable    |
| `created_at`  | `timestamptz` | Nullable    |

## Table `ringkasan_tahunan`

### Columns

| Name                | Type          | Constraints |
|---------------------|---------------|-------------|
| `tahun_id`          | `uuid`        | Primary     |
| `jumlah_pendapatan` | `numeric`     | Nullable    |
| `jumlah_pcb`        | `numeric`     | Nullable    |
| `jumlah_pelepasan`  | `numeric`     | Nullable    |
| `cukai_kena_bayar`  | `numeric`     | Nullable    |
| `lebihan_bayaran`   | `numeric`     | Nullable    |
| `dikira_pada`       | `timestamptz` | Nullable    |

## Table `pemberitahuan`

### Columns

| Name                       | Type                  | Constraints |
|----------------------------|-----------------------|-------------|
| `tajuk`                    | `text`                |             |
| `sub_tajuk`                | `text`                | Nullable    |
| `kandungan`                | `text`                |             |
| `tarikh_mula`              | `date`                |             |
| `tarikh_akhir`             | `date`                |             |
| `id`                       | `uuid`                | Primary     |
| `jenis`                    | `jenis_pemberitahuan` |             |
| `created_at`               | `timestamptz`         |             |
| `hantar_notifikasi_sistem` | `bool`                |             |
