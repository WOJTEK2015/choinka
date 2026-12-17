package com.example

import com.example.data.local.deserializePoints
import com.example.data.local.serializePoints
import com.example.data.repository.ChoinkaRepository
import com.example.model.NormalizedPoint
import com.example.model.StoreCatalog
import com.example.model.StoreProductIds
import com.example.ui.canvas.TreeGeometry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TreeLogicTest {

    @Test
    fun treeGeometry_insideAndOutsideChecks() {
        // Center trunk/middle of tree should be inside
        assertTrue(TreeGeometry.isInsideTree(0.5f, 0.5f))
        // Wide lower branch should be inside
        assertTrue(TreeGeometry.isInsideTree(0.25f, 0.78f))
        // Top corner outside tree silhouette should be outside
        assertFalse(TreeGeometry.isInsideTree(0.15f, 0.20f))
        // Below tree base should be outside
        assertFalse(TreeGeometry.isInsideTree(0.5f, 0.92f))
    }

    @Test
    fun treeGeometry_clampKeepsPointOnBranches() {
        val clamped = TreeGeometry.clampToTree(0.05f, 0.22f)
        assertTrue(TreeGeometry.isInsideTree(clamped.x, clamped.y))
    }

    @Test
    fun pointsSerialization_roundTrip() {
        val original = listOf(
            NormalizedPoint(0.25f, 0.4f),
            NormalizedPoint(0.5f, 0.52f),
            NormalizedPoint(0.75f, 0.65f)
        )
        val encoded = serializePoints(original)
        val decoded = deserializePoints(encoded)
        assertEquals(original, decoded)
    }

    @Test
    fun autoGarland_pointsStayWithinTreeBounds() {
        val garland = ChoinkaRepository.buildAutoGarlandPoints()
        assertTrue(garland.size > 20)
        garland.forEach { pt ->
            assertTrue("Garland point $pt should be on tree", TreeGeometry.isInsideTree(pt.x, pt.y, margin = 0.05f))
        }
    }

    @Test
    fun storeCatalog_entitlementAndVipBundleChecks() {
        assertTrue(StoreCatalog.hasEntitlement(emptySet(), null))
        assertFalse(StoreCatalog.hasEntitlement(emptySet(), StoreProductIds.PACK_ROYAL_ORNAMENTS))

        val singlePack = setOf(StoreProductIds.PACK_ROYAL_ORNAMENTS)
        assertTrue(StoreCatalog.hasEntitlement(singlePack, StoreProductIds.PACK_ROYAL_ORNAMENTS))
        assertFalse(StoreCatalog.hasEntitlement(singlePack, StoreProductIds.REMOVE_ADS))

        val vipOnly = setOf(StoreProductIds.BUNDLE_CHRISTMAS_VIP)
        assertTrue(StoreCatalog.hasEntitlement(vipOnly, StoreProductIds.PACK_ROYAL_ORNAMENTS))
        assertTrue(StoreCatalog.hasEntitlement(vipOnly, StoreProductIds.PACK_ARCTIC_LIGHTS))
        assertTrue(StoreCatalog.hasEntitlement(vipOnly, StoreProductIds.PACK_WINTER_PALACE))
        assertTrue(StoreCatalog.hasEntitlement(vipOnly, StoreProductIds.REMOVE_ADS))
    }
}
