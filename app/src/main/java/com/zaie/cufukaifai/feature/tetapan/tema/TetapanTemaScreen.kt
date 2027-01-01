package com.zaie.cufukaifai.feature.tetapan.tema

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedToggleButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zaie.cufukaifai.R.string.*
import com.zaie.cufukaifai.core.model.enum.ModTema
import com.zaie.cufukaifai.core.model.enum.PilihanTema
import com.zaie.cufukaifai.core.model.enum.SumberWarnaTema
import com.zaie.cufukaifai.feature.tetapan.tema.components.KadPratontonTema
import com.zaie.cufukaifai.ui.components.AppButton
import com.zaie.cufukaifai.ui.components.AppMenuCard
import com.zaie.cufukaifai.ui.components.AppSectionLabel
import com.zaie.cufukaifai.ui.components.AppTopBar
import com.zaie.cufukaifai.ui.deskripsiRes
import com.zaie.cufukaifai.ui.icons.HeroiconsMoon
import com.zaie.cufukaifai.ui.icons.HeroiconsSun
import com.zaie.cufukaifai.ui.icons.HeroiconsSwatch
import com.zaie.cufukaifai.ui.invoke
import com.zaie.cufukaifai.ui.labelRes
import com.zaie.cufukaifai.ui.theme.CufukaifaiTheme
import com.zaie.cufukaifai.ui.theme.bottomFade
import com.zaie.cufukaifai.ui.theme.skemaWarnaBagi
import org.koin.androidx.compose.koinViewModel

