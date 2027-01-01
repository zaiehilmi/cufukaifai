package com.zaie.cufukaifai.core.data.local.profil

import com.zaie.cufukaifai.core.data.local.UserPreferencesDataStore
import com.zaie.cufukaifai.core.domain.model.ProfilPengguna
import com.zaie.cufukaifai.core.domain.repository.ProfilPenggunaRepository
import kotlinx.coroutines.flow.Flow
import org.koin.core.annotation.Single

@Single
class ProfilPenggunaRepositoryImpl(
    private val userPreferencesDataStore: UserPreferencesDataStore,
) : ProfilPenggunaRepository {

    override fun dapatkanProfil(bagiTahunId: String?): Flow<ProfilPengguna> {
        return userPreferencesDataStore.dapatkanProfil(bagiTahunId)
    }

    override suspend fun simpanProfil(bagiTahunId: String?, profil: ProfilPengguna) {
        userPreferencesDataStore.simpanProfil(bagiTahunId, profil)
    }

    override suspend fun padamProfil(bagiTahunId: String) {
        userPreferencesDataStore.padamProfil(bagiTahunId)
    }
}
