package com.zaie.cufukaifai.core.data.remote.tahunTaksiran

import com.zaie.cufukaifai.core.data.remote.enum.TahunStatus
import com.zaie.cufukaifai.core.data.remote.enum.TahunStatusDto
import com.zaie.cufukaifai.core.domain.model.TahunTaksiran
import com.zaie.cufukaifai.core.util.sekarang

fun TahunTaksiranDto.toDomain(): TahunTaksiran {
    return TahunTaksiran(
        id = id ?: "",
        tahun = tahun,
        tarikhMula = tarikh_mula,
        tarikhAkhir = tarikh_akhir,
        tarikhExpire = tarikh_expire,
        tarikhAkhirTuntutan = tarikh_akhir_tuntutan,
        status = status.toDomain(),
        createdAt = created_at ?: sekarang(),
        deletedAt = deleted_at,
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
