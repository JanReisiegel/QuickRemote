package com.reisiegel.quickremote.data.repository

import com.reisiegel.quickremote.data.local.dao.CatalogDao
import com.reisiegel.quickremote.data.local.dao.FavouriteDao
import com.reisiegel.quickremote.data.local.entity.CatalogButtonEntity
import com.reisiegel.quickremote.data.local.entity.CatalogRemoteEntity
import com.reisiegel.quickremote.data.local.entity.FavouriteRemoteEntity
import kotlinx.coroutines.flow.Flow

class RemoteRepository(
    private val catalogDao: CatalogDao,
    private val favouriteDao: FavouriteDao
) {
    fun getAllBrands(): Flow<List<String>> = catalogDao.getAllBrands()

    fun searchBrands(query: String): Flow<List<String>> = catalogDao.searchBrands(query)

    fun getRemotesByBrand(brand: String): Flow<List<String>> = catalogDao.getBrandRemotes(brand)

    fun searchRemote(query: String): Flow<List<String>> = catalogDao.searchRemotes(query)

    fun getAllFavourites(): Flow<List<FavouriteRemoteEntity>> = favouriteDao.getAllFavourites()

    suspend fun getRemote(brand: String, name: String): CatalogRemoteEntity? = catalogDao.getRemote(brand, name)

    suspend fun getRemoteButtons(brand: String, name: String): List<CatalogButtonEntity> = catalogDao.getButtonsForRemote(brand, name)

    suspend fun addFavourite(brand: String, name: String, customName: String? = null) {
        favouriteDao.addFavourite(FavouriteRemoteEntity(brand = brand, name = name, customName = customName))
    }

    suspend fun removeFavourite(brand: String, name: String) {
        favouriteDao.removeFavourite(brand, name)
    }

    suspend fun updateFavouriteIcon(brand: String, name: String, icon: String?) {
        favouriteDao.updateIcon(brand, name, icon)
    }

    suspend fun updateFavouriteCustomName(brand: String, name: String, customName: String?) {
        favouriteDao.renameFavourite(brand, name, customName)
    }

    fun isFavourite(brand: String, name: String): Flow<Boolean> = favouriteDao.isFavourite(brand, name)

    suspend fun toggleFavourite(brand: String, name: String): Boolean {
        val exists = favouriteDao.isFavouriteSync(brand, name)
        return if (exists) {
            favouriteDao.removeFavourite(brand, name)
            false
        } else {
            favouriteDao.addFavourite(FavouriteRemoteEntity(brand = brand, name = name))
            true
        }
    }
}
