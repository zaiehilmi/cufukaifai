package io.zaie.cufukaifai.core.util

/**
 * Buang semua karakter kecuali digit dan titik perpuluhan.
 * Berguna untuk input amaun/gaji.
 */
fun String.bersihkanInputNombor(): String {
    return this.filter { it.isDigit() || it == '.' }
}

/**
 * Ambil baki teks selepas limit karakter tertentu.
 */
fun String.hadkanKarakter(max: Int): String {
    return if (this.length > max) this.take(max) else this
}
