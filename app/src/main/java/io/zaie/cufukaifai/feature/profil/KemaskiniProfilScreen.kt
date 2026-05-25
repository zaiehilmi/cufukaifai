package io.zaie.cufukaifai.feature.profil


import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.zaie.cufukaifai.feature.suaikenal.model.MaritalStatus
import io.zaie.cufukaifai.ui.icons.FeatherChevronLeft

@Composable
fun KemaskiniProfilScreen(
    onBack: () -> Unit,
) {
    // TODO: ambil initial value dari ViewModel / DataStore
    var maritalStatus by rememberSaveable { mutableStateOf(MaritalStatus.SINGLE) }
    var childCount by rememberSaveable { mutableIntStateOf(0) }
    var isOku by rememberSaveable { mutableStateOf(false) }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            // ── App bar ──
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
                    text = "Maklumat Peribadi",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(28.dp),
            ) {
                Spacer(modifier = Modifier.height(4.dp))

                // ── Status Perkahwinan ──
                EditSection(title = "Status Perkahwinan") {
                    EditOptionRow(
                        label = "Bujang",
                        isSelected = maritalStatus == MaritalStatus.SINGLE,
                        onClick = { maritalStatus = MaritalStatus.SINGLE },
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    EditOptionRow(
                        label = "Berkahwin",
                        isSelected = maritalStatus == MaritalStatus.MARRIED,
                        onClick = { maritalStatus = MaritalStatus.MARRIED },
                    )
                }

                // ── Tanggungan Anak ──
                EditSection(title = "Tanggungan Anak") {
                    EditOptionRow(
                        label = "Tiada",
                        isSelected = childCount == 0,
                        onClick = { childCount = 0 },
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    EditOptionRow(
                        label = "Ada anak",
                        isSelected = childCount > 0,
                        onClick = { if (childCount == 0) childCount = 1 },
                    )
                    if (childCount > 0) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Bilangan anak",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(16.dp),
                            ) {
                                CounterButton(label = "−") {
                                    childCount = (childCount - 1).coerceAtLeast(0)
                                }
                                Text(
                                    text = "$childCount",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                )
                                CounterButton(label = "+") {
                                    childCount = (childCount + 1).coerceAtMost(20)
                                }
                            }
                        }
                    }
                }

                // ── OKU ──
                EditSection(title = "Status OKU") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text(
                                text = "Saya seorang OKU",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "Pelepasan tambahan sehingga RM6,000",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                            )
                        }
                        Switch(
                            checked = isOku,
                            onCheckedChange = { isOku = it },
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
            }

            // ── Save button ──
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .navigationBarsPadding()
                    .padding(bottom = 24.dp),
            ) {
                Button(
                    onClick = {
                        // TODO: simpan ke DataStore / Supabase
                        onBack()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.extraLarge,
                ) {
                    Text(
                        text = "Simpan",
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(vertical = 4.dp),
                    )
                }
            }
        }
    }
}

// ── Reusable components ──

@Composable
private fun EditSection(
    title: String,
    content: @Composable () -> Unit,
) {
    Column {
        Text(
            text = title.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
        )
        Spacer(modifier = Modifier.height(10.dp))
        content()
    }
}

@Composable
private fun EditOptionRow(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
            color = if (isSelected) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.onSurface,
        )
        if (isSelected) {
            Icon(
                imageVector = FeatherChevronLeft,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .size(16.dp)
                    .run { this },
            )
        }
    }
}

// ── Counter button yang boleh diguna semula ──
// (Letakkan dalam package yang betul bila refactor kemudian)

@Composable
fun CounterButton(
    label: String,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(32.dp)
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
        )
    }
}
