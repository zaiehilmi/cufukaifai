package com.zaie.cufukaifai.core.domain.model

import com.zaie.cufukaifai.core.data.remote.enum.TahunStatus
import kotlinx.datetime.LocalDate
import kotlin.time.Instant

data class TahunTaksiran(
    val id: String,
    val tahun: Int,
    val tarikhMula: LocalDate,
    val tarikhAkhir: LocalDate,
    val tarikhExpire: LocalDate,
    val tarikhAkhirTuntutan: LocalDate? = null,
    val status: TahunStatus,
    val createdAt: Instant
)
