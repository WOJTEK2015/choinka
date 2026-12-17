package com.example.ui

import android.app.Activity
import android.app.Application
import android.graphics.Bitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.billing.BillingEvent
import com.example.billing.BillingManager
import com.example.data.local.ChoinkaDatabase
import com.example.data.repository.ChoinkaRepository
import com.example.model.BuiltInOrnamentType
import com.example.model.CustomOrnament
import com.example.model.CustomOrnamentShape
import com.example.model.LightDrawMode
import com.example.model.LightPalette
import com.example.model.LightPattern
import com.example.model.LightStrand
import com.example.model.NormalizedPoint
import com.example.model.OrnamentSelection
import com.example.model.PlacedOrnament
import com.example.model.SceneBackdrop
import com.example.model.StoreCatalog
import com.example.model.StoreProduct
import com.example.model.StoreProductIds
import com.example.model.StudioTab
import com.example.model.TreeDesign
import com.example.model.TreeSpecies
import com.example.model.TreeTopper
import com.example.util.OrnamentBitmapHelper
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

data class ChoinkaUiState(
    val trees: List<TreeDesign> = emptyList(),
    val activeTree: TreeDesign = TreeDesign(),
    val placedOrnaments: List<PlacedOrnament> = emptyList(),
    val lightStrands: List<LightStrand> = emptyList(),
    val customOrnaments: List<CustomOrnament> = emptyList(),
    val purchasedProductIds: Set<String> = emptySet(),
    val livePricesPln: Map<String, String> = emptyMap(),
    val isBillingConnected: Boolean = false,
    val adsRemoved: Boolean = false,
    val activeTab: StudioTab = StudioTab.Ornaments,
    val selectedOrnament: OrnamentSelection? = OrnamentSelection.BuiltIn(BuiltInOrnamentType.BAUBLE_RED),
    val selectedPlacedOrnamentId: Long? = null,
    val lightDrawMode: LightDrawMode = LightDrawMode.DRAG_STRAND,
    val selectedLightPalette: LightPalette = LightPalette.WARM_GOLD,
    val customLightColorArgb: Long = 0xFFFF70A6L,
    val lightBulbSize: Float = 1f,
    val lightHasTinsel: Boolean = false,
    val isShowcaseMode: Boolean = false,
    val showCustomPainterDialog: Boolean = false,
    val pendingPhotoBitmap: Bitmap? = null,
    val showTreesSheet: Boolean = false,
    val showStoreSheet: Boolean = false,
    val highlightedStoreProductId: String? = null,
    val statusMessage: String? = null
)

