package com.zaie.cufukaifai.core.domain.usecase.cukai

import com.zaie.cufukaifai.core.domain.model.AnggaranCukai
import com.zaie.cufukaifai.core.domain.model.ModPengiraanCukai
import com.zaie.cufukaifai.core.domain.model.PecahanBanjaranCukai
import com.zaie.cufukaifai.core.domain.model.ProfilPengguna
import com.zaie.cufukaifai.core.domain.model.SlipGaji
import com.zaie.cufukaifai.core.domain.model.StatusBakiCukai
import com.zaie.cufukaifai.core.domain.model.StatusPerkahwinan
import com.zaie.cufukaifai.core.domain.model.utils.FlowResource
import com.zaie.cufukaifai.core.domain.model.utils.Resource
import com.zaie.cufukaifai.core.domain.usecase.pelepasan.DapatkanRingkasanPelepasanUseCase
import com.zaie.cufukaifai.core.domain.usecase.pelepasan.PelepasanDinamikFactory
import com.zaie.cufukaifai.core.domain.usecase.pelepasan.PenapisKategoriProfil
import com.zaie.cufukaifai.core.domain.usecase.pelepasan.RingkasanPelepasan
import com.zaie.cufukaifai.core.model.PelepasanGroupModel
import com.zaie.cufukaifai.core.model.PelepasanItemModel
import com.zaie.cufukaifai.core.util.formatKod
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import org.koin.core.annotation.Factory
import kotlin.math.abs

