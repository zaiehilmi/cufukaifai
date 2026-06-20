package io.zaie.cufukaifai.core.data.remote.ringkasanTahunan

import io.zaie.cufukaifai.core.domain.model.RingkasanTahunan

@Deprecated("Jadual ringkasan_tahunan telah dibuang daripada Supabase.")
fun RingkasanTahunanDto.toDomain(): RingkasanTahunan {
    return RingkasanTahunan(
        tahunId = tahun_id,
        jumlahPendapatan = jumlah_pendapatan,
        jumlahPcb = jumlah_pcb,
        jumlahPelepasan = jumlah_pelepasan,
        cukaiKenaBayar = cukai_kena_bayar,
        lebihanBayaran = lebihan_bayaran,
        dikiraPada = dikira_pada
    )
}
