package com.zaie.cufukaifai.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import com.zaie.cufukaifai.core.util.hitungEkspresi
import com.zaie.cufukaifai.ui.theme.AppTextFieldShape
import com.zaie.cufukaifai.ui.theme.autoScrollOnImeFocus

@Composable
fun AppAmountField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    imeAction: ImeAction = ImeAction.Next,
    isRequired: Boolean = false,
    prefix: String = "RM ",
) {
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusRequester = remember { FocusRequester() }
    var isFocused by remember { mutableStateOf(false) }

    // Guna TextFieldValue untuk kawal kedudukan kursor
    var textFieldValueState by remember {
        mutableStateOf(TextFieldValue(text = value, selection = TextRange(value.length)))
    }

    // Segerakkan state dalaman jika value dari luar berubah (cth: dari ViewModel)
    LaunchedEffect(value) {
        if (textFieldValueState.text != value) {
            textFieldValueState = textFieldValueState.copy(
                text = value,
                selection = TextRange(value.length)
            )
        }
    }

    val containsOperators = value.any { it in "+-*/xX:×÷" }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .autoScrollOnImeFocus(),
    ) {
        OutlinedTextField(
            value = textFieldValueState,
            onValueChange = { newTfv ->
                val filteredText =
                    newTfv.text.filter { it.isDigit() || it == '.' || it in "+-*/xX:×÷ " }
                textFieldValueState = newTfv.copy(text = filteredText)
                onValueChange(filteredText)
            },
            label = {
                Text(if (isRequired) "$label *" else label)
            },
            prefix = { Text(prefix) },
            modifier = Modifier
                .fillMaxWidth()
                .focusRequester(focusRequester)
                .onFocusChanged { isFocused = it.isFocused },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Decimal,
                imeAction = imeAction,
            ),
            keyboardActions = KeyboardActions(
                onNext = {
                    if (containsOperators) onValueChange(value.hitungEkspresi())
                    focusManager.moveFocus(FocusDirection.Down)
                },
                onDone = {
                    if (containsOperators) onValueChange(value.hitungEkspresi())
                    focusManager.clearFocus()
                    keyboardController?.hide()
                }
            ),
            trailingIcon = if (containsOperators) {
                {
                    IconButton(onClick = {
                        val result = value.hitungEkspresi()
                        onValueChange(result)
                        textFieldValueState = TextFieldValue(result, TextRange(result.length))
                    }) {
                        Text(
                            text = "=",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            } else null,
            shape = AppTextFieldShape,
        )

        AnimatedVisibility(
            visible = isFocused,
            enter = expandVertically(),
            exit = shrinkVertically()
        ) {
            Row(
                modifier = Modifier
                    .padding(top = 8.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                listOf("+", "-", "×", "÷").forEach { op ->
                    Surface(
                        onClick = {
                            val newText = value + op
                            // Kemaskini teks DAN letak kursor di hujung
                            textFieldValueState = TextFieldValue(
                                text = newText,
                                selection = TextRange(newText.length)
                            )
                            onValueChange(newText)
                            // Minta fokus balik supaya keyboard tak tutup
                            focusRequester.requestFocus()
                        },
                        shape = MaterialTheme.shapes.small,
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        tonalElevation = 2.dp
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = op,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                }
            }
        }
    }
}
