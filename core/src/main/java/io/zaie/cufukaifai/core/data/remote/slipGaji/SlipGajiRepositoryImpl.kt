package io.zaie.cufukaifai.core.data.remote.slipGaji

import io.github.jan.supabase.postgrest.from
import io.zaie.cufukaifai.core.data.remote.SupabaseClientManager
import io.zaie.cufukaifai.core.data.remote.safeCall
import io.zaie.cufukaifai.core.domain.model.SlipGaji
import io.zaie.cufukaifai.core.domain.model.utils.FlowResource
import io.zaie.cufukaifai.core.domain.model.utils.Resource
import io.zaie.cufukaifai.core.domain.repository.SlipGajiRepository
import kotlinx.coroutines.flow.flow
import org.koin.core.annotation.Single

@Single
class SlipGajiRepositoryImpl(
    private val dbManager: SupabaseClientManager
) : SlipGajiRepository {

    companion object {
        private const val TABLE = "slip_gaji"
    }

    override fun dapatkanSemua(pekerjaanId: String): FlowResource<List<SlipGaji>> = flow {
        val result = dbManager.safeCall { client ->
            client
                .from(TABLE)
                .select {
                    filter {
                        SlipGajiDto::pekerjaan_id eq pekerjaanId
                    }
                }
                .decodeList<SlipGajiDto>()
                .map { it.toDomain() }
        }

        emit(result)

    }

    override fun dapatkan(id: String): FlowResource<SlipGaji?> = flow {
        val result = dbManager.safeCall { client ->
            client
                .from(TABLE)
                .select {
                    filter {
                        SlipGajiDto::id eq id
                    }
                }
                .decodeSingleOrNull<SlipGajiDto>()
                ?.toDomain()
        }

        emit(result)
    }

    override suspend fun tambah(slipGaji: SlipGaji): Resource<Unit> =
        dbManager.safeCall { client ->
            client
                .from(TABLE)
                .insert(slipGaji.toDto())
        }


    override suspend fun kemaskini(slipGaji: SlipGaji): Resource<Unit> =
        dbManager.safeCall { client ->
            client
                .from(TABLE)
                .update(slipGaji.toDto()) {
                    filter {
                        SlipGajiDto::id eq slipGaji.id
                    }
                }
        }


    override suspend fun padam(id: String): Resource<Unit> =
        dbManager.safeCall { client ->
            client
                .from(TABLE)
                .delete {
                    filter {
                        SlipGajiDto::id eq id
                    }
                }
        }
}
