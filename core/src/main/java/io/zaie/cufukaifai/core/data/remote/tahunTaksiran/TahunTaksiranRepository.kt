package io.zaie.cufukaifai.core.data.remote.tahunTaksiran

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

interface TahunTaksiranRepository {
    fun getSenaraiTahun(): Flow<List<TahunTaksiran>>
    fun getTahun(id: String): Flow<TahunTaksiran?>
}

class TahunTaksiranRepositoryImpl(
    private val client: SupabaseClient
) : TahunTaksiranRepository {
    private val namaTable = "tahun_taksiran"

    override fun getSenaraiTahun(): Flow<List<TahunTaksiran>> = flow {
        val dtos: List<TahunTaksiranDto> = client.from(namaTable)
            .select()
            .decodeList()

        emit(dtos.map { it.toDomain() })
    }

    override fun getTahun(id: String): Flow<TahunTaksiran?> = flow {
        val dto: TahunTaksiranDto? = client.from(namaTable)
            .select {
                filter {
                    TahunTaksiranDto::id eq id
                }
            }.decodeSingleOrNull()

        emit(dto?.toDomain())
    }
}