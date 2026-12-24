package com.zaie.cufukaifai.core.model.enum

import java.time.Month
import java.time.format.TextStyle
import java.util.Locale

enum class Bulan(val nilai: Int) {
    JAN(1), FEB(2), MAR(3),
    APR(4), MAY(5), JUN(6),
    JUL(7), AUG(8), SEP(9),
    OCT(10), NOV(11), DEC(12);

    val label: String
        get() = Month.of(nilai)
            .getDisplayName(TextStyle.SHORT, Locale.getDefault())
            .replaceFirstChar { it.uppercase() }

    companion object {
        fun fromNilai(nilai: Int): Bulan? = entries.find { it.nilai == nilai }
    }
}
