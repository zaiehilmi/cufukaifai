package com.zaie.cufukaifai.core.data.remote.kategoriPelepasan

import io.github.jan.supabase.postgrest.from
import com.zaie.cufukaifai.core.data.remote.SupabaseClientManager
import com.zaie.cufukaifai.core.data.remote.safeCall
import com.zaie.cufukaifai.core.domain.model.KategoriPelepasan
import com.zaie.cufukaifai.core.domain.model.utils.FlowResource
import com.zaie.cufukaifai.core.domain.model.utils.Resource
import com.zaie.cufukaifai.core.domain.repository.KategoriPelepasanRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import org.koin.core.annotation.Single

@OptIn(ExperimentalCoroutinesApi::class)
@Single
class KategoriPelepasanRepositoryImpl(
    val dbManager: SupabaseClientManager
) : KategoriPelepasanRepository {

    companion object {
        private const val TABLE = "kategori_pelepasan"
    }

    private val refreshTrigger = MutableSharedFlow<Unit>(replay = 1).apply { tryEmit(Unit) }
    private val trigger = combine(refreshTrigger, dbManager.client.filterNotNull()) { _, _ -> }

    private suspend fun refresh() {
        refreshTrigger.emit(Unit)
    }

    override fun dapatkanSemua(): FlowResource<List<KategoriPelepasan>> =
        trigger.flatMapLatest {
            flow {
                emit(Resource.Loading())
                val result = dbManager.safeCall { client ->
                    client
                        .from(TABLE)
                        .select()
                        .decodeList<KategoriPelepasanDto>()
                        .map { it.toDomain() }
                }

                emit(result)
            }
        }

    override fun dapatkanMengikutTahun(tahunId: String): FlowResource<List<KategoriPelepasan>> =
        trigger.flatMapLatest {
            flow {
                emit(Resource.Loading())
                val result = dbManager.safeCall { client ->
                    client
                        .from(TABLE)
                        .select {
                            filter {
                                KategoriPelepasanDto::tahun_id eq tahunId
                            }
                        }
                        .decodeList<KategoriPelepasanDto>()
                        .map { it.toDomain() }
                }
                emit(result)
            }
        }

    override fun dapatkanSejarah(kod: String): FlowResource<List<KategoriPelepasan>> =
        trigger.flatMapLatest {
            flow {
                emit(Resource.Loading())
                val result = dbManager.safeCall { client ->
                    client
                        .from(TABLE)
                        .select {
                            filter {
                                KategoriPelepasanDto::kod eq kod
                            }
                        }
                        .decodeList<KategoriPelepasanDto>()
                        .map { it.toDomain() }
                }
                emit(result)
            }
        }

    override fun dapatkan(id: String): FlowResource<KategoriPelepasan?> =
        trigger.flatMapLatest {
            flow {
                emit(Resource.Loading())
                val result = dbManager.safeCall { client ->
                    client.from(TABLE)
                        .select {
                            filter {
                                KategoriPelepasanDto::id eq id
                            }
                        }
                        .decodeSingleOrNull<KategoriPelepasanDto>()
                        ?.toDomain()

                }

                emit(result)
            }
        }

    override suspend fun tambah(kategori: KategoriPelepasan): Resource<Unit> =
        dbManager.safeCall { client ->
            client.from(TABLE).insert(kategori.toDto().copy(id = null, created_at = null))
            Unit
        }.also { res ->
            if (res is Resource.Success) refresh()
        }

    override suspend fun tambahBanyak(senaraiKategori: List<KategoriPelepasan>): Resource<Unit> =
        dbManager.safeCall { client ->
            client.from(TABLE)
                .insert(senaraiKategori.map { it.toDto().copy(id = null, created_at = null) })
            Unit
        }.also { res ->
            if (res is Resource.Success) refresh()
        }

    override suspend fun kemaskini(kategori: KategoriPelepasan): Resource<Unit> =
        dbManager.safeCall { client ->
            client.from(TABLE).update(
                {
                    KategoriPelepasanDto::aktif setTo kategori.aktif
                    KategoriPelepasanDto::nama setTo kategori.nama
                    KategoriPelepasanDto::had_maksimum setTo kategori.hadMaksimum
                    KategoriPelepasanDto::deskripsi_ringkas setTo kategori.deskripsiRingkas
                    KategoriPelepasanDto::contoh_item setTo kategori.contohItem
                    KategoriPelepasanDto::is_auto_claim setTo kategori.isAutoClaim
                    KategoriPelepasanDto::susunan setTo kategori.susunan
                    KategoriPelepasanDto::kod setTo kategori.kod
                }
            ) {
                filter {
                    KategoriPelepasanDto::id eq kategori.id
                }
            }
            Unit
        }.also { res ->
            if (res is Resource.Success) refresh()
        }

    override suspend fun padam(id: String): Resource<Unit> =
        dbManager.safeCall { client ->
            client.from(TABLE).delete {
                filter {
                    KategoriPelepasanDto::id eq id
                }
            }
            Unit
        }.also { res ->
            if (res is Resource.Success) refresh()
        }
}
