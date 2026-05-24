package io.zaie.cufukaifai.core.data.remote.pekerjaan

import io.zaie.cufukaifai.core.domain.model.Pekerjaan
import kotlin.time.Clock

fun PekerjaanDto.toDomain(): Pekerjaan {
    return Pekerjaan(
        id = id,
        tahunId = tahun_id,
        namaMajikan = nama_majikan,
        noPendaftaran = no_pendaftaran,
        tarikhMula = tarikh_mula,
        tarikhTamat = tarikh_tamat,
        createdAt = created_at
    )
}

fun Pekerjaan.toDto(): PekerjaanDto {
    return PekerjaanDto(
        id = id,
        tahun_id = tahunId,
        nama_majikan = namaMajikan,
        no_pendaftaran = noPendaftaran,
        tarikh_mula = tarikhMula,
        tarikh_tamat = tarikhTamat,
        created_at = createdAt ?: Clock.System.now()
    )
}
