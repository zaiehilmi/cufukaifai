package com.zaie.cufukaifai.core.data.remote.enum

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
enum class TahunStatusDto {
    @SerialName("draft")
    DRAFT,

    @SerialName("finalized")
    FINALIZED,

    @SerialName("archived")
    ARCHIVED
}
