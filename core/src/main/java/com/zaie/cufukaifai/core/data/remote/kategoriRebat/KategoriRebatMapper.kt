package com.zaie.cufukaifai.core.data.remote.kategoriRebat

import com.zaie.cufukaifai.core.domain.model.KategoriRebat

fun KategoriRebatDto.toDomain(jumlahTerkumpul: Double = 0.0): KategoriRebat {
    return KategoriRebat(
        id = id.orEmpty(),
        tahunId = tahun_id,
        nama = nama,
        aktif = aktif,
        susunan = susunan,
        deskripsiRingkas = deskripsi_ringkas,
        jumlahTerkumpul = jumlahTerkumpul
    )
}

fun KategoriRebat.toDto(): KategoriRebatDto {
    return KategoriRebatDto(
        id = id.ifBlank { null },
        tahun_id = tahunId,
        nama = nama,
        aktif = aktif,
        susunan = susunan,
        deskripsi_ringkas = deskripsiRingkas
    )
}
