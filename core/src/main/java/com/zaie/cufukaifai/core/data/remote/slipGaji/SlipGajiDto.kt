package com.zaie.cufukaifai.core.data.remote.slipGaji

import kotlinx.serialization.Serializable
import kotlin.time.Instant

@Serializable
data class SlipGajiDto(
    val id: String? = null,
    val tahun_id: String,
    val pekerjaan_id: String,
    val bulan: Int,
    val gaji_kasar: Double = 0.00,
    val pcb: Double = 0.00,
    val kwsp: Double = 0.00,
    val socso: Double = 0.00,
    val dokumen_url: String? = null,
    val created_at: Instant? = null
)
