package com.zaie.cufukaifai.feature.tetapan.admin

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.dp
import com.zaie.cufukaifai.R
import com.zaie.cufukaifai.ui.components.AppMenuCard
import com.zaie.cufukaifai.ui.components.AppMenuItem
import com.zaie.cufukaifai.ui.components.AppTopBar
import com.zaie.cufukaifai.ui.icons.HeroiconsCalendar
import com.zaie.cufukaifai.ui.icons.HeroiconsPuzzlePieceOutlined
import com.zaie.cufukaifai.ui.invoke
import com.zaie.cufukaifai.ui.theme.bottomFade

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminScreen(
    onBack: () -> Unit,
    onNavigateToUrusTahun: () -> Unit,
    onNavigateToUrusKategori: () -> Unit,
) {
    val topAppBarScrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(topAppBarScrollBehavior.nestedScrollConnection)
            .bottomFade(),
        topBar = {
            AppTopBar(
                titleText = R.string.tetapan_menu_admin(),
                onPressNavIcon = onBack,
                scrollBehavior = topAppBarScrollBehavior,
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(
                    top = innerPadding.calculateTopPadding(),
                    bottom = innerPadding.calculateBottomPadding(),
                ),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = R.string.admin_desc(),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(modifier = Modifier.height(8.dp))

            AppMenuCard {
                AppMenuItem(
                    icon = HeroiconsCalendar,
                    title = R.string.tambah_slip_section_tahun(),
                    subtitle = R.string.admin_tahun_desc(),
                    onPress = onNavigateToUrusTahun,
                    index = 0,
                    count = 2,
                )
                AppMenuItem(
                    icon = HeroiconsPuzzlePieceOutlined,
                    title = R.string.admin_kategori_title(),
                    subtitle = R.string.admin_kategori_desc(),
                    onPress = onNavigateToUrusKategori,
                    index = 1,
                    count = 2,
                )
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
