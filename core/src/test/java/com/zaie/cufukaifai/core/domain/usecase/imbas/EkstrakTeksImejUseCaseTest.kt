package com.zaie.cufukaifai.core.domain.usecase.imbas

import com.zaie.cufukaifai.core.domain.usecase.imbas.EkstrakTeksImejUseCase.Companion.BarisTeks
import com.zaie.cufukaifai.core.domain.usecase.imbas.EkstrakTeksImejUseCase.Companion.ElemenTeks
import kotlinx.datetime.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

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

    @Test
    fun `susunBarisVisual menyusun semula resit dua kolum dan mengesan jumlah`() {
        val baris = listOf(
            BarisTeks("KEDAI BUKU BESTARI", 40, 20, 420, 55),
            BarisTeks("SUBTOTAL", 40, 120, 200, 150),
            BarisTeks("GRAND TOTAL", 40, 170, 240, 200),
            BarisTeks("RM 58.00", 520, 122, 680, 152),
            BarisTeks("RM 61.50", 520, 172, 680, 202),
        )

        val teks = EkstrakTeksImejUseCase.susunBarisVisual(baris)
        val hasil = EkstrakTeksImejUseCase.parseResitTeks(teks)

        assertEquals(
            """
                KEDAI BUKU BESTARI
                SUBTOTAL  RM 58.00
                GRAND TOTAL  RM 61.50
            """.trimIndent(),
            teks,
        )
        assertEquals("KEDAI BUKU BESTARI", hasil.vendor)
        assertEquals("61.50", hasil.amaun)
    }

    @Test
    fun `susunBarisVisual menyusun semula baris yang sedikit condong`() {
        val angleDeg = 8.0f
        val rad = Math.toRadians(angleDeg.toDouble())
        val cosA = cos(rad)
        val sinA = sin(rad)

        fun putarKotak(teks: String, x: Int, y: Int, w: Int, h: Int): BarisTeks {
            val cx = x + w / 2.0
            val cy = y + h / 2.0
            val rx = cx * cosA - cy * sinA
            val ry = cx * sinA + cy * cosA
            return BarisTeks(
                teks = teks,
                left = (rx - w / 2.0).roundToInt(),
                top = (ry - h / 2.0).roundToInt(),
                right = (rx + w / 2.0).roundToInt(),
                bottom = (ry + h / 2.0).roundToInt(),
                angle = angleDeg,
            )
        }

        val baris = listOf(
            putarKotak("GROSS SALARY", 50, 100, 220, 32),
            putarKotak("RM 5,200.00", 500, 100, 180, 32),
            putarKotak("EMPLOYEE EPF", 50, 160, 220, 32),
            putarKotak("572.00", 500, 160, 120, 32),
        )

        val teks = EkstrakTeksImejUseCase.susunBarisVisual(baris)
        val hasil = EkstrakTeksImejUseCase.parseSlipGajiTeks(teks)

        assertEquals("5200.00", hasil.gajiKasar)
        assertEquals("572.00", hasil.kwsp)
    }

    @Test
    fun `parseSlipGajiTeks menangani jadual dua sisi majikan pekerja dan sempadan perkataan`() {
        val teks = """
            Basic Salary 6,000.00  Employee EPF 715.00
            Leisure Allowance 250.00  KWSP Majikan 780.00
            KWSP Pekerja 715.00  KWSP Majikan 780.00
            SOCSO Pekerja 29.75  SOCSO Majikan 104.15
            EIS Employee 11.90  EIS Employer 11.90
            PCB 120.00
        """.trimIndent()

        val hasil = EkstrakTeksImejUseCase.parseSlipGajiTeks(teks)

        assertEquals("6000.00", hasil.gajiKasar)
        assertEquals("715.00", hasil.kwsp)
        assertEquals("41.65", hasil.socso)
        assertEquals("120.00", hasil.pcb)
    }

    @Test
    fun `parseSlipGajiTeks tidak memadankan LEISURE sebagai EIS`() {
        val teks = """
            Basic Salary 4,000.00
            LEISURE CLUB 150.00
            SOCSO 19.75
        """.trimIndent()

        val hasil = EkstrakTeksImejUseCase.parseSlipGajiTeks(teks)

        assertEquals("4000.00", hasil.gajiKasar)
        assertEquals("19.75", hasil.socso)
    }

    @Test
    fun `parseResitTeks mengendalikan pelbagai format tarikh dan melangkau nombor tidak sah`() {
        assertEquals(
            LocalDate(2025, 3, 15),
            EkstrakTeksImejUseCase.parseResitTeks("Ref: 12-34-56\nDate: 15-Mar-2025").tarikh,
        )
        assertEquals(
            LocalDate(2025, 3, 15),
            EkstrakTeksImejUseCase.parseResitTeks("Issued: Mar 15, 2025").tarikh,
        )
        assertEquals(
            LocalDate(2025, 3, 15),
            EkstrakTeksImejUseCase.parseResitTeks("Tarikh: 15 Mac, 2025").tarikh,
        )
        assertEquals(
            LocalDate(2025, 3, 25),
            EkstrakTeksImejUseCase.parseResitTeks("Date: 03/25/2025").tarikh,
        )
    }

    @Test
    fun `parseResitTeks abaikan tarikh bertitik peratus sst dan utamakan amaun selepas jumlah`() {
        val teks = """
            PAYMENT RECEIPT
            9:41
            KLINIK SEHAT SDN BHD
            Date: 15.03.2025
            SST 6.00%
            Consultation RM 61,50
            CASH 100.00
        """.trimIndent()

        val hasil = EkstrakTeksImejUseCase.parseResitTeks(teks)

        assertEquals("KLINIK SEHAT SDN BHD", hasil.vendor)
        assertEquals("61.50", hasil.amaun)
        assertEquals(LocalDate(2025, 3, 15), hasil.tarikh)
    }

    @Test
    fun `parseResitTeks guna jumlah dan bukan tunai dibayar apabila ada kedua duanya`() {
        val teks = """
            MYDIN HYPERMARKET
            TOTAL RM 61.50
            CASH 100.00
            CHANGE 38.50
        """.trimIndent()

        val hasil = EkstrakTeksImejUseCase.parseResitTeks(teks)

        assertEquals("MYDIN HYPERMARKET", hasil.vendor)
        assertEquals("61.50", hasil.amaun)
    }

    @Test
    fun `parseResitTeks mengekstrak shopee e-invoice dengan tepat termasuk diskaun`() {
        val teks = """
            E-Invoice
            Click to send document by email  Send
            E-Invoice
            Seller Shop Name  BioCare Official Store  Order number  261220DBJFSCT8
            Seller Username  biocareofficialstore
            Seller Address  26 & 28, Jalan Perindustrian Silibin 1
            Issuer Name  Shopee Mobile Malaysia Sdn Bhd  Invoice No. / Code  MYMKTODR20261222INV0006368
            Issuer Address  Level 25, Menara Southpoint  Invoice Date  22/12/2026
            Buyer Name  Ahmad Auzaie bin Hilmi  Invoice Currency Code  MYR
            No.  Description  Quantity  Unit Price  Amount  Tax Amount  Disc  Total Product / Service Price (incl. tax)
            1  (MDA Approved) COFOE Infrared Thermometer  1  61.90  61.90  0.00  5.00  56.90
            Sub Total  61.90  0.00  5.00  56.90
            Total Excluding  Tax Type  Tax Rate  Tax Amount  Total Including
            Tax(excl.disc)  Tax(excl.disc)
            61.90  Not Applicable  0.00%  0.00  61.90
            This document is issued by Shopee Mobile Malaysia Sdn. Bhd. for compliance.
        """.trimIndent()

        val hasil = EkstrakTeksImejUseCase.parseResitTeks(teks)

        assertEquals("BioCare Official Store", hasil.vendor)
        assertEquals("56.90", hasil.amaun)
        assertEquals(LocalDate(2026, 12, 22), hasil.tarikh)
    }

    @Test
    fun `parseResitTeks mengekstrak shopee e-invoice tanpa diskaun`() {
        val teks = """
            Seller Shop Name  BioCare Official Store  Order number  261220DBJFSCT8
            Invoice Date  22/12/2026
            Sub Total  61.90  0.00  0.00  61.90
            Total Excluding  Tax Type  Tax Rate  Tax Amount  Total Including
            Tax(excl.disc)  Tax(excl.disc)
            61.90  Not Applicable  0.00%  0.00  61.90
        """.trimIndent()

        val hasil = EkstrakTeksImejUseCase.parseResitTeks(teks)

        assertEquals("BioCare Official Store", hasil.vendor)
        assertEquals("61.90", hasil.amaun)
        assertEquals(LocalDate(2026, 12, 22), hasil.tarikh)
    }

    @Test
    fun `parseResitTeks mengekstrak tangkapan skrin e-resit dengan teks ui atas`() {
        val teks = """
            10:18
            Payment Successful
            Share Receipt
            Paid To  Watsons Personal Care Stores
            Total Paid  RM 42.80
            Date  20 Dec 2026
        """.trimIndent()

        val hasil = EkstrakTeksImejUseCase.parseResitTeks(teks)

        assertEquals("Watsons Personal Care Stores", hasil.vendor)
        assertEquals("42.80", hasil.amaun)
        assertEquals(LocalDate(2026, 12, 20), hasil.tarikh)
    }

    @Test
    fun `parseResitTeks guna issuer name apabila tiada seller shop name dan abaikan penafian`() {
        val teks = """
            E-Invoice
            This document is issued by Contoh Platform Sdn Bhd for compliance.
            Issuer Name  Farmasi Harapan Sdn Bhd  Invoice Date  18/11/2026
            Buyer Name  Ali bin Abu
            Total Amount  RM 89.00
        """.trimIndent()

        val hasil = EkstrakTeksImejUseCase.parseResitTeks(teks)

        assertEquals("Farmasi Harapan Sdn Bhd", hasil.vendor)
        assertEquals("89.00", hasil.amaun)
        assertEquals(LocalDate(2026, 11, 18), hasil.tarikh)
    }

    @Test
    fun `pecahkanElemenKepadaSegmen mengasingkan kolum jauh dan dua amaun bersebelahan`() {
        val elemenBarisLabel = listOf(
            ElemenTeks("Seller", 40, 100, 110, 128),
            ElemenTeks("Shop", 118, 100, 175, 128),
            ElemenTeks("Name", 183, 100, 245, 128),
            ElemenTeks("BioCare", 320, 100, 410, 128),
            ElemenTeks("Official", 418, 100, 500, 128),
            ElemenTeks("Store", 508, 100, 570, 128),
        )
        val segmenLabel = EkstrakTeksImejUseCase.pecahkanElemenKepadaSegmen(elemenBarisLabel, tinggiBaris = 28)

        assertEquals(listOf("Seller Shop Name", "BioCare Official Store"), segmenLabel.map { it.teks })

        val elemenDuaAmaun = listOf(
            ElemenTeks("61.90", 400, 200, 460, 224),
            ElemenTeks("56.90", 475, 200, 535, 224),
        )
        val segmenAmaun = EkstrakTeksImejUseCase.pecahkanElemenKepadaSegmen(elemenDuaAmaun, tinggiBaris = 24)

        assertEquals(listOf("61.90", "56.90"), segmenAmaun.map { it.teks })
    }

    @Test
    fun `padankanTagAwal memilih vendor amaun paling bawah dan tarikh dengan tepat`() {
        val blokTeks = listOf(
            BlokTeksImbas(0, "BioCare Official Store", 0.3f, 0.1f, 0.55f, 0.13f),
            BlokTeksImbas(1, "22/12/2026", 0.7f, 0.2f, 0.85f, 0.23f),
            BlokTeksImbas(2, "56.90", 0.8f, 0.45f, 0.9f, 0.48f),
            BlokTeksImbas(3, "56.90", 0.8f, 0.55f, 0.9f, 0.58f),
        )

        val tag = EkstrakTeksImejUseCase.padankanTagAwal(
            blokTeks = blokTeks,
            vendor = "BioCare Official Store",
            amaun = "56.90",
            tarikh = LocalDate(2026, 12, 22),
        )

        assertEquals(listOf(0), tag[MedanResit.VENDOR])
        assertEquals(listOf(3), tag[MedanResit.AMAUN])
        assertEquals(listOf(1), tag[MedanResit.TARIKH])
        assertNull(tag[MedanResit.NOTA])
    }

    @Test
    fun `ekstrakAmaunDariTeks mengendalikan amaun penuh nombor bulat dan teks kosong`() {
        assertEquals("56.90", EkstrakTeksImejUseCase.ekstrakAmaunDariTeks("RM 56.90"))
        assertEquals("50.00", EkstrakTeksImejUseCase.ekstrakAmaunDariTeks("RM 50"))
        assertNull(EkstrakTeksImejUseCase.ekstrakAmaunDariTeks("BioCare Official Store"))
    }

    @Test
    fun `gabungBarisPerenggan menggabungkan nama produk tiga baris termasuk tanda sempang`() {
        val barisProduk = listOf(
            listOf(ElemenTeks("(MDA Approved) COFOE", 120, 400, 420, 426)),
            listOf(ElemenTeks("Infrared Thermometer (KF-", 120, 430, 435, 456)),
            listOf(ElemenTeks("HW-003)", 120, 460, 225, 486)),
        )

        val hasil = EkstrakTeksImejUseCase.gabungBarisPerenggan(barisProduk)

        assertEquals(1, hasil.size)
        assertEquals("(MDA Approved) COFOE Infrared Thermometer (KF-HW-003)", hasil[0].teks)
        assertEquals(120, hasil[0].left)
        assertEquals(400, hasil[0].top)
        assertEquals(435, hasil[0].right)
        assertEquals(486, hasil[0].bottom)
    }

    @Test
    fun `gabungBarisPerenggan tidak menggabungkan baris berjarak jauh atau dua amaun`() {
        val barisJauh = listOf(
            listOf(ElemenTeks("BioCare Official Store", 250, 100, 480, 124)),
            listOf(ElemenTeks("biocareofficialstore", 250, 150, 460, 174)),
        )
        assertEquals(2, EkstrakTeksImejUseCase.gabungBarisPerenggan(barisJauh).size)

        val barisAmaun = listOf(
            listOf(ElemenTeks("61.90", 500, 200, 560, 224)),
            listOf(ElemenTeks("56.90", 500, 228, 560, 252)),
        )
        assertEquals(2, EkstrakTeksImejUseCase.gabungBarisPerenggan(barisAmaun).size)
    }

    @Test
    fun `gabungTeksBerbaris menyambung tanda sempang akhir tanpa ruang tambahan`() {
        assertEquals(
            "(MDA Approved) COFOE Infrared Thermometer (KF-HW-003)",
            EkstrakTeksImejUseCase.gabungTeksBerbaris(
                listOf("(MDA Approved) COFOE", "Infrared Thermometer (KF-", "HW-003)")
            ),
        )
    }

    @Test
    fun `parseSlipGajiTeks mengekstrak bulan dan abaikan tarikh lantikan`() {
        val slipBm = """
            SLIP GAJI MAC 2026
            Date Joined: 01/01/2020
            Gaji Kasar RM 5,000.00
        """.trimIndent()
        assertEquals(3, EkstrakTeksImejUseCase.parseSlipGajiTeks(slipBm).bulan)

        val slipEn = """
            Date Joined: 15/06/2021
            PAYSLIP MARCH 2025
            Gross Salary RM 6,500.00
        """.trimIndent()
        assertEquals(3, EkstrakTeksImejUseCase.parseSlipGajiTeks(slipEn).bulan)

        val slipTempoh = """
            EMPLOYEE STATEMENT
            Pay Period: 01/08/2026 - 31/08/2026
            Gross Salary RM 4,800.00
        """.trimIndent()
        assertEquals(8, EkstrakTeksImejUseCase.parseSlipGajiTeks(slipTempoh).bulan)
    }

    @Test
    fun `parseSlipGajiTeks mengabaikan nilai YTD dan EPF ER`() {
        val teks = """
            PAYSLIP JUNE 2026
            YTD Gross        36,000.00
            Gross Salary      6,000.00
            YTD EPF           3,960.00
            EPF (ER)            780.00
            Employee EPF        660.00
            SOCSO                29.75
            EIS                  11.90
            YTD PCB           1,500.00
            PCB                 250.00
        """.trimIndent()

        val hasil = EkstrakTeksImejUseCase.parseSlipGajiTeks(teks)

        assertEquals(6, hasil.bulan)
        assertEquals("6000.00", hasil.gajiKasar)
        assertEquals("660.00", hasil.kwsp)
        assertEquals("41.65", hasil.socso)
        assertEquals("250.00", hasil.pcb)
    }

    @Test
    fun `padankanTagAwalSlip memadankan blok pada baris label tepat dan menggabung SOCSO EIS`() {
        val blokTeks = listOf(
            BlokTeksImbas(0, "YTD EPF", 0.05f, 0.10f, 0.25f, 0.14f),
            BlokTeksImbas(1, "660.00", 0.70f, 0.10f, 0.85f, 0.14f),
            BlokTeksImbas(2, "Gross Salary", 0.05f, 0.20f, 0.30f, 0.24f),
            BlokTeksImbas(3, "6,000.00", 0.70f, 0.20f, 0.85f, 0.24f),
            BlokTeksImbas(4, "Employee EPF", 0.05f, 0.30f, 0.30f, 0.34f),
            BlokTeksImbas(5, "660.00", 0.70f, 0.30f, 0.85f, 0.34f),
            BlokTeksImbas(6, "SOCSO", 0.05f, 0.40f, 0.20f, 0.44f),
            BlokTeksImbas(7, "29.75", 0.70f, 0.40f, 0.85f, 0.44f),
            BlokTeksImbas(8, "EIS", 0.05f, 0.48f, 0.20f, 0.52f),
            BlokTeksImbas(9, "11.90", 0.70f, 0.48f, 0.85f, 0.52f),
            BlokTeksImbas(10, "PCB", 0.05f, 0.56f, 0.20f, 0.60f),
            BlokTeksImbas(11, "250.00", 0.70f, 0.56f, 0.85f, 0.60f),
        )

        val tag = EkstrakTeksImejUseCase.padankanTagAwalSlip(
            blokTeks = blokTeks,
            gajiKasar = "6000.00",
            kwsp = "660.00",
            socso = "29.75",
            eis = "11.90",
            pcb = "250.00",
        )

        assertEquals(listOf(3), tag[MedanSlipGaji.GAJI_KASAR])
        assertEquals(listOf(5), tag[MedanSlipGaji.KWSP])
        assertEquals(listOf(7, 9), tag[MedanSlipGaji.SOCSO_EIS])
        assertEquals(listOf(11), tag[MedanSlipGaji.PCB])
    }

    @Test
    fun `jumlahkanAmaunDariBlok menjumlahkan amaun sah dan pulangkan null jika tiada`() {
        assertEquals("41.65", EkstrakTeksImejUseCase.jumlahkanAmaunDariBlok(listOf("RM 29.75", "11.90")))
        assertEquals("29.75", EkstrakTeksImejUseCase.jumlahkanAmaunDariBlok(listOf("SOCSO", "29.75")))
        assertNull(EkstrakTeksImejUseCase.jumlahkanAmaunDariBlok(listOf("SOCSO", "Tiada nombor")))
    }

    @Test
    fun `parseSlipGajiTeks tetap mengekstrak gaji kasar pada baris dua lajur dengan net pay`() {
        val teks = "Gross Pay  5,000.00  Net Pay  4,200.00"
        val hasil = EkstrakTeksImejUseCase.parseSlipGajiTeks(teks)
        assertEquals("5000.00", hasil.gajiKasar)
    }
}
