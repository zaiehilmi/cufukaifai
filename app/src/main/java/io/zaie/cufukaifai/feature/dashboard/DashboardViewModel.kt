package io.zaie.cufukaifai.feature.dashboard


import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.zaie.cufukaifai.core.domain.model.utils.Resource
import io.zaie.cufukaifai.core.domain.repository.TahunTaksiranRepository
import io.zaie.cufukaifai.core.model.TahunTaksiranModel
import io.zaie.cufukaifai.util.keStringTarikh
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.koin.core.annotation.KoinViewModel

// ── Models (sementara kat sini, migrate ke core:model kemudian) ──

data class ReliefItem(
    val id: String,
    val kod: String,
    val nama: String,
    val hadMaksimum: Double,
    val jumlahDiguna: Double,
    val deskripsi: String = "",
    val contohItem: List<String> = emptyList(),
) {
    val baki: Double get() = (hadMaksimum - jumlahDiguna).coerceAtLeast(0.0)
    val peratusan: Float
        get() = if (hadMaksimum > 0) (jumlahDiguna / hadMaksimum).toFloat().coerceIn(0f, 1f) else 0f
}

data class ReliefGroup(
    val nama: String,
    val items: List<ReliefItem>,
    val isExpanded: Boolean = false,
) {
    val jumlahDiguna: Double get() = items.sumOf { it.jumlahDiguna }
    val hadMaksimum: Double get() = items.sumOf { it.hadMaksimum }
}


data class DashboardUiState(
    val isLoading: Boolean = true,
    val tahunList: List<TahunTaksiranModel> = emptyList(),
    val tahunAktif: TahunTaksiranModel? = null,
    val reliefGroups: List<ReliefGroup> = emptyList(),
    val jumlahDigunaKeseluruhan: Double = 0.0,
    val hadMaksimumKeseluruhan: Double = 0.0,
    val showDeadlineBanner: Boolean = false,
) {
    val peratusanKeseluruhan: Float
        get() = if (hadMaksimumKeseluruhan > 0)
            (jumlahDigunaKeseluruhan / hadMaksimumKeseluruhan).toFloat().coerceIn(0f, 1f)
        else 0f
}

