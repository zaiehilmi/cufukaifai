package com.zaie.cufukaifai.core.domain.usecase.tahun

import com.zaie.cufukaifai.core.domain.model.utils.Resource
import com.zaie.cufukaifai.core.domain.repository.KategoriPelepasanRepository
import com.zaie.cufukaifai.core.domain.repository.KategoriRebatRepository
import com.zaie.cufukaifai.core.domain.repository.ProfilPenggunaRepository
import com.zaie.cufukaifai.core.domain.repository.ResitRepository
import com.zaie.cufukaifai.core.domain.repository.SlipGajiRepository
import com.zaie.cufukaifai.core.domain.repository.TahunTaksiranRepository
import kotlinx.coroutines.flow.first
import org.koin.core.annotation.Factory

@Factory
class PadamKekalTahunUseCase(
    private val tahunRepo: TahunTaksiranRepository,
    private val kategoriRepo: KategoriPelepasanRepository,
    private val rebatRepo: KategoriRebatRepository,
    private val resitRepo: ResitRepository,
    private val slipRepo: SlipGajiRepository,
    private val profilRepo: ProfilPenggunaRepository,
) {
    suspend operator fun invoke(tahunId: String): Resource<Unit> {
        val katRes = kategoriRepo.dapatkanMengikutTahun(tahunId).first { it !is Resource.Loading }
        if (katRes is Resource.Error) return Resource.Error(katRes.error)

        val rebRes = rebatRepo.getKategoriRebat(tahunId).first { it !is Resource.Loading }
        if (rebRes is Resource.Error) return Resource.Error(rebRes.error)

        val katIds = (katRes as? Resource.Success)?.data?.map { it.id }.orEmpty()
        val rebIds = (rebRes as? Resource.Success)?.data?.map { it.id }.orEmpty()

        if (katIds.isNotEmpty() || rebIds.isNotEmpty()) {
            val resitRes = resitRepo.dapatkanBagiKategoriDanRebat(katIds, rebIds)
                .first { it !is Resource.Loading }
            if (resitRes is Resource.Error) return Resource.Error(resitRes.error)

            (resitRes as? Resource.Success)?.data
                ?.mapNotNull { it.gambarUrl }
                ?.forEach { resitRepo.padamFail(it) }
        }

        val slipRes = slipRepo.dapatkanBagiTahun(tahunId).first { it !is Resource.Loading }
        if (slipRes is Resource.Error) return Resource.Error(slipRes.error)

        (slipRes as? Resource.Success)?.data
            ?.mapNotNull { it.dokumenUrl }
            ?.forEach { slipRepo.padamFail(it) }

        val result = tahunRepo.deleteTahun(tahunId)
        if (result is Resource.Success) {
            profilRepo.padamProfil(tahunId)
        }
        return result
    }
}
