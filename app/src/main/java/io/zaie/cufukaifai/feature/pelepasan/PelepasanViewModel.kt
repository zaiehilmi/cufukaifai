package io.zaie.cufukaifai.feature.pelepasan

import androidx.lifecycle.ViewModel
import io.zaie.cufukaifai.core.model.enum.PelepasanSortOption
import io.zaie.cufukaifai.feature.dashboard.ReliefGroup
import io.zaie.cufukaifai.feature.dashboard.ReliefItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import org.koin.core.annotation.KoinViewModel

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

@KoinViewModel
class PelepasanViewModel : ViewModel() {

    val uiState: StateFlow<PelepasanUiState>
        field = MutableStateFlow(PelepasanUiState())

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
                        0.0,
                        "Cermin mata atau lensa sentuh dengan preskripsi.",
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
                        listOf("Yuran universiti", "Kursus profesional")
                    ),
                    ReliefItem(
                        "f5e6a7b8-c9d0-1234-ef01-567890123456",
                        "SKILLS",
                        "Kemahiran & Latihan",
                        2000.0,
                        0.0,
                        "Kursus peningkatan kemahiran.",
                        listOf("Kursus online", "Bengkel")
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
                        "Pembelian barangan gaya hidup.",
                        listOf("Buku", "Peralatan sukan", "Kasut sukan")
                    ),
                    ReliefItem(
                        "b7a8c9d0-e1f2-3456-0123-789012345678",
                        "SPORTS",
                        "Sukan & Rekreasi",
                        500.0,
                        0.0,
                        "Peralatan sukan dan kemudahan.",
                        listOf("Peralatan sukan", "Yuran kelab")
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
            ),
            ReliefGroup(
                nama = "Keluarga",
                items = listOf(
                    ReliefItem(
                        "d9c0e1f2-a3b4-5678-2345-901234567890",
                        "SPOUSE",
                        "Suami/Isteri",
                        4000.0,
                        0.0,
                        "Pelepasan untuk suami atau isteri.",
                        listOf("Pendapatan suami/isteri")
                    ),
                    ReliefItem(
                        "e0d1f2a3-b4c5-6789-3456-012345678901", "CHILD", "Anak", 2000.0, 0.0,
                        "Pelepasan untuk setiap anak.",
                        listOf("Anak di bawah 18 tahun")
                    ),
                ),
            ),
        )
        uiState.update { it.copy(allGroups = groups, isLoading = false) }
    }

    fun setQuery(value: String) =
        uiState.update { it.copy(query = value) }

    fun setSortOption(option: PelepasanSortOption) =
        uiState.update { it.copy(sortOption = option) }
}
