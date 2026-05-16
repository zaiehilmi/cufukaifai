package io.zaie.cufukaifai.core.data.remote.resit

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

interface ResitRepository {
    fun dapatkanSemua(kategoriId: String): Flow<List<Resit>>
    fun dapatkan(id: String): Flow<Resit?>
    suspend fun tambah(resit: Resit)
    suspend fun kemaskini(resit: Resit)
    suspend fun padam(id: String)
}

class ResitRepositoryImpl(
    private val client: SupabaseClient
) : ResitRepository {
    private val namaTable = "resit"

    override fun dapatkanSemua(kategoriId: String): Flow<List<Resit>> = flow {
        val dtos: List<ResitDto> = client.from(namaTable).select {
            filter {
                ResitDto::kategori_id eq kategoriId
            }
        }.decodeList()

        emit(dtos.map { it.toDomain() })
    }

    override fun dapatkan(id: String): Flow<Resit?> = flow {
        val dto: ResitDto? = client.from(namaTable).select {
            filter {
                ResitDto::id eq id
            }
        }.decodeSingleOrNull()

        emit(dto?.toDomain())
    }

    override suspend fun tambah(resit: Resit) {
        client.from(namaTable).insert(resit.toDto())
    }

    override suspend fun kemaskini(resit: Resit) {
        client.from(namaTable).update(resit.toDto()) {
            filter {
                ResitDto::id eq resit.id
            }
        }
    }

    override suspend fun padam(id: String) {
        client.from(namaTable).delete {
            filter {
                ResitDto::id eq id
            }
        }
    }
}