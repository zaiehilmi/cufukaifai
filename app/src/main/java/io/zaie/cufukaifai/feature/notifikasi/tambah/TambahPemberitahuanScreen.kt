package io.zaie.cufukaifai.feature.notifikasi.tambah

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.zaie.cufukaifai.core.util.keStringTarikh
import io.zaie.cufukaifai.feature.notifikasi.tambah.components.TambahPemberitahuanDatePicker
import io.zaie.cufukaifai.ui.components.AppButton
import io.zaie.cufukaifai.ui.components.AppTopBar
import io.zaie.cufukaifai.ui.icons.HeroiconsCalendarDateRangeOutlined
import kotlinx.datetime.*
import org.koin.androidx.compose.koinViewModel
import java.util.Locale
import kotlin.time.Instant

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TambahPemberitahuanScreen(
    onBack: () -> Unit,
    viewModel: TambahPemberitahuanViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showDatePicker by remember { mutableStateOf(value = false) }

    val localeMs = remember { Locale.forLanguageTag("ms-MY") }
    val topAppBarScrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess) onBack()
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(topAppBarScrollBehavior.nestedScrollConnection),
        topBar = {
            AppTopBar(
                onPressNavIcon = onBack,
                isLoading = uiState.isLoading,
                scrollBehavior = topAppBarScrollBehavior
            )
        },
        bottomBar = {
            AppButton(
                onPress = viewModel::simpan,
                isLoading = uiState.isLoading,
                postitionedAtBottom = true
            ) {
                Text(
                    text = "Simpan Peringatan",
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(vertical = 4.dp),
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
        ) {
            Column(
                modifier = Modifier
                    .padding(horizontal = 28.dp)
                    .padding(top = innerPadding.calculateTopPadding())
                    .padding(bottom = innerPadding.calculateBottomPadding() + 100.dp),
            ) {
                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "Cipta\nPeringatan Baru.",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Setkan peringatan atau pengumuman untuk dipaparkan di Dashboard.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                Spacer(modifier = Modifier.height(40.dp))

                OutlinedTextField(
                    value = uiState.tajuk,
                    onValueChange = viewModel::onTajukChange,
                    label = { Text("Tajuk") },
                    placeholder = { Text("Contoh: Deadline e-BE 2024") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = uiState.subTajuk,
                    onValueChange = viewModel::onSubTajukChange,
                    label = { Text("Sub Tajuk") },
                    placeholder = { Text("Ringkasan pendek untuk banner") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = uiState.kandungan,
                    onValueChange = viewModel::onKandunganChange,
                    label = { Text("Kandungan (Markdown)") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 120.dp),
                    shape = MaterialTheme.shapes.medium,
                )

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "Tempoh Peringatan",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )

                Spacer(modifier = Modifier.height(12.dp))

                Surface(
                    onClick = { showDatePicker = true },
                    shape = MaterialTheme.shapes.extraLarge,
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(24.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .background(
                                    MaterialTheme.colorScheme.primaryContainer,
                                    MaterialTheme.shapes.large
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = HeroiconsCalendarDateRangeOutlined,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (uiState.tarikhMula == uiState.tarikhAkhir) {
                                    uiState.tarikhMula.keStringTarikh(localeMs)
                                } else {
                                    "${uiState.tarikhMula.keStringTarikh(localeMs)} - ${
                                        uiState.tarikhAkhir.keStringTarikh(
                                            localeMs
                                        )
                                    }"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Klik untuk tukar julat tarikh",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                if (showDatePicker) {
                    TambahPemberitahuanDatePicker(
                        onDismiss = { showDatePicker = false },
                        onDatesSelected = { start, end ->
                            start?.let {
                                val date = Instant.fromEpochMilliseconds(it)
                                    .toLocalDateTime(TimeZone.UTC).date
                                viewModel.onTarikhMulaChange(date)
                            }
                            end?.let {
                                val date = Instant.fromEpochMilliseconds(it)
                                    .toLocalDateTime(TimeZone.UTC).date
                                viewModel.onTarikhAkhirChange(date)
                            }
                        },
                        initialSelectedStartDateMillis = LocalDateTime(
                            uiState.tarikhMula,
                            LocalTime(0, 0)
                        )
                            .toInstant(TimeZone.UTC).toEpochMilliseconds(),
                        initialSelectedEndDateMillis = LocalDateTime(
                            uiState.tarikhAkhir,
                            LocalTime(0, 0)
                        )
                            .toInstant(TimeZone.UTC).toEpochMilliseconds()
                    )
                }

                if (uiState.error != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = uiState.error!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Notifikasi Sistem",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Hantar notifikasi ke panel notifikasi peranti",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = uiState.hantarNotifikasiSistem,
                        onCheckedChange = viewModel::onHantarNotifikasiSistemChange
                    )
                }

                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}
