package io.zaie.cufukaifai.core.data.remote.ringkasanTahunan

import io.github.jan.supabase.postgrest.from
import io.zaie.cufukaifai.core.data.remote.SupabaseClientManager
import io.zaie.cufukaifai.core.data.remote.safeCall
import io.zaie.cufukaifai.core.domain.model.RingkasanTahunan
import io.zaie.cufukaifai.core.domain.model.utils.FlowResource
import io.zaie.cufukaifai.core.domain.repository.RingkasanTahunanRepository
import kotlinx.coroutines.flow.flow
import org.koin.core.annotation.Single

@Deprecated("Jadual ringkasan_tahunan telah dibuang daripada Supabase.")
@Single
class RingkasanTahunanRepositoryImpl(
    private val dbManager: SupabaseClientManager
) : RingkasanTahunanRepository {

    companion object {
        private const val TABLE = "ringkasan_tahunan"
    }

    override fun dapatkanSemua(): FlowResource<List<RingkasanTahunan>> = flow {
        val result = dbManager.safeCall { client ->
            client
                .from(TABLE)
                .select()
                .decodeList<RingkasanTahunanDto>()
                .map { it.toDomain() }
        }

        emit(result)
    }

    override fun dapatkan(id: String): FlowResource<RingkasanTahunan?> = flow {
        val result = dbManager.safeCall { client ->
            client
                .from(TABLE).select {
                    filter {
                        RingkasanTahunanDto::tahun_id eq id
                    }
                }
                .decodeSingleOrNull<RingkasanTahunanDto>()
                ?.toDomain()
        }

        emit(result)
    }
}
