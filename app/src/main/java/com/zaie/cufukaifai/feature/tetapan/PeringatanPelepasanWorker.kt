package com.zaie.cufukaifai.feature.tetapan

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.zaie.cufukaifai.R
import com.zaie.cufukaifai.core.data.local.UserPreferencesDataStore
import com.zaie.cufukaifai.core.data.remote.SupabaseClientManager
import com.zaie.cufukaifai.core.util.sekarang
import com.zaie.cufukaifai.util.SystemNotificationHelper
import kotlinx.coroutines.flow.first
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import java.util.concurrent.TimeUnit
import kotlin.time.Duration.Companion.days

class PeringatanPelepasanWorker(
    context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams), KoinComponent {

    private val userPrefs: UserPreferencesDataStore by inject()
    private val supabaseClientManager: SupabaseClientManager by inject()

    override suspend fun doWork(): Result {
        if (!userPrefs.peringatanPelepasanAktif.first()) return Result.success()

        val sekarangMs = sekarang().toEpochMilliseconds()
        val terakhirMs = userPrefs.aktivitiSupabaseTerakhirMs.first()
        val tempohSejakAktifMs = if (terakhirMs == 0L) Long.MAX_VALUE else sekarangMs - terakhirMs

        if (tempohSejakAktifMs < SELANG_PING_HARI.days.inWholeMilliseconds) {
            return Result.success()
        }

        val berjaya = supabaseClientManager.testConnection()
        if (berjaya) {
            userPrefs.simpanAktivitiSupabaseTerakhirMs(sekarangMs)
            return Result.success()
        }

        if (tempohSejakAktifMs >= AMBANG_NOTIFIKASI_HARI.days.inWholeMilliseconds) {
            SystemNotificationHelper.showNotification(
                context = applicationContext,
                id = NOTIFIKASI_ID,
                tajuk = applicationContext.getString(R.string.notif_peringatan_tajuk),
                kandungan = applicationContext.getString(R.string.notif_peringatan_kandungan)
            )
        }

        return Result.success()
    }

    companion object {
        private const val WORK_NAME = "peringatan_pelepasan_sync"
        private const val NOTIFIKASI_ID = "peringatan_pelepasan_cukai"
        private const val SELANG_PING_HARI = 5
        private const val AMBANG_NOTIFIKASI_HARI = 6

        fun enqueue(context: Context) {
            val request = PeriodicWorkRequestBuilder<PeringatanPelepasanWorker>(
                1, TimeUnit.DAYS
            ).build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        }

        fun cancel(context: Context) {
            WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
        }
    }
}
