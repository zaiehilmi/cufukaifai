package com.zaie.cufukaifai.feature.auth

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zaie.cufukaifai.R.string.*
import com.zaie.cufukaifai.ui.asString
import com.zaie.cufukaifai.ui.components.AppButton
import com.zaie.cufukaifai.ui.components.AppSnackbarHost
import com.zaie.cufukaifai.ui.components.AppTopBar
import com.zaie.cufukaifai.ui.invoke
import com.zaie.cufukaifai.ui.theme.AppTextFieldShape
import com.zaie.cufukaifai.ui.theme.autoScrollOnImeFocus
import com.zaie.cufukaifai.ui.theme.bottomFade
import com.zaie.cufukaifai.ui.theme.imeViewportPadding
import org.koin.androidx.compose.koinViewModel

@Preview
@Composable
private fun PreviewScreen() {
    LoginScreen(
        onBack = {},
        onLoginSuccess = {}
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    onBack: () -> Unit,
    onLoginSuccess: () -> Unit,
    viewModel: LoginViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val topAppBarScrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

    // Navigate bila berjaya
    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess) onLoginSuccess()
    }

    // Tunjuk error via Snackbar
    val errorText = uiState.error?.asString()
    LaunchedEffect(errorText) {
        errorText?.let { error ->
            snackbarHostState.showSnackbar(error)
            viewModel.dismissError()
        }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(topAppBarScrollBehavior.nestedScrollConnection)
            .bottomFade(),
        topBar = {
            AppTopBar(
                onPressNavIcon = onBack,
                scrollBehavior = topAppBarScrollBehavior,
            )
        },
        contentColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            AppButton(
                onPress = viewModel::connect,
                enabled = uiState.isFormValid && !uiState.isLoading,
                isLoading = uiState.isLoading,
                positionedAtBottom = true
            ) {
                Text(
                    text = if (uiState.isLoading) login_btn_loading() else login_btn_connect(),
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(vertical = 4.dp),
                )
            }
        },
        snackbarHost = { AppSnackbarHost(hostState = snackbarHostState) },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .imeViewportPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 28.dp)
                .padding(
                    top = innerPadding.calculateTopPadding(),
                    bottom = innerPadding.calculateBottomPadding() + 24.dp,
                ),
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = login_title(),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = login_desc(),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(modifier = Modifier.height(40.dp))

            OutlinedTextField(
                value = uiState.url,
                onValueChange = viewModel::setUrl,
                label = { Text(login_label_url()) },
                placeholder = { Text(login_hint_url()) },
                modifier = Modifier
                    .fillMaxWidth()
                    .autoScrollOnImeFocus(),
                singleLine = true,
                isError = uiState.error != null,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Uri,
                    imeAction = ImeAction.Next,
                ),
                shape = AppTextFieldShape,
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = uiState.anonKey,
                onValueChange = viewModel::setAnonKey,
                label = { Text(login_label_key()) },
                placeholder = { Text(login_hint_key()) },
                modifier = Modifier
                    .fillMaxWidth()
                    .autoScrollOnImeFocus(),
                visualTransformation = PasswordVisualTransformation(),
                isError = uiState.error != null,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done,
                ),
                shape = AppTextFieldShape,
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = login_info_api(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
            )
        }
    }
}
