package com.zaie.cufukaifai.core.domain.repository

import com.zaie.cufukaifai.core.data.remote.enum.TahunStatus
import com.zaie.cufukaifai.core.domain.model.TahunTaksiran
import com.zaie.cufukaifai.core.domain.model.utils.FlowResource
import com.zaie.cufukaifai.core.domain.model.utils.Resource
import com.zaie.cufukaifai.core.model.CreateTahunRequest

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
