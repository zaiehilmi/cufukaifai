package io.zaie.cufukaifai.core.data.remote.ringkasanTahunan

import kotlinx.serialization.Serializable
import kotlin.time.Instant

@Deprecated("Jadual ringkasan_tahunan telah dibuang daripada Supabase.")
@Serializable
data class RingkasanTahunanDto(
    val tahun_id: String,
    val jumlah_pendapatan: Double = 0.00,
    val jumlah_pcb: Double = 0.00,
    val jumlah_pelepasan: Double = 0.00,
    val cukai_kena_bayar: Double = 0.00,
    val lebihan_bayaran: Double = 0.00,
    val dikira_pada: Instant
)
