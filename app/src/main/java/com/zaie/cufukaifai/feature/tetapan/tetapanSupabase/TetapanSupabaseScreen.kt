package com.zaie.cufukaifai.feature.tetapan.tetapanSupabase


import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zaie.cufukaifai.R
import com.zaie.cufukaifai.feature.auth.components.KadBantuanSetupSupabase
import com.zaie.cufukaifai.feature.auth.components.PanduanSupabaseSheet
import com.zaie.cufukaifai.feature.tetapan.components.DisconnectSupabaseDialog
import com.zaie.cufukaifai.ui.asString
import com.zaie.cufukaifai.ui.components.AppButton
import com.zaie.cufukaifai.ui.components.AppSnackbarHost
import com.zaie.cufukaifai.ui.components.AppTopBar
import com.zaie.cufukaifai.ui.invoke
import com.zaie.cufukaifai.ui.theme.AppTextFieldShape
import com.zaie.cufukaifai.ui.theme.autoScrollOnImeFocus
import com.zaie.cufukaifai.ui.theme.bottomFade
import com.zaie.cufukaifai.ui.theme.imeViewportPadding
import com.zaie.cufukaifai.util.PanduanOnboarding
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TetapanSupabaseScreen(
    onBack: () -> Unit,
    onDisconnect: () -> Unit,
    viewModel: TetapanSupabaseViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    var showDisconnectDialog by rememberSaveable { mutableStateOf(false) }
    var tunjukPanduanSheet by rememberSaveable { mutableStateOf(false) }
    var sqlSudahDisalin by remember { mutableStateOf(false) }
    val mesejSqlDisalin = R.string.panduan_supabase_sql_disalin()
    val labelSql = R.string.panduan_supabase_label_sql()
    val topAppBarScrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    val anonKeyState = rememberTextFieldState(initialText = uiState.anonKey)
    val currentAnonKey by rememberUpdatedState(uiState.anonKey)

    LaunchedEffect(uiState.anonKey) {
        if (anonKeyState.text.toString() != uiState.anonKey) {
            anonKeyState.setTextAndPlaceCursorAtEnd(uiState.anonKey)
        }
    }

    LaunchedEffect(anonKeyState) {
        snapshotFlow { anonKeyState.text.toString() }
            .drop(1)
            .collect { text ->
                if (text != currentAnonKey) {
                    viewModel.onAnonKeyChange(text)
                }
            }
    }

    LaunchedEffect(uiState.isSaved) {
        if (uiState.isSaved) {
            onBack()
            viewModel.resetSavedState()
        }
    }

    LaunchedEffect(uiState.isDisconnected) {
        if (uiState.isDisconnected) {
            onDisconnect()
        }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(topAppBarScrollBehavior.nestedScrollConnection)
            .bottomFade(),
        topBar = {
            AppTopBar(
                titleText = R.string.tetapan_menu_supabase(),
                onPressNavIcon = onBack,
                scrollBehavior = topAppBarScrollBehavior,
            )
        },
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(bottom = 24.dp), // Kurangkan padding sikit
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                AppButton(
                    onPress = { viewModel.simpan() },
                    enabled = uiState.isFormValid && !uiState.isLoading,
                    isLoading = uiState.isLoading,
                ) {
                    Text(
                        text = R.string.acara_btn_save(),
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(vertical = 4.dp),
                    )
                }

                OutlinedButton(
                    onClick = { showDisconnectDialog = true },
                    enabled = !uiState.isLoading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    shape = MaterialTheme.shapes.extraLarge,
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.error,
                    ),
                ) {
                    Text(
                        text = R.string.supabase_btn_disconnect_full(),
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(vertical = 4.dp),
                    )
                }
            }
        },
        snackbarHost = { AppSnackbarHost(hostState = snackbarHostState) },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .imeViewportPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(
                    top = innerPadding.calculateTopPadding(),
                    bottom = innerPadding.calculateBottomPadding() + 24.dp,
                ),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = R.string.supabase_edit_desc(),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            KadBantuanSetupSupabase(
                onPress = {
                    sqlSudahDisalin = false
                    tunjukPanduanSheet = true
                },
            )

            uiState.error?.let { err ->
                Text(
                    text = err.asString(),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                )
            }

            OutlinedTextField(
                value = uiState.url,
                onValueChange = { viewModel.onUrlChange(it) },
                label = { Text(R.string.login_label_url()) },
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

            OutlinedSecureTextField(
                state = anonKeyState,
                label = { Text(R.string.login_label_key()) },
                placeholder = { Text(R.string.login_hint_key()) },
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

            Text(
                text = R.string.login_info_api(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    if (showDisconnectDialog) {
        DisconnectSupabaseDialog(
            onConfirm = {
                showDisconnectDialog = false
                viewModel.putusSambungan()
            },
            onDismiss = { showDisconnectDialog = false }
        )
    }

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
