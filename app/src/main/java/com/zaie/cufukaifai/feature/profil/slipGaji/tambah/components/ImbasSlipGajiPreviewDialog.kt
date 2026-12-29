package com.zaie.cufukaifai.feature.profil.slipGaji.tambah.components

import android.content.res.Configuration
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil3.compose.AsyncImage
import com.zaie.cufukaifai.R
import com.zaie.cufukaifai.core.domain.usecase.imbas.BlokTeksImbas
import com.zaie.cufukaifai.core.domain.usecase.imbas.EkstrakTeksImejUseCase
import com.zaie.cufukaifai.core.domain.usecase.imbas.HasilImbasSlipGaji
import com.zaie.cufukaifai.core.domain.usecase.imbas.MedanSlipGaji
import com.zaie.cufukaifai.core.model.enum.Bulan
import com.zaie.cufukaifai.ui.components.AppButton
import com.zaie.cufukaifai.ui.components.AppTopBar
import com.zaie.cufukaifai.ui.components.GayaTagBlok
import com.zaie.cufukaifai.ui.components.KawasanImbasInteraktif
import com.zaie.cufukaifai.ui.icons.FeatherX
import com.zaie.cufukaifai.ui.invoke
import com.zaie.cufukaifai.ui.theme.CufukaifaiTheme
import java.io.File

