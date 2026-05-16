package io.zaie.cufukaifai.feature.profil


import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.zaie.cufukaifai.feature.suaikenal.model.MaritalStatus
import io.zaie.cufukaifai.feature.suaikenal.model.UserProfile
import io.zaie.cufukaifai.ui.icons.*

@Composable
fun ProfilScreen(
    onNavigateToEditProfil: () -> Unit,
    onNavigateToSenaraiSlip: () -> Unit,
    onNavigateToTetapan: () -> Unit,
) {
    // TODO: ambil dari ViewModel / DataStore kemudian
    val profile = UserProfile(
        maritalStatus = MaritalStatus.SINGLE,
        childCount = 0,
        isOku = false,
    )

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            // ── Header ──
            Text(
                text = "Profil",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onBackground,
            )

            Spacer(modifier = Modifier.height(24.dp))

            // ── Avatar + summary ──
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Icon(
                    imageVector = FluentuiSystemIconsPerson,
                    contentDescription = null,
                    modifier = Modifier.size(64.dp),
                    tint = Color.Unspecified,
                )
                Column {
                    Text(
                        text = when (profile.maritalStatus) {
                            MaritalStatus.SINGLE -> "Bujang"
                            MaritalStatus.MARRIED -> "Berkahwin"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = buildList {
                            if (profile.childCount > 0) add("${profile.childCount} anak")
                            if (profile.isOku) add("OKU")
                            if (isEmpty()) add("Tiada tanggungan")
                        }.joinToString(" · "),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // ── Menu sections ──
            ProfilMenuCard {
                ProfilMenuItem(
                    icon = HeroiconsUserOutlined,
                    title = "Maklumat Peribadi",
                    subtitle = "Status, tanggungan, OKU",
                    onClick = onNavigateToEditProfil,
                    showDivider = false,
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            ProfilMenuCard {
                ProfilMenuItem(
                    icon = FeatherFeather,
                    title = "Slip Gaji",
                    subtitle = "Urus slip gaji mengikut tahun",
                    onClick = onNavigateToSenaraiSlip,
                    showDivider = false,
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            ProfilMenuCard {
                ProfilMenuItem(
                    icon = HeroiconsCog,
                    title = "Tetapan",
                    subtitle = "Supabase, eksport rekod, admin",
                    onClick = onNavigateToTetapan,
                    showDivider = false,
                )
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

// ── Reusable components ──

@Composable
private fun ProfilMenuCard(
    content: @Composable () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        content()
    }
}

@Composable
private fun ProfilMenuItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    showDivider: Boolean = true,
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(MaterialTheme.shapes.extraLarge)
                .clickable(onClick = onClick)
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(22.dp),
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                )
            }
            Icon(
                imageVector = FeatherChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                modifier = Modifier.size(18.dp),
            )
        }
        if (showDivider) {
            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 16.dp),
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
            )
        }
    }
}