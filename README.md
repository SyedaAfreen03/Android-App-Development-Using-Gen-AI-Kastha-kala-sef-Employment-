# Kashta-Kala – Digital Furniture Catalog & Quotation App

**Kashta-Kala** is an Android application built for local carpenters and furniture makers. It helps artisans showcase modern furniture designs digitally, calculate wood and material requirements, generate accurate client quotations, and maintain a completed work portfolio.

## Problem Statement
Local carpenters and small furniture workshops often rely on outdated paper catalogs and rough manual calculations. This leads to pricing confusion, material wastage, and misunderstandings about final furniture finishes. Kashta-Kala solves this by providing an offline-first digital catalog, estimator, and instant quotation tool.

## Key Features
* **Digital Design Catalog:** Browse categorized furniture blueprints (Sofas, Beds, Cabinets, Dining Tables) with filtering and favorite bookmarks.
* **Wood & Material Estimator:** Calculate required timber in Square Feet (Area) or Cubic Feet (Volume) using preset wood rates (Teak, Sal, Plywood, etc.) or custom rates.
* **Client Quote Generator:** Automatically compute material, labor, hardware, and polish costs with discount options.
* **Offline Quote History (Room Database):** Save, view, copy, and manage past client quotations locally without needing constant internet access.
* **Handcraft Portfolio:** Showcase completed carpentry projects with dimensions, wood details, and customer feedback.
* **Multi-Language Support:** Switch between English and regional languages for easier workshop use.

## New Feature Added (Task 5 Enhancement)
* **Surface Finish Cost Selector & One-Tap Customer Quote Sharing:**
  * Added interactive **Surface Finish Selection** chips in the Client Quote Generator (`Raw / Unfinished`, `Natural Varnish (+5%)`, `Glossy Laminate (+10%)`, and `Matte PU Polish (+15%)`) powered by `WoodPricingHelper.kt`.
  * Selecting a surface finish automatically calculates the extra polish cost and updates the **Final Estimate Total** in real time.
  * Upgraded the **Share Quote** button using Android's `Intent.ACTION_SEND` so carpenters can send the complete itemized quotation directly to customers via WhatsApp, SMS, or Email.

## Technologies Used
* **Platform:** Android Studio
* **Language:** Kotlin
* **UI Framework:** Jetpack Compose & Material Design 3
* **Local Database:** Room Database
* **Architecture:** MVVM (`ui/`, `data/`, `util/`)

## Project Structure
```text
app/src/main/java/com/example/
├── data/                 # Room Database, Entities, Catalog & Wood Presets
├── ui/
│   ├── theme/            # Material 3 Colors & Typography
│   ├── FurnitureDrawing.kt
│   ├── KashtaKalaViewModel.kt
│   └── MainAppUI.kt      # Catalog, Estimator, Quote Maker & Portfolio UI
├── util/
│   └── WoodPricingHelper.kt  # Surface finish cost multiplier logic
└── MainActivity.kt
```

## How to Run
1. Clone this repository:
   ```bash
   git clone https://github.com<your-kashtakala-repo-name>.git
   ```
2. Open the project in **Android Studio**.
3. Let Gradle sync all dependencies, then click **Run ('app')** on an Android emulator or physical device (Android 8.0+).
