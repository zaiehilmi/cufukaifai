package com.zaie.cufukaifai.core.domain.usecase.resit

import com.zaie.cufukaifai.core.domain.model.Resit
import com.zaie.cufukaifai.core.domain.model.utils.Resource
import com.zaie.cufukaifai.core.domain.repository.ResitRepository
import com.zaie.cufukaifai.core.util.sekarang
import kotlinx.datetime.LocalDate
import org.koin.core.annotation.Factory

@Factory
class SimpanResitUseCase(
    private val repository: ResitRepository
) {
    suspend operator fun invoke(
        editResitId: String?,
        kategoriId: String,
        isRebat: Boolean,
        tarikh: LocalDate,
        amaun: Double,
        vendor: String,
        nota: String,
        gambarNama: String?,
        bytes: ByteArray?,
        existingGambarUrl: String?,
        urlAsal: String?
    ): Resource<Unit> {
        var gambarUrl: String? = existingGambarUrl

        // 1. Upload gambar jika ada yang BARU
        bytes?.let { b ->
            val uploadResult = repository.muatNaikFail(
                tahun = tarikh.year,
                vendor = vendor,
                namaFail = gambarNama ?: "resit.jpg",
                bytes = b
            )
            if (uploadResult is Resource.Success) {
                gambarUrl = uploadResult.data
            } else if (uploadResult is Resource.Error) {
                return Resource.Error(com.zaie.cufukaifai.core.domain.model.utils.DataError.Network("Gagal memuat naik gambar: ${uploadResult.error.asString()}"))
            }
        }

        // 2. Simpan resit (Tambah atau Kemaskini)
        val resit = Resit(
            id = editResitId ?: "",
            kategoriId = if (isRebat) null else kategoriId,
            rebatId = if (isRebat) kategoriId else null,
            tarikh = tarikh,
            amaun = amaun,
            vendor = vendor,
            nota = nota,
            gambarUrl = gambarUrl,
            createdAt = sekarang()
        )

        val result = if (editResitId != null) {
            repository.kemaskini(resit)
        } else {
            repository.tambah(resit)
        }

        if (result is Resource.Success) {
            // Padam gambar lama jika ada gambar baru atau gambar dikosongkan
            urlAsal?.let { urlLama ->
                if (urlLama != gambarUrl) {
                    repository.padamFail(urlLama)
                }
            }
            return Resource.Success(Unit)
        } else if (result is Resource.Error) {
            return Resource.Error(result.error)
        }

        return Resource.Error(com.zaie.cufukaifai.core.domain.model.utils.DataError.Network("Ralat tidak diketahui"))
    }
}
