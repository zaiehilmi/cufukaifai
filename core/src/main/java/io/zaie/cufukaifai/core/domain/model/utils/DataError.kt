package io.zaie.cufukaifai.core.domain.model.utils

sealed class DataError {
    data class Network(val message: String) : DataError()
    data object ClientNotReady : DataError()
    data object NotFound : DataError()
}