@Composable
fun ImbasSlipGajiPreviewDialog(
    dokumenUri: Uri,
    isScanning: Boolean,
    hasilImbas: HasilImbasSlipGaji?,
    tagAwal: Map<MedanSlipGaji, List<Int>>,
    mesejImbas: String?,
    onPressGunakan: (
        bulan: Int?,
        gajiKasar: String?,
        kwsp: String?,
        socsoEis: String?,
        pcb: String?,
        tagDipilih: Map<MedanSlipGaji, List<Int>>,
    ) -> Unit,
    onDismiss: () -> Unit,
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false,
        ),
    ) {
        ImbasSlipGajiPreviewContent(
            imejModel = hasilImbas?.pratontonFailPath?.let(::File) ?: dokumenUri,
            isScanning = isScanning,
            hasilImbas = hasilImbas,
            tagAwal = tagAwal,
            mesejImbas = mesejImbas,
            onPressGunakan = onPressGunakan,
            onDismiss = onDismiss,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun ImbasSlipGajiPreviewContent(
    imejModel: Any,
    isScanning: Boolean,
    hasilImbas: HasilImbasSlipGaji?,
    tagAwal: Map<MedanSlipGaji, List<Int>>,
    mesejImbas: String?,
    onPressGunakan: (
        bulan: Int?,
        gajiKasar: String?,
        kwsp: String?,
        socsoEis: String?,
        pcb: String?,
        tagDipilih: Map<MedanSlipGaji, List<Int>>,
    ) -> Unit,
    onDismiss: () -> Unit,
) {
    val tagMap = remember(hasilImbas) {
        mutableStateMapOf<MedanSlipGaji, List<Int>>().apply {
            putAll(tagAwal)
        }
    }
    var bulanDipilih by remember(hasilImbas) { mutableStateOf(hasilImbas?.bulan) }
    var medanAktif by remember { mutableStateOf<MedanSlipGaji?>(null) }
    var blokDipilih by remember { mutableStateOf<BlokTeksImbas?>(null) }
    var ralatTag by remember { mutableStateOf<Int?>(null) }

    LaunchedEffect(hasilImbas, tagAwal) {
        tagMap.clear()
        tagMap.putAll(tagAwal)
        bulanDipilih = hasilImbas?.bulan
        medanAktif = null
        blokDipilih = null
        ralatTag = null
    }

    val blokMengikutId = remember(hasilImbas) {
        hasilImbas?.blokTeks?.associateBy { it.id }.orEmpty()
    }

    val gajiKasarSemasa = tagMap[MedanSlipGaji.GAJI_KASAR]
        ?.firstOrNull()
        ?.let { blokMengikutId[it]?.teks }
        ?.let(EkstrakTeksImejUseCase::ekstrakAmaunDariTeks)

    val kwspSemasa = tagMap[MedanSlipGaji.KWSP]
        ?.firstOrNull()
        ?.let { blokMengikutId[it]?.teks }
        ?.let(EkstrakTeksImejUseCase::ekstrakAmaunDariTeks)

    val socsoIds = tagMap[MedanSlipGaji.SOCSO_EIS].orEmpty().sorted()
    val socsoEisSemasa = socsoIds
        .mapNotNull { blokMengikutId[it]?.teks }
        .takeIf { it.isNotEmpty() }
        ?.let(EkstrakTeksImejUseCase::jumlahkanAmaunDariBlok)

    val pcbSemasa = tagMap[MedanSlipGaji.PCB]
        ?.firstOrNull()
        ?.let { blokMengikutId[it]?.teks }
        ?.let(EkstrakTeksImejUseCase::ekstrakAmaunDariTeks)

    fun tetapkanTag(medan: MedanSlipGaji, blok: BlokTeksImbas) {
        val amaun = EkstrakTeksImejUseCase.ekstrakAmaunDariTeks(blok.teks)
        if (amaun == null) {
            ralatTag = R.string.resit_imbas_ralat_amaun
            return
        }
        ralatTag = null

        if (medan == MedanSlipGaji.SOCSO_EIS) {
            buangBlokDariMedanLainSlip(tagMap, blok.id, kecuali = MedanSlipGaji.SOCSO_EIS)
            val senarai = tagMap[MedanSlipGaji.SOCSO_EIS].orEmpty().toMutableList()
            if (blok.id in senarai) {
                senarai.remove(blok.id)
            } else {
                senarai.add(blok.id)
            }
            if (senarai.isEmpty()) {
                tagMap.remove(MedanSlipGaji.SOCSO_EIS)
            } else {
                tagMap[MedanSlipGaji.SOCSO_EIS] = senarai.sorted()
            }
            return
        }

        buangBlokDariMedanLainSlip(tagMap, blok.id, kecuali = medan)
        val sediaAda = tagMap[medan]
        if (sediaAda == listOf(blok.id)) {
            tagMap.remove(medan)
        } else {
            tagMap[medan] = listOf(blok.id)
        }
    }

    val medanUntukBlok = remember(tagMap.toMap()) {
        buildMap {
            tagMap.forEach { [medan, ids] ->
                ids.forEach { id -> put(id, medan) }
            }
        }
    }

    Scaffold(
        topBar = {
            AppTopBar(
                titleText = R.string.slip_imbas_dialog_title(),
                onPressNavIcon = onDismiss,
                transparentOnScroll = false,
            )
        },
        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = innerPadding.calculateTopPadding()),
        ) {
            when {
                isScanning -> {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            LoadingIndicator()
                            Text(
                                text = R.string.slip_imbas_membaca(),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }

                hasilImbas == null || hasilImbas.blokTeks.isEmpty() -> {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        AsyncImage(
                            model = imejModel,
                            contentDescription = R.string.slip_imbas_cd_pratonton(),
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .clip(MaterialTheme.shapes.large),
                        )
                        Text(
                            text = mesejImbas ?: R.string.slip_imbas_tiada_teks(),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                        FilledTonalButton(
                            onClick = onDismiss,
                            shapes = ButtonDefaults.shapes(),
                        ) {
                            Text(R.string.resit_imbas_tutup_manual())
                        }
                    }
                }

                else -> {
                    val primary = MaterialTheme.colorScheme.primary
                    val onPrimary = MaterialTheme.colorScheme.onPrimary
                    val secondary = MaterialTheme.colorScheme.secondary
                    val onSecondary = MaterialTheme.colorScheme.onSecondary
                    val tertiary = MaterialTheme.colorScheme.tertiary
                    val onTertiary = MaterialTheme.colorScheme.onTertiary
                    val inverseSurface = MaterialTheme.colorScheme.inverseSurface
                    val inverseOnSurface = MaterialTheme.colorScheme.inverseOnSurface
                    val socsoUtamaId = socsoIds.minOrNull()
                    val bilSocso = socsoIds.size

                    val gajiLabel = labelMedanSlip(MedanSlipGaji.GAJI_KASAR)
                    val kwspLabel = labelMedanSlip(MedanSlipGaji.KWSP)
                    val socsoLabel = labelMedanSlip(MedanSlipGaji.SOCSO_EIS)
                    val pcbLabel = labelMedanSlip(MedanSlipGaji.PCB)

                    KawasanImbasInteraktif(
                        imejModel = imejModel,
                        contentDescription = R.string.slip_imbas_cd_pratonton(),
                        blokTeks = hasilImbas.blokTeks,
                        lebarImej = hasilImbas.lebarImej,
                        tinggiImej = hasilImbas.tinggiImej,
                        blokDipilihId = blokDipilih?.id,
                        gayaUntukBlok = { blok ->
                            val medan = medanUntukBlok[blok.id] ?: return@KawasanImbasInteraktif null
                            val [warna, onWarna] = when (medan) {
                                MedanSlipGaji.GAJI_KASAR -> primary to onPrimary
                                MedanSlipGaji.KWSP -> secondary to onSecondary
                                MedanSlipGaji.SOCSO_EIS -> tertiary to onTertiary
                                MedanSlipGaji.PCB -> inverseSurface to inverseOnSurface
                            }
                            val labelMedan = when (medan) {
                                MedanSlipGaji.GAJI_KASAR -> gajiLabel
                                MedanSlipGaji.KWSP -> kwspLabel
                                MedanSlipGaji.SOCSO_EIS -> socsoLabel
                                MedanSlipGaji.PCB -> pcbLabel
                            }
                            val labelBadge = when {
                                medan != MedanSlipGaji.SOCSO_EIS -> labelMedan
                                blok.id == socsoUtamaId && bilSocso > 1 -> "$labelMedan ($bilSocso)"
                                blok.id == socsoUtamaId -> labelMedan
                                else -> null
                            }
                            GayaTagBlok(warna = warna, onWarna = onWarna, labelBadge = labelBadge)
                        },
                        onPressBlok = { blok ->
                            ralatTag = null
                            val aktif = medanAktif
                            if (aktif != null) {
                                tetapkanTag(aktif, blok)
                                blokDipilih = null
                            } else {
                                blokDipilih = if (blokDipilih?.id == blok.id) null else blok
                            }
                        },
                        onPressKosong = {
                            blokDipilih = null
                        },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                    )

                    AnimatedVisibility(
                        visible = blokDipilih != null,
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut(),
                    ) {
                        val blok = blokDipilih
                        if (blok != null) {
                            BarTindakanCepatSlip(
                                blok = blok,
                                medanSediaAda = medanUntukBlok[blok.id],
                                adaSocsoSediaAda = socsoIds.isNotEmpty(),
                                onPressMedan = { medan ->
                                    tetapkanTag(medan, blok)
                                    blokDipilih = null
                                },
                                onPressBuangTag = {
                                    buangBlokDariMedanLainSlip(tagMap, blok.id, kecuali = null)
                                    blokDipilih = null
                                    ralatTag = null
                                },
                                onPressTutup = { blokDipilih = null },
                            )
                        }
                    }

                    PanelKawalanSlipBawah(
                        bulanDipilih = bulanDipilih,
                        medanAktif = medanAktif,
                        ralatTag = ralatTag,
                        gajiKasarSemasa = gajiKasarSemasa,
                        kwspSemasa = kwspSemasa,
                        socsoEisSemasa = socsoEisSemasa,
                        bilSocso = bilSocso,
                        pcbSemasa = pcbSemasa,
                        onPressBuangBulan = { bulanDipilih = null },
                        onPressMedan = { medan ->
                            ralatTag = null
                            blokDipilih = null
                            medanAktif = if (medanAktif == medan) null else medan
                        },
                        onPressBuangMedan = { medan ->
                            tagMap.remove(medan)
                            ralatTag = null
                        },
                        onPressGunakan = {
                            onPressGunakan(
                                bulanDipilih,
                                gajiKasarSemasa,
                                kwspSemasa,
                                socsoEisSemasa,
                                pcbSemasa,
                                tagMap.toMap(),
                            )
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun BarTindakanCepatSlip(
    blok: BlokTeksImbas,
    medanSediaAda: MedanSlipGaji?,
    adaSocsoSediaAda: Boolean,
    onPressMedan: (MedanSlipGaji) -> Unit,
    onPressBuangTag: () -> Unit,
    onPressTutup: () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        tonalElevation = 2.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = "\"${blok.teks}\"",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                IconButton(
                    onClick = onPressTutup,
                    modifier = Modifier.size(28.dp),
                ) {
                    Icon(
                        imageVector = FeatherX,
                        contentDescription = R.string.common_tutup(),
                        modifier = Modifier.size(16.dp),
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                MedanSlipGaji.entries.forEach { medan ->
                    val teksCip = if (
                        medan == MedanSlipGaji.SOCSO_EIS &&
                        adaSocsoSediaAda &&
                        medanSediaAda != MedanSlipGaji.SOCSO_EIS
                    ) {
                        R.string.slip_imbas_tambah_socso()
                    } else {
                        labelMedanSlip(medan)
                    }
                    FilterChip(
                        selected = medanSediaAda == medan,
                        onClick = { onPressMedan(medan) },
                        label = { Text(teksCip) },
                    )
                }
                if (medanSediaAda != null) {
                    FilterChip(
                        selected = false,
                        onClick = onPressBuangTag,
                        label = {
                            Text(
                                text = R.string.resit_imbas_buang(),
                                color = MaterialTheme.colorScheme.error,
                            )
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun PanelKawalanSlipBawah(
    bulanDipilih: Int?,
    medanAktif: MedanSlipGaji?,
    ralatTag: Int?,
    gajiKasarSemasa: String?,
    kwspSemasa: String?,
    socsoEisSemasa: String?,
    bilSocso: Int,
    pcbSemasa: String?,
    onPressBuangBulan: () -> Unit,
    onPressMedan: (MedanSlipGaji) -> Unit,
    onPressBuangMedan: (MedanSlipGaji) -> Unit,
    onPressGunakan: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(top = 14.dp, bottom = 16.dp, start = 16.dp, end = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            val petunjukTeks = when {
                ralatTag != null -> ralatTag()
                medanAktif == MedanSlipGaji.SOCSO_EIS -> R.string.slip_imbas_hint_socso()
                medanAktif != null -> R.string.slip_imbas_hint_medan(labelMedanSlip(medanAktif))
                else -> R.string.slip_imbas_hint_umum()
            }
            Text(
                text = petunjukTeks,
                style = MaterialTheme.typography.labelSmall,
                color = if (ralatTag != null) {
                    MaterialTheme.colorScheme.error
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                maxLines = 2,
            )

            bulanDipilih?.let { nilaiBulan ->
                val labelBulan = Bulan.fromNilai(nilaiBulan)?.label ?: nilaiBulan.toString()
                FilterChip(
                    selected = true,
                    onClick = onPressBuangBulan,
                    label = { Text(R.string.slip_imbas_bulan_dikesan(labelBulan)) },
                    trailingIcon = {
                        Icon(
                            imageVector = FeatherX,
                            contentDescription = R.string.slip_imbas_cd_buang_bulan(),
                            modifier = Modifier.size(14.dp),
                        )
                    },
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    KadMedanSlipTag(
                        medan = MedanSlipGaji.GAJI_KASAR,
                        nilai = gajiKasarSemasa?.let { "RM $it" },
                        isAktif = medanAktif == MedanSlipGaji.GAJI_KASAR,
                        warna = MaterialTheme.colorScheme.primary,
                        warnaContainer = MaterialTheme.colorScheme.primaryContainer,
                        onPress = { onPressMedan(MedanSlipGaji.GAJI_KASAR) },
                        onPressBuang = { onPressBuangMedan(MedanSlipGaji.GAJI_KASAR) },
                        modifier = Modifier.weight(1f),
                    )
                    KadMedanSlipTag(
                        medan = MedanSlipGaji.KWSP,
                        nilai = kwspSemasa?.let { "RM $it" },
                        isAktif = medanAktif == MedanSlipGaji.KWSP,
                        warna = MaterialTheme.colorScheme.secondary,
                        warnaContainer = MaterialTheme.colorScheme.secondaryContainer,
                        onPress = { onPressMedan(MedanSlipGaji.KWSP) },
                        onPressBuang = { onPressBuangMedan(MedanSlipGaji.KWSP) },
                        modifier = Modifier.weight(1f),
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    KadMedanSlipTag(
                        medan = MedanSlipGaji.SOCSO_EIS,
                        nilai = socsoEisSemasa?.let { "RM $it" },
                        labelTambahan = if (bilSocso > 1) " ($bilSocso)" else "",
                        isAktif = medanAktif == MedanSlipGaji.SOCSO_EIS,
                        warna = MaterialTheme.colorScheme.tertiary,
                        warnaContainer = MaterialTheme.colorScheme.tertiaryContainer,
                        onPress = { onPressMedan(MedanSlipGaji.SOCSO_EIS) },
                        onPressBuang = { onPressBuangMedan(MedanSlipGaji.SOCSO_EIS) },
                        modifier = Modifier.weight(1f),
                    )
                    KadMedanSlipTag(
                        medan = MedanSlipGaji.PCB,
                        nilai = pcbSemasa?.let { "RM $it" },
                        isAktif = medanAktif == MedanSlipGaji.PCB,
                        warna = MaterialTheme.colorScheme.inverseSurface,
                        warnaContainer = MaterialTheme.colorScheme.surfaceContainerHighest,
                        onPress = { onPressMedan(MedanSlipGaji.PCB) },
                        onPressBuang = { onPressBuangMedan(MedanSlipGaji.PCB) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            AppButton(
                onPress = onPressGunakan,
                horizontalPadding = 0.dp,
            ) {
                Text(
                    text = R.string.resit_imbas_btn_gunakan(),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

@Composable
private fun KadMedanSlipTag(
    medan: MedanSlipGaji,
    nilai: String?,
    isAktif: Boolean,
    warna: Color,
    warnaContainer: Color,
    onPress: () -> Unit,
    onPressBuang: () -> Unit,
    modifier: Modifier = Modifier,
    labelTambahan: String = "",
) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = if (isAktif) warnaContainer else MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(
            width = if (isAktif) 2.dp else 1.dp,
            color = if (isAktif) warna else MaterialTheme.colorScheme.outlineVariant,
        ),
        modifier = modifier
            .clip(MaterialTheme.shapes.large)
            .clickable(onClick = onPress),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(warna, CircleShape),
                    )
                    Text(
                        text = "${labelMedanSlip(medan)}$labelTambahan",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = nilai ?: R.string.resit_imbas_belum_dipilih(),
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = if (nilai != null) FontWeight.Medium else FontWeight.Normal,
                    color = if (nilai != null) {
                        MaterialTheme.colorScheme.onSurface
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            if (nilai != null) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onPressBuang),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = FeatherX,
                        contentDescription = R.string.resit_imbas_buang_medan(labelMedanSlip(medan)),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(14.dp),
                    )
                }
            }
        }
    }
}

private fun buangBlokDariMedanLainSlip(
    tagMap: MutableMap<MedanSlipGaji, List<Int>>,
    blokId: Int,
    kecuali: MedanSlipGaji?,
) {
    val kunci = tagMap.keys.toList()
    for (medan in kunci) {
        if (medan == kecuali) continue
        val sediaAda = tagMap[medan].orEmpty()
        if (blokId in sediaAda) {
            val baru = sediaAda.filter { it != blokId }
            if (baru.isEmpty()) {
                tagMap.remove(medan)
            } else {
                tagMap[medan] = baru
            }
        }
    }
}

@Composable
private fun labelMedanSlip(medan: MedanSlipGaji): String = when (medan) {
    MedanSlipGaji.GAJI_KASAR -> R.string.tambah_slip_label_gaji_kasar()
    MedanSlipGaji.KWSP -> R.string.slip_label_kwsp()
    MedanSlipGaji.SOCSO_EIS -> R.string.slip_imbas_medan_socso_eis()
    MedanSlipGaji.PCB -> R.string.slip_label_pcb()
}

@Preview(name = "Tag Slip - Light", showBackground = true)
@Preview(name = "Tag Slip - Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ImbasSlipGajiPreviewContentPreview() {
    val sampleHasil = HasilImbasSlipGaji(
        bulan = 3,
        gajiKasar = "6500.00",
        kwsp = "715.00",
        socso = "41.65",
        pcb = "245.50",
        blokTeks = listOf(
            BlokTeksImbas(0, "6,500.00", 0.65f, 0.20f, 0.88f, 0.24f),
            BlokTeksImbas(1, "715.00", 0.65f, 0.30f, 0.88f, 0.34f),
            BlokTeksImbas(2, "29.75", 0.65f, 0.38f, 0.88f, 0.42f),
            BlokTeksImbas(3, "11.90", 0.65f, 0.46f, 0.88f, 0.50f),
            BlokTeksImbas(4, "245.50", 0.65f, 0.56f, 0.88f, 0.60f),
        ),
        lebarImej = 800,
        tinggiImej = 1100,
    )
    CufukaifaiTheme {
        ImbasSlipGajiPreviewContent(
            imejModel = "",
            isScanning = false,
            hasilImbas = sampleHasil,
            tagAwal = mapOf(
                MedanSlipGaji.GAJI_KASAR to listOf(0),
                MedanSlipGaji.KWSP to listOf(1),
                MedanSlipGaji.SOCSO_EIS to listOf(2, 3),
                MedanSlipGaji.PCB to listOf(4),
            ),
            mesejImbas = null,
            onPressGunakan = { _, _, _, _, _, _ -> },
            onDismiss = {},
        )
    }
}

@Preview(name = "Mengimbas - Light", showBackground = true)
@Composable
private fun ImbasSlipGajiLoadingPreview() {
    CufukaifaiTheme {
        ImbasSlipGajiPreviewContent(
            imejModel = "",
            isScanning = true,
            hasilImbas = null,
            tagAwal = emptyMap(),
            mesejImbas = null,
            onPressGunakan = { _, _, _, _, _, _ -> },
            onDismiss = {},
        )
    }
}

@Preview(name = "Tiada Teks - Light", showBackground = true)
@Composable
private fun ImbasSlipGajiEmptyPreview() {
    CufukaifaiTheme {
        ImbasSlipGajiPreviewContent(
            imejModel = "",
            isScanning = false,
            hasilImbas = HasilImbasSlipGaji(),
            tagAwal = emptyMap(),
            mesejImbas = "Tiada teks dapat dikesan pada dokumen ini. Sila isi secara manual.",
            onPressGunakan = { _, _, _, _, _, _ -> },
            onDismiss = {},
        )
    }
}
