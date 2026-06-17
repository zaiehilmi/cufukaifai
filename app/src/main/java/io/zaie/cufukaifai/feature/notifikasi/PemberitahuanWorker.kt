package io.zaie.cufukaifai.feature.notifikasi

import android.content.Context
import androidx.work.*
import io.zaie.cufukaifai.core.domain.model.utils.Resource
import io.zaie.cufukaifai.core.domain.repository.PemberitahuanRepository
import io.zaie.cufukaifai.util.SystemNotificationHelper
import kotlinx.coroutines.flow.first
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import java.util.concurrent.TimeUnit

class PemberitahuanWorker(
    context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams), KoinComponent {

    private val repo: PemberitahuanRepository by inject()

    override suspend fun doWork(): Result {
        val result = repo.getPemberitahuanAktif().first()
        val readIds = repo.getReadPemberitahuanIds().first()
        val notifiedIds = repo.getNotifiedPemberitahuanIds().first()

        if (result is Resource.Success && readIds is Resource.Success && notifiedIds is Resource.Success) {
            result.data.forEach { p ->
                if (p.hantarNotifikasiSistem &&
                    p.id !in notifiedIds.data &&
                    p.id !in readIds.data
                ) {
                    SystemNotificationHelper.showNotification(
                        applicationContext,
                        p.id,
                        p.tajuk,
                        p.subTajuk ?: p.kandungan
                    )
                    repo.markAsNotified(p.id)
                }
            }
        }
        return Result.success()
    }

    companion object {
        fun enqueue(context: Context) {
            val request = PeriodicWorkRequestBuilder<PemberitahuanWorker>(
                15, TimeUnit.MINUTES
            ).setConstraints(
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .build()
            ).build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                "pemberitahuan_sync",
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        }
    }
}
