package io.zaie.cufukaifai.feature.profil.slipGaji.muatnaikSlip.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.zaie.cufukaifai.core.domain.model.Pekerjaan

@Preview
@Composable
private fun PreviewComponent() {
    PekerjaanSelector(
        senaraiPekerjaan = TODO(),
        pekerjaanDipilih = TODO(),
        onPilihPekerjaan = TODO(),
        namaMajikan = TODO(),
        onNamaMajikanChange = TODO(),
        noPendaftaran = TODO(),
        onNoPendaftaranChange = TODO(),
        isTambahBaru = TODO()
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PekerjaanSelector(
    senaraiPekerjaan: List<Pekerjaan>,
    pekerjaanDipilih: Pekerjaan?,
    onPilihPekerjaan: (Pekerjaan?) -> Unit,
    namaMajikan: String,
    onNamaMajikanChange: (String) -> Unit,
    noPendaftaran: String,
    onNoPendaftaranChange: (String) -> Unit,
    isTambahBaru: Boolean
) {
    var expanded by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (!isTambahBaru && senaraiPekerjaan.isNotEmpty()) {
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
                    shape = MaterialTheme.shapes.medium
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

                    HorizontalDivider(Modifier, DividerDefaults.Thickness, DividerDefaults.color)

                    DropdownMenuItem(
                        text = {
                            Text(
                                "+ Tambah Majikan Baru",
                                color = MaterialTheme.colorScheme.primary
                            )
                        },
                        onClick = {
                            onPilihPekerjaan(null)
                            expanded = false
                        }
                    )
                }
            }
        } else {
            // Form untuk tambah baru
            OutlinedTextField(
                value = namaMajikan,
                onValueChange = onNamaMajikanChange,
                label = { Text("Nama Majikan") },
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium
            )
            OutlinedTextField(
                value = noPendaftaran,
                onValueChange = onNoPendaftaranChange,
                label = { Text("No. Pendaftaran (Opsional)") },
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium
            )

            if (senaraiPekerjaan.isNotEmpty()) {
                TextButton(onClick = { onPilihPekerjaan(senaraiPekerjaan.first()) }) {
                    Text("Pilih dari senarai sedia ada")
                }
            }
        }
    }
}
