package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "price_quotes")
data class PriceQuote(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val customerName: String,
    val contactNumber: String,
    val furnitureType: String, // Sofa, Bed, Cabinet, Dining Table, etc.
    val woodType: String, // Teak, Rosewood, Mahogany, Plywood, Pine, etc.
    val lengthFeet: Double,
    val widthFeet: Double,
    val heightFeet: Double,
    val woodThicknessInches: Double,
    val quantity: Int,
    val calculatedSqFt: Double, // Calculated square feet
    val woodUnitRate: Double, // Cost per sqft
    val woodCost: Double,
    val laborCost: Double,
    val hardwareCost: Double, // Hinges, handles, etc.
    val polishCost: Double,
    val discountPercent: Double,
    val totalCost: Double,
    val timestamp: Long = System.currentTimeMillis(),
    val notes: String = ""
)

@Entity(tableName = "portfolio_items")
data class PortfolioItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val furnitureCategory: String,
    val woodUsed: String,
    val overallCost: Double,
    val completionDate: String,
    val dimensions: String,
    val customerFeedback: String = "",
    val designStylingIndex: Int = 0, // Determines which visual canvas composition to draw
    val details: String = ""
)

@Entity(tableName = "favorite_designs")
data class FavoriteDesign(
    @PrimaryKey val designId: Int,
    val isFavorite: Boolean = true
)

@Entity(tableName = "cart_items")
data class CartItem(
    @PrimaryKey val designId: Int,
    val title: String,
    val category: String,
    val quantity: Int,
    val woodType: String,
    val estimatedWoodSqFt: Double,
    val ratePerSqFt: Double,
    val addedTimestamp: Long = System.currentTimeMillis()
)

