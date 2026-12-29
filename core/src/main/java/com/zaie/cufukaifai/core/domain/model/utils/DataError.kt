package com.zaie.cufukaifai.core.domain.model.utils

sealed class DataError {
    data class Network(val message: String) : DataError()
    data object ClientNotReady : DataError()
    data object NotFound : DataError()
    data object PermissionDenied : DataError()
    data object Unknown : DataError()
    data class DownloadFailed(val detail: String? = null) : DataError()
    data object InvalidUrlProtocol : DataError()
    data object InvalidSupabaseUrl : DataError()
    data object MigrationScriptNotFound : DataError()
    data object MigrationSqlFunctionMissing : DataError()
    data object MigrationFailed : DataError()
    data object ConnectionFailed : DataError()
    data object SupabaseInitFailed : DataError()
    data class ConnectException(val detail: String?) : DataError()
    data object EmployerSaveFailed : DataError()
    data object EmployerIdNotFound : DataError()
    data object EmployerNotFound : DataError()
    data object YearListFailed : DataError()
    data object YearNotFound : DataError()
    data object NotificationLoadFailed : DataError()
    data class ReceiptYearNotStarted(val tahun: Int) : DataError()
    data class ReceiptDateOutOfRange(val tahun: Int) : DataError()
    data class ImageUploadFailed(val cause: DataError) : DataError()
    data class UploadFailed(val cause: DataError) : DataError()
    data class ExportFailed(val detail: String? = null) : DataError()

    fun asString(): String = when (this) {
        is Network -> message
        ClientNotReady -> "Sila hubungkan ke Supabase di menu Tetapan."
        NotFound -> "Data tidak dijumpai."
        PermissionDenied -> "Ralat Kebenaran: Sila pastikan bucket storage 'resit' & 'slip_gaji' wujud dan mempunyai Polisi RLS yang betul di Supabase."
        Unknown -> "Ralat tidak diketahui"
        is DownloadFailed -> detail?.takeIf { it.isNotBlank() } ?: "Ralat muat turun"
        InvalidUrlProtocol -> "URL mesti bermula dengan https://"
        InvalidSupabaseUrl -> "Format URL Supabase tidak sah."
        MigrationScriptNotFound -> "Skrip migrasi tidak dijumpai"
        MigrationSqlFunctionMissing -> "Fungsi SQL 'jalankan_migrasi' tidak dijumpai. Sila jalankan skrip SQL Gateway di konsol Supabase."
        MigrationFailed -> "Berjaya sambung tetapi migrasi gagal. Pastikan fungsi SQL 'jalankan_migrasi' telah dimasukkan."
        ConnectionFailed -> "Tidak dapat menyambung. Semak URL dan Publishable Key Supabase anda."
        SupabaseInitFailed -> "Gagal memulakan sambungan Supabase."
        is ConnectException -> "Gagal menyambung: ${detail.orEmpty()}"
        EmployerSaveFailed -> "Gagal simpan majikan"
        EmployerIdNotFound -> "Gagal mencari ID Majikan"
        EmployerNotFound -> "Pekerjaan tidak dijumpai"
        YearListFailed -> "Gagal mendapatkan senarai tahun"
        YearNotFound -> "Tahun tidak dijumpai"
        NotificationLoadFailed -> "Gagal memuat notifikasi"
        is ReceiptYearNotStarted -> "Tahun Taksiran $tahun belum bermula. Muat naik resit dibuka mulai 1 Januari $tahun."
        is ReceiptDateOutOfRange -> "Tarikh resit mestilah antara 1 Januari $tahun hingga 31 Disember $tahun."
        is ImageUploadFailed -> "Gagal memuat naik gambar: ${cause.asString()}"
        is UploadFailed -> "Gagal muat naik: ${cause.asString()}"
        is ExportFailed -> "Gagal menjana eksport: ${detail?.takeIf { it.isNotBlank() } ?: "Ralat tidak diketahui"}"
    }
}
