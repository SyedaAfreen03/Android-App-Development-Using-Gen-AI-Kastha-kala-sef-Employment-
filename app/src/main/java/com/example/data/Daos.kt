package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface QuoteDao {
    @Query("SELECT * FROM price_quotes ORDER BY timestamp DESC")
    fun getAllQuotes(): Flow<List<PriceQuote>>

    @Query("SELECT * FROM price_quotes WHERE id = :id")
    suspend fun getQuoteById(id: Int): PriceQuote?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuote(quote: PriceQuote): Long

    @Delete
    suspend fun deleteQuote(quote: PriceQuote)

    @Query("DELETE FROM price_quotes WHERE id = :id")
    suspend fun deleteQuoteById(id: Int)
}

@Dao
interface PortfolioDao {
    @Query("SELECT * FROM portfolio_items ORDER BY id DESC")
    fun getAllPortfolioItems(): Flow<List<PortfolioItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPortfolioItem(item: PortfolioItem): Long

    @Delete
    suspend fun deletePortfolioItem(item: PortfolioItem)
}

@Dao
interface FavoriteDao {
    @Query("SELECT * FROM favorite_designs")
    fun getAllFavorites(): Flow<List<FavoriteDesign>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorite(favorite: FavoriteDesign)

    @Query("DELETE FROM favorite_designs WHERE designId = :designId")
    suspend fun removeFavorite(designId: Int)

    @Query("SELECT EXISTS(SELECT 1 FROM favorite_designs WHERE designId = :designId)")
    fun isFavoriteFlow(designId: Int): Flow<Boolean>
}

@Dao
interface CartDao {
    @Query("SELECT * FROM cart_items ORDER BY addedTimestamp DESC")
    fun getAllCartItems(): Flow<List<CartItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCartItem(item: CartItem)

    @Update
    suspend fun updateCartItem(item: CartItem)

    @Delete
    suspend fun deleteCartItem(item: CartItem)

    @Query("DELETE FROM cart_items WHERE designId = :designId")
    suspend fun deleteCartItemByDesignId(designId: Int)

    @Query("DELETE FROM cart_items")
    suspend fun clearCart()
}

