package io.zaie.cufukaifai.core.domain.model.utils

import kotlinx.coroutines.flow.Flow

typealias FlowResource<T> = Flow<Resource<T>>

sealed class Resource<out T> {
    data class Success<T>(val data: T) : Resource<T>()
    data class Error(val error: DataError) : Resource<Nothing>()

    inline fun <R> fold(
        onSuccess: (T) -> R,
        onError: (DataError) -> R
    ): R = when (this) {
        is Success -> onSuccess(data)
        is Error -> onError(error)
    }
}
