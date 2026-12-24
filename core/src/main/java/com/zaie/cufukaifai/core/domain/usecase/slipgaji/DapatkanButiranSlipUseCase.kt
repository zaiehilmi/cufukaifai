package com.zaie.cufukaifai.core.domain.usecase.slipgaji

import com.zaie.cufukaifai.core.domain.model.Pekerjaan
import com.zaie.cufukaifai.core.domain.model.SlipGaji
import com.zaie.cufukaifai.core.domain.model.TahunTaksiran
import com.zaie.cufukaifai.core.domain.model.utils.Resource
import com.zaie.cufukaifai.core.domain.repository.PekerjaanRepository
import com.zaie.cufukaifai.core.domain.repository.SlipGajiRepository
import com.zaie.cufukaifai.core.domain.repository.TahunTaksiranRepository
import kotlinx.coroutines.flow.filterNot
import kotlinx.coroutines.flow.first
import org.koin.core.annotation.Factory

data class ButiranSlipData(
    val slip: SlipGaji,
    val pekerjaan: Pekerjaan,
    val tahun: TahunTaksiran
)

@Factory
class DapatkanButiranSlipUseCase(
    private val slipRepo: SlipGajiRepository,
    private val pekerjaanRepo: PekerjaanRepository,
    private val tahunRepo: TahunTaksiranRepository
) {
    suspend operator fun invoke(id: String): Resource<ButiranSlipData> {
        val slipRes = slipRepo.dapatkan(id).filterNot { it is Resource.Loading }.first()
        if (slipRes !is Resource.Success || slipRes.data == null) {
            return Resource.Error(com.zaie.cufukaifai.core.domain.model.utils.DataError.NotFound)
        }

        val slip = slipRes.data
        val pekRes =
            pekerjaanRepo.dapatkan(slip.pekerjaanId).filterNot { it is Resource.Loading }.first()
        if (pekRes !is Resource.Success || pekRes.data == null) {
            return Resource.Error(com.zaie.cufukaifai.core.domain.model.utils.DataError.Network("Pekerjaan tidak dijumpai"))
        }

        val pekerjaan = pekRes.data
        val tahunRes = tahunRepo.getTahunList().filterNot { it is Resource.Loading }.first()
        if (tahunRes !is Resource.Success) {
            return Resource.Error(com.zaie.cufukaifai.core.domain.model.utils.DataError.Network("Gagal mendapatkan senarai tahun"))
        }

        val tahun = tahunRes.data.find { it.id == pekerjaan.tahunId }
            ?: return Resource.Error(com.zaie.cufukaifai.core.domain.model.utils.DataError.Network("Tahun tidak dijumpai"))

        return Resource.Success(ButiranSlipData(slip, pekerjaan, tahun))
    }
}
