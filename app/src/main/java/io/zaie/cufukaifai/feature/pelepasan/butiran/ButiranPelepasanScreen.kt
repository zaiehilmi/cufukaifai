package io.zaie.cufukaifai.feature.pelepasan.butiran

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.zaie.cufukaifai.feature.pelepasan.butiran.components.ButiranPelepasanSectionTitle
import io.zaie.cufukaifai.feature.pelepasan.butiran.components.KesimpulanButiranPelepasanCard
import io.zaie.cufukaifai.feature.pelepasan.butiran.components.ResitUntukPelepasanItem
import io.zaie.cufukaifai.ui.components.AppTopBar
import io.zaie.cufukaifai.ui.icons.FeatherPlus
import io.zaie.cufukaifai.ui.icons.FluentuiSystemIconsReceiptFilled

// ── Dummy models — migrate ke core:model kemudian ──

data class ResitItem(
    val id: String,
    val vendor: String,
    val tarikh: String,
    val amaun: Double,
    val nota: String? = null,
    val adaGambar: Boolean = false,
)

data class ReliefDetailData(
    val id: String,
    val nama: String,
    val deskripsi: String,
    val hadMaksimum: Double,
    val jumlahDiguna: Double,
    val contohItem: List<String>,
    val resitList: List<ResitItem>,
) {
    val baki: Double get() = (hadMaksimum - jumlahDiguna).coerceAtLeast(0.0)
    val peratusan: Float
        get() = if (hadMaksimum > 0)
            (jumlahDiguna / hadMaksimum).toFloat().coerceIn(0f, 1f) else 0f
}


// Dummy data — gantikan dengan Supabase call kemudian
private fun getDummyDetail(kategoriId: String) = ReliefDetailData(
    id = kategoriId,
    nama = "Gaya Hidup",
    deskripsi = "Pelepasan untuk pembelian barangan dan perkhidmatan yang meningkatkan kualiti hidup, termasuk bahan bacaan, peralatan sukan, dan langganan internet.",
    hadMaksimum = 2500.0,
    jumlahDiguna = 1800.0,
    contohItem = listOf(
        "Buku & majalah", "Peralatan sukan", "Kasut sukan",
        "Langganan gym", "Komputer / tablet", "Telefon pintar",
        "Langganan internet", "Yuran kelas sukan",
    ),
    resitList = listOf(
        ResitItem(
            "f1e2d3c4-b5a6-4789-8901-abcdef123456",
            "Popular Bookstore",
            "12 Jan 2024",
            89.90,
            "Buku programming",
            true
        ),
        ResitItem(
            "e2d3c4b5-a6f7-4890-9012-bcdef0123456",
            "Decathlon",
            "3 Feb 2024",
            299.00,
            "Kasut lari",
            true
        ),
        ResitItem(
            "d3c4b5a6-f7e8-4901-0123-cdef01234567",
            "Celebrity Fitness",
            "1 Mac 2024",
            188.00,
            "Yuran bulanan gym"
        ),
        ResitItem(
            "c4b5a6f7-e8d9-4012-1234-def012345678",
            "Maxis",
            "5 Mac 2024",
            98.00,
            "Langganan internet",
            false
        ),
        ResitItem(
            "b5a6f7e8-d9c0-4123-2345-ef0123456789",
            "Apple Store",
            "20 Mac 2024",
            1200.00,
            "iPad",
            true
        ),
    ),
)

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun ButiranPelepasanScreen(
    kategoriId: String,
    onBack: () -> Unit,
    onTambahResit: (String) -> Unit,
) {
    val detail = getDummyDetail(kategoriId)

    val topAppBarScrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

    Scaffold(
        modifier = Modifier.nestedScroll(topAppBarScrollBehavior.nestedScrollConnection),
        topBar = {
            AppTopBar(
                titleText = "Gaya Hidup",
                onPressNavIcon = onBack,
                scrollBehavior = topAppBarScrollBehavior
            )
        },
        floatingActionButton = {
            SmallExtendedFloatingActionButton(
                onClick = { onTambahResit(kategoriId) },
                icon = {
                    Icon(
                        imageVector = FeatherPlus,
                        contentDescription = null,
                    )
                },
                text = { Text("Tambah Resit") },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                top = innerPadding.calculateTopPadding(),
                bottom = innerPadding.calculateBottomPadding() + 80.dp
            ),
        ) {
            item {
                KesimpulanButiranPelepasanCard(
                    modifier = Modifier.padding(bottom = 20.dp),
                    peratusan = detail.peratusan,
                    hadMaksimum = detail.hadMaksimum,
                    baki = detail.baki,
                    jumlahTelahDigunakan = detail.jumlahDiguna
                )
            }

            // ── Info section ──
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    ButiranPelepasanSectionTitle("Tentang Pelepasan Ini")

                    Text(
                        text = detail.deskripsi,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 22.sp,
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    ButiranPelepasanSectionTitle("Contoh Item Yang Layak")

                    // Chips untuk contoh item — expressive FlowRow
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        detail.contohItem.forEach { item ->
                            SuggestionChip(
                                onClick = {},
                                label = {
                                    Text(
                                        text = item,
                                        style = MaterialTheme.typography.labelMedium,
                                    )
                                },
                                shape = MaterialTheme.shapes.extraLarge,
                                colors = SuggestionChipDefaults.suggestionChipColors(
                                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                    labelColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                ),
                                border = null,
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    ButiranPelepasanSectionTitle("Resit (${detail.resitList.size})")
                }

                Spacer(modifier = Modifier.height(8.dp))
            }

            // ── Resit list ──
            if (detail.resitList.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 40.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = FluentuiSystemIconsReceiptFilled,
                                contentDescription = null,
                                modifier = Modifier.size(48.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f),
                            )
                            Text(
                                text = "Tiada resit lagi",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                            )
                            Text(
                                text = "Tekan + untuk tambah resit pertama",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                            )
                        }
                    }
                }
            }

            items(
                items = detail.resitList,
                key = { it.id },
            ) { resit ->
                ResitUntukPelepasanItem(
                    resit = resit,
                    modifier = Modifier.padding(horizontal = 20.dp),
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}
