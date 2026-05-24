package io.zaie.cufukaifai

import android.app.Application
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import dagger.hilt.android.AndroidEntryPoint
import dagger.hilt.android.HiltAndroidApp
import io.zaie.cufukaifai.navigation.CufukaifaiNavHost
import io.zaie.cufukaifai.ui.theme.CufukaifaiTheme

@AndroidEntryPoint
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

@HiltAndroidApp
class CufukaifaiApp : Application()
