package com.zaie.cufukaifai

import android.app.Application
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.zaie.cufukaifai.feature.acara.AcaraWorker
import com.zaie.cufukaifai.navigation.CufukaifaiNavHost
import com.zaie.cufukaifai.ui.theme.CufukaifaiTheme
import com.zaie.cufukaifai.util.AppUpdateManager
import org.koin.android.ext.android.get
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
        get<AppUpdateManager>().bersihkanCachePadaPermulaan()
    }
}
