package io.zaie.cufukaifai.feature.profil.slipGaji.tambah.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import io.zaie.cufukaifai.core.domain.model.Pekerjaan

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PekerjaanSelector(
    senaraiPekerjaan: List<Pekerjaan>,
    pekerjaanDipilih: Pekerjaan?,
    onPilihPekerjaan: (Pekerjaan?) -> Unit,
    onTambahBaru: () -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxWidth()) {
        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = !expanded },
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedTextField(
                value = pekerjaanDipilih?.namaMajikan ?: "Pilih Majikan",
                onValueChange = {},
                readOnly = true,
                label = { Text("Pilih Majikan") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                modifier = Modifier
                    .menuAnchor(
                        type = ExposedDropdownMenuAnchorType.PrimaryNotEditable,
                        enabled = true
                    )
                    .fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                )
            )

            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                senaraiPekerjaan.forEach { pekerjaan ->
                    DropdownMenuItem(
                        text = { Text(pekerjaan.namaMajikan) },
                        onClick = {
                            onPilihPekerjaan(pekerjaan)
                            expanded = false
                        }
                    )
                }

                if (senaraiPekerjaan.isNotEmpty()) {
                    HorizontalDivider(
                        modifier = Modifier,
                        thickness = DividerDefaults.Thickness,
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                    )
                }

                DropdownMenuItem(
                    text = {
                        Text(
                            "+ Tambah Majikan Baru",
                            color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.labelLarge
                        )
                    },
                    onClick = {
                        onTambahBaru()
                        expanded = false
                    }
                )
            }
        }
    }
}
