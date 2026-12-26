package com.zaie.cufukaifai.feature.tetapan.admin.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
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
import com.zaie.cufukaifai.core.domain.model.KategoriPelepasan
import com.zaie.cufukaifai.ui.icons.FeatherPlus
import com.zaie.cufukaifai.ui.icons.FluentuiSystemIconsPersonShield
import com.zaie.cufukaifai.ui.theme.autoScrollOnImeFocus

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TambahKategoriSheet(
    onDismiss: () -> Unit,
    kategoriToEdit: KategoriPelepasan? = null,
    kodSediaAda: List<String> = emptyList(),
    sejarahKategori: Map<String, List<KategoriPelepasan>> = emptyMap(),
    onSimpan: (nama: String, kod: String, had: Double, deskripsi: String, contohItem: List<String>, isAutoClaim: Boolean) -> Unit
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
    var formIsAutoClaim by rememberSaveable { mutableStateOf(kategoriToEdit?.isAutoClaim ?: false) }

    var isCustomKod by rememberSaveable {
        mutableStateOf(
            kategoriToEdit != null && (kodSediaAda.isEmpty() || !kodSediaAda.contains(
                kategoriToEdit.kod
            ))
        )
    }

    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = MaterialTheme.shapes.extraLarge,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = if (kategoriToEdit == null) "Tambah Kategori" else "Kemaskini Kategori",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )

            if (kategoriToEdit == null) {
                Text(
                    text = "Pilihan Pantas",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                AssistChip(
                    onClick = {
                        formNama = "PERKESO (SOCSO)"
                        formKod = "SOCSO"
                        formHad = "350.00"
                        formIsAutoClaim = true
                        isCustomKod = true
                    },
                    label = { Text("PERKESO / SOCSO") },
                    leadingIcon = {
                        Icon(
                            FluentuiSystemIconsPersonShield,
                            null,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    shape = MaterialTheme.shapes.medium,
                    colors = AssistChipDefaults.assistChipColors(
                        labelColor = MaterialTheme.colorScheme.primary,
                        leadingIconContentColor = MaterialTheme.colorScheme.primary
                    )
                )
            }

            if (kodSediaAda.isNotEmpty()) {
                Text(
                    text = "Guna Kod Sedia Ada",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    kodSediaAda.forEach { kod ->
                        FilterChip(
                            selected = !isCustomKod && formKod == kod,
                            onClick = {
                                isCustomKod = false
                                formKod = kod

                                // Auto-populate dari sejarah terbaru
                                val terbaru = sejarahKategori[kod]
                                    ?.sortedByDescending { it.createdAt }
                                    ?.firstOrNull()

                                if (terbaru != null) {
                                    formNama = terbaru.nama
                                    formHad = terbaru.hadMaksimum.toString()
                                    formDeskripsi = terbaru.deskripsiRingkas ?: ""
                                    formContohItem = terbaru.contohItem?.joinToString(", ") ?: ""
                                    formIsAutoClaim = terbaru.isAutoClaim
                                }

                                if (kod.uppercase() == "SOCSO") {
                                    formIsAutoClaim = true
                                }
                            },
                            label = {
                                Text(
                                    kod.lowercase()
                                        .replace("_", " ")
                                        .replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
                                )
                            },
                            shape = MaterialTheme.shapes.medium
                        )
                    }

                    FilterChip(
                        selected = isCustomKod,
                        onClick = {
                            isCustomKod = true
                        },
                        label = { Text("Kod Baru") },
                        leadingIcon = {
                            Icon(
                                FeatherPlus,
                                null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        shape = MaterialTheme.shapes.medium
                    )
                }
            }

            if (isCustomKod || kodSediaAda.isEmpty()) {
                OutlinedTextField(
                    value = formKod,
                    onValueChange = {
                        val kod = it.uppercase()
                        formKod = kod
                        if (kod.trim() == "SOCSO") {
                            formIsAutoClaim = true
                        }
                    },
                    label = { Text("Kod Kategori *") },
                    placeholder = { Text("Contoh: GAYA_HIDUP") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .autoScrollOnImeFocus(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Characters,
                        imeAction = ImeAction.Next,
                    ),
                    shape = MaterialTheme.shapes.medium,
                )
            }

            OutlinedTextField(
                value = formNama,
                onValueChange = { formNama = it },
                label = { Text("Nama Kategori *") },
                modifier = Modifier
                    .fillMaxWidth()
                    .autoScrollOnImeFocus(),
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Words,
                    imeAction = ImeAction.Next,
                ),
                shape = MaterialTheme.shapes.medium,
            )

            OutlinedTextField(
                value = formHad,
                onValueChange = { formHad = it.filter { c -> c.isDigit() || c == '.' } },
                label = { Text("Had Maksimum (RM) *") },
                prefix = { Text("RM ") },
                modifier = Modifier
                    .fillMaxWidth()
                    .autoScrollOnImeFocus(),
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
                modifier = Modifier
                    .fillMaxWidth()
                    .autoScrollOnImeFocus(),
                minLines = 2,
                maxLines = 5,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Default,
                ),
                shape = MaterialTheme.shapes.medium,
            )

            OutlinedTextField(
                value = formContohItem,
                onValueChange = { formContohItem = it },
                label = { Text("Contoh Item (Optional)") },
                placeholder = { Text("Asingkan dengan koma: Buku, Komputer, Sukan") },
                modifier = Modifier
                    .fillMaxWidth()
                    .autoScrollOnImeFocus(),
                minLines = 2,
                maxLines = 3,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Done,
                ),
                shape = MaterialTheme.shapes.medium,
            )

            val isSocso = formKod.uppercase().trim() == "SOCSO"
            ListItem(
                supportingContent = {
                    Text(
                        if (isSocso) "Untuk PERKESO, kiraan ini dituntut secara automatik melalui slip gaji yang anda masukkan."
                        else "Tanda jika item ini dikira secara automatik oleh sistem (cth: Individu RM9,000)"
                    )
                },
                trailingContent = {
                    Switch(
                        checked = formIsAutoClaim,
                        onCheckedChange = { formIsAutoClaim = it }
                    )
                },
                colors = ListItemDefaults.colors(containerColor = androidx.compose.ui.graphics.Color.Transparent),
                modifier = Modifier.padding(horizontal = 0.dp)
            ) {
                Text("Auto-claim")
            }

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
                                listContoh,
                                formIsAutoClaim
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
