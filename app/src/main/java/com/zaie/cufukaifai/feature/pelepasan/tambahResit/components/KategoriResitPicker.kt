package com.zaie.cufukaifai.feature.pelepasan.tambahResit.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.zaie.cufukaifai.core.domain.model.KategoriPelepasan
import com.zaie.cufukaifai.core.domain.model.KategoriRebat
import com.zaie.cufukaifai.ui.icons.HeroiconsPuzzlePieceOutlined

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KategoriResitPicker(
    modifier: Modifier = Modifier,
    selectedKategoriId: String?,
    isRebat: Boolean,
    senaraiKategori: List<KategoriPelepasan>,
    senaraiRebat: List<KategoriRebat> = emptyList(),
    onKategoriSelected: (String, Boolean) -> Unit,
    onTambahKategori: () -> Unit,
    isLoading: Boolean,
    isFixed: Boolean,
) {
    var expanded by remember { mutableStateOf(false) }

    val selectedName = if (isRebat) {
        senaraiRebat.find { it.id == selectedKategoriId }?.nama
    } else {
        senaraiKategori.find { it.id == selectedKategoriId }?.nama
    }

    ExposedDropdownMenuBox(
        expanded = expanded && !isFixed,
        onExpandedChange = { if (!isFixed) expanded = it },
        modifier = modifier.fillMaxWidth()
    ) {
        OutlinedTextField(
            value = selectedName ?: if (isLoading) "Memuat..." else "Pilih Kategori",
            onValueChange = {},
            readOnly = true,
            label = { Text("Kategori *") },
            trailingIcon = {
                if (!isFixed) {
                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
                }
            },
            leadingIcon = {
                Icon(
                    imageVector = HeroiconsPuzzlePieceOutlined,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            },
            modifier = Modifier
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                .fillMaxWidth(),
            shape = MaterialTheme.shapes.medium,
            colors = if (isFixed) {
                OutlinedTextFieldDefaults.colors(
                    disabledTextColor = MaterialTheme.colorScheme.onSurface,
                    disabledBorderColor = MaterialTheme.colorScheme.outline,
                    disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    disabledLeadingIconColor = MaterialTheme.colorScheme.primary,
                )
            } else {
                ExposedDropdownMenuDefaults.outlinedTextFieldColors()
            },
            enabled = !isFixed
        )

        if (!isFixed) {
            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                if (senaraiKategori.isNotEmpty()) {
                    Text(
                        text = "PELEPASAN CUKAI",
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        color = MaterialTheme.colorScheme.primary
                    )
                    senaraiKategori.forEach { kategori ->
                        DropdownMenuItem(
                            text = { Text(kategori.nama) },
                            onClick = {
                                onKategoriSelected(kategori.id, false)
                                expanded = false
                            }
                        )
                    }
                }

                if (senaraiRebat.isNotEmpty()) {
                    if (senaraiKategori.isNotEmpty()) HorizontalDivider()
                    Text(
                        text = "REBAT CUKAI",
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        color = MaterialTheme.colorScheme.secondary
                    )
                    senaraiRebat.forEach { rebat ->
                        DropdownMenuItem(
                            text = { Text(rebat.nama) },
                            onClick = {
                                onKategoriSelected(rebat.id, true)
                                expanded = false
                            }
                        )
                    }
                }

                HorizontalDivider()

                DropdownMenuItem(
                    text = {
                        Text(
                            "Urus Kategori",
                            color = MaterialTheme.colorScheme.primary
                        )
                    },
                    onClick = {
                        expanded = false
                        onTambahKategori()
                    }
                )
            }
        }
    }
}
