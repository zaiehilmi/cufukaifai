package com.zaie.cufukaifai.core.data.remote.pekerjaan

import com.zaie.cufukaifai.core.domain.model.Pekerjaan
import com.zaie.cufukaifai.core.util.sekarang

fun PekerjaanDto.toDomain(): Pekerjaan {
    return Pekerjaan(
        id = id ?: "",
        tahunId = tahun_id,
        namaMajikan = nama_majikan,
        noPendaftaran = no_pendaftaran,
        tarikhMula = tarikh_mula,
        tarikhTamat = tarikh_tamat,
        createdAt = created_at ?: sekarang()
    )
}

fun Pekerjaan.toDto(): PekerjaanDto {
    return PekerjaanDto(
        id = id.ifBlank { null },
        tahun_id = tahunId,
        nama_majikan = namaMajikan,
        no_pendaftaran = noPendaftaran,
        tarikh_mula = tarikhMula,
        tarikh_tamat = tarikhTamat,
        created_at = null // Let DB handle created_at on insert
    )
}
