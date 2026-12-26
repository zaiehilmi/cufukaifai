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
import androidx.compose.ui.unit.dp
import com.zaie.cufukaifai.core.domain.model.KategoriRebat
import com.zaie.cufukaifai.ui.theme.autoScrollOnImeFocus

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TambahRebatSheet(
    onDismiss: () -> Unit,
    rebatToEdit: KategoriRebat? = null,
    onSimpan: (nama: String, deskripsi: String) -> Unit
) {
    var formNama by rememberSaveable { mutableStateOf(rebatToEdit?.nama ?: "") }
    var formDeskripsi by rememberSaveable {
        mutableStateOf(
            rebatToEdit?.deskripsiRingkas ?: ""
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
                text = if (rebatToEdit == null) "Tambah Rebat" else "Kemaskini Rebat",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )

            OutlinedTextField(
                value = formNama,
                onValueChange = { formNama = it },
                label = { Text("Nama Rebat *") },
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
                        if (formNama.isNotBlank()) {
                            onSimpan(formNama, formDeskripsi)
                            onDismiss()
                        }
                    },
                    enabled = formNama.isNotBlank(),
                ) {
                    Text(if (rebatToEdit == null) "Tambah" else "Simpan")
                }
            }
        }
    }
}
