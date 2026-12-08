package ca.canadataxcalculator

/**
 * General consumer sales-tax defaults. Rates are percentages.
 * Tax applicability can vary by product, service, buyer, and place-of-supply rules.
 */
data class Region(
    val code: String,
    val name: String,
    val taxSystem: TaxSystem,
    val gst: Double = 0.0,
    val pst: Double = 0.0,
    val pstName: String = "PST",
    val hst: Double = 0.0
) {
    val provincialLabel: String get() = when (taxSystem) {
        TaxSystem.GST_PST -> "$pstName (${fmtRate(pst)}%)"
        TaxSystem.GST_ONLY -> "Provincial tax"
        TaxSystem.HST -> "HST (${fmtRate(hst)}%)"
    }
}

enum class TaxSystem { GST_ONLY, GST_PST, HST }

val regions = listOf(
    Region("AB", "Alberta", TaxSystem.GST_ONLY, gst = 5.0),
    Region("BC", "British Columbia", TaxSystem.GST_PST, gst = 5.0, pst = 7.0),
    Region("MB", "Manitoba", TaxSystem.GST_PST, gst = 5.0, pst = 7.0, pstName = "RST"),
    Region("NB", "New Brunswick", TaxSystem.HST, hst = 15.0),
    Region("NL", "Newfoundland and Labrador", TaxSystem.HST, hst = 15.0),
    Region("NT", "Northwest Territories", TaxSystem.GST_ONLY, gst = 5.0),
    Region("NS", "Nova Scotia", TaxSystem.HST, hst = 14.0),
    Region("NU", "Nunavut", TaxSystem.GST_ONLY, gst = 5.0),
    Region("ON", "Ontario", TaxSystem.HST, hst = 13.0),
    Region("PE", "Prince Edward Island", TaxSystem.HST, hst = 15.0),
    Region("QC", "Quebec", TaxSystem.GST_PST, gst = 5.0, pst = 9.975, pstName = "QST"),
    Region("SK", "Saskatchewan", TaxSystem.GST_PST, gst = 5.0, pst = 6.0),
    Region("YT", "Yukon", TaxSystem.GST_ONLY, gst = 5.0)
)

data class Calculation(
    val originalPrice: Double,
    val discount: Double,
    val taxableSubtotal: Double,
    val gst: Double,
    val provincial: Double,
    val hst: Double,
    val tip: Double,
    val totalTax: Double,
    val total: Double
)

fun calculate(
    price: Double,
    region: Region,
    gstEnabled: Boolean,
    provincialEnabled: Boolean,
    tipPercent: Double,
    salePercent: Double
): Calculation {
    val safePrice = price.coerceAtLeast(0.0)
    val discount = safePrice * salePercent.coerceIn(0.0, 100.0) / 100.0
    val subtotal = (safePrice - discount).coerceAtLeast(0.0)
    val gst = if (region.taxSystem != TaxSystem.HST && gstEnabled) subtotal * region.gst / 100.0 else 0.0
    val provincial = if (region.taxSystem == TaxSystem.GST_PST && provincialEnabled) subtotal * region.pst / 100.0 else 0.0
    val hst = if (region.taxSystem == TaxSystem.HST && gstEnabled) subtotal * region.hst / 100.0 else 0.0
    // Tip is calculated on the discounted pre-tax subtotal.
    val tip = subtotal * tipPercent.coerceAtLeast(0.0) / 100.0
    val taxes = gst + provincial + hst
    return Calculation(safePrice, discount, subtotal, gst, provincial, hst, tip, taxes,
        subtotal + taxes + tip)
}

fun fmtRate(value: Double): String =
    if (value % 1.0 == 0.0) value.toInt().toString() else value.toString().trimEnd('0').trimEnd('.')
