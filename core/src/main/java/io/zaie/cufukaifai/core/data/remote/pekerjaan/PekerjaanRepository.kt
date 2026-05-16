package io.zaie.cufukaifai.core.data.remote.pekerjaan

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

interface PekerjaanRepository {
    fun dapatkanSemua(tahunId: String): Flow<List<Pekerjaan>>
    fun dapatkan(id: String): Flow<Pekerjaan?>
    suspend fun tambah(pekerjaan: Pekerjaan)
    suspend fun kemaskini(pekerjaan: Pekerjaan)
    suspend fun padam(id: String)
}

class PekerjaanRepositoryImpl(
    private val client: SupabaseClient
) : PekerjaanRepository {
    private val namaTable = "pekerjaan"

    override fun dapatkanSemua(tahunId: String): Flow<List<Pekerjaan>> = flow {
        val dtoList: List<PekerjaanDto> = client.from(namaTable).select {
            filter {
                PekerjaanDto::tahun_id eq tahunId
            }
        }.decodeList()

        emit(dtoList.map { it.toDomain() })
    }

    override fun dapatkan(id: String): Flow<Pekerjaan?> = flow {
        val dto: PekerjaanDto? = client.from(namaTable).select {
            filter {
                PekerjaanDto::id eq id
            }
        }.decodeSingleOrNull()

        emit(dto?.toDomain())
    }

    override suspend fun tambah(pekerjaan: Pekerjaan) {
        client.from(namaTable).insert(pekerjaan.toDto())
    }

    override suspend fun kemaskini(pekerjaan: Pekerjaan) {
        client.from(namaTable).update(pekerjaan.toDto()) {
            filter {
                PekerjaanDto::id eq pekerjaan.id
            }
        }
    }

    override suspend fun padam(id: String) {
        client.from(namaTable).delete {
            filter {
                PekerjaanDto::id eq id
            }
        }
    }
}