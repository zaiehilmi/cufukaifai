package com.zaie.cufukaifai.ui

import android.content.Context
import androidx.annotation.StringRes
import com.zaie.cufukaifai.R
import com.zaie.cufukaifai.core.domain.model.KategoriPelepasan
import com.zaie.cufukaifai.core.domain.model.utils.DataError
import com.zaie.cufukaifai.core.domain.usecase.eksport.LabelEksport
import com.zaie.cufukaifai.core.domain.usecase.pelepasan.JenisPelepasanDinamik
import com.zaie.cufukaifai.core.domain.usecase.pelepasan.PelepasanDinamikFactory
import com.zaie.cufukaifai.core.domain.usecase.pelepasan.SebabTidakBerkaitan
import com.zaie.cufukaifai.core.model.enum.ModTema
import com.zaie.cufukaifai.core.model.enum.PelepasanSortOption
import com.zaie.cufukaifai.core.model.enum.SumberWarnaTema

fun DataError.toUiText(): UiText = when (this) {
    is DataError.Network -> message.takeIf { it.isNotBlank() }?.let(UiText::Dynamic)
        ?: UiText.of(R.string.error_unknown)
    DataError.ClientNotReady -> UiText.of(R.string.error_client_not_ready)
    DataError.NotFound -> UiText.of(R.string.error_not_found)
    DataError.PermissionDenied -> UiText.of(R.string.error_permission_denied)
    DataError.Unknown -> UiText.of(R.string.error_unknown)
    is DataError.DownloadFailed -> detail?.takeIf { it.isNotBlank() }?.let(UiText::Dynamic)
        ?: UiText.of(R.string.error_download_failed)
    DataError.InvalidUrlProtocol -> UiText.of(R.string.error_invalid_url_protocol)
    DataError.InvalidSupabaseUrl -> UiText.of(R.string.error_invalid_supabase_url)
    DataError.MigrationScriptNotFound -> UiText.of(R.string.error_migration_script_not_found)
    DataError.MigrationSqlFunctionMissing -> UiText.of(R.string.error_migration_sql_function_missing)
    DataError.MigrationFailed -> UiText.of(R.string.error_migration_failed)
    DataError.ConnectionFailed -> UiText.of(R.string.error_connection_failed)
    DataError.SupabaseInitFailed -> UiText.of(R.string.error_supabase_init_failed)
    is DataError.ConnectException -> UiText.of(R.string.error_connect_exception, detail.orEmpty())
    DataError.EmployerSaveFailed -> UiText.of(R.string.error_employer_save_failed)
    DataError.EmployerIdNotFound -> UiText.of(R.string.error_employer_id_not_found)
    DataError.EmployerNotFound -> UiText.of(R.string.error_employer_not_found)
    DataError.YearListFailed -> UiText.of(R.string.error_year_list_failed)
    DataError.YearNotFound -> UiText.of(R.string.error_year_not_found)
    DataError.NotificationLoadFailed -> UiText.of(R.string.error_notification_load_failed)
    is DataError.ReceiptYearNotStarted -> UiText.of(R.string.error_receipt_year_not_started, tahun)
    is DataError.ReceiptDateOutOfRange -> UiText.of(R.string.error_receipt_date_out_of_range, tahun)
    is DataError.ImageUploadFailed -> UiText.of(R.string.error_image_upload_failed, cause.toUiText())
    is DataError.UploadFailed -> UiText.of(R.string.error_upload_failed, cause.toUiText())
    is DataError.ExportFailed -> UiText.of(
        R.string.error_export_failed,
        detail?.takeIf { it.isNotBlank() }?.let(UiText::Dynamic) ?: UiText.of(R.string.error_unknown),
    )
}

@StringRes
fun PelepasanSortOption.labelRes(): Int = when (this) {
    PelepasanSortOption.BAKI_TERBANYAK -> R.string.sort_baki_terbanyak
    PelepasanSortOption.PERATUSAN_TINGGI -> R.string.sort_peratusan_tinggi
    PelepasanSortOption.PERATUSAN_RENDAH -> R.string.sort_peratusan_rendah
    PelepasanSortOption.NAMA_AZ -> R.string.sort_nama_az
}

