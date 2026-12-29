package com.zaie.cufukaifai.core.model

import com.zaie.cufukaifai.core.data.remote.enum.TahunStatus
import com.zaie.cufukaifai.core.domain.model.TahunTaksiran
import com.zaie.cufukaifai.core.domain.model.belumBermula
import com.zaie.cufukaifai.core.util.bakiHari
import com.zaie.cufukaifai.core.util.keStringTarikh
import com.zaie.cufukaifai.core.util.tarikhHariIni
import kotlinx.datetime.LocalDate

data class TahunTaksiranModel(
    val id: String,
    val tahun: Int,
    val tarikhExpire: String,
    val hariSebelumDeadline: Int,
    val belumBermula: Boolean = false,
    val status: TahunStatus = TahunStatus.DRAFT,
) {
    companion object {
        fun fromDomain(domain: TahunTaksiran, hariIni: LocalDate = tarikhHariIni()) =
            TahunTaksiranModel(
                id = domain.id,
                tahun = domain.tahun,
                tarikhExpire = domain.tarikhExpire.keStringTarikh(),
                hariSebelumDeadline = domain.tarikhExpire.bakiHari(),
                belumBermula = domain.belumBermula(hariIni),
                status = domain.status,
            )
    }
}
