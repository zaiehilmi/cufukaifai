package com.zaie.cufukaifai.core.domain.usecase.cukai

import com.zaie.cufukaifai.core.domain.model.ModPengiraanCukai
import com.zaie.cufukaifai.core.domain.model.ProfilPengguna
import com.zaie.cufukaifai.core.domain.model.PuncaSemakanPcb
import com.zaie.cufukaifai.core.domain.model.SemakanPcb
import com.zaie.cufukaifai.core.domain.model.StatusPerkahwinan
import com.zaie.cufukaifai.core.domain.model.StatusSemakanPcb
import kotlin.math.abs

object KiraSemakanPcb {
    const val AMBANG_BEZA_TAHUNAN_MIN = 600.0
    const val AMBANG_NISBAH_MIN = 0.25

    fun kira(
        modAktif: ModPengiraanCukai,
        bilBulanSlipUnik: Int,
        pcbTahunan: Double,
        cukaiBersih: Double,
        pelepasanResitDanSocso: Double,
        rebatZakatDanLain: Double,
        profil: ProfilPengguna,
    ): SemakanPcb? {
        if (bilBulanSlipUnik <= 0) return null
        if (modAktif == ModPengiraanCukai.SEBENAR && bilBulanSlipUnik < 12) return null

        val adalahUnjuran = modAktif == ModPengiraanCukai.UNJURAN && bilBulanSlipUnik in 1..11
        val bezaTahunan = pcbTahunan - cukaiBersih
        val absBeza = abs(bezaTahunan)
        val nisbah = when {
            cukaiBersih > 0.0 -> absBeza / cukaiBersih
            pcbTahunan > 0.0 -> 1.0
            else -> 0.0
        }
        val ketara = absBeza >= AMBANG_BEZA_TAHUNAN_MIN && (cukaiBersih == 0.0 || nisbah >= AMBANG_NISBAH_MIN)

        val status = when {
            ketara && bezaTahunan > 0.0 -> StatusSemakanPcb.TERLEBIH_POTONG
            ketara && bezaTahunan < 0.0 -> StatusSemakanPcb.TERKURANG_POTONG
            else -> StatusSemakanPcb.SELARAS
        }

        val punca = when (status) {
            StatusSemakanPcb.TERLEBIH_POTONG -> when {
                cukaiBersih == 0.0 -> PuncaSemakanPcb.CUKAI_SIFAR_PCB_MASIH_DIPOTONG
                profil.statusPerkahwinan == StatusPerkahwinan.BERKAHWIN ||
                    profil.bilanganAnak > 0 ||
                    profil.isOku -> PuncaSemakanPcb.PROFIL_KELUARGA_OKU_BELUM_KEMASKINI
                else -> PuncaSemakanPcb.PELEPASAN_ATAU_ZAKAT_TP1
            }

            StatusSemakanPcb.TERKURANG_POTONG -> PuncaSemakanPcb.PCB_KURANG_DARIPADA_ANGGARAN
            StatusSemakanPcb.SELARAS -> null
        }

        return SemakanPcb(
            status = status,
            pcbBulananPurata = pcbTahunan / 12.0,
            cukaiBulananAnggaran = cukaiBersih / 12.0,
            bezaBulanan = bezaTahunan / 12.0,
            bezaTahunan = bezaTahunan,
            punca = punca,
            bilBulanRujukan = bilBulanSlipUnik,
            adalahUnjuran = adalahUnjuran,
        )
    }
}
