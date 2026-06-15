package io.zaie.cufukaifai.feature.tetapan.admin.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

import io.zaie.cufukaifai.core.domain.model.KategoriPelepasan

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TambahKategoriSheet(
    onDismiss: () -> Unit,
    kategoriToEdit: KategoriPelepasan? = null,
    onSimpan: (nama: String, kod: String, had: Double, deskripsi: String, contohItem: List<String>) -> Unit
) {
    var formNama by rememberSaveable { mutableStateOf(kategoriToEdit?.nama ?: "") }
    var formKod by rememberSaveable { mutableStateOf(kategoriToEdit?.kod ?: "") }
    var formHad by rememberSaveable {
        mutableStateOf(
            kategoriToEdit?.hadMaksimum?.toString() ?: ""
        )
    }
    var formDeskripsi by rememberSaveable { mutableStateOf(kategoriToEdit?.deskripsiRingkas ?: "") }
    var formContohItem by rememberSaveable {
        mutableStateOf(kategoriToEdit?.contohItem?.joinToString(", ") ?: "")
    }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = MaterialTheme.shapes.extraLarge,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = if (kategoriToEdit == null) "Tambah Kategori" else "Kemaskini Kategori",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )

            OutlinedTextField(
                value = formNama,
                onValueChange = { formNama = it },
                label = { Text("Nama Kategori *") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Words,
                    imeAction = ImeAction.Next,
                ),
                shape = MaterialTheme.shapes.medium,
            )

            OutlinedTextField(
                value = formKod,
                onValueChange = { formKod = it.uppercase() },
                label = { Text("Kod *") },
                placeholder = { Text("Contoh: CUSTOM_EDU") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Characters,
                    imeAction = ImeAction.Next,
                ),
                shape = MaterialTheme.shapes.medium,
            )

            OutlinedTextField(
                value = formHad,
                onValueChange = { formHad = it.filter { c -> c.isDigit() || c == '.' } },
                label = { Text("Had Maksimum (RM) *") },
                prefix = { Text("RM ") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Decimal,
                    imeAction = ImeAction.Next,
                ),
                shape = MaterialTheme.shapes.medium,
            )

            OutlinedTextField(
                value = formDeskripsi,
                onValueChange = { formDeskripsi = it },
                label = { Text("Deskripsi Ringkas (Optional)") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2,
                maxLines = 3,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Next,
                ),
                shape = MaterialTheme.shapes.medium,
            )

            OutlinedTextField(
                value = formContohItem,
                onValueChange = { formContohItem = it },
                label = { Text("Contoh Item (Optional)") },
                placeholder = { Text("Asingkan dengan koma: Buku, Komputer, Sukan") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2,
                maxLines = 3,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Done,
                ),
                shape = MaterialTheme.shapes.medium,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) {
                TextButton(onClick = onDismiss) {
                    Text("Batal")
                }
                Spacer(modifier = Modifier.width(8.dp))
                TextButton(
                    onClick = {
                        if (formNama.isNotBlank() && formKod.isNotBlank() && formHad.isNotBlank()) {
                            val listContoh = formContohItem.split(",")
                                .map { it.trim() }
                                .filter { it.isNotBlank() }

                            onSimpan(
                                formNama,
                                formKod,
                                formHad.toDoubleOrNull() ?: 0.0,
                                formDeskripsi,
                                listContoh
                            )
                            onDismiss()
                        }
                    },
                    enabled = formNama.isNotBlank() && formKod.isNotBlank() && formHad.isNotBlank(),
                ) {
                    Text(if (kategoriToEdit == null) "Tambah" else "Simpan")
                }
            }
        }
    }
}
