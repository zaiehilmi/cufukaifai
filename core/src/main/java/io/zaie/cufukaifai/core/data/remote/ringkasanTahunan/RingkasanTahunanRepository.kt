package io.zaie.cufukaifai.core.data.remote.ringkasanTahunan

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

interface RingkasanTahunanRepository {
    fun dapatkanSemua(): Flow<List<RingkasanTahunan>>
    fun dapatkan(id: String): Flow<RingkasanTahunan?>
}

class RingkasanTahunanRepositoryImpl(
    private val client: SupabaseClient
) : RingkasanTahunanRepository {
    private val namaTable = "ringkasan_tahunan"

    override fun dapatkanSemua(): Flow<List<RingkasanTahunan>> = flow {
        val dtos: List<RingkasanTahunanDto> = client.from(namaTable)
            .select()
            .decodeList()

        emit(dtos.map { it.toDomain() })

    }

    override fun dapatkan(id: String): Flow<RingkasanTahunan?> = flow {
        val dto: RingkasanTahunanDto? = client.from(namaTable).select {
            filter {
                RingkasanTahunanDto::tahun_id eq id
            }
        }.decodeSingleOrNull()

        emit(dto?.toDomain())
    }
}