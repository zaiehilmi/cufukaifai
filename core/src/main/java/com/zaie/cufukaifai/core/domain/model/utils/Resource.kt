package com.zaie.cufukaifai.core.domain.model.utils

import kotlinx.coroutines.flow.Flow

typealias FlowResource<T> = Flow<Resource<T>>

sealed class Resource<out T> {
    data class Success<T>(val data: T) : Resource<T>()
    data class Error(val error: DataError) : Resource<Nothing>()
    data class Loading(val progress: Float? = null) : Resource<Nothing>()

    inline fun <R> fold(
        onSuccess: (T) -> R,
        onError: (DataError) -> R,
        onLoading: (Float?) -> R = { null as R } // Default return null or handle appropriately
    ): R = when (this) {
        is Success -> onSuccess(data)
        is Error -> onError(error)
        is Loading -> onLoading(progress)
    }
}
