package ca.canadataxcalculator

import org.junit.Assert.assertEquals
import org.junit.Test

class TaxCalculatorTest {
    @Test fun britishColumbiaHundredDollars() {
        val bc = regions.first { it.code == "BC" }
        val r = calculate(100.0, bc, true, true, 0.0, 0.0)
        assertEquals(5.0, r.gst, 0.0001)
        assertEquals(7.0, r.provincial, 0.0001)
        assertEquals(112.0, r.total, 0.0001)
    }

    @Test fun novaScotiaUsesFourteenPercentHst() {
        val ns = regions.first { it.code == "NS" }
        val r = calculate(100.0, ns, true, true, 0.0, 0.0)
        assertEquals(14.0, r.hst, 0.0001)
        assertEquals(114.0, r.total, 0.0001)
    }

    @Test fun discountThenTaxThenPreTaxTip() {
        val bc = regions.first { it.code == "BC" }
        val r = calculate(100.0, bc, true, true, 10.0, 20.0)
        assertEquals(80.0, r.taxableSubtotal, 0.0001)
        assertEquals(9.6, r.totalTax, 0.0001)
        assertEquals(8.0, r.tip, 0.0001)
        assertEquals(97.6, r.total, 0.0001)
    }

    @Test fun allThirteenRegionsArePresent() {
        assertEquals(13, regions.size)
        assertEquals(13, regions.map { it.code }.distinct().size)
    }
}
