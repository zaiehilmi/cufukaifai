package io.zaie.cufukaifai

import android.app.Application
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import io.zaie.cufukaifai.navigation.CufukaifaiNavHost
import io.zaie.cufukaifai.ui.theme.CufukaifaiTheme
import io.zaie.cufukaifai.di.AppModule
import io.zaie.cufukaifai.di.module
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin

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

class CufukaifaiApp : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidLogger()
            androidContext(this@CufukaifaiApp)
            modules(AppModule().module())
        }
    }
}
