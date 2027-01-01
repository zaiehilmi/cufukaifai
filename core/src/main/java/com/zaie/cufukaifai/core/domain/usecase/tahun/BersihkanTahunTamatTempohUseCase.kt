package com.zaie.cufukaifai.core.domain.usecase.tahun

import com.zaie.cufukaifai.core.domain.model.sudahTamatTempohPadam
import com.zaie.cufukaifai.core.domain.model.utils.DataError
import com.zaie.cufukaifai.core.domain.model.utils.Resource
import com.zaie.cufukaifai.core.domain.repository.TahunTaksiranRepository
import com.zaie.cufukaifai.core.util.sekarang
import org.koin.core.annotation.Factory
import kotlin.time.Instant

@Factory
class BersihkanTahunTamatTempohUseCase(
    private val tahunRepo: TahunTaksiranRepository,
    private val padamKekalTahunUseCase: PadamKekalTahunUseCase,
) {
    suspend operator fun invoke(masaSemasa: Instant = sekarang()): Resource<Int> {
        val senaraiRes = tahunRepo.dapatkanSenaraiTahunDipadam()
        if (senaraiRes is Resource.Error) return Resource.Error(senaraiRes.error)

        val tahunTamat = (senaraiRes as? Resource.Success)?.data
            .orEmpty()
            .filter { it.sudahTamatTempohPadam(masaSemasa) }

        var berjaya = 0
        var ralatPertama: DataError? = null

        for (tahun in tahunTamat) {
            when (val res = padamKekalTahunUseCase(tahun.id)) {
                is Resource.Success -> berjaya++
                is Resource.Error -> if (ralatPertama == null) ralatPertama = res.error
                else -> Unit
            }
        }

        return if (ralatPertama != null) {
            Resource.Error(ralatPertama)
        } else {
            Resource.Success(berjaya)
        }
    }
}
