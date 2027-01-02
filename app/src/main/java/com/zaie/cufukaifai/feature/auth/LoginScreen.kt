package com.zaie.cufukaifai.feature.auth

import android.content.res.Configuration
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.zaie.cufukaifai.R
import com.zaie.cufukaifai.R.string.*
import com.zaie.cufukaifai.feature.auth.components.KadBantuanSetupSupabase
import com.zaie.cufukaifai.feature.auth.components.PanduanSupabaseSheet
import com.zaie.cufukaifai.ui.UiText
import com.zaie.cufukaifai.ui.asString
import com.zaie.cufukaifai.ui.components.AppButton
import com.zaie.cufukaifai.ui.components.AppSnackbarHost
import com.zaie.cufukaifai.ui.components.AppTopBar
import com.zaie.cufukaifai.ui.invoke
import com.zaie.cufukaifai.ui.theme.AppTextFieldShape
import com.zaie.cufukaifai.ui.theme.CufukaifaiTheme
import com.zaie.cufukaifai.ui.theme.autoScrollOnImeFocus
import com.zaie.cufukaifai.ui.theme.bottomFade
import com.zaie.cufukaifai.ui.theme.imeViewportPadding
import com.zaie.cufukaifai.util.PanduanOnboarding
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel

@Composable
fun LoginScreen(
    onBack: () -> Unit,
    onLoginSuccess: () -> Unit,
    viewModel: LoginViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    var tunjukPanduanSheet by rememberSaveable { mutableStateOf(false) }
    var sqlSudahDisalin by remember { mutableStateOf(false) }
    val mesejSqlDisalin = panduan_supabase_sql_disalin()
    val labelSql = panduan_supabase_label_sql()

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

    LoginContent(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onPressBack = onBack,
        onUrlChange = viewModel::setUrl,
        onAnonKeyChange = viewModel::setAnonKey,
        onPressConnect = viewModel::connect,
        onPressPanduan = {
            sqlSudahDisalin = false
            tunjukPanduanSheet = true
        },
    )

    if (tunjukPanduanSheet) {
        PanduanSupabaseSheet(
            sudahDisalin = sqlSudahDisalin,
            onPressSalinSql = {
                PanduanOnboarding.salinKePapanKeratan(
                    context = context,
                    label = labelSql,
                    teks = PanduanOnboarding.SQL_GATEWAY_SCRIPT,
                )
                sqlSudahDisalin = true
                coroutineScope.launch {
                    snackbarHostState.showSnackbar(mesejSqlDisalin)
                }
            },
            onPressBukaPanduan = {
                PanduanOnboarding.bukaPautanLuaran(context, PanduanOnboarding.PANDUAN_URL)
            },
            onPressTutup = { tunjukPanduanSheet = false },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun LoginContent(
    uiState: LoginUiState,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    onPressBack: () -> Unit,
    onUrlChange: (String) -> Unit,
    onAnonKeyChange: (String) -> Unit,
    onPressConnect: () -> Unit,
    onPressPanduan: () -> Unit,
) {
    val topAppBarScrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    val anonKeyState = rememberTextFieldState(initialText = uiState.anonKey)
    val isInspectionMode = LocalInspectionMode.current
    val vaultComposition by rememberLottieComposition(
        LottieCompositionSpec.RawRes(R.raw.lottie_supabase_vault)
    )
    val vaultProgress by animateLottieCompositionAsState(
        composition = vaultComposition,
        isPlaying = !isInspectionMode,
        iterations = 1,
    )

    LaunchedEffect(anonKeyState) {
        snapshotFlow { anonKeyState.text.toString() }
            .drop(1)
            .collect { onAnonKeyChange(it) }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(topAppBarScrollBehavior.nestedScrollConnection)
            .bottomFade(),
        topBar = {
            AppTopBar(
                onPressNavIcon = onPressBack,
                scrollBehavior = topAppBarScrollBehavior,
            )
        },
        contentColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            AppButton(
                onPress = onPressConnect,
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
            Spacer(modifier = Modifier.height(8.dp))

            LottieAnimation(
                composition = vaultComposition,
                progress = { if (isInspectionMode) 1f else vaultProgress },
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size(136.dp)
                    .align(Alignment.CenterHorizontally),
            )

            Spacer(modifier = Modifier.height(12.dp))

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

            Spacer(modifier = Modifier.height(20.dp))

            KadBantuanSetupSupabase(onPress = onPressPanduan)

            Spacer(modifier = Modifier.height(28.dp))

            OutlinedTextField(
                value = uiState.url,
                onValueChange = onUrlChange,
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

            OutlinedSecureTextField(
                state = anonKeyState,
                label = { Text(login_label_key()) },
                placeholder = { Text(login_hint_key()) },
                modifier = Modifier
                    .fillMaxWidth()
                    .autoScrollOnImeFocus(),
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

@Preview(name = "Light", showBackground = true)
@Preview(name = "Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun LoginContentPreview() {
    CufukaifaiTheme {
        LoginContent(
            uiState = LoginUiState(),
            onPressBack = {},
            onUrlChange = {},
            onAnonKeyChange = {},
            onPressConnect = {},
            onPressPanduan = {},
        )
    }
}

@Preview(name = "Loading", showBackground = true)
@Composable
private fun LoginContentLoadingPreview() {
    CufukaifaiTheme {
        LoginContent(
            uiState = LoginUiState(
                url = "https://contoh.supabase.co",
                anonKey = "sb_publishable_contoh",
                isLoading = true,
            ),
            onPressBack = {},
            onUrlChange = {},
            onAnonKeyChange = {},
            onPressConnect = {},
            onPressPanduan = {},
        )
    }
}

@Preview(name = "Error", showBackground = true)
@Composable
private fun LoginContentErrorPreview() {
    CufukaifaiTheme {
        LoginContent(
            uiState = LoginUiState(
                url = "http://contoh.supabase.co",
                anonKey = "sb_publishable_contoh",
                error = UiText.of(error_invalid_url_protocol),
            ),
            onPressBack = {},
            onUrlChange = {},
            onAnonKeyChange = {},
            onPressConnect = {},
            onPressPanduan = {},
        )
    }
}
