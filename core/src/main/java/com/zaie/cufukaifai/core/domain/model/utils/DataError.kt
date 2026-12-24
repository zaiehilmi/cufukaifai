package com.zaie.cufukaifai.core.domain.model.utils

sealed class DataError {
    data class Network(val message: String) : DataError()
    data object ClientNotReady : DataError()
    data object NotFound : DataError()
    data object PermissionDenied : DataError()

    fun asString(): String = when (this) {
        is Network -> message
        ClientNotReady -> "Sila hubungkan ke Supabase di menu Tetapan."
        NotFound -> "Data tidak dijumpai."
        PermissionDenied -> "Ralat Kebenaran: Sila pastikan bucket storage 'resit' & 'slip_gaji' wujud dan mempunyai Polisi RLS yang betul di Supabase."
    }
}
