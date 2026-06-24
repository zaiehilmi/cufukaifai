package io.zaie.cufukaifai.core.data.remote.resit

import io.zaie.cufukaifai.core.domain.model.Resit
import io.zaie.cufukaifai.core.util.sekarang

fun ResitDto.toDomain(): Resit {
    return Resit(
        id = id ?: "",
        kategoriId = kategori_id,
        rebatId = kategori_rebat_id,
        tarikh = tarikh,
        amaun = amaun,
        vendor = vendor,
        nota = nota,
        gambarUrl = gambar_url,
        createdAt = created_at ?: sekarang()
    )
}

fun Resit.toDto(): ResitDto {
    return ResitDto(
        id = id.ifBlank { null },
        kategori_id = kategoriId,
        kategori_rebat_id = rebatId,
        tarikh = tarikh,
        amaun = amaun,
        vendor = vendor,
        nota = nota,
        gambar_url = gambarUrl,
        created_at = null
    )
}
