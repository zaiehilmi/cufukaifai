package io.zaie.cufukaifai.core.data.remote.slipGaji

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

interface SlipGajiRepository {
    fun dapatkanSemua(pekerjaanId: String): Flow<List<SlipGaji>>
    fun dapatkan(id: String): Flow<SlipGaji?>
    suspend fun tambah(slipGaji: SlipGaji)
    suspend fun kemaskini(slipGaji: SlipGaji)
    suspend fun padam(id: String)
}

//@Singleton
class SlipGajiRepositoryImpl(
    private val client: SupabaseClient
) : SlipGajiRepository {
    private val namaTable = "slip_gaji"

    override fun dapatkanSemua(pekerjaanId: String): Flow<List<SlipGaji>> = flow {
        val dtos: List<SlipGajiDto> = client.from(namaTable).select {
            filter {
                SlipGajiDto::pekerjaan_id eq pekerjaanId
            }
        }.decodeList()

        emit(dtos.map { it.toDomain() })

    }

    override fun dapatkan(id: String): Flow<SlipGaji?> = flow {
        val dto: SlipGajiDto? = client.from(namaTable).select {
            filter {
                SlipGajiDto::id eq id
            }
        }.decodeSingleOrNull()

        emit(dto?.toDomain())
    }

    override suspend fun tambah(slipGaji: SlipGaji) {
        client.from(namaTable).insert(slipGaji.toDto())
    }

    override suspend fun kemaskini(slipGaji: SlipGaji) {
        client.from(namaTable).update(slipGaji.toDto()) {
            filter {
                SlipGajiDto::id eq slipGaji.id
            }
        }
    }

    override suspend fun padam(id: String) {
        client.from(namaTable).delete {
            filter {
                SlipGajiDto::id eq id
            }
        }
    }
}