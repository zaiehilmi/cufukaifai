package com.zaie.cufukaifai.core.domain.repository

import com.zaie.cufukaifai.core.data.remote.enum.TahunStatus
import com.zaie.cufukaifai.core.domain.model.TahunTaksiran
import com.zaie.cufukaifai.core.domain.model.utils.FlowResource
import com.zaie.cufukaifai.core.domain.model.utils.Resource
import com.zaie.cufukaifai.core.model.CreateTahunRequest

interface TahunTaksiranRepository {

    // Flow — emit semula bila data berubah (hanya tahun aktif)
    fun getTahunList(): FlowResource<List<TahunTaksiran>>

    // Flow — tahun dalam bahagian "Baru Dipadam"
    fun getTahunDipadamList(): FlowResource<List<TahunTaksiran>>

    // Single fetch untuk cases yang tak perlu reactive
    suspend fun getTahunById(id: String): Resource<TahunTaksiran?>
    suspend fun dapatkanSenaraiTahunDipadam(): Resource<List<TahunTaksiran>>

    // CRUD
    suspend fun createTahun(request: CreateTahunRequest): Resource<TahunTaksiran>
    suspend fun updateStatus(id: String, status: TahunStatus): Resource<TahunTaksiran>
    suspend fun softDeleteTahun(id: String): Resource<TahunTaksiran>
    suspend fun pulihkanTahun(id: String): Resource<TahunTaksiran>
    suspend fun deleteTahun(id: String): Resource<Unit>
}
