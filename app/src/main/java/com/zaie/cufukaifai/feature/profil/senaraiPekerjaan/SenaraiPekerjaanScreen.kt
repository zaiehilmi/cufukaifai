package com.zaie.cufukaifai.feature.profil.senaraiPekerjaan

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zaie.cufukaifai.feature.profil.senaraiPekerjaan.components.PekerjaanBottomSheet
import com.zaie.cufukaifai.feature.profil.senaraiPekerjaan.components.PekerjaanTimelineItem
import com.zaie.cufukaifai.ui.components.AppTopBar
import com.zaie.cufukaifai.ui.icons.FeatherPlus
import com.zaie.cufukaifai.ui.theme.bottomFade
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SenaraiPekerjaanScreen(
    onBack: () -> Unit,
    onButiranPekerjaan: (tahunId: String, id: String) -> Unit,
    viewModel: SenaraiPekerjaanViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showAddSheet by remember { mutableStateOf(false) }
    var pekerjaanIdPadam by remember { mutableStateOf<String?>(null) }
    val topAppBarScrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(topAppBarScrollBehavior.nestedScrollConnection)
            .bottomFade(),
        topBar = {
            AppTopBar(
                titleText = "Pekerjaan",
                onPressNavIcon = onBack,
                isLoading = uiState.isLoading,
                scrollBehavior = topAppBarScrollBehavior,
            )
        },
        floatingActionButton = {
            if (uiState.tahunList.isNotEmpty()) {
                ExtendedFloatingActionButton(
                    onClick = { showAddSheet = true },
                    icon = { Icon(FeatherPlus, contentDescription = null) },
                    text = { Text("Tambah Pekerjaan") },
                    shape = MaterialTheme.shapes.extraLarge,
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                    contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                )
            }
        }
    ) { innerPadding ->
        if (uiState.senaraiPekerjaan.isEmpty() && !uiState.isLoading) {
            Box(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Tiada rekod pekerjaan.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    top = innerPadding.calculateTopPadding() + 16.dp,
                    bottom = innerPadding.calculateBottomPadding() + 100.dp,
                ),
            ) {
                itemsIndexed(uiState.senaraiPekerjaan, key = { _, p -> p.id }) { index, pekerjaan ->
                    PekerjaanTimelineItem(
                        pekerjaan = pekerjaan,
                        isFirst = index == 0,
                        isLast = index == uiState.senaraiPekerjaan.lastIndex,
                        onPress = { onButiranPekerjaan(pekerjaan.tahunId, pekerjaan.id) },
                        onDelete = { pekerjaanIdPadam = pekerjaan.id }
                    )
                }
            }
        }
    }

    if (showAddSheet) {
        uiState.tahunList.firstOrNull()?.id?.let { tahunId ->
            PekerjaanBottomSheet(
                tahunId = tahunId,
                onDismiss = { showAddSheet = false },
                onSuccess = {}
            )
        }
    }

    if (pekerjaanIdPadam != null) {
        val namaMajikan = uiState.senaraiPekerjaan.find { it.id == pekerjaanIdPadam }?.namaMajikan
            ?: "pekerjaan ini"
        AlertDialog(
            onDismissRequest = { pekerjaanIdPadam = null },
            shape = MaterialTheme.shapes.extraLarge,
            title = {
                Text(
                    text = "Padam Rekod?",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            },
            text = {
                Text(
                    text = "Adakah anda pasti untuk memadam rekod perkhidmatan di \"$namaMajikan\"?",
                    style = MaterialTheme.typography.bodyMedium,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        pekerjaanIdPadam?.let { viewModel.padamPekerjaan(it) }
                        pekerjaanIdPadam = null
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error,
                    ),
                ) { Text("Padam") }
            },
            dismissButton = {
                TextButton(onClick = { pekerjaanIdPadam = null }) { Text("Batal") }
            },
        )
    }
}
