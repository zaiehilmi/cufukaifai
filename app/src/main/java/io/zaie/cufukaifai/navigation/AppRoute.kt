package io.zaie.cufukaifai.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

// ── Routes ──
// Setiap destination implement NavKey + @Serializable
// Type-safe: argument terus letak dalam data class, bukan string route

@Serializable
sealed interface CufukaifaiNavKey : NavKey

@Serializable
data object Welcome : CufukaifaiNavKey

// fromOnboarding = true  → lepas onboarding selesai, terus ke Dashboard
// fromOnboarding = false → dari Welcome > Log Masuk, terus ke Dashboard
@Serializable
data class Login(val fromOnboarding: Boolean = false) : CufukaifaiNavKey

@Serializable
data object Onboarding : CufukaifaiNavKey

@Serializable
data class MuatnaikSlip(val fromOnboarding: Boolean = false) : CufukaifaiNavKey

@Serializable
data class MuatnaikSlipPreview(val fromOnboarding: Boolean = false) : CufukaifaiNavKey

@Serializable
data object Dashboard : CufukaifaiNavKey  // buat kemudian
