package com.zaie.cufukaifai.core.domain.usecase.imbas

import kotlinx.datetime.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class EkstrakTeksImejUseCaseTest {

    @Test
    fun `parseResitTeks mengekstrak vendor amaun dan tarikh dengan tepat`() {
        val teks = """
            TAX INVOICE
            POPULAR BOOK CO (M) SDN BHD
            Lot 123, Mid Valley
            Date: 15/03/2025
            Buku Rujukan         RM 45.90
            Alat Tulis           RM 12.10
            SUBTOTAL             RM 58.00
            GRAND TOTAL          RM 61.50
        """.trimIndent()

        val hasil = EkstrakTeksImejUseCase.parseResitTeks(teks)

        assertEquals("POPULAR BOOK CO (M) SDN BHD", hasil.vendor)
        assertEquals("61.50", hasil.amaun)
        assertEquals(LocalDate(2025, 3, 15), hasil.tarikh)
    }

    @Test
    fun `parseSlipGajiTeks mengekstrak gaji kasar kwsp socso eis dan pcb`() {
        val teks = """
            PAYSLIP MARCH 2025
            Gross Salary      RM 6,500.00
            Employee EPF         715.00
            SOCSO                 29.75
            EIS                   11.90
            PCB / MTD            245.50
        """.trimIndent()

        val hasil = EkstrakTeksImejUseCase.parseSlipGajiTeks(teks)

        assertEquals("6500.00", hasil.gajiKasar)
        assertEquals("715.00", hasil.kwsp)
        assertEquals("41.65", hasil.socso)
        assertEquals("245.50", hasil.pcb)
    }
}
