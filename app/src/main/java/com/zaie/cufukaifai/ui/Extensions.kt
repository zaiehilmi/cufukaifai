package com.zaie.cufukaifai.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource

/**
 * Memudahkan pengambilan teks dari resources.
 */
@Composable
fun Int.terjemah(): String = stringResource(this)

@Composable
fun Int.terjemah(vararg args: Any): String = stringResource(this, *args)

/**
 * Membolehkan ID string dipanggil terus sebagai fungsi untuk terjemahan.
 * Contoh: R.string.nama_key()
 */
@Composable
operator fun Int.invoke(): String = stringResource(this)

@Composable
operator fun Int.invoke(vararg args: Any): String = stringResource(this, *args)
