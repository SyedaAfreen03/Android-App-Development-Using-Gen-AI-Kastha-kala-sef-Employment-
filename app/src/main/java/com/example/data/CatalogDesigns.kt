package com.example.data

data class FurnitureDesign(
    val id: Int,
    val title: String,
    val category: String, // Sofa, Bed, Cabinet, Dining Table
    val description: String,
    val woodTypeRecommendation: String,
    val standardDimensions: String,
    val estimatedWoodSqFt: Double,
    val complexityLevel: String, // Simple, Medium, Complex
    val aestheticTag: String, // Minimalist, Traditional, Mid-Century, Geometric
    val imagePresetIndex: Int // Helper to determine custom Canvas drawings/icons
)

object CatalogDatabase {
    val designs = listOf(
        FurnitureDesign(
            id = 1,
            title = "Royal Teak Bed Frame",
            category = "Bed",
            description = "Premium hand-carved solid teakwood king-size bed frame. Rich honey-wax finish, featuring beautiful geometric joinery on the headboard and dovetail corner connections.",
            woodTypeRecommendation = "Teakwood",
            standardDimensions = "6.5ft (L) x 6.0ft (W) x 3.5ft (H)",
            estimatedWoodSqFt = 48.0,
            complexityLevel = "Complex",
            aestheticTag = "Royal Traditional",
            imagePresetIndex = 0
        ),
        FurnitureDesign(
            id = 2,
            title = "Scandinavian Wooden Sofa",
            category = "Sofa",
            description = "A sleek, clean-lined 3-seater sofa frame in seasoned white ash. Uses exposed lap-joints and tapered legs for an elegant, floating mid-century look.",
            woodTypeRecommendation = "Rosewood / Ash",
            standardDimensions = "6.0ft (L) x 2.8ft (W) x 2.6ft (H)",
            estimatedWoodSqFt = 24.0,
            complexityLevel = "Simple",
            aestheticTag = "Scandinavian Minimalist",
            imagePresetIndex = 1
        ),
        FurnitureDesign(
            id = 3,
            title = "Grand Shahi Almirah",
            category = "Cabinet",
            description = "Heavy heirloom wardrobe with deep paneling, internal soft-close drawer slides, and natural mahogany grain highlights. Highly secure mortise-and-tenon construction.",
            woodTypeRecommendation = "Mahogany",
            standardDimensions = "4.2ft (W) x 1.9ft (D) x 6.8ft (H)",
            estimatedWoodSqFt = 65.0,
            complexityLevel = "Complex",
            aestheticTag = "Traditional Regal",
            imagePresetIndex = 2
        ),
        FurnitureDesign(
            id = 4,
            title = "Live Edge Dining Table",
            category = "Dining Table",
            description = "Rustic yet modern 6-seater dining table with a thick live-edge slab top. Paired with robust interlocking timber trestle legs and high-durability oil polish.",
            woodTypeRecommendation = "Teakwood / Walnut",
            standardDimensions = "5.5ft (L) x 3.0ft (W) x 2.5ft (H)",
            estimatedWoodSqFt = 35.0,
            complexityLevel = "Medium",
            aestheticTag = "Rustic Contemporary",
            imagePresetIndex = 3
        ),
        FurnitureDesign(
            id = 5,
            title = "Floating Geometric Bookshelf",
            category = "Cabinet",
            description = "A modern asymmetrical partition bookshelf, wall-mounted. Features clean interlocking finger joints and beautiful satin-finished natural pine panels.",
            woodTypeRecommendation = "Pine / Plywood",
            standardDimensions = "3.8ft (W) x 1.0ft (D) x 3.0ft (H)",
            estimatedWoodSqFt = 16.0,
            complexityLevel = "Simple",
            aestheticTag = "Geometric Modern",
            imagePresetIndex = 4
        ),
        FurnitureDesign(
            id = 6,
            title = "Chesterfield Frame Couch",
            category = "Sofa",
            description = "Heavy interior structural framing with solid premium wood understructure. Perfect proportions, designed to support tufted leather with exposed polished stub feet.",
            woodTypeRecommendation = "Rosewood / Salwood",
            standardDimensions = "7.2ft (L) x 3.2ft (W) x 2.7ft (H)",
            estimatedWoodSqFt = 38.0,
            complexityLevel = "Medium",
            aestheticTag = "Classic Luxury",
            imagePresetIndex = 5
        ),
        FurnitureDesign(
            id = 7,
            title = "Sleek Sideboard Credenza",
            category = "Cabinet",
            description = "Elegant long television console or dining room sideboard. Highlighted by slatted tambour-style sliding sliding doors and brass-tipped wooden legs.",
            woodTypeRecommendation = "Mahogany / Walnut",
            standardDimensions = "5.0ft (W) x 1.6ft (D) x 2.2ft (H)",
            estimatedWoodSqFt = 30.0,
            complexityLevel = "Medium",
            aestheticTag = "Mid-Century Sleek",
            imagePresetIndex = 6
        )
    )
}
