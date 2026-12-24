package com.zaie.cufukaifai.core.model

import com.zaie.cufukaifai.core.data.remote.enum.TahunStatus
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CreateTahunRequest(
    val tahun: Int,
    @SerialName("tarikh_mula") val tarikhMula: String,
    @SerialName("tarikh_akhir") val tarikhAkhir: String,
    @SerialName("tarikh_expire") val tarikhExpire: String,
    @SerialName("tarikh_akhir_tuntutan") val tarikhAkhirTuntutan: String? = null,
    val status: TahunStatus = TahunStatus.DRAFT,
)