@StringRes
fun ModTema.labelRes(): Int = when (this) {
    ModTema.IKUT_SISTEM -> R.string.tema_mod_sistem
    ModTema.CERAH -> R.string.tema_mod_cerah
    ModTema.GELAP -> R.string.tema_mod_gelap
}

@StringRes
fun SumberWarnaTema.labelRes(): Int = when (this) {
    SumberWarnaTema.WARNA_BULANAN -> R.string.tema_warna_bulanan
    SumberWarnaTema.DINAMIK -> R.string.tema_warna_dinamik
    SumberWarnaTema.JENAMA -> R.string.tema_warna_jenama
}

@StringRes
fun SumberWarnaTema.deskripsiRes(): Int = when (this) {
    SumberWarnaTema.WARNA_BULANAN -> R.string.tema_warna_bulanan_desc
    SumberWarnaTema.DINAMIK -> R.string.tema_warna_dinamik_desc
    SumberWarnaTema.JENAMA -> R.string.tema_warna_jenama_desc
}

@StringRes
fun SebabTidakBerkaitan.labelRes(): Int = when (this) {
    SebabTidakBerkaitan.TIADA_ANAK -> R.string.sebab_tidak_berkaitan_tiada_anak
    SebabTidakBerkaitan.BUKAN_BERKAHWIN -> R.string.sebab_tidak_berkaitan_bukan_berkahwin
    SebabTidakBerkaitan.BUKAN_OKU -> R.string.sebab_tidak_berkaitan_bukan_oku
}

fun KategoriPelepasan.namaUiText(): UiText = when (PelepasanDinamikFactory.jenisBagi(id)) {
    JenisPelepasanDinamik.INDIVIDU -> UiText.of(R.string.dinamik_individu_nama)
    JenisPelepasanDinamik.PASANGAN -> UiText.of(R.string.dinamik_pasangan_nama)
    JenisPelepasanDinamik.ANAK -> {
        val bil = (hadMaksimum / PelepasanDinamikFactory.HAD_PER_ANAK).toInt()
        UiText.of(R.string.dinamik_anak_nama, bil)
    }
    JenisPelepasanDinamik.OKU -> UiText.of(R.string.dinamik_oku_nama)
    null -> UiText.dynamic(nama)
}

fun KategoriPelepasan.deskripsiUiText(): UiText? = when (PelepasanDinamikFactory.jenisBagi(id)) {
    JenisPelepasanDinamik.INDIVIDU -> UiText.of(R.string.dinamik_individu_desc)
    JenisPelepasanDinamik.PASANGAN -> UiText.of(R.string.dinamik_pasangan_desc)
    JenisPelepasanDinamik.ANAK -> UiText.of(R.string.dinamik_anak_desc)
    JenisPelepasanDinamik.OKU -> UiText.of(R.string.dinamik_oku_desc)
    null -> deskripsiRingkas?.let(UiText::dynamic)
}

fun KategoriPelepasan.contohItemUiTexts(): List<UiText> = when (PelepasanDinamikFactory.jenisBagi(id)) {
    JenisPelepasanDinamik.INDIVIDU -> listOf(
        UiText.of(R.string.dinamik_individu_contoh_1),
        UiText.of(R.string.dinamik_individu_contoh_2),
    )
    JenisPelepasanDinamik.PASANGAN -> listOf(
        UiText.of(R.string.dinamik_berdasarkan_profil),
        UiText.of(R.string.dinamik_individu_contoh_2),
    )
    JenisPelepasanDinamik.ANAK -> {
        val bil = (hadMaksimum / PelepasanDinamikFactory.HAD_PER_ANAK).toInt()
        listOf(
            UiText.of(R.string.dinamik_anak_contoh_1, bil),
            UiText.of(R.string.dinamik_berdasarkan_profil),
        )
    }
    JenisPelepasanDinamik.OKU -> listOf(
        UiText.of(R.string.dinamik_oku_contoh_1),
        UiText.of(R.string.dinamik_berdasarkan_profil),
    )
    null -> contohItem?.map(UiText::dynamic).orEmpty()
}

