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
import com.zaie.cufukaifai.R
import com.zaie.cufukaifai.core.domain.model.KategoriPelepasan
import com.zaie.cufukaifai.ui.icons.FeatherPlus
import com.zaie.cufukaifai.ui.icons.FluentuiSystemIconsPersonShield
import com.zaie.cufukaifai.ui.invoke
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
                text = if (kategoriToEdit == null) R.string.admin_btn_tambah_kategori() else R.string.admin_btn_kemaskini_kategori(),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )

            if (kategoriToEdit == null) {
                Text(
                    text = R.string.admin_pilihan_pantas(),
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
                    shape = MaterialTheme.shapes.large,
                    colors = AssistChipDefaults.assistChipColors(
                        labelColor = MaterialTheme.colorScheme.primary,
                        leadingIconContentColor = MaterialTheme.colorScheme.primary
                    )
                )
            }

            if (kodSediaAda.isNotEmpty()) {
                Text(
                    text = R.string.admin_guna_kod_sedia(),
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
                            shape = MaterialTheme.shapes.large
                        )
                    }

                    FilterChip(
                        selected = isCustomKod,
                        onClick = {
                            isCustomKod = true
                        },
                        label = { Text(R.string.admin_kod_baru()) },
                        leadingIcon = {
                            Icon(
                                FeatherPlus,
                                null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        shape = MaterialTheme.shapes.large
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
                    label = { Text(R.string.admin_label_kod_kategori()) },
                    placeholder = { Text(R.string.admin_hint_kod_kategori()) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .autoScrollOnImeFocus(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Characters,
                        imeAction = ImeAction.Next,
                    ),
                    shape = MaterialTheme.shapes.large,
                )
            }

            OutlinedTextField(
                value = formNama,
                onValueChange = { formNama = it },
                label = { Text(R.string.admin_label_nama_kategori()) },
                modifier = Modifier
                    .fillMaxWidth()
                    .autoScrollOnImeFocus(),
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Words,
                    imeAction = ImeAction.Next,
                ),
                shape = MaterialTheme.shapes.large,
            )

            OutlinedTextField(
                value = formHad,
                onValueChange = { formHad = it.filter { c -> c.isDigit() || c == '.' } },
                label = { Text(R.string.admin_label_had_maks()) },
                prefix = { Text("RM ") },
                modifier = Modifier
                    .fillMaxWidth()
                    .autoScrollOnImeFocus(),
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Decimal,
                    imeAction = ImeAction.Next,
                ),
                shape = MaterialTheme.shapes.large,
            )

            OutlinedTextField(
                value = formDeskripsi,
                onValueChange = { formDeskripsi = it },
                label = { Text(R.string.admin_label_deskripsi()) },
                modifier = Modifier
                    .fillMaxWidth()
                    .autoScrollOnImeFocus(),
                minLines = 2,
                maxLines = 5,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Default,
                ),
                shape = MaterialTheme.shapes.large,
            )

            OutlinedTextField(
                value = formContohItem,
                onValueChange = { formContohItem = it },
                label = { Text(R.string.admin_label_contoh_item()) },
                placeholder = { Text(R.string.admin_hint_contoh_item()) },
                modifier = Modifier
                    .fillMaxWidth()
                    .autoScrollOnImeFocus(),
                minLines = 2,
                maxLines = 3,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Done,
                ),
                shape = MaterialTheme.shapes.large,
            )

            val isSocso = formKod.uppercase().trim() == "SOCSO"
            ListItem(
                supportingContent = {
                    Text(
                        if (isSocso) R.string.admin_auto_claim_socso()
                        else R.string.admin_auto_claim_desc()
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
                Text(R.string.admin_auto_claim_label())
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) {
                TextButton(onClick = onDismiss) {
                    Text(R.string.common_batal())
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
                    Text(if (kategoriToEdit == null) R.string.common_tambah() else R.string.common_simpan())
                }
            }
        }
    }
}
