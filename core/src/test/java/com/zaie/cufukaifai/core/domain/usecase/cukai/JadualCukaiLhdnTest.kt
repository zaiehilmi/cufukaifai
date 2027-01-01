package com.zaie.cufukaifai.core.domain.usecase.cukai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class JadualCukaiLhdnTest {

    @Test
    fun `setiap sempadan banjaran menghasilkan cukai dan kadar marginal tepat`() {
        val kesUjian = listOf(
            Triple(0.0, 0.0, 0.0),
            Triple(5_000.0, 0.0, 0.0),
            Triple(5_001.0, 0.01, 1.0),
            Triple(20_000.0, 150.0, 1.0),
            Triple(35_000.0, 600.0, 3.0),
            Triple(35_001.0, 600.06, 6.0),
            Triple(50_000.0, 1_500.0, 6.0),
            Triple(70_000.0, 3_700.0, 11.0),
            Triple(100_000.0, 9_400.0, 19.0),
            Triple(400_000.0, 84_400.0, 25.0),
            Triple(600_000.0, 136_400.0, 26.0),
            Triple(2_000_000.0, 528_400.0, 28.0),
            Triple(2_500_000.0, 678_400.0, 30.0),
        )

        kesUjian.forEach { [pendapatan, jangkaCukai, jangkaMarginal] ->
            val hasil = JadualCukaiLhdn.kiraCukai(pendapatan)
            assertEquals("Cukai kasar bagi RM$pendapatan", jangkaCukai, hasil.cukaiKasar, 0.001)
            assertEquals("Kadar marginal bagi RM$pendapatan", jangkaMarginal, hasil.kadarMarginal, 0.001)
            assertEquals(
                "Jumlah pecahan banjaran bagi RM$pendapatan",
                hasil.cukaiKasar,
                hasil.pecahanBanjaran.sumOf { it.cukaiBanjaran },
                0.001,
            )
        }
    }

    @Test
    fun `pendapatan bercukai negatif menghasilkan sifar`() {
        val hasil = JadualCukaiLhdn.kiraCukai(-1000.0)
        assertEquals(0.0, hasil.cukaiKasar, 0.001)
        assertEquals(0.0, hasil.kadarMarginal, 0.001)
        assertTrue(hasil.pecahanBanjaran.isEmpty())
    }

    @Test
    fun `banjaran YA 2027 menggunakan kadar baharu tanpa menjejaskan YA 2026`() {
        val kesUjian2027 = listOf(
            Triple(70_000.0, 3_700.0, 11.0),
            Triple(100_000.0, 9_100.0, 18.0),
            Triple(150_000.0, 21_100.0, 24.0),
            Triple(400_000.0, 83_600.0, 25.0),
            Triple(600_000.0, 135_600.0, 26.0),
            Triple(1_000_000.0, 247_600.0, 28.0),
            Triple(1_500_000.0, 397_600.0, 30.0),
            Triple(2_000_000.0, 547_600.0, 30.0),
        )

        kesUjian2027.forEach { [pendapatan, jangkaCukai, jangkaMarginal] ->
            val hasil = JadualCukaiLhdn.kiraCukai(pendapatan, tahun = 2027)
            assertEquals("Cukai kasar YA 2027 bagi RM$pendapatan", jangkaCukai, hasil.cukaiKasar, 0.001)
            assertEquals("Kadar marginal YA 2027 bagi RM$pendapatan", jangkaMarginal, hasil.kadarMarginal, 0.001)
            assertEquals(
                "Jumlah pecahan banjaran YA 2027 bagi RM$pendapatan",
                hasil.cukaiKasar,
                hasil.pecahanBanjaran.sumOf { it.cukaiBanjaran },
                0.001,
            )
        }

        val hasil2026Pada100k = JadualCukaiLhdn.kiraCukai(100_000.0, tahun = 2026)
        assertEquals(9_400.0, hasil2026Pada100k.cukaiKasar, 0.001)
        assertEquals(19.0, hasil2026Pada100k.kadarMarginal, 0.001)

        val hasil2026Pada2j = JadualCukaiLhdn.kiraCukai(2_000_000.0, tahun = 2026)
        assertEquals(528_400.0, hasil2026Pada2j.cukaiKasar, 0.001)
        assertEquals(28.0, hasil2026Pada2j.kadarMarginal, 0.001)
    }
}
