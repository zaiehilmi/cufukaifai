package com.zaie.cufukaifai.core.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class StatusPerkahwinan {
    BUJANG,
    BERKAHWIN,
}

@Serializable
data class ProfilPengguna(
    val statusPerkahwinan: StatusPerkahwinan = StatusPerkahwinan.BUJANG,
    val pasanganTiadaPendapatan: Boolean = false,
    val bilanganAnak: Int = 0,
    val isOku: Boolean = false,
)
