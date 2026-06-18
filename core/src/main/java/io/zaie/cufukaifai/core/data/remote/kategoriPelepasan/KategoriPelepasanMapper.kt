package io.zaie.cufukaifai.core.data.remote.kategoriPelepasan

import io.zaie.cufukaifai.core.domain.model.KategoriPelepasan
import io.zaie.cufukaifai.core.util.sekarang


fun KategoriPelepasanDto.toDomain(): KategoriPelepasan {
    return KategoriPelepasan(
        id = id ?: "",
        tahunId = tahun_id,
        kod = kod,
        nama = nama,
        hadMaksimum = had_maksimum,
        aktif = aktif,
        isCustom = is_custom,
        isAutoClaim = is_auto_claim,
        susunan = susunan,
        deskripsiRingkas = deskripsi_ringkas,
        contohItem = contoh_item,
        createdAt = created_at ?: sekarang()
    )
}

fun KategoriPelepasan.toDto(): KategoriPelepasanDto {
    return KategoriPelepasanDto(
        id = if (id.isBlank()) null else id,
        tahun_id = tahunId,
        kod = kod,
        nama = nama,
        had_maksimum = hadMaksimum,
        aktif = aktif,
        is_custom = isCustom,
        is_auto_claim = isAutoClaim,
        susunan = susunan,
        deskripsi_ringkas = deskripsiRingkas,
        contoh_item = contohItem,
        created_at = null
    )
}
