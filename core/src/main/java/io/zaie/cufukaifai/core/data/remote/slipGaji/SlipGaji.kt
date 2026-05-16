package io.zaie.cufukaifai.core.data.remote.slipGaji

import kotlin.time.Instant


data class SlipGaji(
    val id: String,
    val pekerjaanId: String,
    val bulan: Int,
    val gajiKasar: Double,
    val pcb: Double,
    val kwsp: Double,
    val socso: Double,
    val dokumenUrl: String? = null,
    val createdAt: Instant
)