@Composable
fun TetapanTemaScreen(
    onBack: () -> Unit,
    viewModel: TetapanTemaViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    TetapanTemaContent(
        uiState = uiState,
        onBack = onBack,
        onPilihModTema = viewModel::pilihModTema,
        onPilihSumberWarna = viewModel::pilihSumberWarna,
        onSimpan = { viewModel.simpanTema(onSelesai = onBack) },
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun TetapanTemaContent(
    uiState: TetapanTemaUiState,
    onBack: () -> Unit,
    onPilihModTema: (ModTema) -> Unit,
    onPilihSumberWarna: (SumberWarnaTema) -> Unit,
    onSimpan: () -> Unit,
) {
    val topAppBarScrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    val drafDarkTheme = when (uiState.drafModTema) {
        ModTema.IKUT_SISTEM -> isSystemInDarkTheme()
        ModTema.CERAH -> false
        ModTema.GELAP -> true
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(topAppBarScrollBehavior.nestedScrollConnection)
            .bottomFade(),
        topBar = {
            AppTopBar(
                titleText = tema_title(),
                onPressNavIcon = onBack,
                scrollBehavior = topAppBarScrollBehavior,
            )
        },
        bottomBar = {
            AppButton(
                onPress = onSimpan,
                enabled = uiState.adaPerubahan && !uiState.sedangMenyimpan,
                isLoading = uiState.sedangMenyimpan,
                positionedAtBottom = true,
            ) {
                Text(text = tema_btn_simpan())
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(
                    top = innerPadding.calculateTopPadding() + 8.dp,
                    bottom = innerPadding.calculateBottomPadding() + 24.dp,
                ),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            AppSectionLabel(
                text = tema_section_pratonton(),
                modifier = Modifier.padding(horizontal = 4.dp),
            )

            KadPratontonTema(
                drafPilihan = uiState.drafPilihan,
                adaPerubahan = uiState.adaPerubahan,
            )

            Spacer(modifier = Modifier.height(4.dp))

            AppSectionLabel(
                text = tema_section_mod(),
                modifier = Modifier.padding(horizontal = 4.dp),
            )

            KumpulanPilihanModTema(
                modDipilih = uiState.drafModTema,
                onPilihMod = onPilihModTema,
            )

            Spacer(modifier = Modifier.height(4.dp))

            AppSectionLabel(
                text = tema_section_warna(),
                modifier = Modifier.padding(horizontal = 4.dp),
            )

            AppMenuCard {
                val senaraiSumber = SumberWarnaTema.entries
                senaraiSumber.forEachIndexed { index, sumber ->
                    val skema = skemaWarnaBagi(
                        sumberWarna = sumber,
                        darkTheme = drafDarkTheme,
                    )
                    val dipilih = uiState.drafSumberWarna == sumber

                    SegmentedListItem(
                        onClick = { onPilihSumberWarna(sumber) },
                        shapes = ListItemDefaults.segmentedShapes(
                            index = index,
                            count = senaraiSumber.size,
                        ),
                        colors = ListItemDefaults.segmentedColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        ),
                        verticalAlignment = Alignment.CenterVertically,
                        leadingContent = {
                            SwatchSumberWarna(
                                warnaUtama = skema.primary,
                                warnaSekunder = skema.secondary,
                                warnaTiga = skema.tertiaryContainer,
                            )
                        },
                        supportingContent = {
                            Text(
                                text = stringResource(sumber.deskripsiRes()),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        },
                        trailingContent = {
                            RadioButton(
                                selected = dipilih,
                                onClick = null,
                            )
                        },
                    ) {
                        Text(
                            text = stringResource(sumber.labelRes()),
                            style = MaterialTheme.typography.bodyMediumEmphasized,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun KumpulanPilihanModTema(
    modDipilih: ModTema,
    onPilihMod: (ModTema) -> Unit,
) {
    val senaraiMod = ModTema.entries
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy((-1).dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        senaraiMod.forEachIndexed { index, mod ->
            val dipilih = mod == modDipilih
            val bentuk = when {
                senaraiMod.size == 1 -> ToggleButtonDefaults.shapesFor(ButtonDefaults.MinHeight)
                index == 0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                index == senaraiMod.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
            }

            OutlinedToggleButton(
                checked = dipilih,
                onCheckedChange = { if (it) onPilihMod(mod) },
                shapes = bentuk,
                modifier = Modifier.weight(1f),
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = mod.ikon(),
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = stringResource(mod.labelRes()),
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

private fun ModTema.ikon(): ImageVector = when (this) {
    ModTema.IKUT_SISTEM -> HeroiconsSwatch
    ModTema.CERAH -> HeroiconsSun
    ModTema.GELAP -> HeroiconsMoon
}

@Composable
private fun SwatchSumberWarna(
    warnaUtama: Color,
    warnaSekunder: Color,
    warnaTiga: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(
        modifier = modifier
            .size(36.dp)
            .clip(CircleShape),
    ) {
        val setengah = size.height / 2f
        val separuhLebar = size.width / 2f
        drawRect(
            color = warnaUtama,
            topLeft = Offset.Zero,
            size = Size(size.width, setengah),
        )
        drawRect(
            color = warnaSekunder,
            topLeft = Offset(0f, setengah),
            size = Size(separuhLebar, setengah),
        )
        drawRect(
            color = warnaTiga,
            topLeft = Offset(separuhLebar, setengah),
            size = Size(separuhLebar, setengah),
        )
    }
}

@Preview(name = "Tetapan Tema - Tiada Perubahan (Light)", showBackground = true)
@Composable
private fun TetapanTemaNoChangesPreview() {
    CufukaifaiTheme(modTema = ModTema.CERAH, sumberWarna = SumberWarnaTema.WARNA_BULANAN) {
        TetapanTemaContent(
            uiState = TetapanTemaUiState(
                pilihanTersimpan = PilihanTema(ModTema.IKUT_SISTEM, SumberWarnaTema.WARNA_BULANAN),
                drafModTema = ModTema.IKUT_SISTEM,
                drafSumberWarna = SumberWarnaTema.WARNA_BULANAN,
                sudahDimuatkan = true,
            ),
            onBack = {},
            onPilihModTema = {},
            onPilihSumberWarna = {},
            onSimpan = {},
        )
    }
}

@Preview(name = "Tetapan Tema - Draf Gelap dalam Skrin Cerah", showBackground = true)
@Composable
private fun TetapanTemaDraftDarkPreview() {
    CufukaifaiTheme(modTema = ModTema.CERAH, sumberWarna = SumberWarnaTema.WARNA_BULANAN) {
        TetapanTemaContent(
            uiState = TetapanTemaUiState(
                pilihanTersimpan = PilihanTema(ModTema.CERAH, SumberWarnaTema.WARNA_BULANAN),
                drafModTema = ModTema.GELAP,
                drafSumberWarna = SumberWarnaTema.JENAMA,
                sudahDimuatkan = true,
            ),
            onBack = {},
            onPilihModTema = {},
            onPilihSumberWarna = {},
            onSimpan = {},
        )
    }
}

@Preview(name = "Tetapan Tema - Dark Mode Jenama", showBackground = true)
@Composable
private fun TetapanTemaDarkModePreview() {
    CufukaifaiTheme(modTema = ModTema.GELAP, sumberWarna = SumberWarnaTema.JENAMA) {
        TetapanTemaContent(
            uiState = TetapanTemaUiState(
                pilihanTersimpan = PilihanTema(ModTema.GELAP, SumberWarnaTema.JENAMA),
                drafModTema = ModTema.GELAP,
                drafSumberWarna = SumberWarnaTema.JENAMA,
                sudahDimuatkan = true,
            ),
            onBack = {},
            onPilihModTema = {},
            onPilihSumberWarna = {},
            onSimpan = {},
        )
    }
}
