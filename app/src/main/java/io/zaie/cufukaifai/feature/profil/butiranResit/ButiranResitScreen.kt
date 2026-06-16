package io.zaie.cufukaifai.feature.profil.butiranResit

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import io.zaie.cufukaifai.core.util.formatRM
import io.zaie.cufukaifai.core.util.keStringTarikh
import io.zaie.cufukaifai.ui.components.AppTopBar
import io.zaie.cufukaifai.ui.icons.FeatherEdit2
import io.zaie.cufukaifai.ui.icons.FeatherTrash2
import io.zaie.cufukaifai.ui.icons.HeroiconsCalendar
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ButiranResitScreen(
    resitId: String,
    onBack: () -> Unit,
    onEdit: (String) -> Unit,
    onPreview: (String, String) -> Unit,
    viewModel: ButiranResitViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(resitId) {
        viewModel.loadResit(resitId)
    }

    LaunchedEffect(uiState.isDeleted) {
        if (uiState.isDeleted) {
            onBack()
        }
    }

    Scaffold(
        topBar = {
            AppTopBar(
                titleText = "Butiran Resit",
                onPressNavIcon = onBack,
                actions = {
                    IconButton(onClick = { onEdit(resitId) }) {
                        Icon(FeatherEdit2, contentDescription = "Edit")
                    }
                    IconButton(onClick = viewModel::padamResit) {
                        Icon(
                            FeatherTrash2,
                            contentDescription = "Padam",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        if (uiState.isLoading && uiState.resit == null) {
            Box(
                Modifier
                    .fillMaxSize()
                    .padding(innerPadding), contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            uiState.resit?.let { resit ->
                Column(
                    modifier = Modifier
                        .padding(innerPadding)
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Gambar Preview Card
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(240.dp)
                            .clickable {
                                resit.gambarUrl?.let { onPreview(it, resit.vendor ?: "Resit") }
                            },
                        shape = MaterialTheme.shapes.extraLarge,
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            if (!resit.gambarUrl.isNullOrBlank()) {
                                AsyncImage(
                                    model = resit.gambarUrl,
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .fillMaxWidth()
                                        .background(
                                            MaterialTheme.colorScheme.surfaceVariant.copy(
                                                alpha = 0.7f
                                            )
                                        )
                                        .padding(8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        "Tekan untuk besarkan",
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }
                            } else {
                                Text("Tiada Gambar", style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }

                    // Maklumat
                    Text(
                        text = resit.vendor ?: "Tiada Nama Vendor",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            HeroiconsCalendar,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = resit.tarikh.keStringTarikh(),
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }

                    HorizontalDivider()

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Jumlah", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = resit.amaun.formatRM(),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    if (!resit.nota.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Nota", style = MaterialTheme.typography.titleSmall)
                        Surface(
                            tonalElevation = 2.dp,
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = resit.nota!!,
                                modifier = Modifier.padding(12.dp),
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }
        }
    }
}
