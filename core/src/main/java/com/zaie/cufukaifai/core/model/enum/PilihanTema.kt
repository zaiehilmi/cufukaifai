package com.zaie.cufukaifai.core.model.enum

enum class ModTema {
    IKUT_SISTEM,
    CERAH,
    GELAP;

    companion object {
        fun dariNama(nama: String?): ModTema =
            entries.firstOrNull { it.name == nama } ?: IKUT_SISTEM
    }
}

enum class SumberWarnaTema {
    WARNA_BULANAN,
    DINAMIK,
    JENAMA;

    companion object {
        fun dariNama(nama: String?): SumberWarnaTema =
            entries.firstOrNull { it.name == nama } ?: WARNA_BULANAN
    }
}

data class PilihanTema(
    val modTema: ModTema = ModTema.IKUT_SISTEM,
    val sumberWarna: SumberWarnaTema = SumberWarnaTema.WARNA_BULANAN,
)
