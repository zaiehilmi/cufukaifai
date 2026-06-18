package io.zaie.cufukaifai.feature.pelepasan.tambahResit.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import io.zaie.cufukaifai.core.domain.model.KategoriPelepasan
import io.zaie.cufukaifai.ui.icons.HeroiconsPuzzlePieceOutlined

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KategoriResitPicker(
    selectedKategoriId: String?,
    senaraiKategori: List<KategoriPelepasan>,
    onKategoriSelected: (String) -> Unit,
    onTambahKategori: () -> Unit,
    isLoading: Boolean,
    isFixed: Boolean,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    val selectedKategori = senaraiKategori.find { it.id == selectedKategoriId }

    ExposedDropdownMenuBox(
        expanded = expanded && !isFixed,
        onExpandedChange = { if (!isFixed) expanded = it },
        modifier = modifier.fillMaxWidth()
    ) {
        OutlinedTextField(
            value = selectedKategori?.nama ?: if (isLoading) "Memuat..." else "Pilih Kategori",
            onValueChange = {},
            readOnly = true,
            label = { Text("Kategori Pelepasan *") },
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
                senaraiKategori.forEach { kategori ->
                    DropdownMenuItem(
                        text = { Text(kategori.nama) },
                        onClick = {
                            onKategoriSelected(kategori.id)
                            expanded = false
                        }
                    )
                }

                HorizontalDivider()

                DropdownMenuItem(
                    text = {
                        Text(
                            "Tambah Kategori Baru",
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
