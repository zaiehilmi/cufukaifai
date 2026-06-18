package io.zaie.cufukaifai.core.data.remote.slipGaji

import io.zaie.cufukaifai.core.domain.model.SlipGaji
import io.zaie.cufukaifai.core.util.sekarang

fun SlipGajiDto.toDomain(): SlipGaji {
    return SlipGaji(
        id = id ?: "",
        pekerjaanId = pekerjaan_id,
        bulan = bulan,
        gajiKasar = gaji_kasar,
        pcb = pcb,
        kwsp = kwsp,
        socso = socso,
        dokumenUrl = dokumen_url,
        createdAt = created_at ?: sekarang()
    )
}

fun SlipGaji.toDto(): SlipGajiDto {
    return SlipGajiDto(
        id = id.ifBlank { null },
        pekerjaan_id = pekerjaanId,
        bulan = bulan,
        gaji_kasar = gajiKasar,
        pcb = pcb,
        kwsp = kwsp,
        socso = socso,
        dokumen_url = dokumenUrl,
        created_at = null
    )
}
