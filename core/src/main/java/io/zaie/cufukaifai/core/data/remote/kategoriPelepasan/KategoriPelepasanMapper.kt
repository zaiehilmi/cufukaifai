package io.zaie.cufukaifai.core.data.remote.kategoriPelepasan

import io.zaie.cufukaifai.core.domain.model.KategoriPelepasan


fun KategoriPelepasanDto.toDomain(): KategoriPelepasan {
    return KategoriPelepasan(
        id = id,
        tahunId = tahun_id,
        kod = kod,
        nama = nama,
        hadMaksimum = had_maksimum,
        aktif = aktif,
        isCustom = is_custom,
        susunan = susunan,
        deskripsiRingkas = deskripsi_ringkas,
        contohItem = contoh_item,
        createdAt = created_at
    )
}
