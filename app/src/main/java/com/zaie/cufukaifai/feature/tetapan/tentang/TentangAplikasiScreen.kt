package com.zaie.cufukaifai.feature.tetapan.tentang

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zaie.cufukaifai.R.string.*
import com.zaie.cufukaifai.ui.components.AppButton
import com.zaie.cufukaifai.ui.components.AppLinearWavyProgressIndicator
import com.zaie.cufukaifai.ui.components.AppMenuCard
import com.zaie.cufukaifai.ui.components.AppMenuItem
import com.zaie.cufukaifai.ui.components.AppSectionLabel
import com.zaie.cufukaifai.ui.components.AppTopBar
import com.zaie.cufukaifai.ui.icons.FeatherChevronRight
import com.zaie.cufukaifai.ui.icons.HeroiconsCloud
import com.zaie.cufukaifai.ui.icons.HeroiconsDocumentTextOutlined
import com.zaie.cufukaifai.ui.icons.HeroiconsPuzzlePieceOutlined
import com.zaie.cufukaifai.ui.invoke
import com.zaie.cufukaifai.ui.theme.bottomFade
import com.zaie.cufukaifai.util.AppUpdateChecker
import com.zaie.cufukaifai.util.ItemNotaKemaskini
import com.zaie.cufukaifai.util.KemaskiniTersedia
import com.zaie.cufukaifai.util.PanduanOnboarding
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun TentangAplikasiScreen(
    onBack: () -> Unit,
    viewModel: TentangAplikasiViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(uiState.kemaskiniTersedia?.tag) {
        if (uiState.kemaskiniTersedia != null) {
            viewModel.tandakanDilihat()
        }
    }

    val topAppBarScrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(topAppBarScrollBehavior.nestedScrollConnection)
            .bottomFade(),
        topBar = {
            AppTopBar(
                titleText = tentang_title(),
                onPressNavIcon = onBack,
                scrollBehavior = topAppBarScrollBehavior,
                transparentOnScroll = true,
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(
                    top = innerPadding.calculateTopPadding() + 8.dp,
                    bottom = innerPadding.calculateBottomPadding(),
                    start = 20.dp,
                    end = 20.dp,
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            IdentitiAplikasiHeader(
                versiNama = uiState.versiNama,
            )

            Spacer(modifier = Modifier.height(28.dp))

            KadStatusKemaskini(
                kemaskini = uiState.kemaskiniTersedia,
                sedangSemak = uiState.sedangSemak,
                ralatSemakan = uiState.ralatSemakan,
                sedangMuatTurun = uiState.sedangMuatTurun,
                kemajuanMuatTurun = uiState.kemajuanMuatTurun,
                failApkSediaDipasang = uiState.failApkSediaDipasang,
                ralatMuatTurun = uiState.ralatMuatTurun,
                onPressSemak = viewModel::semakKemaskini,
                onPressKemaskini = viewModel::muatTurunDanPasang,
                onPressPautan = { PanduanOnboarding.bukaPautanLuaran(context, it) },
            )

            Spacer(modifier = Modifier.height(24.dp))

            AppSectionLabel(
                text = tentang_section_pautan(),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
            )

            Spacer(modifier = Modifier.height(8.dp))

            AppMenuCard {
                AppMenuItem(
                    icon = HeroiconsDocumentTextOutlined,
                    title = tentang_pautan_panduan(),
                    subtitle = tentang_pautan_panduan_desc(),
                    onPress = {
                        PanduanOnboarding.bukaPautanLuaran(context, PanduanOnboarding.PANDUAN_URL)
                    },
                    index = 0,
                    count = 3,
                )
                AppMenuItem(
                    icon = HeroiconsCloud,
                    title = tentang_pautan_github(),
                    subtitle = tentang_pautan_github_desc(),
                    onPress = {
                        PanduanOnboarding.bukaPautanLuaran(context, AppUpdateChecker.REPO_URL)
                    },
                    index = 1,
                    count = 3,
                )
                AppMenuItem(
                    icon = HeroiconsDocumentTextOutlined,
                    title = tentang_pautan_keluaran(),
                    subtitle = tentang_pautan_keluaran_desc(),
                    onPress = {
                        PanduanOnboarding.bukaPautanLuaran(context, AppUpdateChecker.RELEASES_URL)
                    },
                    index = 2,
                    count = 3,
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = tentang_pembangun(),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = tentang_hak_cipta(uiState.tahunSemasa),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
private fun IdentitiAplikasiHeader(
    versiNama: String,
) {
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (isPreview) {
            Box(
                modifier = Modifier
                    .size(76.dp)
                    .clip(MaterialTheme.shapes.large)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = HeroiconsPuzzlePieceOutlined,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(36.dp),
                )
            }
        } else {
            val appIcon = remember(context) {
                context.packageManager
                    .getApplicationIcon(context.applicationInfo)
                    .toBitmap()
                    .asImageBitmap()
            }
            Image(
                bitmap = appIcon,
                contentDescription = app_name(),
                modifier = Modifier
                    .size(76.dp)
                    .clip(MaterialTheme.shapes.large),
            )
        }

        Text(
            text = app_name(),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
        )

        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.secondaryContainer,
        ) {
            Text(
                text = "v$versiNama",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun KadStatusKemaskini(
    kemaskini: KemaskiniTersedia?,
    sedangSemak: Boolean,
    ralatSemakan: Boolean,
    sedangMuatTurun: Boolean,
    kemajuanMuatTurun: Float?,
    failApkSediaDipasang: Boolean,
    ralatMuatTurun: Boolean,
    onPressSemak: () -> Unit,
    onPressKemaskini: () -> Unit,
    onPressPautan: (String) -> Unit,
) {
    val adaKemaskini = kemaskini != null
    val containerColor = if (adaKemaskini) {
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
    } else {
        MaterialTheme.colorScheme.surfaceContainerLow
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = containerColor),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (kemaskini != null) {
                val notaKemaskini = remember(kemaskini.nota) {
                    AppUpdateChecker.parseNotaKemaskini(kemaskini.nota)
                }

                Text(
                    text = tentang_kemaskini_tersedia(kemaskini.labelVersi),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )

                if (notaKemaskini.item.isEmpty()) {
                    Text(
                        text = tentang_kemaskini_nota_default(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        notaKemaskini.item.forEachIndexed { index, item ->
                            when (item) {
                                is ItemNotaKemaskini.Tajuk -> {
                                    Text(
                                        text = item.teks,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = if (index > 0) Modifier.padding(top = 6.dp) else Modifier,
                                    )
                                }

                                is ItemNotaKemaskini.Butiran -> {
                                    Text(
                                        text = item.teks,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }

                if (notaKemaskini.pautanChangelog != null) {
                    val labelChangelog = notaKemaskini.julatVersi?.let {
                        tentang_lihat_changelog_julat(it)
                    } ?: tentang_lihat_changelog()

                    Surface(
                        onClick = { onPressPautan(notaKemaskini.pautanChangelog) },
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.55f),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = labelChangelog,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.weight(1f),
                            )
                            Icon(
                                imageVector = FeatherChevronRight,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }

                if (sedangMuatTurun) {
                    AppLinearWavyProgressIndicator(
                        isLoading = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    val peratus = kemajuanMuatTurun?.let { "${(it * 100).toInt()}%" } ?: ""
                    Text(
                        text = tentang_kemaskini_memuat_turun(peratus).trim(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                if (ralatMuatTurun) {
                    Text(
                        text = tentang_kemaskini_ralat_muat_turun(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }

                AppButton(
                    horizontalPadding = 0.dp,
                    enabled = !sedangMuatTurun,
                    isLoading = sedangMuatTurun,
                    onPress = onPressKemaskini,
                ) {
                    Text(
                        text = when {
                            sedangMuatTurun -> tentang_btn_memuat_turun()
                            failApkSediaDipasang -> tentang_btn_pasang()
                            else -> tentang_btn_kemaskini()
                        }
                    )
                }
            } else {
                Text(
                    text = if (ralatSemakan) tentang_status_ralat() else tentang_status_terkini(),
                    style = MaterialTheme.typography.titleSmall,
                    color = if (ralatSemakan) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                )

                AppLinearWavyProgressIndicator(
                    isLoading = sedangSemak,
                    modifier = Modifier.fillMaxWidth(),
                )

                FilledTonalButton(
                    onClick = onPressSemak,
                    enabled = !sedangSemak,
                    shapes = ButtonDefaults.shapes(),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = if (sedangSemak) tetapan_menu_kemaskini_menyemak()
                        else tentang_btn_semak()
                    )
                }
            }
        }
    }
}
