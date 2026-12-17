package com.example.data.repository

import com.example.data.local.ChoinkaDao
import com.example.data.local.toDomain
import com.example.data.local.toEntity
import com.example.model.BuiltInOrnamentType
import com.example.model.CustomOrnament
import com.example.model.LightPalette
import com.example.model.LightStrand
import com.example.model.NormalizedPoint
import com.example.model.PlacedOrnament
import com.example.model.TreeDesign
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.io.File

class ChoinkaRepository(private val dao: ChoinkaDao) {

    fun observeTrees(): Flow<List<TreeDesign>> =
        dao.observeTrees().map { list -> list.map { it.toDomain() } }

    fun observeTree(treeId: Long): Flow<TreeDesign?> =
        dao.observeTree(treeId).map { it?.toDomain() }

    fun observeOrnamentsForTree(treeId: Long): Flow<List<PlacedOrnament>> =
        dao.observeOrnamentsForTree(treeId).map { list -> list.map { it.toDomain() } }

    fun observeLightStrandsForTree(treeId: Long): Flow<List<LightStrand>> =
        dao.observeLightStrandsForTree(treeId).map { list -> list.map { it.toDomain() } }

    fun observeCustomOrnaments(): Flow<List<CustomOrnament>> =
        dao.observeCustomOrnaments().map { list -> list.map { it.toDomain() } }

    suspend fun ensureDefaultTreeExists(): Long {
        if (dao.getTreeCount() > 0) return -1L
        val treeId = dao.insertTree(TreeDesign(name = "Świąteczna Choinka").toEntity())
        // Seed one gentle warm garland and a few starter ornaments so first impression shines
        val starterGarland = buildAutoGarlandPoints()
        dao.insertLightStrand(
            LightStrand(
                treeId = treeId,
                points = starterGarland,
                palette = LightPalette.WARM_GOLD,
                bulbSize = 1f,
                hasTinsel = false
            ).toEntity()
        )
        val starterOrnaments = listOf(
            PlacedOrnament(treeId = treeId, builtInType = BuiltInOrnamentType.BAUBLE_RED, normX = 0.45f, normY = 0.34f),
            PlacedOrnament(treeId = treeId, builtInType = BuiltInOrnamentType.BAUBLE_GOLD, normX = 0.56f, normY = 0.44f),
            PlacedOrnament(treeId = treeId, builtInType = BuiltInOrnamentType.GINGERBREAD, normX = 0.41f, normY = 0.56f),
            PlacedOrnament(treeId = treeId, builtInType = BuiltInOrnamentType.BAUBLE_RED, normX = 0.61f, normY = 0.66f),
            PlacedOrnament(treeId = treeId, builtInType = BuiltInOrnamentType.BELL, normX = 0.37f, normY = 0.74f),
            PlacedOrnament(treeId = treeId, builtInType = BuiltInOrnamentType.CANDY_CANE, normX = 0.52f, normY = 0.77f)
        )
        starterOrnaments.forEach { dao.insertPlacedOrnament(it.toEntity()) }
        return treeId
    }

    suspend fun createNewTree(name: String): Long {
        val treeId = dao.insertTree(TreeDesign(name = name).toEntity())
        return treeId
    }

    suspend fun updateTree(tree: TreeDesign) {
        dao.updateTree(tree.copy(updatedAt = System.currentTimeMillis()).toEntity())
    }

    suspend fun deleteTree(treeId: Long) {
        dao.deleteTree(treeId)
    }

    suspend fun addPlacedOrnament(ornament: PlacedOrnament): Long {
        return dao.insertPlacedOrnament(ornament.toEntity())
    }

    suspend fun updatePlacedOrnament(ornament: PlacedOrnament) {
        dao.updatePlacedOrnament(ornament.toEntity())
    }

    suspend fun deletePlacedOrnament(id: Long) {
        dao.deletePlacedOrnament(id)
    }

    suspend fun clearTreeDecorations(treeId: Long) {
        dao.clearOrnamentsForTree(treeId)
        dao.clearLightStrandsForTree(treeId)
    }

    suspend fun addLightStrand(strand: LightStrand): Long {
        return dao.insertLightStrand(strand.toEntity())
    }

    suspend fun deleteLightStrand(id: Long) {
        dao.deleteLightStrand(id)
    }

    suspend fun clearLightStrands(treeId: Long) {
        dao.clearLightStrandsForTree(treeId)
    }

    suspend fun saveCustomOrnament(ornament: CustomOrnament): Long {
        return dao.insertCustomOrnament(ornament.toEntity())
    }

    suspend fun deleteCustomOrnament(ornament: CustomOrnament) {
        dao.deletePlacedByCustomId(ornament.id)
        dao.deleteCustomOrnament(ornament.id)
        runCatching { File(ornament.imagePath).delete() }
    }

    fun observePurchasedProductIds(): Flow<Set<String>> =
        dao.observePurchasedProductIds().map { it.toSet() }

    suspend fun recordPurchase(productId: String, purchaseToken: String) {
        dao.insertPurchasedProduct(
            com.example.data.local.PurchasedProductEntity(
                productId = productId,
                purchaseToken = purchaseToken,
                purchasedAt = System.currentTimeMillis()
            )
        )
    }

    companion object {
        fun buildAutoGarlandPoints(): List<NormalizedPoint> {
            // Sweeping 4-tier S-curve draping down the pine silhouette (normalized 0..1)
            val points = mutableListOf<NormalizedPoint>()
            val tiers = listOf(
                0.24f to 0.32f,
                0.37f to 0.47f,
                0.52f to 0.63f,
                0.68f to 0.79f
            )
            tiers.forEachIndexed { idx, (yStart, yEnd) ->
                val steps = 8
                val leftToRight = idx % 2 == 0
                for (i in 0..steps) {
                    val t = i.toFloat() / steps
                    val sag = kotlin.math.sin(t * Math.PI).toFloat() * 0.028f
                    val y = (yStart + t * (yEnd - yStart) + sag).coerceIn(0.15f, 0.82f)
                    val halfWidth = com.example.ui.canvas.TreeGeometry.halfWidthAtY(y) * 0.90f
                    val x = if (leftToRight) {
                        0.5f - halfWidth + t * (2f * halfWidth)
                    } else {
                        0.5f + halfWidth - t * (2f * halfWidth)
                    }
                    points.add(NormalizedPoint(x.coerceIn(0.08f, 0.92f), y))
                }
            }
            return points
        }
    }
}
