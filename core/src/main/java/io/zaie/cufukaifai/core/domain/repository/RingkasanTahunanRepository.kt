package io.zaie.cufukaifai.core.domain.repository

import io.zaie.cufukaifai.core.domain.model.RingkasanTahunan
import io.zaie.cufukaifai.core.domain.model.utils.FlowResource

@Deprecated("Jadual ringkasan_tahunan telah dibuang daripada Supabase.")
interface RingkasanTahunanRepository {
    fun dapatkanSemua(): FlowResource<List<RingkasanTahunan>>
    fun dapatkan(id: String): FlowResource<RingkasanTahunan?>
}
