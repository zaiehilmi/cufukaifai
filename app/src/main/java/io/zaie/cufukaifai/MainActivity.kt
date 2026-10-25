package io.zaie.cufukaifai

import android.app.Application
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import io.zaie.cufukaifai.feature.acara.AcaraWorker
import io.zaie.cufukaifai.navigation.CufukaifaiNavHost
import io.zaie.cufukaifai.ui.theme.CufukaifaiTheme
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.annotation.KoinApplication
import org.koin.plugin.module.dsl.startKoin

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CufukaifaiTheme {
                CufukaifaiNavHost()
            }
        }
    }
}

@KoinApplication
class CufukaifaiApp : Application() {

    override fun onCreate() {
        super.onCreate()

        startKoin<CufukaifaiApp> {
            allowOverride(true)
            androidLogger()
            androidContext(this@CufukaifaiApp)
        }

        AcaraWorker.enqueue(this)
    }
}
