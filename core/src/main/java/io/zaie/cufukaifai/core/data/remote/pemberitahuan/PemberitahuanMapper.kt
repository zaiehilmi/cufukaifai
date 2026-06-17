package io.zaie.cufukaifai.core.data.remote.pemberitahuan

import io.zaie.cufukaifai.core.domain.model.JenisPemberitahuan
import io.zaie.cufukaifai.core.domain.model.Pemberitahuan
import kotlinx.datetime.Instant

fun PemberitahuanDto.toDomain(): Pemberitahuan {
    return Pemberitahuan(
        id = id ?: "",
        tajuk = tajuk,
        subTajuk = sub_tajuk,
        kandungan = kandungan,
        tarikhMula = tarikh_mula,
        tarikhAkhir = tarikh_akhir,
        jenis = try {
            JenisPemberitahuan.valueOf(jenis)
        } catch (e: Exception) {
            JenisPemberitahuan.PENGUMUMAN
        },
        hantarNotifikasiSistem = hantar_notifikasi_sistem,
        createdAt = created_at ?: Instant.fromEpochMilliseconds(0)
    )
}
