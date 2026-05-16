package io.zaie.cufukaifai.core.data.remote.kategoriPelepasan

import io.github.jan.supabase.postgrest.from
import io.zaie.cufukaifai.core.data.remote.DatabaseInstance
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

interface KategoriPelepasanRepository {
    fun dapatkanSemua(): Flow<List<KategoriPelepasan>>
    fun dapatkan(id: String): Flow<KategoriPelepasan?>
}

class KategoriPelepasanRepositoryImpl(
    val dbService: DatabaseInstance
) : KategoriPelepasanRepository {
    private val namaTable = "kategori_pelepasan"

    override fun dapatkanSemua(): Flow<List<KategoriPelepasan>> = flow {
        val dtoList: List<KategoriPelepasanDto> = dbService.client
            .from(namaTable)
            .select()
            .decodeList()

        emit(dtoList.map { it.toDomain() })
    }

    override fun dapatkan(id: String): Flow<KategoriPelepasan?> = flow {
        val dto: KategoriPelepasanDto? = dbService.client.from(namaTable).select {
            filter {
                KategoriPelepasanDto::id eq id
            }
        }.decodeSingleOrNull()

        emit(dto?.toDomain())
    }
}