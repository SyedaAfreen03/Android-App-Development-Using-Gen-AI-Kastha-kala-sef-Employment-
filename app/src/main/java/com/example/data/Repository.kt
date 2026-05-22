package com.example.data

import kotlinx.coroutines.flow.Flow

class KashtaKalaRepository(
    private val quoteDao: QuoteDao,
    private val portfolioDao: PortfolioDao,
    private val favoriteDao: FavoriteDao,
    private val cartDao: CartDao
) {
    val allQuotes: Flow<List<PriceQuote>> = quoteDao.getAllQuotes()
    val allPortfolioItems: Flow<List<PortfolioItem>> = portfolioDao.getAllPortfolioItems()
    val allFavorites: Flow<List<FavoriteDesign>> = favoriteDao.getAllFavorites()
    val allCartItems: Flow<List<CartItem>> = cartDao.getAllCartItems()

    suspend fun insertCartItem(item: CartItem) {
        cartDao.insertCartItem(item)
    }

    suspend fun updateCartItem(item: CartItem) {
        cartDao.updateCartItem(item)
    }

    suspend fun deleteCartItem(item: CartItem) {
        cartDao.deleteCartItem(item)
    }

    suspend fun deleteCartItemByDesignId(designId: Int) {
        cartDao.deleteCartItemByDesignId(designId)
    }

    suspend fun clearCart() {
        cartDao.clearCart()
    }

    suspend fun insertQuote(quote: PriceQuote): Long {
        return quoteDao.insertQuote(quote)
    }

    suspend fun deleteQuote(quote: PriceQuote) {
        quoteDao.deleteQuote(quote)
    }

    suspend fun deleteQuoteById(id: Int) {
        quoteDao.deleteQuoteById(id)
    }

    suspend fun insertPortfolioItem(item: PortfolioItem): Long {
        return portfolioDao.insertPortfolioItem(item)
    }

    suspend fun deletePortfolioItem(item: PortfolioItem) {
        portfolioDao.deletePortfolioItem(item)
    }

    suspend fun setDesignFavorite(designId: Int, isFav: Boolean) {
        if (isFav) {
            favoriteDao.insertFavorite(FavoriteDesign(designId, true))
        } else {
            favoriteDao.removeFavorite(designId)
        }
    }

    fun isDesignFavoriteFlow(designId: Int): Flow<Boolean> {
        return favoriteDao.isFavoriteFlow(designId)
    }
}