private data class StudioControlsState(
    val activeTab: StudioTab = StudioTab.Ornaments,
    val selectedOrnament: OrnamentSelection? = OrnamentSelection.BuiltIn(BuiltInOrnamentType.BAUBLE_RED),
    val selectedPlacedOrnamentId: Long? = null,
    val lightDrawMode: LightDrawMode = LightDrawMode.DRAG_STRAND,
    val selectedLightPalette: LightPalette = LightPalette.WARM_GOLD,
    val customLightColorArgb: Long = 0xFFFF70A6L,
    val lightBulbSize: Float = 1f,
    val lightHasTinsel: Boolean = false,
    val isShowcaseMode: Boolean = false,
    val showCustomPainterDialog: Boolean = false,
    val pendingPhotoBitmap: Bitmap? = null,
    val showTreesSheet: Boolean = false,
    val showStoreSheet: Boolean = false,
    val highlightedStoreProductId: String? = null,
    val statusMessage: String? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class ChoinkaViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = ChoinkaDatabase.getInstance(application).choinkaDao()
    private val repository = ChoinkaRepository(dao)
    private val billingManager = BillingManager(application)

    private val activeTreeIdFlow = MutableStateFlow<Long?>(null)
    private val controlsState = MutableStateFlow(StudioControlsState())

    private val allTreesFlow = repository.observeTrees()
    private val customOrnamentsFlow = repository.observeCustomOrnaments()
    private val purchasedIdsFlow = repository.observePurchasedProductIds()

    private val resolvedTreeIdFlow = combine(allTreesFlow, activeTreeIdFlow) { trees, requestedId ->
        when {
            requestedId != null && trees.any { it.id == requestedId } -> requestedId
            trees.isNotEmpty() -> trees.first().id
            else -> null
        }
    }

    private val activeTreeFlow = resolvedTreeIdFlow.flatMapLatest { id ->
        if (id == null) flowOf(null) else repository.observeTree(id)
    }

    private val placedOrnamentsFlow = resolvedTreeIdFlow.flatMapLatest { id ->
        if (id == null) flowOf(emptyList()) else repository.observeOrnamentsForTree(id)
    }

    private val lightStrandsFlow = resolvedTreeIdFlow.flatMapLatest { id ->
        if (id == null) flowOf(emptyList()) else repository.observeLightStrandsForTree(id)
    }

    private val storeStateFlow = combine(
        purchasedIdsFlow,
        billingManager.productDetails,
        billingManager.isBillingConnected
    ) { purchased, detailsMap, connected ->
        val prices = detailsMap.mapValues { (_, details) ->
            details.oneTimePurchaseOfferDetails?.formattedPrice ?: ""
        }.filterValues { it.isNotBlank() }
        Triple(purchased, prices, connected)
    }

    val uiState: StateFlow<ChoinkaUiState> = combine(
        allTreesFlow,
        activeTreeFlow,
        placedOrnamentsFlow,
        lightStrandsFlow,
        customOrnamentsFlow,
        storeStateFlow,
        controlsState
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val trees = values[0] as List<TreeDesign>
        val activeTree = (values[1] as TreeDesign?) ?: TreeDesign()
        @Suppress("UNCHECKED_CAST")
        val placed = values[2] as List<PlacedOrnament>
        @Suppress("UNCHECKED_CAST")
        val strands = values[3] as List<LightStrand>
        @Suppress("UNCHECKED_CAST")
        val customs = values[4] as List<CustomOrnament>
        @Suppress("UNCHECKED_CAST")
        val storeTriple = values[5] as Triple<Set<String>, Map<String, String>, Boolean>
        val controls = values[6] as StudioControlsState

        val purchasedIds = storeTriple.first
        val adsRemoved = StoreCatalog.hasEntitlement(purchasedIds, StoreProductIds.REMOVE_ADS)

        val validSelectedPlaced = controls.selectedPlacedOrnamentId?.takeIf { selId ->
            placed.any { it.id == selId }
        }

        ChoinkaUiState(
            trees = trees,
            activeTree = activeTree,
            placedOrnaments = placed,
            lightStrands = strands,
            customOrnaments = customs,
            purchasedProductIds = purchasedIds,
            livePricesPln = storeTriple.second,
            isBillingConnected = storeTriple.third,
            adsRemoved = adsRemoved,
            activeTab = controls.activeTab,
            selectedOrnament = controls.selectedOrnament,
            selectedPlacedOrnamentId = validSelectedPlaced,
            lightDrawMode = controls.lightDrawMode,
            selectedLightPalette = controls.selectedLightPalette,
            customLightColorArgb = controls.customLightColorArgb,
            lightBulbSize = controls.lightBulbSize,
            lightHasTinsel = controls.lightHasTinsel,
            isShowcaseMode = controls.isShowcaseMode,
            showCustomPainterDialog = controls.showCustomPainterDialog,
            pendingPhotoBitmap = controls.pendingPhotoBitmap,
            showTreesSheet = controls.showTreesSheet,
            showStoreSheet = controls.showStoreSheet,
            highlightedStoreProductId = controls.highlightedStoreProductId,
            statusMessage = controls.statusMessage
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ChoinkaUiState()
    )

    init {
        viewModelScope.launch {
            val seededId = repository.ensureDefaultTreeExists()
            if (seededId > 0L) {
                activeTreeIdFlow.value = seededId
            }
        }
        viewModelScope.launch {
            billingManager.events.collect { event ->
                when (event) {
                    is BillingEvent.PurchaseVerified -> {
                        repository.recordPurchase(event.productId, event.purchaseToken)
                        val title = StoreCatalog.products.firstOrNull { it.productId == event.productId }?.title
                            ?: "Pakiet"
                        controlsState.update {
                            it.copy(statusMessage = "Odblokowano: $title")
                        }
                    }
                    is BillingEvent.PurchasePending -> {
                        controlsState.update {
                            it.copy(statusMessage = "Płatność oczekuje na zaksięgowanie w Google Play")
                        }
                    }
                    is BillingEvent.Message -> {
                        controlsState.update { it.copy(statusMessage = event.text) }
                    }
                }
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        billingManager.destroy()
    }

    fun selectTab(tab: StudioTab) {
        controlsState.update {
            it.copy(
                activeTab = tab,
                selectedPlacedOrnamentId = null
            )
        }
    }

    fun selectOrnamentPalette(selection: OrnamentSelection) {
        if (selection is OrnamentSelection.BuiltIn) {
            val required = selection.type.requiredPackId
            if (!StoreCatalog.hasEntitlement(uiState.value.purchasedProductIds, required)) {
                openStore(required)
                return
            }
        }
        controlsState.update {
            it.copy(
                selectedOrnament = selection,
                selectedPlacedOrnamentId = null
            )
        }
    }

    fun selectPlacedOrnament(id: Long?) {
        controlsState.update { it.copy(selectedPlacedOrnamentId = id) }
    }

    fun placeOrnamentAt(normX: Float, normY: Float) {
        val state = uiState.value
        val treeId = state.activeTree.id
        if (treeId == 0L) return
        val selection = state.selectedOrnament ?: return

        viewModelScope.launch {
            val newOrnament = when (selection) {
                is OrnamentSelection.BuiltIn -> PlacedOrnament(
                    treeId = treeId,
                    builtInType = selection.type,
                    normX = normX,
                    normY = normY,
                    scale = 1f,
                    rotationDeg = (Random.nextFloat() - 0.5f) * 10f
                )
                is OrnamentSelection.Custom -> PlacedOrnament(
                    treeId = treeId,
                    customOrnamentId = selection.ornament.id,
                    normX = normX,
                    normY = normY,
                    scale = 1.05f,
                    rotationDeg = 0f
                )
            }
            val newId = repository.addPlacedOrnament(newOrnament)
            controlsState.update { it.copy(selectedPlacedOrnamentId = newId) }
        }
    }

    fun movePlacedOrnament(id: Long, normX: Float, normY: Float) {
        val existing = uiState.value.placedOrnaments.firstOrNull { it.id == id } ?: return
        viewModelScope.launch {
            repository.updatePlacedOrnament(existing.copy(normX = normX, normY = normY))
        }
    }

    fun scaleSelectedOrnament(delta: Float) {
        val selectedId = uiState.value.selectedPlacedOrnamentId ?: return
        val existing = uiState.value.placedOrnaments.firstOrNull { it.id == selectedId } ?: return
        val nextScale = (existing.scale + delta).coerceIn(0.6f, 1.8f)
        viewModelScope.launch {
            repository.updatePlacedOrnament(existing.copy(scale = nextScale))
        }
    }

    fun rotateSelectedOrnament(deltaDeg: Float) {
        val selectedId = uiState.value.selectedPlacedOrnamentId ?: return
        val existing = uiState.value.placedOrnaments.firstOrNull { it.id == selectedId } ?: return
        val nextRot = ((existing.rotationDeg + deltaDeg + 180f) % 360f) - 180f
        viewModelScope.launch {
            repository.updatePlacedOrnament(existing.copy(rotationDeg = nextRot))
        }
    }

    fun duplicateSelectedOrnament() {
        val selectedId = uiState.value.selectedPlacedOrnamentId ?: return
        val existing = uiState.value.placedOrnaments.firstOrNull { it.id == selectedId } ?: return
        viewModelScope.launch {
            val copy = existing.copy(
                id = 0L,
                normX = (existing.normX + 0.06f).coerceIn(0.15f, 0.85f),
                normY = (existing.normY + 0.04f).coerceIn(0.16f, 0.82f)
            )
            val newId = repository.addPlacedOrnament(copy)
            controlsState.update { it.copy(selectedPlacedOrnamentId = newId) }
        }
    }

    fun deleteSelectedOrnament() {
        val selectedId = uiState.value.selectedPlacedOrnamentId ?: return
        viewModelScope.launch {
            repository.deletePlacedOrnament(selectedId)
            controlsState.update { it.copy(selectedPlacedOrnamentId = null) }
        }
    }

    fun setLightDrawMode(mode: LightDrawMode) {
        controlsState.update { it.copy(lightDrawMode = mode) }
    }

    fun selectLightPalette(palette: LightPalette) {
        if (!StoreCatalog.hasEntitlement(uiState.value.purchasedProductIds, palette.requiredPackId)) {
            openStore(palette.requiredPackId)
            return
        }
        controlsState.update { it.copy(selectedLightPalette = palette) }
    }

    fun setCustomLightColor(argb: Long) {
        controlsState.update {
            it.copy(
                selectedLightPalette = LightPalette.CUSTOM,
                customLightColorArgb = argb
            )
        }
    }

    fun setLightBulbSize(size: Float) {
        controlsState.update { it.copy(lightBulbSize = size.coerceIn(0.7f, 1.5f)) }
    }

    fun setLightHasTinsel(hasTinsel: Boolean) {
        controlsState.update { it.copy(lightHasTinsel = hasTinsel) }
    }

    fun addLightStrand(points: List<NormalizedPoint>) {
        val state = uiState.value
        val treeId = state.activeTree.id
        if (treeId == 0L || points.isEmpty()) return
        viewModelScope.launch {
            repository.addLightStrand(
                LightStrand(
                    treeId = treeId,
                    points = points,
                    palette = state.selectedLightPalette,
                    customColorArgb = state.customLightColorArgb,
                    bulbSize = state.lightBulbSize,
                    hasTinsel = state.lightHasTinsel
                )
            )
            if (!state.activeTree.lightsOn) {
                repository.updateTree(state.activeTree.copy(lightsOn = true))
            }
        }
    }

    fun addAutoGarland() {
        val state = uiState.value
        val treeId = state.activeTree.id
        if (treeId == 0L) return
        viewModelScope.launch {
            repository.addLightStrand(
                LightStrand(
                    treeId = treeId,
                    points = ChoinkaRepository.buildAutoGarlandPoints(),
                    palette = state.selectedLightPalette,
                    customColorArgb = state.customLightColorArgb,
                    bulbSize = state.lightBulbSize,
                    hasTinsel = state.lightHasTinsel
                )
            )
            if (!state.activeTree.lightsOn) {
                repository.updateTree(state.activeTree.copy(lightsOn = true))
            }
        }
    }

    fun undoLastLightStrand() {
        val last = uiState.value.lightStrands.lastOrNull() ?: return
        viewModelScope.launch {
            repository.deleteLightStrand(last.id)
        }
    }

    fun clearAllLights() {
        val treeId = uiState.value.activeTree.id
        if (treeId == 0L) return
        viewModelScope.launch {
            repository.clearLightStrands(treeId)
        }
    }

    fun toggleLights() {
        val tree = uiState.value.activeTree
        if (tree.id == 0L) return
        viewModelScope.launch {
            repository.updateTree(tree.copy(lightsOn = !tree.lightsOn))
        }
    }

    fun setLightPattern(pattern: LightPattern) {
        if (!StoreCatalog.hasEntitlement(uiState.value.purchasedProductIds, pattern.requiredPackId)) {
            openStore(pattern.requiredPackId)
            return
        }
        val tree = uiState.value.activeTree
        if (tree.id == 0L) return
        viewModelScope.launch {
            repository.updateTree(tree.copy(lightPattern = pattern, lightsOn = true))
        }
    }

    fun setTreeSpecies(species: TreeSpecies) {
        if (!StoreCatalog.hasEntitlement(uiState.value.purchasedProductIds, species.requiredPackId)) {
            openStore(species.requiredPackId)
            return
        }
        val tree = uiState.value.activeTree
        if (tree.id == 0L) return
        viewModelScope.launch {
            repository.updateTree(tree.copy(species = species))
        }
    }

    fun setTreeTopper(topper: TreeTopper) {
        if (!StoreCatalog.hasEntitlement(uiState.value.purchasedProductIds, topper.requiredPackId)) {
            openStore(topper.requiredPackId)
            return
        }
        val tree = uiState.value.activeTree
        if (tree.id == 0L) return
        viewModelScope.launch {
            repository.updateTree(tree.copy(topper = topper))
        }
    }

    fun setSceneBackdrop(backdrop: SceneBackdrop) {
        val tree = uiState.value.activeTree
        if (tree.id == 0L) return
        viewModelScope.launch {
            repository.updateTree(tree.copy(backdrop = backdrop))
        }
    }

    fun toggleSnow() {
        val tree = uiState.value.activeTree
        if (tree.id == 0L) return
        viewModelScope.launch {
            repository.updateTree(tree.copy(snowEnabled = !tree.snowEnabled))
        }
    }

    fun toggleGifts() {
        val tree = uiState.value.activeTree
        if (tree.id == 0L) return
        viewModelScope.launch {
            repository.updateTree(tree.copy(giftsEnabled = !tree.giftsEnabled))
        }
    }

    fun magicSprinkle() {
        val state = uiState.value
        val treeId = state.activeTree.id
        if (treeId == 0L) return
        viewModelScope.launch {
            val unlockedBuiltIn = BuiltInOrnamentType.entries.filter {
                StoreCatalog.hasEntitlement(state.purchasedProductIds, it.requiredPackId)
            }
            val sampleSpots = listOf(
                0.50f to 0.25f,
                0.42f to 0.36f,
                0.58f to 0.38f,
                0.35f to 0.50f,
                0.51f to 0.49f,
                0.65f to 0.52f,
                0.28f to 0.65f,
                0.45f to 0.64f,
                0.61f to 0.67f,
                0.73f to 0.69f,
                0.23f to 0.78f,
                0.39f to 0.77f,
                0.57f to 0.79f,
                0.76f to 0.78f
            )
            sampleSpots.shuffled().take(7).forEach { (x, y) ->
                val jitterX = (x + (Random.nextFloat() - 0.5f) * 0.04f).coerceIn(0.18f, 0.82f)
                val jitterY = (y + (Random.nextFloat() - 0.5f) * 0.03f).coerceIn(0.18f, 0.81f)
                repository.addPlacedOrnament(
                    PlacedOrnament(
                        treeId = treeId,
                        builtInType = unlockedBuiltIn.random(),
                        normX = jitterX,
                        normY = jitterY,
                        scale = 0.88f + Random.nextFloat() * 0.26f,
                        rotationDeg = (Random.nextFloat() - 0.5f) * 14f
                    )
                )
            }
            if (state.lightStrands.isEmpty()) {
                repository.addLightStrand(
                    LightStrand(
                        treeId = treeId,
                        points = ChoinkaRepository.buildAutoGarlandPoints(),
                        palette = state.selectedLightPalette,
                        customColorArgb = state.customLightColorArgb,
                        bulbSize = state.lightBulbSize,
                        hasTinsel = true
                    )
                )
            }
        }
    }

    fun clearCurrentTree() {
        val treeId = uiState.value.activeTree.id
        if (treeId == 0L) return
        viewModelScope.launch {
            repository.clearTreeDecorations(treeId)
            controlsState.update { it.copy(selectedPlacedOrnamentId = null) }
        }
    }

    fun openCustomPainter() {
        controlsState.update { it.copy(showCustomPainterDialog = true) }
    }

    fun closeCustomPainter() {
        controlsState.update { it.copy(showCustomPainterDialog = false) }
    }

    fun onPhotoPicked(uri: android.net.Uri) {
        viewModelScope.launch {
            val bitmap = OrnamentBitmapHelper.copyPhotoUriToSquareBitmap(getApplication(), uri)
            if (bitmap != null) {
                controlsState.update { it.copy(pendingPhotoBitmap = bitmap) }
            } else {
                controlsState.update { it.copy(statusMessage = "Nie udało się wczytać wybranego zdjęcia") }
            }
        }
    }

    fun dismissPhotoCreator() {
        controlsState.update { it.copy(pendingPhotoBitmap = null) }
    }

    fun saveCustomOrnamentFromBitmap(
        name: String,
        shape: CustomOrnamentShape,
        frameColorArgb: Long,
        bitmap: Bitmap
    ) {
        viewModelScope.launch {
            val path = OrnamentBitmapHelper.saveCustomBitmapToFile(
                context = getApplication(),
                bitmap = bitmap,
                fileNamePrefix = "custom"
            )
            val cleanName = name.trim().ifEmpty { "Moja ozdoba" }
            val newId = repository.saveCustomOrnament(
                CustomOrnament(
                    name = cleanName,
                    shape = shape,
                    frameColorArgb = frameColorArgb,
                    imagePath = path
                )
            )
            val created = CustomOrnament(
                id = newId,
                name = cleanName,
                shape = shape,
                frameColorArgb = frameColorArgb,
                imagePath = path
            )
            controlsState.update {
                it.copy(
                    showCustomPainterDialog = false,
                    pendingPhotoBitmap = null,
                    activeTab = StudioTab.Custom,
                    selectedOrnament = OrnamentSelection.Custom(created),
                    statusMessage = "Dodano własną ozdobę: $cleanName"
                )
            }
        }
    }

    fun deleteCustomOrnament(ornament: CustomOrnament) {
        viewModelScope.launch {
            repository.deleteCustomOrnament(ornament)
            controlsState.update { state ->
                val resetSelection = if (
                    state.selectedOrnament is OrnamentSelection.Custom &&
                    state.selectedOrnament.ornament.id == ornament.id
                ) {
                    OrnamentSelection.BuiltIn(BuiltInOrnamentType.BAUBLE_RED)
                } else state.selectedOrnament
                state.copy(selectedOrnament = resetSelection)
            }
        }
    }

    fun toggleShowcaseMode(enabled: Boolean) {
        controlsState.update {
            it.copy(
                isShowcaseMode = enabled,
                selectedPlacedOrnamentId = null
            )
        }
    }

    fun setShowTreesSheet(show: Boolean) {
        controlsState.update { it.copy(showTreesSheet = show) }
    }

    fun switchTree(treeId: Long) {
        activeTreeIdFlow.value = treeId
        controlsState.update {
            it.copy(
                showTreesSheet = false,
                selectedPlacedOrnamentId = null
            )
        }
    }

    fun createNewTree(name: String) {
        viewModelScope.launch {
            val cleanName = name.trim().ifEmpty { "Nowa Choinka" }
            val newId = repository.createNewTree(cleanName)
            activeTreeIdFlow.value = newId
            controlsState.update {
                it.copy(
                    showTreesSheet = false,
                    selectedPlacedOrnamentId = null
                )
            }
        }
    }

    fun deleteTree(tree: TreeDesign) {
        if (uiState.value.trees.size <= 1) return
        viewModelScope.launch {
            repository.deleteTree(tree.id)
            if (uiState.value.activeTree.id == tree.id) {
                activeTreeIdFlow.value = null
            }
        }
    }

    fun openStore(highlightProductId: String? = null) {
        controlsState.update {
            it.copy(
                showStoreSheet = true,
                highlightedStoreProductId = highlightProductId
            )
        }
    }

    fun closeStore() {
        controlsState.update {
            it.copy(
                showStoreSheet = false,
                highlightedStoreProductId = null
            )
        }
    }

    fun buyProduct(activity: Activity?, product: StoreProduct) {
        if (activity != null && billingManager.hasPlayStoreProduct(product.productId)) {
            val launched = billingManager.launchPurchase(activity, product.productId)
            if (!launched) {
                controlsState.update {
                    it.copy(statusMessage = "Nie udało się uruchomić płatności Google Play")
                }
            }
        } else if (BuildConfig.DEBUG) {
            viewModelScope.launch {
                repository.recordPurchase(product.productId, "debug_preview_${System.currentTimeMillis()}")
                controlsState.update {
                    it.copy(
                        statusMessage = "Tryb testowy: odblokowano ${product.title} (${product.fallbackPricePln})"
                    )
                }
            }
        } else {
            controlsState.update {
                it.copy(statusMessage = "Sklep Google Play nie jest jeszcze dostępny dla tej aplikacji")
            }
        }
    }

    fun restorePurchases() {
        billingManager.restorePurchases()
        controlsState.update {
            it.copy(statusMessage = "Sprawdzono historię zakupów Google Play")
        }
    }

    fun clearStatusMessage() {
        controlsState.update { it.copy(statusMessage = null) }
    }
}
