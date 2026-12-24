package com.zaie.cufukaifai.core.data.session

import com.zaie.cufukaifai.core.domain.model.TahunTaksiran
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import org.koin.core.annotation.Single

@Single
class AppSession {
    val tahunAktif: StateFlow<TahunTaksiran?>
        field = MutableStateFlow<TahunTaksiran?>(null)

    fun setTahunAktif(tahun: TahunTaksiran?) {
        tahunAktif.value = tahun
    }
}
