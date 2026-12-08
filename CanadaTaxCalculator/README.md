# Canada Tax Calculator

An open-source Android sales-tax calculator for all 10 Canadian provinces and 3 territories. The UI follows the original iPhone calculator's dark translucent panel, large price/total, tax switches, tip and sale percentage fields, and compact action icons.

## Features

- General consumer sales-tax defaults for all 13 provinces and territories
- GST, HST, PST, RST and QST display and enable/disable controls
- Discount applied before sales tax
- Tip calculated on the discounted pre-tax subtotal
- Live total and tax breakdown
- Copy total and share calculation
- Offline operation; rates are bundled locally
- Kotlin calculation unit tests

## Rates included

| Region | General rate setup |
|---|---|
| Alberta | 5% GST |
| British Columbia | 5% GST + 7% PST |
| Manitoba | 5% GST + 7% RST |
| New Brunswick | 15% HST |
| Newfoundland and Labrador | 15% HST |
| Northwest Territories | 5% GST |
| Nova Scotia | 14% HST |
| Nunavut | 5% GST |
| Ontario | 13% HST |
| Prince Edward Island | 15% HST |
| Quebec | 5% GST + 9.975% QST |
| Saskatchewan | 5% GST + 6% PST |
| Yukon | 5% GST |

Rates are general consumer defaults and are not a guarantee of the tax treatment of every transaction. Taxability and rates can depend on the item/service, exemptions, buyer status, delivery destination and place-of-supply rules. Certain supplies are zero-rated or exempt. Provincial taxes may have special cases. Always verify unusual transactions with the relevant tax authority.

## Build with Android Studio

1. Install the current stable Android Studio and Android SDK Platform 35.
2. Extract this project ZIP.
3. In Android Studio, choose **Open** and select the `CanadaTaxCalculator` folder.
4. Allow Gradle sync to finish. Use JDK 17 (Android Studio's bundled JBR is suitable).
5. Connect an Android device with USB debugging enabled, or create an emulator.
6. Select **Run**.

To create an APK: **Build → Build Bundle(s) / APK(s) → Build APK(s)**. Android Studio will show the output path.

## Project layout

```text
CanadaTaxCalculator/
├── app/
│   ├── src/main/java/ca/canadataxcalculator/
│   │   ├── MainActivity.kt
│   │   └── TaxData.kt
│   ├── src/main/assets/provinces.json
│   └── src/test/java/ca/canadataxcalculator/TaxCalculatorTest.kt
├── build.gradle.kts
├── settings.gradle.kts
└── README.md
```

## Tax calculation behaviour

- The sale discount reduces the entered price first.
- GST/PST/RST/QST or HST is calculated on that discounted subtotal.
- Tip is calculated on the discounted pre-tax subtotal.
- HST is treated as one combined tax and is not added on top of GST.
- The calculator rounds displayed currency values to two decimal places. It is intended as a consumer estimate; point-of-sale rounding and tax rules can differ.

## Official rate reference

Canada Revenue Agency: [Charge and collect the GST/HST — which rate to charge](https://www.canada.ca/en/revenue-agency/services/tax/businesses/topics/gst-hst-businesses/charge-collect-which-rate.html)

CRA notes that the rate depends on place of supply and that some supplies are zero-rated or exempt. Nova Scotia's general HST rate is 14% from April 1, 2025.

## Open-source licence

MIT. See [LICENSE](LICENSE).
