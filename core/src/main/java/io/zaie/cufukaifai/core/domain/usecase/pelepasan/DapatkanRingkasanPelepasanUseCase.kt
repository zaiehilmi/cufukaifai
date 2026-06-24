package io.zaie.cufukaifai.core.domain.usecase.pelepasan

import io.zaie.cufukaifai.core.domain.model.KategoriRebat
import io.zaie.cufukaifai.core.domain.model.utils.FlowResource
import io.zaie.cufukaifai.core.domain.model.utils.Resource
import io.zaie.cufukaifai.core.domain.repository.KategoriPelepasanRepository
import io.zaie.cufukaifai.core.domain.repository.KategoriRebatRepository
import io.zaie.cufukaifai.core.domain.repository.ResitRepository
import io.zaie.cufukaifai.core.model.PelepasanGroupModel
import io.zaie.cufukaifai.core.model.PelepasanItemModel
import io.zaie.cufukaifai.core.util.formatKod
import kotlinx.coroutines.flow.combine
import org.koin.core.annotation.Factory

data class RingkasanPelepasan(
    val groups: List<PelepasanGroupModel>,
    val rebat: List<KategoriRebat>,
    val jumlahDigunaKeseluruhan: Double,
    val hadMaksimumKeseluruhan: Double,
    val jumlahRebatKeseluruhan: Double
)

@Factory
class DapatkanRingkasanPelepasanUseCase(
    private val kategoriRepo: KategoriPelepasanRepository,
    private val rebatRepo: KategoriRebatRepository,
    private val resitRepo: ResitRepository
) {
    operator fun invoke(tahunId: String): FlowResource<RingkasanPelepasan> {
        return combine(
            kategoriRepo.dapatkanMengikutTahun(tahunId),
            rebatRepo.getKategoriRebat(tahunId),
            resitRepo.dapatkanSemua()
        ) { kategoriRes, rebatRes, resitRes ->
            when {
                kategoriRes is Resource.Loading || rebatRes is Resource.Loading || resitRes is Resource.Loading -> {
                    Resource.Loading()
                }

                kategoriRes is Resource.Success && rebatRes is Resource.Success && resitRes is Resource.Success -> {
                    val items = kategoriRes.data
                        .filter { it.aktif }
                        .map { domain ->
                            val jumlahResit = resitRes.data
                                .filter { it.kategoriId == domain.id }
                                .sumOf { it.amaun }

                            PelepasanItemModel(
                                id = domain.id,
                                kod = domain.kod,
                                nama = domain.nama,
                                hadMaksimum = domain.hadMaksimum,
                                jumlahDiguna = if (domain.isAutoClaim) domain.hadMaksimum else jumlahResit,
                                isAutoClaim = domain.isAutoClaim,
                                deskripsi = domain.deskripsiRingkas ?: "",
                                contohItem = domain.contohItem ?: emptyList()
                            )
                        }

                    val totalRebat = resitRes.data
                        .filter { resit ->
                            rebatRes.data.any { it.id == resit.rebatId }
                        }
                        .sumOf { it.amaun }

                    val groups = items
                        .filter { it.hadMaksimum > 0 }
                        .groupBy { it.kod }
                        .map { (kod, groupItems) ->
                            PelepasanGroupModel(
                                nama = kod.formatKod(),
                                items = groupItems
                            )
                        }
                        .sortedBy { it.nama }

                    Resource.Success(
                        RingkasanPelepasan(
                            groups = groups,
                            rebat = rebatRes.data.map { domain ->
                                val total = resitRes.data
                                    .filter { it.rebatId == domain.id }
                                    .sumOf { it.amaun }
                                domain.copy(jumlahTerkumpul = total)
                            },
                            jumlahDigunaKeseluruhan = items.sumOf { it.jumlahDiguna },
                            hadMaksimumKeseluruhan = items.sumOf { it.hadMaksimum },
                            jumlahRebatKeseluruhan = totalRebat
                        )
                    )
                }

                kategoriRes is Resource.Error -> Resource.Error(kategoriRes.error)
                rebatRes is Resource.Error -> Resource.Error(rebatRes.error)
                resitRes is Resource.Error -> Resource.Error(resitRes.error)
                else -> Resource.Error(
                    io.zaie.cufukaifai.core.domain.model.utils.DataError.Network(
                        "Ralat tidak diketahui"
                    )
                )
            }
        }
    }
}
