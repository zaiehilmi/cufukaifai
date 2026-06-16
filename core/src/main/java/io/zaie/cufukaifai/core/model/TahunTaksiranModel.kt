package io.zaie.cufukaifai.core.model

import io.zaie.cufukaifai.core.domain.model.TahunTaksiran
import io.zaie.cufukaifai.core.util.bakiHari
import io.zaie.cufukaifai.core.util.keStringTarikh

data class TahunTaksiranModel(
    val id: String,
    val tahun: Int,
    val tarikhExpire: String,
    val hariSebelumDeadline: Int,
) {
    companion object {
        fun fromDomain(domain: TahunTaksiran) =
            TahunTaksiranModel(
                id = domain.id,
                tahun = domain.tahun,
                tarikhExpire = domain.tarikhExpire.keStringTarikh(),
                hariSebelumDeadline = domain.tarikhExpire.bakiHari()
            )
    }
}