@Factory
class KiraAnggaranCukaiUseCase(
    private val dapatkanRingkasanPelepasanUseCase: DapatkanRingkasanPelepasanUseCase,
) {
    operator fun invoke(
        tahunId: String,
        tahun: Int,
        modFlow: Flow<ModPengiraanCukai?> = flowOf(null),
    ): FlowResource<AnggaranCukai?> {
        return combine(
            dapatkanRingkasanPelepasanUseCase(tahunId = tahunId, tahun = tahun),
            modFlow,
        ) { res, modDipilih ->
            when (res) {
                is Resource.Loading -> Resource.Loading()
                is Resource.Error -> Resource.Error(res.error)
                is Resource.Success -> Resource.Success(
                    kira(
                        tahun = tahun,
                        ringkasan = res.data,
                        slips = res.data.slips,
                        profil = res.data.profil,
                        modDipilih = modDipilih,
                    )
                )
            }
        }
    }

    private data class ButiranCukaiDalaman(
        val pendapatanBercukai: Double,
        val cukaiKasar: Double,
        val kadarMarginal: Double,
        val pecahanBanjaran: List<PecahanBanjaranCukai>,
        val rebatIndividu: Double,
        val rebatPasangan: Double,
        val rebatZakatDanLain: Double,
        val jumlahRebatDipakai: Double,
        val cukaiBersih: Double,
    )

    companion object {
        private val KOD_KWSP = setOf("KWSP", "EPF")
        private val KOD_PROFIL = setOf("PROFIL_INDIVIDU", "PROFIL_KELUARGA")

        fun kira(
            tahun: Int,
            ringkasan: RingkasanPelepasan,
            slips: List<SlipGaji>,
            profil: ProfilPengguna,
            modDipilih: ModPengiraanCukai? = null,
        ): AnggaranCukai? {
            val bilBulanUnik = slips.map { it.bulan }.distinct().size
            if (bilBulanUnik == 0) return null

            val bolehTukarMod = bilBulanUnik in 1..11
            val modAktif = if (!bolehTukarMod) {
                ModPengiraanCukai.SEBENAR
            } else {
                modDipilih ?: ModPengiraanCukai.UNJURAN
            }
            val faktorUnjuran = if (modAktif == ModPengiraanCukai.UNJURAN && bolehTukarMod) {
                12.0 / bilBulanUnik
            } else {
                1.0
            }

            val pendapatanTahunan = slips.sumOf { it.gajiKasar } * faktorUnjuran
            val pcbTahunan = slips.sumOf { it.pcb } * faktorUnjuran
            val kwspTahunan = slips.sumOf { it.kwsp } * faktorUnjuran

            val semuaItem = ringkasan.groups.flatMap { it.items }
            val adaKategoriKwsp = semuaItem.any { it.kod.uppercase() in KOD_KWSP }
            val pelepasanKwspAuto = if (adaKategoriKwsp) {
                0.0
            } else {
                kwspTahunan.coerceAtMost(JadualCukaiLhdn.HAD_KWSP_AUTO)
            }

            val pelepasanProfil = semuaItem
                .filter {
                    PelepasanDinamikFactory.isDinamikId(it.id) ||
                        it.kod.uppercase() in KOD_PROFIL
                }
                .sumOf { it.jumlahDiguna }
            val pelepasanResitDanSocso =
                (ringkasan.jumlahDigunaKeseluruhan - pelepasanProfil).coerceAtLeast(0.0)
            val jumlahPelepasan = ringkasan.jumlahDigunaKeseluruhan + pelepasanKwspAuto

            val cukaiSemasa = kiraButiranCukai(
                pendapatanTahunan = pendapatanTahunan,
                jumlahPelepasan = jumlahPelepasan,
                rebatZakatDanLain = ringkasan.jumlahRebatKeseluruhan,
                profil = profil,
                tahun = tahun,
            )

            // Asas perbandingan menggunakan profil bujang (individu asas sahaja)
            // dengan pendapatan, resit, SOCSO, Auto-KWSP, dan zakat yang sama.
            val pelepasanTambahanProfil = semuaItem
                .filter {
                    PelepasanDinamikFactory.isDinamikId(it.id) &&
                        !PelepasanDinamikFactory.isIndividuId(it.id)
                }
                .sumOf { it.jumlahDiguna }
            val jumlahPelepasanAsas = (jumlahPelepasan - pelepasanTambahanProfil).coerceAtLeast(0.0)
            val cukaiAsas = kiraButiranCukai(
                pendapatanTahunan = pendapatanTahunan,
                jumlahPelepasan = jumlahPelepasanAsas,
                rebatZakatDanLain = ringkasan.jumlahRebatKeseluruhan,
                profil = ProfilPengguna(),
                tahun = tahun,
            )
            val penjimatanProfil = (cukaiAsas.cukaiBersih - cukaiSemasa.cukaiBersih).coerceAtLeast(0.0)

            val bezaPcb = pcbTahunan - cukaiSemasa.cukaiBersih
            val statusBaki = when {
                bezaPcb > JadualCukaiLhdn.EPSILON_SEIMBANG -> StatusBakiCukai.PULANGAN
                bezaPcb < -JadualCukaiLhdn.EPSILON_SEIMBANG -> StatusBakiCukai.BAKI_BAYAR
                else -> StatusBakiCukai.SEIMBANG
            }
            val amaunBakiAtauPulangan = if (statusBaki == StatusBakiCukai.SEIMBANG) {
                0.0
            } else {
                abs(bezaPcb)
            }
            val kadarEfektif = if (pendapatanTahunan > 0.0) {
                (cukaiSemasa.cukaiBersih / pendapatanTahunan) * 100.0
            } else {
                0.0
            }

            val peluangPenjimatan = KiraPeluangPenjimatan.kira(
                pendapatanBercukai = cukaiSemasa.pendapatanBercukai,
                cukaiBersih = cukaiSemasa.cukaiBersih,
                rebatZakatDanLain = ringkasan.jumlahRebatKeseluruhan,
                profil = profil,
                groupsRelevan = ringkasan.groups,
                tahun = tahun,
            )

            val semakanPcb = KiraSemakanPcb.kira(
                modAktif = modAktif,
                bilBulanSlipUnik = bilBulanUnik,
                pcbTahunan = pcbTahunan,
                cukaiBersih = cukaiSemasa.cukaiBersih,
                pelepasanResitDanSocso = pelepasanResitDanSocso,
                rebatZakatDanLain = ringkasan.jumlahRebatKeseluruhan,
                profil = profil,
            )

            return AnggaranCukai(
                tahun = tahun,
                bilBulanSlipUnik = bilBulanUnik,
                modAktif = modAktif,
                bolehTukarMod = bolehTukarMod,
                pendapatanTahunan = pendapatanTahunan,
                pelepasanProfil = pelepasanProfil,
                pelepasanResitDanSocso = pelepasanResitDanSocso,
                pelepasanKwspAuto = pelepasanKwspAuto,
                jumlahPelepasan = jumlahPelepasan,
                pendapatanBercukai = cukaiSemasa.pendapatanBercukai,
                cukaiKasar = cukaiSemasa.cukaiKasar,
                pecahanBanjaran = cukaiSemasa.pecahanBanjaran,
                rebatIndividu = cukaiSemasa.rebatIndividu,
                rebatPasangan = cukaiSemasa.rebatPasangan,
                rebatZakatDanLain = cukaiSemasa.rebatZakatDanLain,
                jumlahRebatDipakai = cukaiSemasa.jumlahRebatDipakai,
                cukaiBersih = cukaiSemasa.cukaiBersih,
                pcbTahunan = pcbTahunan,
                statusBaki = statusBaki,
                amaunBakiAtauPulangan = amaunBakiAtauPulangan,
                kadarMarginal = cukaiSemasa.kadarMarginal,
                kadarEfektif = kadarEfektif,
                penjimatanProfil = penjimatanProfil,
                profil = profil,
                peluangPenjimatan = peluangPenjimatan,
                semakanPcb = semakanPcb,
            )
        }

        /**
         * Mengira anggaran cukai menggunakan profil gantian tanpa mengubah data sedia ada,
         * sesuai untuk pratonton langsung di skrin Maklumat Peribadi.
         */
        fun kiraDenganProfilGantian(
            tahunId: String,
            tahun: Int,
            ringkasanAsal: RingkasanPelepasan,
            profilGantian: ProfilPengguna,
            modDipilih: ModPengiraanCukai? = null,
        ): AnggaranCukai? {
            val itemBukanDinamik = (
                ringkasanAsal.groups.flatMap { it.items } +
                    ringkasanAsal.kategoriTidakBerkaitan
                )
                .filterNot { PelepasanDinamikFactory.isDinamikId(it.id) }
                .map { item ->
                    item.copy(
                        sebabTidakBerkaitan = PenapisKategoriProfil.nilaiSebabTidakBerkaitan(
                            id = item.id,
                            kod = item.kod,
                            nama = item.nama,
                            jumlahDiguna = item.jumlahDiguna,
                            profil = profilGantian,
                        )?.label,
                    )
                }
            val kodSediaAda = itemBukanDinamik.map { it.kod }.toSet()

            val itemDinamikBaharu = PelepasanDinamikFactory.janaKategori(
                bagiTahunId = tahunId,
                profil = profilGantian,
                kodSediaAda = kodSediaAda,
                tahun = tahun,
            ).map { domain ->
                PelepasanItemModel(
                    id = domain.id,
                    kod = domain.kod,
                    nama = domain.nama,
                    hadMaksimum = domain.hadMaksimum,
                    jumlahDiguna = domain.hadMaksimum,
                    isAutoClaim = domain.isAutoClaim,
                    deskripsi = domain.deskripsiRingkas ?: "",
                    contohItem = domain.contohItem ?: emptyList(),
                )
            }

            val semuaItem = itemDinamikBaharu + itemBukanDinamik
            val [itemBerkaitan, itemTidakBerkaitan] = semuaItem
                .filter { it.hadMaksimum > 0.0 }
                .partition { it.berkaitanProfil }
            val groupsGantian = itemBerkaitan
                .groupBy { it.kod }
                .map { [kod, items] ->
                    PelepasanGroupModel(
                        nama = kod.formatKod(),
                        items = items,
                    )
                }
                .sortedBy { it.nama }

            val ringkasanGantian = ringkasanAsal.copy(
                groups = groupsGantian,
                jumlahDigunaKeseluruhan = itemBerkaitan.sumOf { it.jumlahDiguna },
                hadMaksimumKeseluruhan = itemBerkaitan.sumOf { it.hadMaksimum },
                profil = profilGantian,
                kategoriTidakBerkaitan = itemTidakBerkaitan.sortedBy { it.nama },
            )

            return kira(
                tahun = tahun,
                ringkasan = ringkasanGantian,
                slips = ringkasanAsal.slips,
                profil = profilGantian,
                modDipilih = modDipilih,
            )
        }

        internal fun kiraCukaiBersihDaripadaBercukai(
            pendapatanBercukai: Double,
            rebatZakatDanLain: Double,
            profil: ProfilPengguna,
            tahun: Int? = null,
        ): Double = kiraButiranDaripadaBercukai(
            pendapatanBercukai = pendapatanBercukai,
            rebatZakatDanLain = rebatZakatDanLain,
            profil = profil,
            tahun = tahun,
        ).cukaiBersih

        private fun kiraButiranCukai(
            pendapatanTahunan: Double,
            jumlahPelepasan: Double,
            rebatZakatDanLain: Double,
            profil: ProfilPengguna,
            tahun: Int? = null,
        ): ButiranCukaiDalaman = kiraButiranDaripadaBercukai(
            pendapatanBercukai = (pendapatanTahunan - jumlahPelepasan).coerceAtLeast(0.0),
            rebatZakatDanLain = rebatZakatDanLain,
            profil = profil,
            tahun = tahun,
        )

        private fun kiraButiranDaripadaBercukai(
            pendapatanBercukai: Double,
            rebatZakatDanLain: Double,
            profil: ProfilPengguna,
            tahun: Int? = null,
        ): ButiranCukaiDalaman {
            val hasilJadual = JadualCukaiLhdn.kiraCukai(pendapatanBercukai, tahun = tahun)

            val layakRebatStatutori =
                pendapatanBercukai > 0.0 &&
                    pendapatanBercukai <= JadualCukaiLhdn.HAD_PENDAPATAN_REBAT_STATUTORI
            val rebatIndividu = if (layakRebatStatutori) JadualCukaiLhdn.REBAT_INDIVIDU else 0.0
            val rebatPasangan = if (
                layakRebatStatutori &&
                profil.statusPerkahwinan == StatusPerkahwinan.BERKAHWIN &&
                profil.pasanganTiadaPendapatan
            ) {
                JadualCukaiLhdn.REBAT_PASANGAN
            } else {
                0.0
            }

            val jumlahRebatLayak = rebatIndividu + rebatPasangan + rebatZakatDanLain
            val jumlahRebatDipakai = minOf(hasilJadual.cukaiKasar, jumlahRebatLayak)
            val cukaiBersih = (hasilJadual.cukaiKasar - jumlahRebatDipakai).coerceAtLeast(0.0)

            return ButiranCukaiDalaman(
                pendapatanBercukai = pendapatanBercukai,
                cukaiKasar = hasilJadual.cukaiKasar,
                kadarMarginal = hasilJadual.kadarMarginal,
                pecahanBanjaran = hasilJadual.pecahanBanjaran,
                rebatIndividu = rebatIndividu,
                rebatPasangan = rebatPasangan,
                rebatZakatDanLain = rebatZakatDanLain,
                jumlahRebatDipakai = jumlahRebatDipakai,
                cukaiBersih = cukaiBersih,
            )
        }
    }
}
