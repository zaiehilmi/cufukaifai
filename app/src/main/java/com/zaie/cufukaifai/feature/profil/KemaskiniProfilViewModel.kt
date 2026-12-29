package com.zaie.cufukaifai.feature.profil

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zaie.cufukaifai.core.data.session.AppSession
import com.zaie.cufukaifai.core.domain.model.AnggaranCukai
import com.zaie.cufukaifai.core.domain.model.ProfilPengguna
import com.zaie.cufukaifai.core.domain.model.StatusPerkahwinan
import com.zaie.cufukaifai.core.domain.model.TahunTaksiran
import com.zaie.cufukaifai.core.domain.model.pilihTahunLalai
import com.zaie.cufukaifai.core.domain.model.utils.Resource
import com.zaie.cufukaifai.core.domain.repository.ProfilPenggunaRepository
import com.zaie.cufukaifai.core.domain.repository.TahunTaksiranRepository
import com.zaie.cufukaifai.core.domain.usecase.cukai.KiraAnggaranCukaiUseCase
import com.zaie.cufukaifai.core.domain.usecase.pelepasan.DapatkanRingkasanPelepasanUseCase
import com.zaie.cufukaifai.core.domain.usecase.pelepasan.PelepasanDinamikFactory
import com.zaie.cufukaifai.core.domain.usecase.pelepasan.RingkasanPelepasan
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.koin.core.annotation.KoinViewModel

data class KemaskiniProfilUiState(
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val tahunList: List<TahunTaksiran> = emptyList(),
    val tahunDipilih: TahunTaksiran? = null,
    val profil: ProfilPengguna = ProfilPengguna(),
    val jumlahPelepasanProfil: Double = PelepasanDinamikFactory.HAD_INDIVIDU,
    val pecahanPelepasanProfil: List<Pair<String, Double>> = emptyList(),
    val pratontonAnggaranCukai: AnggaranCukai? = null,
    val hadOkuSemasa: Double = PelepasanDinamikFactory.HAD_OKU_2025,
)

