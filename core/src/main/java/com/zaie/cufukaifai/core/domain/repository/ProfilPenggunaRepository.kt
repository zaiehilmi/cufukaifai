package com.zaie.cufukaifai.core.domain.repository

import com.zaie.cufukaifai.core.domain.model.ProfilPengguna
import kotlinx.coroutines.flow.Flow

interface ProfilPenggunaRepository {
    fun dapatkanProfil(bagiTahunId: String?): Flow<ProfilPengguna>
    suspend fun simpanProfil(bagiTahunId: String?, profil: ProfilPengguna)
    suspend fun padamProfil(bagiTahunId: String)
}