fun binaLabelEksport(context: Context): LabelEksport = LabelEksport(
    pdfTitle = context.getString(R.string.eksport_doc_pdf_title),
    pdfYearGenerated = { tahun, tarikh ->
        context.getString(R.string.eksport_doc_pdf_year_generated, tahun, tarikh)
    },
    statusSingle = context.getString(R.string.eksport_doc_status_single),
    statusMarried = context.getString(R.string.eksport_doc_status_married),
    statusMarriedNoIncomeSpouse = context.getString(R.string.eksport_doc_status_married_no_income),
    yes = context.getString(R.string.common_ya),
    no = context.getString(R.string.common_tidak),
    pdfProfileLine = { status, anak, oku ->
        context.getString(R.string.eksport_doc_pdf_profile, status, anak, oku)
    },
    section1Title = context.getString(R.string.eksport_doc_sec1_title),
    totalReliefClaimed = { used, limit ->
        context.getString(R.string.eksport_doc_total_relief, used, limit)
    },
    totalRebate = { amount ->
        context.getString(R.string.eksport_doc_total_rebate, amount)
    },
    payslipSummary = { months, gross, epf, socso, pcb ->
        context.getString(R.string.eksport_doc_payslip_summary, months, gross, epf, socso, pcb)
    },
    section2Title = context.getString(R.string.eksport_doc_sec2_title),
    colCategory = context.getString(R.string.eksport_doc_col_category),
    colClaimed = context.getString(R.string.eksport_doc_col_claimed),
    colMaxLimit = context.getString(R.string.eksport_doc_col_max_limit),
    colBalance = context.getString(R.string.eksport_doc_col_balance),
    autoSuffix = context.getString(R.string.eksport_doc_auto_suffix),
    section3Title = context.getString(R.string.eksport_doc_sec3_title),
    section4Title = { count ->
        context.getString(R.string.eksport_doc_sec4_title, count)
    },
    emptyReceipts = context.getString(R.string.eksport_doc_empty_receipts),
    colDate = context.getString(R.string.eksport_doc_col_date),
    colVendor = context.getString(R.string.eksport_doc_col_vendor),
    colAmount = context.getString(R.string.eksport_doc_col_amount),
    rebatePrefix = { nama ->
        context.getString(R.string.eksport_doc_rebate_prefix, nama)
    },
    pdfFooterNote = context.getString(R.string.eksport_doc_pdf_footer),
    csvHeader = context.getString(R.string.eksport_doc_csv_header),
    csvReliefSection = context.getString(R.string.eksport_doc_csv_relief),
    csvRebateSection = context.getString(R.string.eksport_doc_csv_rebate),
    csvReceiptSection = context.getString(R.string.eksport_doc_csv_receipt),
    csvPayslipSection = context.getString(R.string.eksport_doc_csv_payslip),
    csvAutoClaim = context.getString(R.string.eksport_doc_csv_auto_claim),
    csvReceipt = context.getString(R.string.eksport_doc_csv_receipt_note),
    csvTaxRebate = context.getString(R.string.eksport_doc_csv_tax_rebate),
    defaultEmployer = context.getString(R.string.eksport_doc_default_employer),
    monthLabel = { bulan ->
        context.getString(R.string.eksport_doc_month_label, bulan)
    },
    pdfFileName = { tahun ->
        context.getString(R.string.eksport_doc_pdf_filename, tahun)
    },
    csvFileName = { tahun ->
        context.getString(R.string.eksport_doc_csv_filename, tahun)
    },
    zipFileName = { tahun ->
        context.getString(R.string.eksport_doc_zip_filename, tahun)
    },
)
