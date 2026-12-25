package com.zaie.cufukaifai.core.data.remote.pemberitahuan

import io.github.jan.supabase.postgrest.from
import com.zaie.cufukaifai.core.data.local.pemberitahuan.PemberitahuanDataStore
import com.zaie.cufukaifai.core.data.remote.SupabaseClientManager
import com.zaie.cufukaifai.core.data.remote.safeCall
import com.zaie.cufukaifai.core.domain.model.Pemberitahuan
import com.zaie.cufukaifai.core.domain.model.utils.FlowResource
import com.zaie.cufukaifai.core.domain.model.utils.Resource
import com.zaie.cufukaifai.core.domain.repository.PemberitahuanRepository
import com.zaie.cufukaifai.core.util.sekarang
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.datetime.TimeZoneContext
import kotlinx.datetime.toLocalDateTime
import org.koin.core.annotation.Single

@OptIn(ExperimentalCoroutinesApi::class)
@Single
class PemberitahuanRepositoryImpl(
    private val dbManager: SupabaseClientManager,
    private val localDataStore: PemberitahuanDataStore,
) : PemberitahuanRepository {

    companion object {
        private const val TABLE = "pemberitahuan"
    }

    private val refreshTrigger = MutableSharedFlow<Unit>(replay = 1).apply { tryEmit(Unit) }
    private val trigger = combine(refreshTrigger, dbManager.client.filterNotNull()) { _, _ -> }

    override fun getPemberitahuanAktif(): FlowResource<List<Pemberitahuan>> =
        trigger.flatMapLatest { aktif() }

    private fun aktif(): FlowResource<List<Pemberitahuan>> = flow {
        emit(Resource.Loading())
        val today = sekarang().toLocalDateTime(TimeZoneContext.System.currentTimeZone()).date

        val result = dbManager.safeCall { client ->
            client
                .from(TABLE)
                .select {
                    filter {
                        PemberitahuanDto::tarikh_mula lte today
                        PemberitahuanDto::tarikh_akhir gte today
                    }
                }
                .decodeList<PemberitahuanDto>()
                .map { it.toDomain() }
        }
        emit(result)
    }

    override suspend fun tambahPemberitahuan(pemberitahuan: PemberitahuanDto): Resource<Pemberitahuan> =
        dbManager.safeCall { client ->
            client
                .from(TABLE)
                .insert(pemberitahuan) {
                    select()
                }
                .decodeSingle<PemberitahuanDto>()
                .toDomain()
        }.also { if (it is Resource.Success) refreshTrigger.emit(Unit) }

    override suspend fun kemaskiniPemberitahuan(
        id: String,
        pemberitahuan: PemberitahuanDto
    ): Resource<Pemberitahuan> = dbManager.safeCall { client ->
        client
            .from(TABLE)
            .update(pemberitahuan) {
                filter {
                    PemberitahuanDto::id eq id
                }
                select()
            }
            .decodeSingle<PemberitahuanDto>()
            .toDomain()
    }.also {
        if (it is Resource.Success) {
            if (pemberitahuan.hantar_notifikasi_sistem) localDataStore.resetStatus(id)
            refreshTrigger.emit(Unit)
        }
    }

    override suspend fun padamPemberitahuan(id: String): Resource<Unit> =
        dbManager.safeCall { client ->
            client
                .from(TABLE)
                .delete {
                    filter {
                        PemberitahuanDto::id eq id
                    }
                }
            Unit
        }.also { if (it is Resource.Success) refreshTrigger.emit(Unit) }

    override suspend fun markAsRead(id: String) {
        localDataStore.markAsRead(id)
    }

    override suspend fun markAsNotified(id: String) {
        localDataStore.markAsNotified(id)
    }

    override suspend fun resetStatusNotifikasi(id: String) {
        localDataStore.resetStatus(id)
    }

    override suspend fun bersihkanIdLama(activeIds: List<String>) {
        localDataStore.bersihkanIdLama(activeIds)
    }

    override fun getReadPemberitahuanIds(): FlowResource<Set<String>> =
        localDataStore.readIds.map { Resource.Success(it) }

    override fun getNotifiedPemberitahuanIds(): FlowResource<Set<String>> =
        localDataStore.notifiedIds.map { Resource.Success(it) }
}
