package io.zaie.cufukaifai.feature.acara.tambah

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.zaie.cufukaifai.feature.acara.tambah.components.PilihTarikhCard
import io.zaie.cufukaifai.ui.components.AppButton
import io.zaie.cufukaifai.ui.components.AppTopBar
import io.zaie.cufukaifai.ui.components.TetapanSwitch
import io.zaie.cufukaifai.ui.theme.bottomFade
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TambahAcaraScreen(
    onBack: () -> Unit,
    viewModel: TambahAcaraViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val topAppBarScrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess) onBack()
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(topAppBarScrollBehavior.nestedScrollConnection)
            .bottomFade(),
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
                positionedAtBottom = true
            ) {
                Text(
                    text = "Simpan Acara",
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(top = innerPadding.calculateTopPadding())
                .padding(bottom = innerPadding.calculateBottomPadding() + 100.dp),
        ) {
            Text(
                text = "Cipta\nAcara Baru.",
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
                text = "Tempoh Acara",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )

            Spacer(modifier = Modifier.height(12.dp))

            PilihTarikhCard(
                tarikhMula = uiState.tarikhMula,
                tarikhAkhir = uiState.tarikhAkhir,
                onTarikhMulaChange = viewModel::onTarikhMulaChange,
                onTarikhAkhirChange = viewModel::onTarikhAkhirChange
            )

            if (uiState.error != null) {
                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = uiState.error!!,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            TetapanSwitch(
                tajuk = "Notifikasi Sistem",
                subTajuk = "Hantar notifikasi ke panel notifikasi peranti",
                checkedState = uiState.hantarNotifikasiSistem,
                onCheckedChange = viewModel::onHantarNotifikasiSistemChange
            )

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
