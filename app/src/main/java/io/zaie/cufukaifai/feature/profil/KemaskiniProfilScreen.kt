package io.zaie.cufukaifai.feature.profil


import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.zaie.cufukaifai.feature.profil.components.EditOptionRow
import io.zaie.cufukaifai.feature.suaikenal.model.MaritalStatus
import io.zaie.cufukaifai.ui.components.AppButton
import io.zaie.cufukaifai.ui.components.AppCounterButton
import io.zaie.cufukaifai.ui.components.AppSection
import io.zaie.cufukaifai.ui.components.AppTopBar

@Composable
fun KemaskiniProfilScreen(
    onBack: () -> Unit,
) {
    // TODO: ambil initial value dari ViewModel / DataStore
    var maritalStatus by rememberSaveable { mutableStateOf(MaritalStatus.SINGLE) }
    var childCount by rememberSaveable { mutableIntStateOf(0) }
    var isOku by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            AppTopBar(
                titleText = "Maklumat Peribadi",
                onPressNavIcon = onBack
            )
        },
        bottomBar = {
            AppButton(
                onPress = {
                    // TODO: simpan ke DataStore / Supabase
                    onBack()
                },
                postitionedAtBottom = true
            ) {
                Text(
                    text = "Simpan",
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(vertical = 4.dp),
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(28.dp),
        ) {
            Spacer(modifier = Modifier.height(4.dp))

            // ── Status Perkahwinan ──
            AppSection(title = "Status Perkahwinan") {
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
            AppSection(title = "Tanggungan Anak") {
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
                            AppCounterButton(label = "−") {
                                childCount = (childCount - 1).coerceAtLeast(0)
                            }
                            Text(
                                text = "$childCount",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                            AppCounterButton(label = "+") {
                                childCount = (childCount + 1).coerceAtMost(20)
                            }
                        }
                    }
                }
            }

            // ── OKU ──
            AppSection(title = "Status OKU") {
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
    }
}
