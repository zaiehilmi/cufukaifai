package io.zaie.cufukaifai.core.data.remote.tahunTaksiran

import io.zaie.cufukaifai.core.data.remote.enum.TahunStatus
import kotlinx.datetime.LocalDate
import kotlin.time.Instant

data class TahunTaksiran(
    val id: String,
    val tahun: Int,
    val tarikhMula: LocalDate,
    val tarikhAkhir: LocalDate,
    val tarikhExpire: LocalDate,
    val status: TahunStatus,
    val createdAt: Instant
)