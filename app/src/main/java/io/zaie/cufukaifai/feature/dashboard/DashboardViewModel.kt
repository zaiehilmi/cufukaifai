package io.zaie.cufukaifai.feature.dashboard


import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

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

data class TahunTaksiran(
    val id: String,
    val tahun: Int,
    val tarikhExpire: String,
    val hariSebelumDeadline: Int,
)

data class DashboardUiState(
    val isLoading: Boolean = true,
    val tahunList: List<TahunTaksiran> = emptyList(),
    val tahunAktif: TahunTaksiran? = null,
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

class DashboardViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init {
        loadDummyData()
    }

    private fun loadDummyData() {
        val tahunList = listOf(
            TahunTaksiran("1", 2024, "30 Apr 2025", 0),
            TahunTaksiran("2", 2023, "30 Apr 2024", 0),
        )

        val groups = listOf(
            ReliefGroup(
                nama = "Kesihatan",
                items = listOf(
                    ReliefItem(
                        "1", "MEDICAL", "Perubatan & Rawatan", 10000.0, 1200.0,
                        "Perbelanjaan rawatan diri, suami/isteri atau anak.",
                        listOf("Klinik swasta", "Hospital", "Ubat preskripsi")
                    ),
                    ReliefItem(
                        "2", "DENTAL", "Pergigian", 1000.0, 350.0,
                        "Rawatan pergigian asas.",
                        listOf("Scaling gigi", "Cabut gigi", "Tampalan")
                    ),
                    ReliefItem(
                        "3", "GLASSES", "Cermin Mata & Lensa", 1000.0, 800.0,
                        "Cermin mata atau lensa sentuh dengan preskripsi.",
                        listOf("Cermin mata preskripsi", "Lensa sentuh")
                    ),
                ),
            ),
            ReliefGroup(
                nama = "Pendidikan",
                items = listOf(
                    ReliefItem(
                        "4", "EDU_SELF", "Pendidikan Diri", 7000.0, 3000.0,
                        "Kursus atau program yang diiktiraf.",
                        listOf("Yuran universiti", "Kursus profesional", "Sijil kemahiran")
                    ),
                    ReliefItem(
                        "5", "SKILLS", "Kemahiran & Latihan", 2000.0, 500.0,
                        "Kursus peningkatan kemahiran.",
                        listOf("Kursus online", "Bengkel", "Latihan industri")
                    ),
                ),
            ),
            ReliefGroup(
                nama = "Gaya Hidup",
                items = listOf(
                    ReliefItem(
                        "6", "LIFESTYLE", "Gaya Hidup", 2500.0, 1800.0,
                        "Pembelian barangan dan perkhidmatan gaya hidup.",
                        listOf("Buku", "Peralatan sukan", "Langganan gym", "Kasut sukan")
                    ),
                    ReliefItem(
                        "7", "SPORTS", "Sukan & Rekreasi", 500.0, 200.0,
                        "Peralatan sukan dan kemudahan.",
                        listOf("Peralatan sukan", "Yuran kelab sukan")
                    ),
                ),
            ),
            ReliefGroup(
                nama = "Teknologi",
                items = listOf(
                    ReliefItem(
                        "8", "TECH", "Peralatan Teknologi", 2500.0, 2500.0,
                        "Telefon, komputer dan tablet.",
                        listOf("Smartphone", "Laptop", "Tablet")
                    ),
                ),
            ),
        )

        val jumlahDiguna = groups.sumOf { g -> g.items.sumOf { it.jumlahDiguna } }
        val hadMaksimum = groups.sumOf { g -> g.items.sumOf { it.hadMaksimum } }

        _uiState.update {
            it.copy(
                isLoading = false,
                tahunList = tahunList,
                tahunAktif = tahunList.first(),
                reliefGroups = groups,
                jumlahDigunaKeseluruhan = jumlahDiguna,
                hadMaksimumKeseluruhan = hadMaksimum,
                showDeadlineBanner = true,
            )
        }
    }

    fun pilihTahun(tahun: TahunTaksiran) {
        _uiState.update { it.copy(tahunAktif = tahun) }
        // TODO: reload data dari Supabase untuk tahun dipilih
    }

    fun toggleGroup(groupNama: String) {
        _uiState.update { state ->
            state.copy(
                reliefGroups = state.reliefGroups.map { group ->
                    if (group.nama == groupNama) group.copy(isExpanded = !group.isExpanded)
                    else group
                }
            )
        }
    }

    fun dismissBanner() {
        _uiState.update { it.copy(showDeadlineBanner = false) }
    }
}