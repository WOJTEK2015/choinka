package com.example.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.model.BuiltInOrnamentType
import com.example.model.CustomOrnament
import com.example.model.CustomOrnamentShape
import com.example.model.LightPalette
import com.example.model.LightPattern
import com.example.model.LightStrand
import com.example.model.NormalizedPoint
import com.example.model.PlacedOrnament
import com.example.model.SceneBackdrop
import com.example.model.TreeDesign
import com.example.model.TreeSpecies
import com.example.model.TreeTopper

@Entity(tableName = "trees")
data class TreeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val species: String,
    val topper: String,
    val backdrop: String,
    val lightsOn: Boolean,
    val lightPattern: String,
    val snowEnabled: Boolean,
    val giftsEnabled: Boolean,
    val updatedAt: Long
)

@Entity(
    tableName = "placed_ornaments",
    foreignKeys = [
        ForeignKey(
            entity = TreeEntity::class,
            parentColumns = ["id"],
            childColumns = ["treeId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("treeId")]
)
data class PlacedOrnamentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val treeId: Long,
    val builtInType: String?,
    val customOrnamentId: Long?,
    val normX: Float,
    val normY: Float,
    val scale: Float,
    val rotationDeg: Float
)

@Entity(
    tableName = "light_strands",
    foreignKeys = [
        ForeignKey(
            entity = TreeEntity::class,
            parentColumns = ["id"],
            childColumns = ["treeId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("treeId")]
)
data class LightStrandEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val treeId: Long,
    val pointsSerialized: String,
    val palette: String,
    val customColorArgb: Long,
    val bulbSize: Float,
    val hasTinsel: Boolean
)

@Entity(tableName = "custom_ornaments")
data class CustomOrnamentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val shape: String,
    val frameColorArgb: Long,
    val imagePath: String,
    val createdAt: Long
)

@Entity(tableName = "purchased_products")
data class PurchasedProductEntity(
    @PrimaryKey val productId: String,
    val purchaseToken: String,
    val purchasedAt: Long
)

fun TreeEntity.toDomain(): TreeDesign = TreeDesign(
    id = id,
    name = name,
    species = enumValueOrDefault(species, TreeSpecies.CLASSIC_SPRUCE),
    topper = enumValueOrDefault(topper, TreeTopper.GOLD_STAR),
    backdrop = enumValueOrDefault(backdrop, SceneBackdrop.WINTER_NIGHT),
    lightsOn = lightsOn,
    lightPattern = enumValueOrDefault(lightPattern, LightPattern.TWINKLE),
    snowEnabled = snowEnabled,
    giftsEnabled = giftsEnabled,
    updatedAt = updatedAt
)

fun TreeDesign.toEntity(): TreeEntity = TreeEntity(
    id = id,
    name = name,
    species = species.name,
    topper = topper.name,
    backdrop = backdrop.name,
    lightsOn = lightsOn,
    lightPattern = lightPattern.name,
    snowEnabled = snowEnabled,
    giftsEnabled = giftsEnabled,
    updatedAt = updatedAt
)

fun PlacedOrnamentEntity.toDomain(): PlacedOrnament = PlacedOrnament(
    id = id,
    treeId = treeId,
    builtInType = builtInType?.let { name ->
        BuiltInOrnamentType.entries.firstOrNull { it.name == name }
    },
    customOrnamentId = customOrnamentId,
    normX = normX,
    normY = normY,
    scale = scale,
    rotationDeg = rotationDeg
)

fun PlacedOrnament.toEntity(): PlacedOrnamentEntity = PlacedOrnamentEntity(
    id = id,
    treeId = treeId,
    builtInType = builtInType?.name,
    customOrnamentId = customOrnamentId,
    normX = normX,
    normY = normY,
    scale = scale,
    rotationDeg = rotationDeg
)

fun LightStrandEntity.toDomain(): LightStrand = LightStrand(
    id = id,
    treeId = treeId,
    points = deserializePoints(pointsSerialized),
    palette = enumValueOrDefault(palette, LightPalette.WARM_GOLD),
    customColorArgb = customColorArgb,
    bulbSize = bulbSize,
    hasTinsel = hasTinsel
)

fun LightStrand.toEntity(): LightStrandEntity = LightStrandEntity(
    id = id,
    treeId = treeId,
    pointsSerialized = serializePoints(points),
    palette = palette.name,
    customColorArgb = customColorArgb,
    bulbSize = bulbSize,
    hasTinsel = hasTinsel
)

fun CustomOrnamentEntity.toDomain(): CustomOrnament = CustomOrnament(
    id = id,
    name = name,
    shape = enumValueOrDefault(shape, CustomOrnamentShape.CIRCLE),
    frameColorArgb = frameColorArgb,
    imagePath = imagePath,
    createdAt = createdAt
)

fun CustomOrnament.toEntity(): CustomOrnamentEntity = CustomOrnamentEntity(
    id = id,
    name = name,
    shape = shape.name,
    frameColorArgb = frameColorArgb,
    imagePath = imagePath,
    createdAt = createdAt
)

private inline fun <reified T : Enum<T>> enumValueOrDefault(name: String, default: T): T {
    return enumValues<T>().firstOrNull { it.name == name } ?: default
}

fun serializePoints(points: List<NormalizedPoint>): String {
    return points.joinToString(";") { "${it.x},${it.y}" }
}

fun deserializePoints(raw: String): List<NormalizedPoint> {
    if (raw.isBlank()) return emptyList()
    return raw.split(";").mapNotNull { pair ->
        val parts = pair.split(",")
        if (parts.size == 2) {
            val x = parts[0].toFloatOrNull()
            val y = parts[1].toFloatOrNull()
            if (x != null && y != null) NormalizedPoint(x, y) else null
        } else null
    }
}
