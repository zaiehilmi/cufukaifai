package com.zaie.cufukaifai.feature.acara

import android.content.Context
import androidx.work.*
import com.zaie.cufukaifai.core.domain.model.utils.Resource
import com.zaie.cufukaifai.core.domain.repository.PemberitahuanRepository
import com.zaie.cufukaifai.util.SystemNotificationHelper
import kotlinx.coroutines.flow.first
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import java.util.concurrent.TimeUnit

class AcaraWorker(
    context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams), KoinComponent {

    private val repo: PemberitahuanRepository by inject()

    override suspend fun doWork(): Result {
        // Skip initial Resource.Loading() emission before Supabase responds
        val result = repo.getPemberitahuanAktif().first { it !is Resource.Loading }
        if (result is Resource.Error) return Result.retry()

        val readIds = repo.getReadPemberitahuanIds().first()
        val notifiedIds = repo.getNotifiedPemberitahuanIds().first()

        if (result is Resource.Success && readIds is Resource.Success && notifiedIds is Resource.Success) {
            result.data.forEach { p ->
                if (p.hantarNotifikasiSistem &&
                    p.id !in notifiedIds.data &&
                    p.id !in readIds.data
                ) {
                    val dipaparkan = SystemNotificationHelper.showNotification(
                        applicationContext,
                        p.id,
                        p.tajuk,
                        p.subTajuk ?: p.kandungan
                    )
                    if (dipaparkan) {
                        repo.markAsNotified(p.id)
                    }
                }
            }
        }
        return Result.success()
    }

    companion object {
        fun enqueue(context: Context) {
            val request = PeriodicWorkRequestBuilder<AcaraWorker>(
                15, TimeUnit.MINUTES
            ).setConstraints(
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .build()
            ).build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                "acara_sync",
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        }
    }
}
