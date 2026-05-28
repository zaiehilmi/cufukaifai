package io.zaie.cufukaifai.feature.pelepasan

import androidx.lifecycle.ViewModel
import io.zaie.cufukaifai.core.model.enum.PelepasanSortOption
import io.zaie.cufukaifai.feature.dashboard.ReliefGroup
import io.zaie.cufukaifai.feature.dashboard.ReliefItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class PelepasanUiState(
    val isLoading: Boolean = true,
    val allGroups: List<ReliefGroup> = emptyList(),
    val query: String = "",
    val sortOption: PelepasanSortOption = PelepasanSortOption.BAKI_TERBANYAK,
) {
    // Flatten semua items dengan group nama sebagai metadata
    data class FlatItem(val item: ReliefItem, val groupNama: String)

    val flatItems: List<FlatItem>
        get() {
            val all = allGroups.flatMap { group ->
                group.items.map { FlatItem(it, group.nama) }
            }

            val filtered = if (query.isBlank()) all
            else all.filter {
                it.item.nama.contains(query, ignoreCase = true) ||
                        it.groupNama.contains(query, ignoreCase = true)
            }

            return when (sortOption) {
                PelepasanSortOption.BAKI_TERBANYAK -> filtered.sortedByDescending { it.item.baki }
                PelepasanSortOption.PERATUSAN_TINGGI -> filtered.sortedByDescending { it.item.peratusan }
                PelepasanSortOption.PERATUSAN_RENDAH -> filtered.sortedBy { it.item.peratusan }
                PelepasanSortOption.NAMA_AZ -> filtered.sortedBy { it.item.nama }
            }
        }
}

class PelepasanViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(PelepasanUiState())
    val uiState: StateFlow<PelepasanUiState> = _uiState.asStateFlow()

    init {
        loadDummyData()
    }

    private fun loadDummyData() {
        // TODO: gantikan dengan Supabase call — ambil SEMUA kategori termasuk yang kosong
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
                        "3", "GLASSES", "Cermin Mata & Lensa", 1000.0, 0.0,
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
                        listOf("Yuran universiti", "Kursus profesional")
                    ),
                    ReliefItem(
                        "5", "SKILLS", "Kemahiran & Latihan", 2000.0, 0.0,
                        "Kursus peningkatan kemahiran.",
                        listOf("Kursus online", "Bengkel")
                    ),
                ),
            ),
            ReliefGroup(
                nama = "Gaya Hidup",
                items = listOf(
                    ReliefItem(
                        "6", "LIFESTYLE", "Gaya Hidup", 2500.0, 1800.0,
                        "Pembelian barangan gaya hidup.",
                        listOf("Buku", "Peralatan sukan", "Kasut sukan")
                    ),
                    ReliefItem(
                        "7", "SPORTS", "Sukan & Rekreasi", 500.0, 0.0,
                        "Peralatan sukan dan kemudahan.",
                        listOf("Peralatan sukan", "Yuran kelab")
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
            ReliefGroup(
                nama = "Keluarga",
                items = listOf(
                    ReliefItem(
                        "9", "SPOUSE", "Suami/Isteri", 4000.0, 0.0,
                        "Pelepasan untuk suami atau isteri.",
                        listOf("Pendapatan suami/isteri")
                    ),
                    ReliefItem(
                        "10", "CHILD", "Anak", 2000.0, 0.0,
                        "Pelepasan untuk setiap anak.",
                        listOf("Anak di bawah 18 tahun")
                    ),
                ),
            ),
        )
        _uiState.update { it.copy(allGroups = groups, isLoading = false) }
    }

    fun setQuery(value: String) =
        _uiState.update { it.copy(query = value) }

    fun setSortOption(option: PelepasanSortOption) =
        _uiState.update { it.copy(sortOption = option) }
}
