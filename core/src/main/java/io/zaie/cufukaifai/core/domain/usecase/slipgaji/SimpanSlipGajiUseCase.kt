package io.zaie.cufukaifai.core.domain.usecase.slipgaji

import io.zaie.cufukaifai.core.domain.model.Pekerjaan
import io.zaie.cufukaifai.core.domain.model.SlipGaji
import io.zaie.cufukaifai.core.domain.model.utils.Resource
import io.zaie.cufukaifai.core.domain.repository.PekerjaanRepository
import io.zaie.cufukaifai.core.domain.repository.SlipGajiRepository
import io.zaie.cufukaifai.core.util.sekarang
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.first
import org.koin.core.annotation.Factory

@Factory
class SimpanSlipGajiUseCase(
    private val slipRepo: SlipGajiRepository,
    private val pekerjaanRepo: PekerjaanRepository
) {
    suspend operator fun invoke(
        editSlipId: String?,
        tahunId: String,
        tahunValue: Int,
        pekerjaanDipilih: Pekerjaan?,
        isTambahPekerjaanBaru: Boolean,
        namaMajikan: String,
        noPendaftaran: String,
        bulan: Int,
        gajiKasar: Double,
        pcb: Double,
        kwsp: Double,
        socso: Double,
        dokumenNama: String?,
        bytes: ByteArray?,
        existingDokumenUrl: String?,
        urlAsal: String?
    ): Resource<Unit> {
        var pekerjaanId = pekerjaanDipilih?.id

        // 1. Jika pekerjaan baru, tambah dulu ke DB
        if (isTambahPekerjaanBaru || pekerjaanId == null) {
            val pekerjaanBaru = Pekerjaan(
                id = "",
                tahunId = tahunId,
                namaMajikan = namaMajikan,
                noPendaftaran = noPendaftaran.ifBlank { null },
                createdAt = sekarang()
            )
            val resPekerjaan = pekerjaanRepo.tambah(pekerjaanBaru)
            if (resPekerjaan is Resource.Error) {
                return Resource.Error(io.zaie.cufukaifai.core.domain.model.utils.DataError.Network("Gagal simpan majikan"))
            }

            // Fetch yang terbaru untuk dapatkan ID
            val all = pekerjaanRepo.dapatkanSemua(tahunId)
                .filter { it is Resource.Success }
                .first()

            if (all is Resource.Success<List<Pekerjaan>>) {
                pekerjaanId = all.data.find { it.namaMajikan == namaMajikan }?.id
            }
        }

        if (pekerjaanId == null) {
            return Resource.Error(io.zaie.cufukaifai.core.domain.model.utils.DataError.Network("Gagal mencari ID Majikan"))
        }

        var dokumenUrl: String? = existingDokumenUrl

        // 2. Upload dokumen jika ada yang baru
        bytes?.let { b ->
            val uploadResult = slipRepo.muatNaikFail(
                namaMajikan = namaMajikan,
                tahun = tahunValue,
                bulan = bulan,
                namaFail = dokumenNama ?: "slip_gaji.jpg",
                bytes = b
            )

            if (uploadResult is Resource.Success) {
                dokumenUrl = uploadResult.data
            } else if (uploadResult is Resource.Error) {
                return Resource.Error(io.zaie.cufukaifai.core.domain.model.utils.DataError.Network("Gagal muat naik: ${uploadResult.error.asString()}"))
            }
        }

        // 3. Simpan Slip Gaji (Tambah atau Kemaskini)
        val slipGaji = SlipGaji(
            id = editSlipId ?: "",
            tahunId = tahunId,
            pekerjaanId = pekerjaanId,
            bulan = bulan,
            gajiKasar = gajiKasar,
            pcb = pcb,
            kwsp = kwsp,
            socso = socso,
            dokumenUrl = dokumenUrl,
            createdAt = sekarang()
        )

        val result = if (editSlipId != null) {
            slipRepo.kemaskini(slipGaji)
        } else {
            slipRepo.tambah(slipGaji)
        }

        if (result is Resource.Success) {
            // Padam dokumen lama jika ada dokumen baru atau dokumen dikosongkan
            urlAsal?.let { urlLama ->
                if (urlLama != dokumenUrl) {
                    slipRepo.padamFail(urlLama)
                }
            }
            return Resource.Success(Unit)
        } else if (result is Resource.Error) {
            return Resource.Error(result.error)
        }

        return Resource.Error(io.zaie.cufukaifai.core.domain.model.utils.DataError.Network("Ralat tidak diketahui"))
    }
}
