package com.zaie.cufukaifai.ui

import android.content.Context
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.res.stringResource

/**
 * Abstraksi teks bebas-Context yang serasi untuk migrasi ke Kotlin Multiplatform /
 * Compose Multiplatform Resources (tukar Int -> StringResource apabila migrasi).
 */
@Immutable
sealed interface UiText {
    data class Dynamic(val value: String) : UiText

    class Resource(
        @param:StringRes val resId: Int,
        vararg val args: Any,
    ) : UiText {
        override fun equals(other: Any?): Boolean {
            if (this === other) return true
            if (other !is Resource) return false
            return resId == other.resId && args.contentEquals(other.args)
        }

        override fun hashCode(): Int {
            var result = resId
            result = 31 * result + args.contentHashCode()
            return result
        }

        override fun toString(): String = "Resource(resId=$resId, args=${args.contentToString()})"
    }

    companion object {
        fun of(@StringRes resId: Int, vararg args: Any): UiText = Resource(resId, *args)
        fun dynamic(value: String): UiText = Dynamic(value)
    }
}

@Composable
fun UiText.asString(): String = when (this) {
    is UiText.Dynamic -> value
    is UiText.Resource -> {
        val resolvedArgs = args.map { arg ->
            if (arg is UiText) arg.asString() else arg
        }.toTypedArray()
        if (resolvedArgs.isEmpty()) stringResource(resId)
        else stringResource(resId, *resolvedArgs)
    }
}

fun UiText.asString(context: Context): String = when (this) {
    is UiText.Dynamic -> value
    is UiText.Resource -> {
        val resolvedArgs = args.map { arg ->
            if (arg is UiText) arg.asString(context) else arg
        }.toTypedArray()
        if (resolvedArgs.isEmpty()) context.getString(resId)
        else context.getString(resId, *resolvedArgs)
    }
}
