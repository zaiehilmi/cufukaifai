package io.zaie.cufukaifai.core.data.remote.tahunTaksiran

import io.zaie.cufukaifai.core.data.remote.enum.TahunStatus
import io.zaie.cufukaifai.core.data.remote.enum.TahunStatusDto
import io.zaie.cufukaifai.core.domain.model.TahunTaksiran

import kotlin.time.Clock

fun TahunTaksiranDto.toDomain(): TahunTaksiran {
    return TahunTaksiran(
        id = id ?: "",
        tahun = tahun,
        tarikhMula = tarikh_mula,
        tarikhAkhir = tarikh_akhir,
        tarikhExpire = tarikh_expire,
        tarikhAkhirTuntutan = tarikh_akhir_tuntutan,
        status = status.toDomain(),
        createdAt = created_at ?: Clock.System.now()
    )
}

fun TahunStatusDto.toDomain(): TahunStatus {
    return when (this) {
        TahunStatusDto.DRAFT -> TahunStatus.DRAFT
        TahunStatusDto.FINALIZED -> TahunStatus.FINALIZED
        TahunStatusDto.ARCHIVED -> TahunStatus.ARCHIVED
    }
}

fun TahunStatus.toDto(): TahunStatusDto {
    return when (this) {
        TahunStatus.DRAFT -> TahunStatusDto.DRAFT
        TahunStatus.FINALIZED -> TahunStatusDto.FINALIZED
        TahunStatus.ARCHIVED -> TahunStatusDto.ARCHIVED
    }
}
