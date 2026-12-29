package com.zaie.cufukaifai.core.domain.usecase.pelepasan

import com.zaie.cufukaifai.core.domain.model.KategoriRebat
import com.zaie.cufukaifai.core.domain.model.ProfilPengguna
import com.zaie.cufukaifai.core.domain.model.SlipGaji
import com.zaie.cufukaifai.core.domain.model.jumlahTerkumpul
import com.zaie.cufukaifai.core.domain.model.utils.FlowResource
import com.zaie.cufukaifai.core.domain.model.utils.Resource
import com.zaie.cufukaifai.core.domain.repository.KategoriPelepasanRepository
import com.zaie.cufukaifai.core.domain.repository.KategoriRebatRepository
import com.zaie.cufukaifai.core.domain.repository.ProfilPenggunaRepository
import com.zaie.cufukaifai.core.domain.repository.ResitRepository
import com.zaie.cufukaifai.core.domain.repository.SlipGajiRepository
import com.zaie.cufukaifai.core.model.PelepasanGroupModel
import com.zaie.cufukaifai.core.model.PelepasanItemModel
import com.zaie.cufukaifai.core.util.formatKod
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import org.koin.core.annotation.Factory

data class RingkasanPelepasan(
    val groups: List<PelepasanGroupModel>,
    val rebat: List<KategoriRebat>,
    val jumlahDigunaKeseluruhan: Double,
    val hadMaksimumKeseluruhan: Double,
    val jumlahRebatKeseluruhan: Double,
    val slips: List<SlipGaji> = emptyList(),
    val profil: ProfilPengguna = ProfilPengguna(),
    val kategoriTidakBerkaitan: List<PelepasanItemModel> = emptyList(),
    val bilanganKategoriManual: Int = 0,
    val bilanganResit: Int = 0,
)

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
@Factory
class DapatkanRingkasanPelepasanUseCase(
    private val kategoriRepo: KategoriPelepasanRepository,
    private val rebatRepo: KategoriRebatRepository,
    private val resitRepo: ResitRepository,
    private val slipRepo: SlipGajiRepository,
    private val profilRepo: ProfilPenggunaRepository,
) {
    operator fun invoke(tahunId: String, tahun: Int? = null): FlowResource<RingkasanPelepasan> {
        return combine(
            kategoriRepo.dapatkanMengikutTahun(tahunId),
            rebatRepo.getKategoriRebat(tahunId),
        ) { kategoriRes, rebatRes ->
            Pair(kategoriRes, rebatRes)
        }.flatMapLatest { [kategoriRes, rebatRes] ->
            when {
                kategoriRes is Resource.Loading || rebatRes is Resource.Loading -> {
                    flowOf(Resource.Loading())
                }

                kategoriRes is Resource.Error -> flowOf(Resource.Error(kategoriRes.error))
                rebatRes is Resource.Error -> flowOf(Resource.Error(rebatRes.error))
                kategoriRes is Resource.Success && rebatRes is Resource.Success -> {
                    combine(
                        resitRepo.dapatkanBagiKategoriDanRebat(
                            kategoriIds = kategoriRes.data.map { it.id },
                            rebatIds = rebatRes.data.map { it.id },
                        ),
                        slipRepo.dapatkanBagiTahun(tahunId),
                        profilRepo.dapatkanProfil(bagiTahunId = tahunId),
                    ) { resitRes, slipRes, profil ->
                        if (slipRes is Resource.Success) {
                            calculateRingkasan(tahunId, kategoriRes, rebatRes, resitRes, slipRes.data, profil, tahun)
                        } else if (slipRes is Resource.Loading) {
                            Resource.Loading()
                        } else {
                            calculateRingkasan(tahunId, kategoriRes, rebatRes, resitRes, emptyList(), profil, tahun)
                        }
                    }
                }

                else -> flowOf(
                    Resource.Error(
                        com.zaie.cufukaifai.core.domain.model.utils.DataError.Network(
                            "Ralat tidak diketahui"
                        )
                    )
                )
            }
        }
    }

    private fun calculateRingkasan(
        tahunId: String,
        kategoriRes: Resource<List<com.zaie.cufukaifai.core.domain.model.KategoriPelepasan>>,
        rebatRes: Resource<List<KategoriRebat>>,
        resitRes: Resource<List<com.zaie.cufukaifai.core.domain.model.Resit>>,
        allSlips: List<SlipGaji>,
        profil: ProfilPengguna,
        tahun: Int? = null,
    ): Resource<RingkasanPelepasan> {
        return when {
            kategoriRes is Resource.Loading || rebatRes is Resource.Loading || resitRes is Resource.Loading -> {
                Resource.Loading()
            }

            kategoriRes is Resource.Success && rebatRes is Resource.Success && resitRes is Resource.Success -> {
                Resource.Success(
                    hitungRingkasan(
                        tahunId = tahunId,
                        kategoriList = kategoriRes.data,
                        rebatList = rebatRes.data,
                        resitList = resitRes.data,
                        allSlips = allSlips,
                        profil = profil,
                        tahun = tahun,
                    )
                )
            }

            kategoriRes is Resource.Error -> Resource.Error(kategoriRes.error)
            rebatRes is Resource.Error -> Resource.Error(rebatRes.error)
            resitRes is Resource.Error -> Resource.Error(resitRes.error)
            else -> Resource.Error(
                com.zaie.cufukaifai.core.domain.model.utils.DataError.Network(
                    "Ralat tidak diketahui"
                )
            )
        }
    }

    companion object {
        fun hitungRingkasan(
            tahunId: String,
            kategoriList: List<com.zaie.cufukaifai.core.domain.model.KategoriPelepasan>,
            rebatList: List<KategoriRebat>,
            resitList: List<com.zaie.cufukaifai.core.domain.model.Resit>,
            allSlips: List<SlipGaji>,
            profil: ProfilPengguna,
            tahun: Int? = null,
        ): RingkasanPelepasan {
            val kategoriAktif = kategoriList.filter { it.aktif }
            val kategoriDinamik = PelepasanDinamikFactory.janaKategori(
                bagiTahunId = tahunId,
                profil = profil,
                kodSediaAda = kategoriAktif.map { it.kod }.toSet(),
                tahun = tahun,
            )
            val semuaKategori = kategoriDinamik + kategoriAktif

            val items = semuaKategori
                .map { domain ->
                    val jumlahResit = resitList
                        .filter { it.kategoriId == domain.id }
                        .sumOf { it.amaun }

                    val jumlahAuto = if (domain.isAutoClaim) {
                        if (domain.kod.uppercase() == "SOCSO") {
                            allSlips.jumlahTerkumpul("SOCSO")
                        } else {
                            domain.hadMaksimum
                        }
                    } else 0.0

                    val jumlahDiguna =
                        if (domain.isAutoClaim && domain.kod.uppercase() != "SOCSO") {
                            jumlahAuto
                        } else {
                            (jumlahResit + jumlahAuto)
                        }

                    val jumlahDigunaTerhad = jumlahDiguna.coerceAtMost(domain.hadMaksimum)
                    PelepasanItemModel(
                        id = domain.id,
                        kod = domain.kod,
                        nama = domain.nama,
                        hadMaksimum = domain.hadMaksimum,
                        jumlahDiguna = jumlahDigunaTerhad,
                        isAutoClaim = domain.isAutoClaim,
                        deskripsi = domain.deskripsiRingkas ?: "",
                        contohItem = domain.contohItem ?: emptyList(),
                        sebabTidakBerkaitan = PenapisKategoriProfil.nilaiSebabTidakBerkaitan(
                            id = domain.id,
                            kod = domain.kod,
                            nama = domain.nama,
                            jumlahDiguna = jumlahDigunaTerhad,
                            profil = profil,
                        )?.label,
                    )
                }

            val totalRebat = resitList
                .filter { resit ->
                    rebatList.any { it.id == resit.rebatId }
                }
                .sumOf { it.amaun }

            val [itemBerkaitan, itemTidakBerkaitan] = items
                .filter { it.hadMaksimum > 0 }
                .partition { it.berkaitanProfil }

            val groups = itemBerkaitan
                .groupBy { it.kod }
                .map { [kod, groupItems] ->
                    PelepasanGroupModel(
                        nama = kod.formatKod(),
                        items = groupItems
                    )
                }
                .sortedBy { it.nama }

            return RingkasanPelepasan(
                groups = groups,
                rebat = rebatList.map { domain ->
                    val total = resitList
                        .filter { it.rebatId == domain.id }
                        .sumOf { it.amaun }
                    domain.copy(jumlahTerkumpul = total)
                },
                jumlahDigunaKeseluruhan = itemBerkaitan.sumOf { it.jumlahDiguna },
                hadMaksimumKeseluruhan = itemBerkaitan.sumOf { it.hadMaksimum },
                jumlahRebatKeseluruhan = totalRebat,
                slips = allSlips,
                profil = profil,
                kategoriTidakBerkaitan = itemTidakBerkaitan.sortedBy { it.nama },
                bilanganKategoriManual = kategoriAktif.size,
                bilanganResit = resitList.size,
            )
        }
    }
}