@KoinViewModel
class DashboardViewModel(
    private val tahunTaksiranRepo: TahunTaksiranRepository
) : ViewModel() {

    val uiState: StateFlow<DashboardUiState>
        field = MutableStateFlow(DashboardUiState())

    init {
        viewModelScope.launch {
            setLoading(true)
            initTahunTaksiran()
            // masukkan lagi semua panggilan database kat sini
            loadDummyData()
            setLoading(false)
        }

    }

    private suspend fun initTahunTaksiran() {
        when (val senaraiTahun = tahunTaksiranRepo.getTahunList().first()) {
            is Resource.Success -> {
                val mappedTahun = senaraiTahun.data.map { tahun ->
                    TahunTaksiranModel(
                        id = tahun.id,
                        tahun = tahun.tahun,
                        tarikhExpire = tahun.tarikhExpire.keStringTarikh(),
                        hariSebelumDeadline = 0,
                    )
                }

                uiState.update {
                    it.copy(
                        tahunList = mappedTahun,
                        tahunAktif = mappedTahun.firstOrNull(),
                    )
                }
            }

            else -> {
                Log.d("ViewModel", "Ralat semasa fetch tahun taksiran")
            }
        }
    }

    private fun loadDummyData() {
        val groups = listOf(
            ReliefGroup(
                nama = "Kesihatan",
                items = listOf(
                    ReliefItem(
                        "b1a2c3d4-e5f6-7890-abcd-ef1234567890",
                        "MEDICAL",
                        "Perubatan & Rawatan",
                        10000.0,
                        1200.0,
                        "Perbelanjaan rawatan diri, suami/isteri atau anak.",
                        listOf("Klinik swasta", "Hospital", "Ubat preskripsi")
                    ),
                    ReliefItem(
                        "c2b3d4e5-f6a7-8901-bcde-f23456789012",
                        "DENTAL",
                        "Pergigian",
                        1000.0,
                        350.0,
                        "Rawatan pergigian asas.",
                        listOf("Scaling gigi", "Cabut gigi", "Tampalan")
                    ),
                    ReliefItem(
                        "d3c4e5f6-a7b8-9012-cdef-345678901234",
                        "GLASSES",
                        "Cermin Mata & Lensa",
                        1000.0,
                        800.0,
                        "Cermin mata or lensa sentuh dengan preskripsi.",
                        listOf("Cermin mata preskripsi", "Lensa sentuh")
                    ),
                ),
            ),
            ReliefGroup(
                nama = "Pendidikan",
                items = listOf(
                    ReliefItem(
                        "e4d5f6a7-b8c9-0123-def0-456789012345",
                        "EDU_SELF",
                        "Pendidikan Diri",
                        7000.0,
                        3000.0,
                        "Kursus atau program yang diiktiraf.",
                        listOf("Yuran universiti", "Kursus profesional", "Sijil kemahiran")
                    ),
                    ReliefItem(
                        "f5e6a7b8-c9d0-1234-ef01-567890123456",
                        "SKILLS",
                        "Kemahiran & Latihan",
                        2000.0,
                        500.0,
                        "Kursus peningkatan kemahiran.",
                        listOf("Kursus online", "Bengkel", "Latihan industri")
                    ),
                ),
            ),
            ReliefGroup(
                nama = "Gaya Hidup",
                items = listOf(
                    ReliefItem(
                        "a6f7b8c9-d0e1-2345-f012-678901234567",
                        "LIFESTYLE",
                        "Gaya Hidup",
                        2500.0,
                        1800.0,
                        "Pembelian barangan dan perkhidmatan gaya hidup.",
                        listOf("Buku", "Peralatan sukan", "Langganan gym", "Kasut sukan")
                    ),
                    ReliefItem(
                        "b7a8c9d0-e1f2-3456-0123-789012345678",
                        "SPORTS",
                        "Sukan & Rekreasi",
                        500.0,
                        200.0,
                        "Peralatan sukan dan kemudahan.",
                        listOf("Peralatan sukan", "Yuran kelab sukan")
                    ),
                ),
            ),
            ReliefGroup(
                nama = "Teknologi",
                items = listOf(
                    ReliefItem(
                        "c8b9d0e1-f2a3-4567-1234-890123456789",
                        "TECH",
                        "Peralatan Teknologi",
                        2500.0,
                        2500.0,
                        "Telefon, komputer dan tablet.",
                        listOf("Smartphone", "Laptop", "Tablet")
                    ),
                ),
            )
        )

        val jumlahDiguna = groups.sumOf { g -> g.items.sumOf { it.jumlahDiguna } }
        val hadMaksimum = groups.sumOf { g -> g.items.sumOf { it.hadMaksimum } }

        uiState.update {
            it.copy(
                isLoading = false,
                reliefGroups = groups,
                jumlahDigunaKeseluruhan = jumlahDiguna,
                hadMaksimumKeseluruhan = hadMaksimum,
                showDeadlineBanner = true,
            )
        }
    }

    fun pilihTahun(tahun: TahunTaksiranModel) {
        uiState.update { it.copy(tahunAktif = tahun) }
        // TODO: reload data dari Supabase untuk tahun dipilih
    }

    fun toggleGroup(groupNama: String) {
        uiState.update { state ->
            state.copy(
                reliefGroups = state.reliefGroups.map { group ->
                    if (group.nama == groupNama) group.copy(isExpanded = !group.isExpanded)
                    else group
                }
            )
        }
    }

    fun dismissBanner() {
        uiState.update { it.copy(showDeadlineBanner = false) }
    }

    fun onUrusTahunTaksiran() {
        // TODO: Implementasi tambah tahun baru
        Log.i("DashboardViewModel", "Tambah tahun baru diklik")
    }

    // MARK: Utiliti

    private fun setLoading(loading: Boolean) {
        uiState.update { it.copy(isLoading = loading) }
    }
}
