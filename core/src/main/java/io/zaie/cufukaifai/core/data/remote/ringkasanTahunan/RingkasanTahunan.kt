package io.zaie.cufukaifai.core.data.remote.ringkasanTahunan

import kotlin.time.Instant

data class RingkasanTahunan(
    val tahunId: String,
    val jumlahPendapatan: Double,
    val jumlahPcb: Double,
    val jumlahPelepasan: Double,
    val cukaiKenaBayar: Double,
    val lebihanBayaran: Double,
    val dikiraPada: Instant
)