@KoinViewModel
class KemaskiniProfilViewModel(
    private val profilRepo: ProfilPenggunaRepository,
    private val tahunRepo: TahunTaksiranRepository,
    private val dapatkanRingkasanPelepasanUseCase: DapatkanRingkasanPelepasanUseCase,
    private val appSession: AppSession,
) : ViewModel() {

    val uiState: StateFlow<KemaskiniProfilUiState>
        field = MutableStateFlow(KemaskiniProfilUiState())

    private var muatProfilJob: Job? = null
    private var muatRingkasanJob: Job? = null
    private var ringkasanTahunSemasa: RingkasanPelepasan? = null

    init {
        muatSenaraiTahun()
    }

    private fun muatSenaraiTahun() {
        viewModelScope.launch {
            tahunRepo.getTahunList().collect { res ->
                when (res) {
                    is Resource.Success -> {
                        val senarai = res.data
                        val tahunDipilih = uiState.value.tahunDipilih
                            ?: appSession.tahunAktif.value?.let { aktif ->
                                senarai.find { it.id == aktif.id }
                            }
                            ?: senarai.pilihTahunLalai()

                        uiState.update {
                            it.copy(
                                tahunList = senarai,
                                tahunDipilih = tahunDipilih,
                            )
                        }
                        muatProfilBagi(tahunDipilih)
                    }

                    is Resource.Error -> {
                        muatProfilBagi(appSession.tahunAktif.value)
                    }

                    is Resource.Loading -> {
                        if (uiState.value.tahunList.isEmpty()) {
                            uiState.update { it.copy(isLoading = true) }
                        }
                    }
                }
            }
        }
    }

    private fun muatProfilBagi(tahun: TahunTaksiran?) {
        muatProfilJob?.cancel()
        muatProfilJob = viewModelScope.launch {
            val profil = profilRepo.dapatkanProfil(bagiTahunId = tahun?.id).first()
            uiState.update {
                it.copy(
                    isLoading = false,
                    profil = profil,
                    hadOkuSemasa = PelepasanDinamikFactory.hadOkuBagi(tahun?.tahun),
                )
            }
            kemaskiniPratonton(profil = profil, tahun = tahun)
        }
        muatRingkasanBagi(tahun)
    }

    private fun muatRingkasanBagi(tahun: TahunTaksiran?) {
        muatRingkasanJob?.cancel()
        ringkasanTahunSemasa = null
        if (tahun == null) return
        muatRingkasanJob = viewModelScope.launch {
            dapatkanRingkasanPelepasanUseCase(tahunId = tahun.id, tahun = tahun.tahun).collect { res ->
                if (res is Resource.Success) {
                    ringkasanTahunSemasa = res.data
                    kemaskiniPratonton(
                        profil = uiState.value.profil,
                        tahun = uiState.value.tahunDipilih,
                    )
                }
            }
        }
    }

    private fun kemaskiniPratonton(profil: ProfilPengguna, tahun: TahunTaksiran?) {
        val tahunId = tahun?.id ?: "pratonton"
        val nilaiTahun = tahun?.tahun
        val kategoriProfil = PelepasanDinamikFactory.janaKategori(
            bagiTahunId = tahunId,
            profil = profil,
            tahun = nilaiTahun,
        )
        val jumlahProfil = kategoriProfil.sumOf { it.hadMaksimum }
        val pecahan = kategoriProfil.map { it.nama to it.hadMaksimum }
        val ringkasan = ringkasanTahunSemasa
        val anggaran = if (ringkasan != null && tahun != null) {
            KiraAnggaranCukaiUseCase.kiraDenganProfilGantian(
                tahunId = tahun.id,
                tahun = tahun.tahun,
                ringkasanAsal = ringkasan,
                profilGantian = profil,
            )
        } else {
            null
        }

        uiState.update {
            it.copy(
                jumlahPelepasanProfil = jumlahProfil,
                pecahanPelepasanProfil = pecahan,
                pratontonAnggaranCukai = anggaran,
                hadOkuSemasa = PelepasanDinamikFactory.hadOkuBagi(nilaiTahun),
            )
        }
    }

    fun pilihTahun(tahun: TahunTaksiran) {
        if (uiState.value.tahunDipilih?.id == tahun.id) return
        uiState.update {
            it.copy(
                tahunDipilih = tahun,
                isLoading = true,
                pratontonAnggaranCukai = null,
                hadOkuSemasa = PelepasanDinamikFactory.hadOkuBagi(tahun.tahun),
            )
        }
        muatProfilBagi(tahun)
    }

    fun setStatusPerkahwinan(status: StatusPerkahwinan) {
        val profilBaharu = uiState.value.profil.let { profil ->
            val pasanganTiadaPendapatan =
                if (status == StatusPerkahwinan.BUJANG) false else profil.pasanganTiadaPendapatan
            profil.copy(
                statusPerkahwinan = status,
                pasanganTiadaPendapatan = pasanganTiadaPendapatan,
            )
        }
        uiState.update { it.copy(profil = profilBaharu) }
        kemaskiniPratonton(profil = profilBaharu, tahun = uiState.value.tahunDipilih)
    }

    fun setPasanganTiadaPendapatan(tiadaPendapatan: Boolean) {
        val profilBaharu = uiState.value.profil.copy(pasanganTiadaPendapatan = tiadaPendapatan)
        uiState.update { it.copy(profil = profilBaharu) }
        kemaskiniPratonton(profil = profilBaharu, tahun = uiState.value.tahunDipilih)
    }

    fun setBilanganAnak(bilangan: Int) {
        val clamped = bilangan.coerceIn(0, 20)
        val profilBaharu = uiState.value.profil.copy(bilanganAnak = clamped)
        uiState.update { it.copy(profil = profilBaharu) }
        kemaskiniPratonton(profil = profilBaharu, tahun = uiState.value.tahunDipilih)
    }

    fun setOku(isOku: Boolean) {
        val profilBaharu = uiState.value.profil.copy(isOku = isOku)
        uiState.update { it.copy(profil = profilBaharu) }
        kemaskiniPratonton(profil = profilBaharu, tahun = uiState.value.tahunDipilih)
    }

    fun simpan(onSuccess: () -> Unit) {
        val state = uiState.value
        viewModelScope.launch {
            uiState.update { it.copy(isSaving = true) }
            profilRepo.simpanProfil(
                bagiTahunId = state.tahunDipilih?.id,
                profil = state.profil,
            )
            uiState.update { it.copy(isSaving = false) }
            onSuccess()
        }
    }
}
