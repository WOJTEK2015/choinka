package com.example.model

import androidx.compose.ui.graphics.Color

enum class SceneBackdrop(val label: String) {
    WINTER_NIGHT("Zimowa noc"),
    FIRESIDE("Przy kominku"),
    FROSTY_DAWN("Mroźny świt")
}

enum class TreeSpecies(
    val label: String,
    val darkFoliage: Color,
    val midFoliage: Color,
    val highlightFoliage: Color,
    val requiredPackId: String? = null
) {
    CLASSIC_SPRUCE(
        label = "Świerk",
        darkFoliage = Color(0xFF0B3B24),
        midFoliage = Color(0xFF155E3A),
        highlightFoliage = Color(0xFF258052)
    ),
    SNOWY_FIR(
        label = "Jodła",
        darkFoliage = Color(0xFF113E36),
        midFoliage = Color(0xFF1F6357),
        highlightFoliage = Color(0xFF3E8C7D)
    ),
    SILVER_PINE(
        label = "Srebrzysta",
        darkFoliage = Color(0xFF1B3A4B),
        midFoliage = Color(0xFF2B5B70),
        highlightFoliage = Color(0xFF568EA6)
    ),
    GOLDEN_CYPRESS(
        label = "Złocista",
        darkFoliage = Color(0xFF1F421D),
        midFoliage = Color(0xFF356A2B),
        highlightFoliage = Color(0xFF5B9341)
    ),
    FROSTED_BLUE(
        label = "Błękitna jodła",
        darkFoliage = Color(0xFF16324F),
        midFoliage = Color(0xFF245780),
        highlightFoliage = Color(0xFF66B2D8),
        requiredPackId = StoreProductIds.PACK_WINTER_PALACE
    )
}

enum class TreeTopper(val label: String, val requiredPackId: String? = null) {
    GOLD_STAR("Gwiazda"),
    CRYSTAL_SNOWFLAKE("Śnieżynka"),
    ANGEL("Aniołek"),
    RED_BOW("Kokarda"),
    ROYAL_CROWN("Korona", requiredPackId = StoreProductIds.PACK_WINTER_PALACE),
    NONE("Brak")
}

enum class LightPattern(val label: String, val requiredPackId: String? = null) {
    TWINKLE("Migotanie"),
    WAVE("Fala"),
    CHASE("Gonitwa"),
    BREATHE("Puls"),
    STEADY("Stałe"),
    SPARKLE_CASCADE("Kaskada", requiredPackId = StoreProductIds.PACK_ARCTIC_LIGHTS)
}

enum class LightPalette(
    val label: String,
    val colors: List<Color>,
    val requiredPackId: String? = null
) {
    WARM_GOLD(
        label = "Ciepła biel",
        colors = listOf(Color(0xFFFFE59E), Color(0xFFFFC95C), Color(0xFFFFF2CC))
    ),
    CLASSIC_MULTI(
        label = "Kolorowe",
        colors = listOf(
            Color(0xFFFF4D5A),
            Color(0xFFFFC83D),
            Color(0xFF36D986),
            Color(0xFF42A5FF),
            Color(0xFFC26BFF)
        )
    ),
    CRIMSON_GOLD(
        label = "Czerwień i złoto",
        colors = listOf(Color(0xFFE53948), Color(0xFFFFD05B), Color(0xFFFFF0C2))
    ),
    ICE_BLUE(
        label = "Lodowy błękit",
        colors = listOf(Color(0xFF7BE0FF), Color(0xFFE2F8FF), Color(0xFF589CFF))
    ),
    CANDY_PASTEL(
        label = "Pastelowe",
        colors = listOf(Color(0xFFFF9EBB), Color(0xFFA7F3D0), Color(0xFFFDE68A), Color(0xFFC4B5FD))
    ),
    AURORA(
        label = "Zorza Polarna",
        colors = listOf(Color(0xFF38F2AF), Color(0xFF3ED8FF), Color(0xFFB56BFF)),
        requiredPackId = StoreProductIds.PACK_ARCTIC_LIGHTS
    ),
    CHAMPAGNE(
        label = "Szampańskie",
        colors = listOf(Color(0xFFFFF8E8), Color(0xFFF7D58B), Color(0xFFE3B15B)),
        requiredPackId = StoreProductIds.PACK_ARCTIC_LIGHTS
    ),
    CUSTOM(
        label = "Własny kolor",
        colors = listOf(Color(0xFFFFB74D))
    )
}

