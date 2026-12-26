package com.example.kashtakala.util // Match your project's package name + .util

object WoodPricingHelper {

    fun getWoodRatePerSqFt(woodType: String): Double {
        return when (woodType) {
            "Teak Wood" -> 450.0
            "Sal Wood" -> 320.0
            "Plywood (Marine)" -> 210.0
            "MDF Board" -> 140.0
            else -> 250.0
        }
    }

    fun getFinishMultiplier(finishType: String): Double {
        return when (finishType) {
            "Matte PU Polish" -> 1.15
            "Glossy Laminate" -> 1.10
            "Natural Varnish" -> 1.05
            else -> 1.00
        }
    }

    fun calculateMaterialCost(areaSqFt: Double, woodType: String, finishType: String): Double {
        return areaSqFt * getWoodRatePerSqFt(woodType) * getFinishMultiplier(finishType)
    }

    fun formatShareableQuote(
        itemName: String,
        woodType: String,
        finishType: String,
        areaSqFt: Double,
        materialCost: Double,
        laborCost: Double,
        totalCost: Double
    ): String {
        return """
            *KASHTA-KALA DIGITAL QUOTATION*
            --------------------------------
            Furniture Item : $itemName
            Wood Selected  : $woodType
            Surface Finish : $finishType
            Estimated Area : ${String.format("%.2f", areaSqFt)} sq.ft
            Material Cost  : Rs. ${String.format("%.2f", materialCost)}
            Labor Charges  : Rs. ${String.format("%.2f", laborCost)}
            --------------------------------
            *TOTAL ESTIMATE : Rs. ${String.format("%.2f", totalCost)}*
            Generated via Kashta-Kala App
        """.trimIndent()
    }
}
