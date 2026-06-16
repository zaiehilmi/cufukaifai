package io.zaie.cufukaifai.core.model.enum

enum class Bulan(val label: String, val nilai: Int) {
    JAN("Jan", 1), FEB("Feb", 2), MAC("Mac", 3),
    APR("Apr", 4), MEI("Mei", 5), JUN("Jun", 6),
    JUL("Jul", 7), OGO("Ogo", 8), SEP("Sep", 9),
    OKT("Okt", 10), NOV("Nov", 11), DIS("Dis", 12);

    companion object {
        fun fromNilai(nilai: Int): Bulan? = entries.find { it.nilai == nilai }
    }
}