enum class BuiltInOrnamentType(val label: String, val requiredPackId: String? = null) {
    BAUBLE_RED("Czerwona"),
    BAUBLE_GOLD("Złota"),
    BAUBLE_EMERALD("Szmaragd"),
    BAUBLE_ICE("Lodowa"),
    BAUBLE_ROSE("Różowa"),
    GINGERBREAD("Pierniczek"),
    CANDY_CANE("Laska"),
    BELL("Dzwonek"),
    SNOWFLAKE("Śnieżynka"),
    PINECONE("Szyszka"),
    HEART("Serce"),
    BOW("Kokardka"),
    ROYAL_CROWN("Korona", requiredPackId = StoreProductIds.PACK_ROYAL_ORNAMENTS),
    CRYSTAL_ICICLE("Sopel", requiredPackId = StoreProductIds.PACK_ROYAL_ORNAMENTS),
    GOLDEN_REINDEER("Renifer", requiredPackId = StoreProductIds.PACK_ROYAL_ORNAMENTS),
    FABERGE_EGG("Fabergé", requiredPackId = StoreProductIds.PACK_ROYAL_ORNAMENTS)
}

enum class CustomOrnamentShape(val label: String) {
    CIRCLE("Bombka"),
    STAR("Gwiazdka"),
    HEART("Serce"),
    BELL("Dzwonek"),
    DIAMOND("Kryształ")
}

data class NormalizedPoint(
    val x: Float,
    val y: Float
)

data class CustomOrnament(
    val id: Long = 0L,
    val name: String,
    val shape: CustomOrnamentShape,
    val frameColorArgb: Long,
    val imagePath: String,
    val createdAt: Long = System.currentTimeMillis()
)

data class PlacedOrnament(
    val id: Long = 0L,
    val treeId: Long,
    val builtInType: BuiltInOrnamentType? = null,
    val customOrnamentId: Long? = null,
    val normX: Float,
    val normY: Float,
    val scale: Float = 1f,
    val rotationDeg: Float = 0f
)

data class LightStrand(
    val id: Long = 0L,
    val treeId: Long,
    val points: List<NormalizedPoint>,
    val palette: LightPalette,
    val customColorArgb: Long = 0xFFFFD166L,
    val bulbSize: Float = 1f,
    val hasTinsel: Boolean = false
)

data class TreeDesign(
    val id: Long = 0L,
    val name: String = "Moja Choinka",
    val species: TreeSpecies = TreeSpecies.CLASSIC_SPRUCE,
    val topper: TreeTopper = TreeTopper.GOLD_STAR,
    val backdrop: SceneBackdrop = SceneBackdrop.WINTER_NIGHT,
    val lightsOn: Boolean = true,
    val lightPattern: LightPattern = LightPattern.TWINKLE,
    val snowEnabled: Boolean = true,
    val giftsEnabled: Boolean = true,
    val updatedAt: Long = System.currentTimeMillis()
)

sealed interface StudioTab {
    data object Ornaments : StudioTab
    data object Custom : StudioTab
    data object Lights : StudioTab
    data object TreeStyle : StudioTab
}

enum class LightDrawMode(val label: String) {
    DRAG_STRAND("Rysuj łańcuch"),
    TAP_BULBS("Pojedyncze lampki")
}

sealed interface OrnamentSelection {
    data class BuiltIn(val type: BuiltInOrnamentType) : OrnamentSelection
    data class Custom(val ornament: CustomOrnament) : OrnamentSelection
}
