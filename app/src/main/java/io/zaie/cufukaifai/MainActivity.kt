package io.zaie.cufukaifai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import io.zaie.cufukaifai.navigation.CufukaifaiNavHost
import io.zaie.cufukaifai.ui.theme.CufukaifaiTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CufukaifaiTheme {
                CufukaifaiNavHost()
            }
        }
    }
}