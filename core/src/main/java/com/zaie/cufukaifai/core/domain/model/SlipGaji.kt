package com.zaie.cufukaifai.core.domain.model

import kotlin.time.Instant

data class SlipGaji(
    val id: String,
    val tahunId: String,
    val pekerjaanId: String,
    val bulan: Int,
    val gajiKasar: Double,
    val pcb: Double,
    val kwsp: Double,
    val socso: Double,
    val dokumenUrl: String? = null,
    val createdAt: Instant
) {
    /**
     * Mengambil nilai caruman berdasarkan kod kategori pelepasan.
     */
    fun nilai(bagiKod: String): Double {
        return when (bagiKod.uppercase()) {
            "SOCSO" -> socso
            "KWSP" -> kwsp
            "PCB" -> pcb
            "GAJI_KASAR" -> gajiKasar
            else -> 0.0
        }
    }
}

fun List<SlipGaji>.jumlahTerkumpul(bagiKategori: String): Double {
    return this.sumOf { it.nilai(bagiKod = bagiKategori) }
}
