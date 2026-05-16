package io.zaie.cufukaifai.feature.pelepasan.butiran


import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.zaie.cufukaifai.ui.icons.FeatherChevronLeft
import io.zaie.cufukaifai.ui.icons.FeatherPlus
import io.zaie.cufukaifai.ui.icons.FluentuiSystemIconsReceiptFilled
import io.zaie.cufukaifai.ui.icons.HeroiconsCalendar
import io.zaie.cufukaifai.util.formatRM
import java.text.NumberFormat
import java.util.Locale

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
        ResitItem("1", "Popular Bookstore", "12 Jan 2024", 89.90, "Buku programming", true),
        ResitItem("2", "Decathlon", "3 Feb 2024", 299.00, "Kasut lari", true),
        ResitItem("3", "Celebrity Fitness", "1 Mac 2024", 188.00, "Yuran bulanan gym"),
        ResitItem("4", "Maxis", "5 Mac 2024", 98.00, "Langganan internet", false),
        ResitItem("5", "Apple Store", "20 Mac 2024", 1200.00, "iPad", true),
    ),
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ButiranPelepasanScreen(
    kategoriId: String,
    onBack: () -> Unit,
    onTambahResit: (String) -> Unit,
) {
    val detail = getDummyDetail(kategoriId)

    // Spring animation untuk progress — lebih expressive dari tween biasa
    val animatedProgress by animateFloatAsState(
        targetValue = detail.peratusan,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow,
        ),
        label = "progressSpring",
    )

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding(),
                contentPadding = PaddingValues(bottom = 100.dp),
            ) {
                // ── App bar ──
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(onClick = onBack) {
                            Icon(
                                imageVector = FeatherChevronLeft,
                                contentDescription = "Kembali",
                            )
                        }
                        Text(
                            text = detail.nama,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }

                // ── Hero card — expressive gradient + spring progress ──
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                            .clip(MaterialTheme.shapes.extraLarge)
                            .background(
                                brush = Brush.linearGradient(
                                    colors = listOf(
                                        MaterialTheme.colorScheme.primaryContainer,
                                        MaterialTheme.colorScheme.secondaryContainer,
                                    )
                                )
                            )
                            .padding(24.dp),
                    ) {
                        Column {
                            // Peratusan besar — expressive typography
                            Text(
                                text = "${(detail.peratusan * 100).toInt()}%",
                                fontSize = 56.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                lineHeight = 56.sp,
                            )

                            Text(
                                text = "daripada had digunakan",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.6f),
                            )

                            Spacer(modifier = Modifier.height(20.dp))

                            // Custom thick progress bar — expressive
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(12.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(
                                        MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.15f)
                                    ),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(animatedProgress)
                                        .height(12.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(MaterialTheme.colorScheme.primary),
                                )
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // RM breakdown
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                AmountLabel(
                                    label = "Digunakan",
                                    amount = detail.jumlahDiguna.formatRM(),
                                )
                                AmountLabel(
                                    label = "Baki",
                                    amount = detail.baki.formatRM(),
                                    align = Alignment.End,
                                )
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = "Had Maksimum: ${detail.hadMaksimum.formatRM()}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.5f),
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))
                }

                // ── Info section ──
                item {
                    Column(
                        modifier = Modifier.padding(horizontal = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        SectionLabel("Tentang Pelepasan Ini")

                        Text(
                            text = detail.deskripsi,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 22.sp,
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        SectionLabel("Contoh Item Yang Layak")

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

                        SectionLabel("Resit (${detail.resitList.size})")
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
                    ResitCard(
                        resit = resit,
                        modifier = Modifier.padding(horizontal = 20.dp),
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }

            // ── FAB — expressive extended FAB ──
            ExtendedFloatingActionButton(
                onClick = { onTambahResit(kategoriId) },
                icon = {
                    Icon(
                        imageVector = FeatherPlus,
                        contentDescription = null,
                    )
                },
                text = { Text("Tambah Resit") },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .navigationBarsPadding()
                    .padding(end = 20.dp, bottom = 24.dp),
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = MaterialTheme.shapes.extraLarge,
            )
        }
    }
}

// ── Components ──

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
        letterSpacing = 1.sp,
    )
}

@Composable
private fun AmountLabel(
    label: String,
    amount: String,
    align: Alignment.Horizontal = Alignment.Start,
) {
    Column(horizontalAlignment = align) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.6f),
        )
        Text(
            text = amount,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
        )
    }
}

@Composable
private fun ResitCard(
    resit: ResitItem,
    modifier: Modifier = Modifier,
) {
    val format = NumberFormat.getNumberInstance(Locale("ms", "MY"))
    format.minimumFractionDigits = 2

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Icon bulat — expressive shape
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(50))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = FluentuiSystemIconsReceiptFilled,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(22.dp),
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = resit.vendor,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (resit.nota != null) {
                    Text(
                        text = resit.nota,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = HeroiconsCalendar,
                        contentDescription = null,
                        modifier = Modifier.size(12.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                    )
                    Text(
                        text = resit.tarikh,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                    )
                }
            }

            Text(
                text = "RM ${format.format(resit.amaun)}",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}