package com.zaie.cufukaifai.feature.tetapan.components

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontWeight
import com.zaie.cufukaifai.R
import com.zaie.cufukaifai.ui.invoke

@Composable
fun DisconnectSupabaseDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = MaterialTheme.shapes.extraLarge,
        title = {
            Text(
                text = R.string.supabase_disconnect_title(),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
        },
        text = {
            Text(
                text = R.string.supabase_disconnect_desc(),
                style = MaterialTheme.typography.bodyMedium,
            )
        },
        confirmButton = {
            TextButton(
                onClick = onConfirm,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = MaterialTheme.colorScheme.error,
                ),
            ) {
                Text(R.string.supabase_disconnect_btn())
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(R.string.common_batal())
            }
        },
    )
}
