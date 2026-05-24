package io.zaie.cufukaifai.core.domain.repository

import io.zaie.cufukaifai.core.domain.model.KategoriPelepasan
import io.zaie.cufukaifai.core.domain.model.utils.FlowResource

interface KategoriPelepasanRepository {
    fun dapatkanSemua(): FlowResource<List<KategoriPelepasan>>
    fun dapatkan(id: String): FlowResource<KategoriPelepasan?>
}
