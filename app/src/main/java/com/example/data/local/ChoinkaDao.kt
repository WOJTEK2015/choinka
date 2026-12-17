package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ChoinkaDao {
    @Query("SELECT * FROM trees ORDER BY updatedAt DESC")
    fun observeTrees(): Flow<List<TreeEntity>>

    @Query("SELECT * FROM trees WHERE id = :treeId")
    fun observeTree(treeId: Long): Flow<TreeEntity?>

    @Query("SELECT COUNT(*) FROM trees")
    suspend fun getTreeCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTree(tree: TreeEntity): Long

    @Update
    suspend fun updateTree(tree: TreeEntity)

    @Query("DELETE FROM trees WHERE id = :treeId")
    suspend fun deleteTree(treeId: Long)

    @Query("SELECT * FROM placed_ornaments WHERE treeId = :treeId ORDER BY id ASC")
    fun observeOrnamentsForTree(treeId: Long): Flow<List<PlacedOrnamentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlacedOrnament(ornament: PlacedOrnamentEntity): Long

    @Update
    suspend fun updatePlacedOrnament(ornament: PlacedOrnamentEntity)

    @Query("DELETE FROM placed_ornaments WHERE id = :id")
    suspend fun deletePlacedOrnament(id: Long)

    @Query("DELETE FROM placed_ornaments WHERE treeId = :treeId")
    suspend fun clearOrnamentsForTree(treeId: Long)

    @Query("DELETE FROM placed_ornaments WHERE customOrnamentId = :customOrnamentId")
    suspend fun deletePlacedByCustomId(customOrnamentId: Long)

    @Query("SELECT * FROM light_strands WHERE treeId = :treeId ORDER BY id ASC")
    fun observeLightStrandsForTree(treeId: Long): Flow<List<LightStrandEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLightStrand(strand: LightStrandEntity): Long

    @Query("DELETE FROM light_strands WHERE id = :id")
    suspend fun deleteLightStrand(id: Long)

    @Query("DELETE FROM light_strands WHERE treeId = :treeId")
    suspend fun clearLightStrandsForTree(treeId: Long)

    @Query("SELECT * FROM custom_ornaments ORDER BY createdAt DESC")
    fun observeCustomOrnaments(): Flow<List<CustomOrnamentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomOrnament(ornament: CustomOrnamentEntity): Long

    @Query("DELETE FROM custom_ornaments WHERE id = :id")
    suspend fun deleteCustomOrnament(id: Long)

    @Query("SELECT productId FROM purchased_products")
    fun observePurchasedProductIds(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPurchasedProduct(product: PurchasedProductEntity)
}
