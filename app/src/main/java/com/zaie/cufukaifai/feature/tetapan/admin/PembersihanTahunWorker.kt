package com.zaie.cufukaifai.feature.tetapan.admin

import android.content.Context
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.zaie.cufukaifai.core.domain.model.utils.Resource
import com.zaie.cufukaifai.core.domain.repository.CredentialRepository
import com.zaie.cufukaifai.core.domain.usecase.tahun.BersihkanTahunTamatTempohUseCase
import kotlinx.coroutines.flow.first
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import java.util.concurrent.TimeUnit

class PembersihanTahunWorker(
    context: Context,
    workerParams: WorkerParameters,
) : CoroutineWorker(context, workerParams), KoinComponent {

    private val credentialRepository: CredentialRepository by inject()
    private val bersihkanTahunTamatTempohUseCase: BersihkanTahunTamatTempohUseCase by inject()

    override suspend fun doWork(): Result {
        if (!credentialRepository.credentials.first().isValid) return Result.success()

        return when (bersihkanTahunTamatTempohUseCase()) {
            is Resource.Success -> Result.success()
            is Resource.Error -> Result.retry()
            else -> Result.success()
        }
    }

    companion object {
        private const val WORK_NAME_BERKALA = "pembersihan_tahun_dipadam_berkala"
        private const val WORK_NAME_SEGERA = "pembersihan_tahun_dipadam_segera"

        private fun networkConstraints(): Constraints =
            Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()

        fun enqueueBerkala(context: Context) {
            val request = PeriodicWorkRequestBuilder<PembersihanTahunWorker>(
                1, TimeUnit.DAYS
            ).setConstraints(networkConstraints()).build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME_BERKALA,
                ExistingPeriodicWorkPolicy.KEEP,
                request,
            )
        }

        fun jalankanSegera(context: Context) {
            val request = OneTimeWorkRequestBuilder<PembersihanTahunWorker>()
                .setConstraints(networkConstraints())
                .build()

            WorkManager.getInstance(context).enqueueUniqueWork(
                WORK_NAME_SEGERA,
                ExistingWorkPolicy.KEEP,
                request,
            )
        }
    }
}
