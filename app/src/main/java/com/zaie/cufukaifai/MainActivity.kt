package com.zaie.cufukaifai

import android.app.Application
import android.os.Bundle
import android.view.View
import android.view.ViewTreeObserver
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zaie.cufukaifai.core.data.local.UserPreferencesDataStore
import com.zaie.cufukaifai.feature.acara.AcaraWorker
import com.zaie.cufukaifai.feature.tetapan.admin.PembersihanTahunWorker
import com.zaie.cufukaifai.navigation.CufukaifaiNavHost
import com.zaie.cufukaifai.ui.theme.CufukaifaiTheme
import com.zaie.cufukaifai.util.AppUpdateManager
import org.koin.android.ext.android.get
import org.koin.android.ext.android.inject
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.annotation.KoinApplication
import org.koin.plugin.module.dsl.startKoin

class MainActivity : ComponentActivity() {
    private val userPreferencesDataStore: UserPreferencesDataStore by inject()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        splashScreen.setOnExitAnimationListener { it.remove() }

        var temaSedia = false
        val contentView = findViewById<View>(android.R.id.content)
        contentView.viewTreeObserver.addOnPreDrawListener(
            object : ViewTreeObserver.OnPreDrawListener {
                override fun onPreDraw(): Boolean {
                    if (!temaSedia) return false
                    contentView.viewTreeObserver.removeOnPreDrawListener(this)
                    return true
                }
            }
        )

        setContent {
            val pilihanTema by userPreferencesDataStore.pilihanTema.collectAsStateWithLifecycle(
                initialValue = null
            )
            val temaSemasa = pilihanTema ?: return@setContent
            temaSedia = true
            CufukaifaiTheme(
                modTema = temaSemasa.modTema,
                sumberWarna = temaSemasa.sumberWarna,
            ) {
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
        PembersihanTahunWorker.enqueueBerkala(this)
        get<AppUpdateManager>().bersihkanCachePadaPermulaan()
    }
}
