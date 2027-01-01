package com.zaie.cufukaifai.feature.tetapan

import android.app.Activity
import android.app.LocaleManager
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.zaie.cufukaifai.R.string.*
import com.zaie.cufukaifai.ui.invoke

fun bukaTetapanBahasaAplikasi(context: Context) {
    val packageUri = Uri.fromParts("package", context.packageName, null)
    val localeIntent = Intent(Settings.ACTION_APP_LOCALE_SETTINGS, packageUri).apply {
        if (context !is Activity) addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    val fallbackIntent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, packageUri).apply {
        if (context !is Activity) addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    try {
        context.startActivity(localeIntent)
    } catch (_: ActivityNotFoundException) {
        try {
            context.startActivity(fallbackIntent)
        } catch (_: ActivityNotFoundException) {
            // Tiada skrin tetapan tersedia pada peranti
        }
    }
}

@Composable
fun ingatLabelBahasaSemasa(): String {
    if (LocalInspectionMode.current) {
        return tetapan_menu_bahasa_ikut_sistem(tetapan_bahasa_melayu())
    }

    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    var resumeTick by remember { mutableIntStateOf(0) }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        resumeTick++
    }

    val [ikutSistem, kodBahasa] = remember(context, configuration, resumeTick) {
        val localeManager = context.getSystemService(LocaleManager::class.java)
        val appLocales = localeManager?.applicationLocales
        if (appLocales == null || appLocales.isEmpty) {
            val kodSistem = configuration.locales.get(0)?.language
            true to kodSistem
        } else {
            val kodAplikasi = appLocales.get(0)?.language
            false to kodAplikasi
        }
    }

    val namaBahasa = if (kodBahasa == "en") {
        tetapan_bahasa_english()
    } else {
        tetapan_bahasa_melayu()
    }

    return if (ikutSistem) {
        tetapan_menu_bahasa_ikut_sistem(namaBahasa)
    } else {
        namaBahasa
    }
}
