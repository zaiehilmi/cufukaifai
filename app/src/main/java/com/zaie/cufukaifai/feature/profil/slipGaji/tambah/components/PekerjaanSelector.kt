package com.zaie.cufukaifai.feature.profil.slipGaji.tambah.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.zaie.cufukaifai.R.string.pekerjaan_btn_tambah_baru
import com.zaie.cufukaifai.R.string.pekerjaan_placeholder_pilih
import com.zaie.cufukaifai.core.domain.model.Pekerjaan
import com.zaie.cufukaifai.ui.invoke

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
                value = pekerjaanDipilih?.namaMajikan ?: pekerjaan_placeholder_pilih(),
                onValueChange = {},
                readOnly = true,
                label = { Text(pekerjaan_placeholder_pilih()) },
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
                            pekerjaan_btn_tambah_baru(),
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
