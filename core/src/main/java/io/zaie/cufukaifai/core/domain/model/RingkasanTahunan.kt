package io.zaie.cufukaifai.core.domain.model

import kotlin.time.Instant

@Deprecated("Jadual ringkasan_tahunan telah dibuang daripada Supabase.")
data class RingkasanTahunan(
    val tahunId: String,
    val jumlahPendapatan: Double,
    val jumlahPcb: Double,
    val jumlahPelepasan: Double,
    val cukaiKenaBayar: Double,
    val lebihanBayaran: Double,
    val dikiraPada: Instant
)
