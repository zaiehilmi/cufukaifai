package io.zaie.cufukaifai.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

// ── Routes ──
// Setiap destination implement NavKey + @Serializable
// Type-safe: argument terus letak dalam data class, bukan string route

@Serializable
sealed interface CufukaifaiNavKey : NavKey

@Serializable
data object Splash : CufukaifaiNavKey

@Serializable
data object Welcome : CufukaifaiNavKey

@Serializable
data class Login(val fromOnboarding: Boolean = false) : CufukaifaiNavKey

@Serializable
data object SuaiKenal : CufukaifaiNavKey

// fromOnboarding = true  → lepas preview, terus ke Login
// fromOnboarding = false → lepas preview, back ke Profile
@Serializable
data class MuatnaikSlip(
    val fromOnboarding: Boolean = false,
    val slipId: String? = null,
    val tahunId: String? = null
) : CufukaifaiNavKey

// SlipPreview perlu tahu sama ada dari onboarding atau profile
// supaya onSaveSuccess route ke tempat yang betul
@Serializable
data class MuatnaikSlipPreview(
    val fromOnboarding: Boolean = false,
    val isEdit: Boolean = false
) : CufukaifaiNavKey

@Serializable
data object BottomNavigationBar : CufukaifaiNavKey

@Deprecated("Gunakan BottomNavigationBar, skrin ini dikawal secara dalaman di BottomNavHost")
@Serializable
data object Dashboard : CufukaifaiNavKey

@Deprecated("Gunakan BottomNavigationBar, skrin ini dikawal secara dalaman di BottomNavHost")
@Serializable
data object Profil : CufukaifaiNavKey

@Serializable
data object KemaskiniProfil : CufukaifaiNavKey

@Serializable
data object SenaraiSlip : CufukaifaiNavKey

@Serializable
data class ButiranSlip(val slipId: String) : CufukaifaiNavKey

@Serializable
data object SenaraiPekerjaan : CufukaifaiNavKey

@Serializable
data class TambahPekerjaan(
    val tahunId: String,
    val pekerjaanId: String? = null
) : CufukaifaiNavKey

@Serializable
data object SenaraiResit : CufukaifaiNavKey

@Serializable
data class ButiranResit(val resitId: String) : CufukaifaiNavKey

@Serializable
data class DokumenPreview(
    val url: String,
    val title: String,
    val mimeType: String? = null
) : CufukaifaiNavKey

@Deprecated("Gunakan BottomNavigationBar, skrin ini dikawal secara dalaman di BottomNavHost")
@Serializable
data object Pelepasan : CufukaifaiNavKey

@Serializable
data class ButiranPelepasan(val kategoriId: String) : CufukaifaiNavKey

@Serializable
data class ButiranRebat(val rebatId: String) : CufukaifaiNavKey

@Serializable
data class TambahResit(
    val kategoriId: String? = null,
    val resitId: String? = null,
    val isRebat: Boolean = false
) : CufukaifaiNavKey

@Serializable
data object Tetapan : CufukaifaiNavKey

@Serializable
data object SupabaseSetting : CufukaifaiNavKey

@Serializable
data object EksportRekod : CufukaifaiNavKey

@Serializable
data object Admin : CufukaifaiNavKey

@Serializable
data object UrusTahun : CufukaifaiNavKey

@Serializable
data object UrusKategori : CufukaifaiNavKey

@Serializable
data object SenaraiAcara : CufukaifaiNavKey

@Serializable
data class ButiranAcara(val notifikasiId: String) : CufukaifaiNavKey

@Serializable
data class TambahAcara(val notifikasiId: String? = null) : CufukaifaiNavKey
