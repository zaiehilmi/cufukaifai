package io.zaie.cufukaifai.core.data.remote.kategoriPengecualian

import io.zaie.cufukaifai.core.domain.model.KategoriPengecualian

fun KategoriPengecualianDto.toDomain(jumlahTerkumpul: Double = 0.0): KategoriPengecualian {
    return KategoriPengecualian(
        id = id.orEmpty(),
        tahunId = tahun_id,
        nama = nama,
        aktif = aktif,
        susunan = susunan,
        deskripsiRingkas = deskripsi_ringkas,
        jumlahTerkumpul = jumlahTerkumpul
    )
}

fun KategoriPengecualian.toDto(): KategoriPengecualianDto {
    return KategoriPengecualianDto(
        id = id.ifBlank { null },
        tahun_id = tahunId,
        nama = nama,
        aktif = aktif,
        susunan = susunan,
        deskripsi_ringkas = deskripsiRingkas
    )
}
