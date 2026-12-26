package com.zaie.cufukaifai.feature.pelepasan.tambahResit.components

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
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil3.compose.AsyncImage
import com.zaie.cufukaifai.core.domain.usecase.imbas.BlokTeksImbas
import com.zaie.cufukaifai.core.domain.usecase.imbas.EkstrakTeksImejUseCase
import com.zaie.cufukaifai.core.domain.usecase.imbas.HasilImbasResit
import com.zaie.cufukaifai.core.domain.usecase.imbas.MedanResit
import com.zaie.cufukaifai.core.util.keStringTarikh
import com.zaie.cufukaifai.ui.components.AppButton
import com.zaie.cufukaifai.ui.components.AppTopBar
import com.zaie.cufukaifai.ui.components.GayaTagBlok
import com.zaie.cufukaifai.ui.components.KawasanImbasInteraktif
import com.zaie.cufukaifai.ui.icons.FeatherX
import kotlinx.datetime.LocalDate
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ImbasResitPreviewDialog(
    gambarUri: Uri,
    isScanning: Boolean,
    hasilImbas: HasilImbasResit?,
    tagAwal: Map<MedanResit, List<Int>>,
    mesejImbas: String?,
    onGunakan: (
        vendor: String?,
        amaun: String?,
        tarikh: LocalDate?,
        nota: String?,
        tagDipilih: Map<MedanResit, List<Int>>,
    ) -> Unit,
    onDismiss: () -> Unit,
) {
    val tagMap = remember(hasilImbas) {
        mutableStateMapOf<MedanResit, List<Int>>().apply {
            putAll(tagAwal)
        }
    }
    var medanAktif by remember { mutableStateOf<MedanResit?>(null) }
    var blokDipilih by remember { mutableStateOf<BlokTeksImbas?>(null) }
    var ralatTag by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(hasilImbas, tagAwal) {
        tagMap.clear()
        tagMap.putAll(tagAwal)
        medanAktif = null
        blokDipilih = null
        ralatTag = null
    }

    val blokMengikutId = remember(hasilImbas) {
        hasilImbas?.blokTeks?.associateBy { it.id }.orEmpty()
    }

    val vendorSemasa = tagMap[MedanResit.VENDOR]
        ?.firstOrNull()
        ?.let { blokMengikutId[it]?.teks?.trim() }
        ?.takeIf { it.isNotBlank() }

    val amaunSemasa = tagMap[MedanResit.AMAUN]
        ?.firstOrNull()
        ?.let { blokMengikutId[it]?.teks }
        ?.let { EkstrakTeksImejUseCase.ekstrakAmaunDariTeks(it) }

    val tarikhSemasa = tagMap[MedanResit.TARIKH]
        ?.firstOrNull()
        ?.let { blokMengikutId[it]?.teks }
        ?.let { EkstrakTeksImejUseCase.ekstrakTarikhDariTeks(it) }

    val notaSemasa = tagMap[MedanResit.NOTA]
        ?.sorted()
        ?.mapNotNull { blokMengikutId[it]?.teks?.trim() }
        ?.filter { it.isNotBlank() }
        ?.let { EkstrakTeksImejUseCase.gabungTeksBerbaris(it) }
        ?.takeIf { it.isNotBlank() }

    fun tetapkanTag(medan: MedanResit, blok: BlokTeksImbas) {
        ralatTag = null
        when (medan) {
            MedanResit.VENDOR -> {
                buangBlokDariMedanLain(tagMap, blok.id, kecuali = MedanResit.VENDOR)
                val sediaAda = tagMap[MedanResit.VENDOR]
                if (sediaAda == listOf(blok.id)) {
                    tagMap.remove(MedanResit.VENDOR)
                } else {
                    tagMap[MedanResit.VENDOR] = listOf(blok.id)
                }
            }

            MedanResit.AMAUN -> {
                val amaun = EkstrakTeksImejUseCase.ekstrakAmaunDariTeks(blok.teks)
                if (amaun == null) {
                    ralatTag = "Teks dipilih tidak mengandungi amaun yang sah."
                    return
                }
                buangBlokDariMedanLain(tagMap, blok.id, kecuali = MedanResit.AMAUN)
                val sediaAda = tagMap[MedanResit.AMAUN]
                if (sediaAda == listOf(blok.id)) {
                    tagMap.remove(MedanResit.AMAUN)
                } else {
                    tagMap[MedanResit.AMAUN] = listOf(blok.id)
                }
            }

            MedanResit.TARIKH -> {
                val tarikh = EkstrakTeksImejUseCase.ekstrakTarikhDariTeks(blok.teks)
                if (tarikh == null) {
                    ralatTag = "Teks dipilih tidak mengandungi tarikh yang sah."
                    return
                }
                buangBlokDariMedanLain(tagMap, blok.id, kecuali = MedanResit.TARIKH)
                val sediaAda = tagMap[MedanResit.TARIKH]
                if (sediaAda == listOf(blok.id)) {
                    tagMap.remove(MedanResit.TARIKH)
                } else {
                    tagMap[MedanResit.TARIKH] = listOf(blok.id)
                }
            }

            MedanResit.NOTA -> {
                buangBlokDariMedanLain(tagMap, blok.id, kecuali = MedanResit.NOTA)
                val senarai = tagMap[MedanResit.NOTA].orEmpty().toMutableList()
                if (blok.id in senarai) {
                    senarai.remove(blok.id)
                } else {
                    senarai.add(blok.id)
                }
                if (senarai.isEmpty()) {
                    tagMap.remove(MedanResit.NOTA)
                } else {
                    tagMap[MedanResit.NOTA] = senarai.sorted()
                }
            }
        }
    }

    val medanUntukBlok = remember(tagMap.toMap()) {
        buildMap {
            tagMap.forEach { [medan, ids] ->
                ids.forEach { id -> put(id, medan) }
            }
        }
    }

    val localeSistem = remember { Locale.getDefault() }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false,
        ),
    ) {
        Scaffold(
            topBar = {
                AppTopBar(
                    titleText = "Tag Maklumat Resit",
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
                                    text = "Membaca teks dari gambar...",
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
                                model = gambarUri,
                                contentDescription = "Pratonton resit",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                                    .clip(MaterialTheme.shapes.large),
                            )
                            Text(
                                text = mesejImbas ?: "Tiada teks dapat dikesan pada gambar ini.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                            )
                            FilledTonalButton(
                                onClick = onDismiss,
                                shapes = ButtonDefaults.shapes(),
                            ) {
                                Text("Tutup & Isi Manual")
                            }
                        }
                    }

                    else -> {
                        val primary = MaterialTheme.colorScheme.primary
                        val onPrimary = MaterialTheme.colorScheme.onPrimary
                        val tertiary = MaterialTheme.colorScheme.tertiary
                        val onTertiary = MaterialTheme.colorScheme.onTertiary
                        val secondary = MaterialTheme.colorScheme.secondary
                        val onSecondary = MaterialTheme.colorScheme.onSecondary
                        val inverseSurface = MaterialTheme.colorScheme.inverseSurface
                        val inverseOnSurface = MaterialTheme.colorScheme.inverseOnSurface
                        val notaIds = tagMap[MedanResit.NOTA].orEmpty()
                        val notaUtamaId = notaIds.minOrNull()
                        val bilanganNota = notaIds.size

                        KawasanImbasInteraktif(
                            imejModel = gambarUri,
                            contentDescription = "Pratonton resit",
                            blokTeks = hasilImbas.blokTeks,
                            lebarImej = hasilImbas.lebarImej,
                            tinggiImej = hasilImbas.tinggiImej,
                            blokDipilihId = blokDipilih?.id,
                            gayaUntukBlok = { blok ->
                                val medan = medanUntukBlok[blok.id] ?: return@KawasanImbasInteraktif null
                                val [warna, onWarna] = when (medan) {
                                    MedanResit.VENDOR -> primary to onPrimary
                                    MedanResit.AMAUN -> tertiary to onTertiary
                                    MedanResit.TARIKH -> secondary to onSecondary
                                    MedanResit.NOTA -> inverseSurface to inverseOnSurface
                                }
                                val labelBadge = when {
                                    medan != MedanResit.NOTA -> labelMedan(medan)
                                    blok.id == notaUtamaId && bilanganNota > 1 -> "${labelMedan(medan)} ($bilanganNota)"
                                    blok.id == notaUtamaId -> labelMedan(medan)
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
                                BarTindakanCepat(
                                    blok = blok,
                                    medanSediaAda = medanUntukBlok[blok.id],
                                    adaNotaSediaAda = tagMap[MedanResit.NOTA].orEmpty().isNotEmpty(),
                                    onPilihMedan = { medan ->
                                        tetapkanTag(medan, blok)
                                        blokDipilih = null
                                    },
                                    onBuangTag = {
                                        buangBlokDariMedanLain(tagMap, blok.id, kecuali = null)
                                        blokDipilih = null
                                        ralatTag = null
                                    },
                                    onTutup = { blokDipilih = null },
                                )
                            }
                        }

                        PanelKawalanBawah(
                            medanAktif = medanAktif,
                            ralatTag = ralatTag,
                            vendorSemasa = vendorSemasa,
                            amaunSemasa = amaunSemasa,
                            tarikhSemasa = tarikhSemasa?.keStringTarikh(localeSistem),
                            notaSemasa = notaSemasa,
                            bilanganNota = tagMap[MedanResit.NOTA].orEmpty().size,
                            onPressMedan = { medan ->
                                ralatTag = null
                                blokDipilih = null
                                medanAktif = if (medanAktif == medan) null else medan
                            },
                            onBuangMedan = { medan ->
                                tagMap.remove(medan)
                                ralatTag = null
                            },
                            onGunakan = {
                                onGunakan(
                                    vendorSemasa,
                                    amaunSemasa,
                                    tarikhSemasa,
                                    notaSemasa,
                                    tagMap.toMap(),
                                )
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BarTindakanCepat(
    blok: BlokTeksImbas,
    medanSediaAda: MedanResit?,
    adaNotaSediaAda: Boolean,
    onPilihMedan: (MedanResit) -> Unit,
    onBuangTag: () -> Unit,
    onTutup: () -> Unit,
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
                    onClick = onTutup,
                    modifier = Modifier.size(28.dp),
                ) {
                    Icon(
                        imageVector = FeatherX,
                        contentDescription = "Tutup",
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
                MedanResit.entries.forEach { medan ->
                    val teksCip = if (medan == MedanResit.NOTA && adaNotaSediaAda && medanSediaAda != MedanResit.NOTA) {
                        "+ Tambah Nota"
                    } else {
                        labelMedan(medan)
                    }
                    FilterChip(
                        selected = medanSediaAda == medan,
                        onClick = { onPilihMedan(medan) },
                        label = { Text(teksCip) },
                    )
                }
                if (medanSediaAda != null) {
                    FilterChip(
                        selected = false,
                        onClick = onBuangTag,
                        label = {
                            Text(
                                text = "Buang",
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
private fun PanelKawalanBawah(
    medanAktif: MedanResit?,
    ralatTag: String?,
    vendorSemasa: String?,
    amaunSemasa: String?,
    tarikhSemasa: String?,
    notaSemasa: String?,
    bilanganNota: Int,
    onPressMedan: (MedanResit) -> Unit,
    onBuangMedan: (MedanResit) -> Unit,
    onGunakan: () -> Unit,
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
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            val petunjukTeks = when {
                ralatTag != null -> ralatTag
                medanAktif == MedanResit.NOTA -> "Tekan teks produk pada gambar untuk tambah ke Nota (boleh lebih dari satu)"
                medanAktif != null -> "Tekan teks pada gambar untuk tetapkan ${labelMedan(medanAktif)}"
                else -> "Tekan mana-mana teks pada gambar, atau pilih medan di bawah"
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

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    KadMedanTag(
                        medan = MedanResit.VENDOR,
                        nilai = vendorSemasa,
                        isAktif = medanAktif == MedanResit.VENDOR,
                        warna = MaterialTheme.colorScheme.primary,
                        warnaContainer = MaterialTheme.colorScheme.primaryContainer,
                        onPress = { onPressMedan(MedanResit.VENDOR) },
                        onBuang = { onBuangMedan(MedanResit.VENDOR) },
                        modifier = Modifier.weight(1f),
                    )
                    KadMedanTag(
                        medan = MedanResit.AMAUN,
                        nilai = amaunSemasa?.let { "RM $it" },
                        isAktif = medanAktif == MedanResit.AMAUN,
                        warna = MaterialTheme.colorScheme.tertiary,
                        warnaContainer = MaterialTheme.colorScheme.tertiaryContainer,
                        onPress = { onPressMedan(MedanResit.AMAUN) },
                        onBuang = { onBuangMedan(MedanResit.AMAUN) },
                        modifier = Modifier.weight(1f),
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    KadMedanTag(
                        medan = MedanResit.TARIKH,
                        nilai = tarikhSemasa,
                        isAktif = medanAktif == MedanResit.TARIKH,
                        warna = MaterialTheme.colorScheme.secondary,
                        warnaContainer = MaterialTheme.colorScheme.secondaryContainer,
                        onPress = { onPressMedan(MedanResit.TARIKH) },
                        onBuang = { onBuangMedan(MedanResit.TARIKH) },
                        modifier = Modifier.weight(1f),
                    )
                    KadMedanTag(
                        medan = MedanResit.NOTA,
                        nilai = notaSemasa,
                        labelTambahan = if (bilanganNota > 1) " ($bilanganNota)" else "",
                        isAktif = medanAktif == MedanResit.NOTA,
                        warna = MaterialTheme.colorScheme.inverseSurface,
                        warnaContainer = MaterialTheme.colorScheme.surfaceContainerHighest,
                        onPress = { onPressMedan(MedanResit.NOTA) },
                        onBuang = { onBuangMedan(MedanResit.NOTA) },
                        maxLines = 2,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            AppButton(
                onPress = onGunakan,
                horizontalPadding = 0.dp,
            ) {
                Text(
                    text = "Gunakan Maklumat",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

@Composable
private fun KadMedanTag(
    medan: MedanResit,
    nilai: String?,
    isAktif: Boolean,
    warna: Color,
    warnaContainer: Color,
    onPress: () -> Unit,
    onBuang: () -> Unit,
    modifier: Modifier = Modifier,
    labelTambahan: String = "",
    maxLines: Int = 1,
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
                        text = "${labelMedan(medan)}$labelTambahan",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = nilai ?: "Belum dipilih",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = if (nilai != null) FontWeight.Medium else FontWeight.Normal,
                    color = if (nilai != null) {
                        MaterialTheme.colorScheme.onSurface
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                    },
                    maxLines = maxLines,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            if (nilai != null) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onBuang),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = FeatherX,
                        contentDescription = "Buang ${labelMedan(medan)}",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(14.dp),
                    )
                }
            }
        }
    }
}

private fun buangBlokDariMedanLain(
    tagMap: MutableMap<MedanResit, List<Int>>,
    blokId: Int,
    kecuali: MedanResit?,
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

private fun labelMedan(medan: MedanResit): String = when (medan) {
    MedanResit.VENDOR -> "Vendor"
    MedanResit.AMAUN -> "Amaun"
    MedanResit.TARIKH -> "Tarikh"
    MedanResit.NOTA -> "Nota"
}
