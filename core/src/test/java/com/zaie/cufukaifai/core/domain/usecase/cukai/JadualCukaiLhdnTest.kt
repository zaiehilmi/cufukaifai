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

        kesUjian.forEach { (pendapatan, jangkaCukai, jangkaMarginal) ->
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
}
