package io.zaie.cufukaifai.feature.suaikenal.model


data class UserProfile(
    val maritalStatus: MaritalStatus = MaritalStatus.SINGLE,
    val childCount: Int = 0,
    val isOku: Boolean = false,
    val hasSalarySlip: Boolean = false,
)

enum class MaritalStatus {
    SINGLE,
    MARRIED,
}