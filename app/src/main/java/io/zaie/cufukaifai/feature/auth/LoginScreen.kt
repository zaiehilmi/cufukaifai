package io.zaie.cufukaifai.feature.auth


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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import io.zaie.cufukaifai.ui.icons.FeatherChevronLeft

@Composable
fun LoginScreen(
    onBack: () -> Unit,
    onLoginSuccess: () -> Unit,
) {
    var supabaseUrl by rememberSaveable { mutableStateOf("") }
    var anonKey by rememberSaveable { mutableStateOf("") }

    val isFormValid = supabaseUrl.isNotBlank() && anonKey.isNotBlank()

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 28.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Column {
                // Back button
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.padding(top = 8.dp, start = 0.dp),
                ) {
                    Icon(
                        imageVector = FeatherChevronLeft,
                        contentDescription = "Kembali",
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Header
                Text(
                    text = "Sambung ke\nSupabase anda.",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Data anda kekal dalam database anda sendiri. Kami tak simpan apa-apa.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                Spacer(modifier = Modifier.height(40.dp))

                // Supabase URL
                OutlinedTextField(
                    value = supabaseUrl,
                    onValueChange = { supabaseUrl = it },
                    label = { Text("Supabase URL") },
                    placeholder = { Text("https://xxxx.supabase.co") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Uri,
                        imeAction = ImeAction.Next,
                    ),
                    shape = MaterialTheme.shapes.medium,
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Anon Key
                OutlinedTextField(
                    value = anonKey,
                    onValueChange = { anonKey = it },
                    label = { Text("Anon Key") },
                    placeholder = { Text("eyJhbGciOiJIUzI1NiIs...") },
                    modifier = Modifier.fillMaxWidth(),
                    // Sorok anon key macam password — ia sensitive
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done,
                    ),
                    shape = MaterialTheme.shapes.medium,
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Jumpa dalam Supabase Dashboard → Project Settings → API",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                )
            }

            // Connect button
            Button(
                onClick = {
                    // TODO: simpan ke DataStore, init Supabase client
                    onLoginSuccess()
                },
                enabled = isFormValid,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 32.dp),
                shape = MaterialTheme.shapes.extraLarge,
            ) {
                Text(
                    text = "Sambung",
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(vertical = 4.dp),
                )
            }
        }
    }
}