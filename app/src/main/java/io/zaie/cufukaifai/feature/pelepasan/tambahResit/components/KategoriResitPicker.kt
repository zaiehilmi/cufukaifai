package io.zaie.cufukaifai.feature.pelepasan.tambahResit.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.zaie.cufukaifai.core.domain.model.KategoriPelepasan
import io.zaie.cufukaifai.core.domain.model.KategoriPengecualian
import io.zaie.cufukaifai.ui.icons.HeroiconsPuzzlePieceOutlined

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KategoriResitPicker(
    modifier: Modifier = Modifier,
    selectedKategoriId: String?,
    isPengecualian: Boolean,
    senaraiKategori: List<KategoriPelepasan>,
    senaraiPengecualian: List<KategoriPengecualian> = emptyList(),
    onKategoriSelected: (String, Boolean) -> Unit,
    onTambahKategori: () -> Unit,
    isLoading: Boolean,
    isFixed: Boolean,
) {
    var expanded by remember { mutableStateOf(false) }

    val selectedName = if (isPengecualian) {
        senaraiPengecualian.find { it.id == selectedKategoriId }?.nama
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

                if (senaraiPengecualian.isNotEmpty()) {
                    if (senaraiKategori.isNotEmpty()) HorizontalDivider()
                    Text(
                        text = "PENGECUALIAN CUKAI",
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        color = MaterialTheme.colorScheme.secondary
                    )
                    senaraiPengecualian.forEach { pengecualian ->
                        DropdownMenuItem(
                            text = { Text(pengecualian.nama) },
                            onClick = {
                                onKategoriSelected(pengecualian.id, true)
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
