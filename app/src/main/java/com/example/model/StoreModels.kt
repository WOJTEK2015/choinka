package com.example.model

import androidx.compose.ui.graphics.Color

object StoreProductIds {
    const val PACK_ROYAL_ORNAMENTS = "pack_royal_ornaments"
    const val PACK_ARCTIC_LIGHTS = "pack_arctic_lights"
    const val PACK_WINTER_PALACE = "pack_winter_palace"
    const val REMOVE_ADS = "remove_ads"
    const val BUNDLE_CHRISTMAS_VIP = "bundle_christmas_vip"
}

data class StoreProduct(
    val productId: String,
    val title: String,
    val subtitle: String,
    val features: List<String>,
    val fallbackPricePln: String,
    val accentColor: Color,
    val badgeText: String? = null
)

object StoreCatalog {
    val products: List<StoreProduct> = listOf(
        StoreProduct(
            productId = StoreProductIds.BUNDLE_CHRISTMAS_VIP,
            title = "Pakiet Świąteczny VIP",
            subtitle = "Wszystkie dodatki + brak reklam",
            features = listOf(
                "Królewskie ozdoby (Korona, Sopel, Renifer, Fabergé)",
                "Światełka Zorza Polarna, Szampan i efekt Kaskady",
                "Błękitna jodła i królewski czubek",
                "Trwałe usunięcie wszystkich reklam"
            ),
            fallbackPricePln = "14,99 zł",
            accentColor = Color(0xFFF4C152),
            badgeText = "NAJLEPSZA OFERTA"
        ),
        StoreProduct(
            productId = StoreProductIds.PACK_ROYAL_ORNAMENTS,
            title = "Królewskie Ozdoby",
            subtitle = "4 ekskluzywne ozdoby kolekcjonerskie",
            features = listOf(
                "Złota Korona Królewska",
                "Kryształowy Sopel Lodu",
                "Złoty Renifer i Bombka Fabergé"
            ),
            fallbackPricePln = "7,99 zł",
            accentColor = Color(0xFFD63B49)
        ),
        StoreProduct(
            productId = StoreProductIds.PACK_ARCTIC_LIGHTS,
            title = "Zorza Polarna",
            subtitle = "Nowe palety lampek i animacja Kaskady",
            features = listOf(
                "Paleta Zorza Polarna i Szampański blask",
                "Animacja świetlna Kaskada iskier"
            ),
            fallbackPricePln = "4,99 zł",
            accentColor = Color(0xFF4EB8E5)
        ),
        StoreProduct(
            productId = StoreProductIds.PACK_WINTER_PALACE,
            title = "Zimowy Pałac",
            subtitle = "Błękitna jodła i królewska korona",
            features = listOf(
                "Gatunek drzewka: Błękitna jodła",
                "Czubek choinki: Królewska korona"
            ),
            fallbackPricePln = "6,99 zł",
            accentColor = Color(0xFF39A276)
        ),
        StoreProduct(
            productId = StoreProductIds.REMOVE_ADS,
            title = "Usuń Reklamy",
            subtitle = "Czyste studio dekorowania bez banerów",
            features = listOf(
                "Wyłącza wszystkie reklamy w całej aplikacji",
                "Jednorazowy zakup na stałe"
            ),
            fallbackPricePln = "9,99 zł",
            accentColor = Color(0xFFB56733)
        )
    )

    fun hasEntitlement(purchasedIds: Set<String>, requiredPackId: String?): Boolean {
        if (requiredPackId == null) return true
        return purchasedIds.contains(requiredPackId) ||
            purchasedIds.contains(StoreProductIds.BUNDLE_CHRISTMAS_VIP)
    }

    fun isProductOwned(purchasedIds: Set<String>, productId: String): Boolean {
        if (purchasedIds.contains(productId)) return true
        if (purchasedIds.contains(StoreProductIds.BUNDLE_CHRISTMAS_VIP)) return true
        if (productId == StoreProductIds.BUNDLE_CHRISTMAS_VIP) {
            return purchasedIds.containsAll(
                listOf(
                    StoreProductIds.PACK_ROYAL_ORNAMENTS,
                    StoreProductIds.PACK_ARCTIC_LIGHTS,
                    StoreProductIds.PACK_WINTER_PALACE,
                    StoreProductIds.REMOVE_ADS
                )
            )
        }
        return false
    }
}
