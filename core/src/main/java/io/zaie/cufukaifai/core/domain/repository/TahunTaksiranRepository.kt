package io.zaie.cufukaifai.core.domain.repository

import io.zaie.cufukaifai.core.data.remote.enum.TahunStatus
import io.zaie.cufukaifai.core.domain.model.TahunTaksiran
import io.zaie.cufukaifai.core.domain.model.utils.FlowResource
import io.zaie.cufukaifai.core.model.CreateTahunRequest

import io.zaie.cufukaifai.core.domain.model.utils.Resource

interface TahunTaksiranRepository {

    // Flow — emit semula bila data berubah
    fun getTahunList(): FlowResource<List<TahunTaksiran>>

    // Single fetch untuk cases yang tak perlu reactive
    suspend fun getTahunById(id: String): Resource<TahunTaksiran?>

    // CRUD
    suspend fun createTahun(request: CreateTahunRequest): Resource<TahunTaksiran>
    suspend fun updateStatus(id: String, status: TahunStatus): Resource<TahunTaksiran>
    suspend fun deleteTahun(id: String): Resource<Unit>
}
