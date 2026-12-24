package com.zaie.cufukaifai.core.util

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

/**
 * Buang semua karakter kecuali digit dan titik perpuluhan.
 * Berguna untuk input amaun/gaji.
 */
fun String.bersihkanInputNombor(): String {
    return this.filter { it.isDigit() || it == '.' }
}

/**
 * Mengira ekspresi matematik ringkas (+, -, *, /, x, :) daripada String.
 */
fun String.hitungEkspresi(): String {
    if (this.isBlank()) return this

    // Tukar simbol mesra pengguna kepada operator matematik
    val normalized = this.replace("x", "*", ignoreCase = true)
        .replace("×", "*")
        .replace(":", "/")
        .replace("÷", "/")
        .replace(" ", "")

    // Ambil karakter yang sah sahaja
    val clean = normalized.filter { it.isDigit() || it == '.' || it in "+-*/" }
    if (clean.isEmpty() || clean.none { it in "+-*/" }) return this

    return try {
        val result = object {
            var pos = -1
            var ch = 0

            fun nextChar() {
                ch = if (++pos < clean.length) clean[pos].code else -1
            }

            fun eat(charToEat: Int): Boolean {
                if (ch == charToEat) {
                    nextChar()
                    return true
                }
                return false
            }

            fun parse(): Double {
                nextChar()
                val x = parseExpression()
                if (pos < clean.length) throw IllegalArgumentException()
                return x
            }

            fun parseExpression(): Double {
                var x = parseTerm()
                while (true) {
                    if (eat('+'.code)) x += parseTerm()
                    else if (eat('-'.code)) x -= parseTerm()
                    else return x
                }
            }

            fun parseTerm(): Double {
                var x = parseFactor()
                while (true) {
                    if (eat('*'.code)) x *= parseFactor()
                    else if (eat('/'.code)) x /= parseFactor()
                    else return x
                }
            }

            fun parseFactor(): Double {
                if (eat('+'.code)) return parseFactor()
                if (eat('-'.code)) return -parseFactor()
                var x: Double
                val startPos = pos
                if (eat('('.code)) {
                    x = parseExpression()
                    eat(')'.code)
                } else if (ch >= '0'.code && ch <= '9'.code || ch == '.'.code) {
                    while (ch >= '0'.code && ch <= '9'.code || ch == '.'.code) nextChar()
                    val part = clean.substring(startPos, pos)
                    x = part.toDoubleOrNull() ?: 0.0
                } else {
                    throw IllegalArgumentException()
                }
                return x
            }
        }.parse()

        if (!result.isFinite()) return ""

        // Guna DecimalFormat supaya sentiasa guna titik (.) bukan koma (,)
        val symbols = DecimalFormatSymbols(Locale.US)
        val df = DecimalFormat("#.##", symbols)
        val formatted = df.format(result)

        if (formatted == "-0") "0" else formatted
    } catch (e: Exception) {
        this
    }
}

/**
 * Ambil baki teks selepas limit karakter tertentu.
 */
fun String.hadkanKarakter(max: Int): String {
    return if (this.length > max) this.take(max) else this
}
