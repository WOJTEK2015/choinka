package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.RotateLeft
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Park
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.LightDrawMode
import com.example.model.StudioTab
import com.example.ui.canvas.TreeStage
import com.example.ui.components.RotatingAdBanner
import com.example.ui.components.StudioDock
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.ui.dialogs.CustomOrnamentPainterDialog
import com.example.ui.dialogs.PhotoOrnamentDialog
import com.example.ui.dialogs.StoreSheet
import com.example.ui.dialogs.TreesManagerSheet
import com.example.util.OrnamentBitmapHelper
import kotlinx.coroutines.launch

@Composable
fun ChoinkaScreen(
    viewModel: ChoinkaViewModel
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val treeGraphicsLayer = rememberGraphicsLayer()

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri ->
            if (uri != null) {
                viewModel.onPhotoPicked(uri)
            }
        }
    )

    LaunchedEffect(state.statusMessage) {
        val msg = state.statusMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusMessage()
        }
    }

    BackHandler(enabled = state.isShowcaseMode) {
        viewModel.toggleShowcaseMode(false)
    }

    val shareTreeCard: () -> Unit = {
        scope.launch {
            runCatching {
                val bitmap = treeGraphicsLayer.toImageBitmap().asAndroidBitmap()
                OrnamentBitmapHelper.shareBitmapAsCard(
                    context = context,
                    bitmap = bitmap,
                    chooserTitle = "Wyślij świąteczną choinkę"
                )
            }
        }
    }

    val density = LocalDensity.current
    var dockHeightDp by remember { mutableStateOf(250.dp) }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background
    ) { _ ->
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isWideScreen = maxWidth >= 720.dp

            if (isWideScreen && !state.isShowcaseMode) {
                Row(modifier = Modifier.fillMaxSize()) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    ) {
                        TreeStageWrapper(
                            state = state,
                            treeGraphicsLayer = treeGraphicsLayer,
                            viewModel = viewModel,
                            onShareCard = shareTreeCard
                        )
                    }
                    Surface(
                        modifier = Modifier
                            .width(380.dp)
                            .fillMaxHeight(),
                        color = MaterialTheme.colorScheme.surface
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .statusBarsPadding()
                                .navigationBarsPadding(),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            if (!state.adsRemoved) {
                                RotatingAdBanner(
                                    initialOffset = 3,
                                    modifier = Modifier.padding(12.dp),
                                    testTag = "wide_secondary_ad_banner"
                                )
                            } else {
                                Spacer(Modifier.size(1.dp))
                            }
                            StudioDock(
                                state = state,
                                onSelectTab = viewModel::selectTab,
                                onSelectOrnament = viewModel::selectOrnamentPalette,
                                onOpenCustomPainter = viewModel::openCustomPainter,
                                onPickPhotoOrnament = {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                onDeleteCustomOrnament = viewModel::deleteCustomOrnament,
                                onSetLightDrawMode = viewModel::setLightDrawMode,
                                onSelectLightPalette = viewModel::selectLightPalette,
                                onSetCustomLightColor = viewModel::setCustomLightColor,
                                onSetLightPattern = viewModel::setLightPattern,
                                onSetBulbSize = viewModel::setLightBulbSize,
                                onSetHasTinsel = viewModel::setLightHasTinsel,
                                onAddAutoGarland = viewModel::addAutoGarland,
                                onUndoLastLightStrand = viewModel::undoLastLightStrand,
                                onClearAllLights = viewModel::clearAllLights,
                                onSetTreeSpecies = viewModel::setTreeSpecies,
                                onSetTreeTopper = viewModel::setTreeTopper,
                                onSetBackdrop = viewModel::setSceneBackdrop,
                                onToggleSnow = viewModel::toggleSnow,
                                onToggleGifts = viewModel::toggleGifts
                            )
                        }
                    }
                }
            } else {
                Box(modifier = Modifier.fillMaxSize()) {
                    TreeStageWrapper(
                        state = state,
                        treeGraphicsLayer = treeGraphicsLayer,
                        viewModel = viewModel,
                        onShareCard = shareTreeCard,
                        bottomContentPadding = if (state.isShowcaseMode) 0.dp else dockHeightDp
                    )

                    AnimatedVisibility(
                        visible = !state.isShowcaseMode,
                        enter = slideInVertically { it } + fadeIn(),
                        exit = slideOutVertically { it } + fadeOut(),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .onSizeChanged { size ->
                                dockHeightDp = with(density) { size.height.toDp() }
                            }
                    ) {
                        StudioDock(
                            state = state,
                            onSelectTab = viewModel::selectTab,
                            onSelectOrnament = viewModel::selectOrnamentPalette,
                            onOpenCustomPainter = viewModel::openCustomPainter,
                            onPickPhotoOrnament = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            onDeleteCustomOrnament = viewModel::deleteCustomOrnament,
                            onSetLightDrawMode = viewModel::setLightDrawMode,
                            onSelectLightPalette = viewModel::selectLightPalette,
                            onSetCustomLightColor = viewModel::setCustomLightColor,
                            onSetLightPattern = viewModel::setLightPattern,
                            onSetBulbSize = viewModel::setLightBulbSize,
                            onSetHasTinsel = viewModel::setLightHasTinsel,
                            onAddAutoGarland = viewModel::addAutoGarland,
                            onUndoLastLightStrand = viewModel::undoLastLightStrand,
                            onClearAllLights = viewModel::clearAllLights,
                            onSetTreeSpecies = viewModel::setTreeSpecies,
                            onSetTreeTopper = viewModel::setTreeTopper,
                            onSetBackdrop = viewModel::setSceneBackdrop,
                            onToggleSnow = viewModel::toggleSnow,
                            onToggleGifts = viewModel::toggleGifts
                        )
                    }
                }
            }
        }
    }

    if (state.showCustomPainterDialog) {
        CustomOrnamentPainterDialog(
            adsRemoved = state.adsRemoved,
            onDismiss = viewModel::closeCustomPainter,
            onSave = { name, shape, frameColorArgb, bitmap ->
                viewModel.saveCustomOrnamentFromBitmap(name, shape, frameColorArgb, bitmap)
            }
        )
    }

    val pendingPhoto = state.pendingPhotoBitmap
    if (pendingPhoto != null) {
        PhotoOrnamentDialog(
            photoBitmap = pendingPhoto,
            adsRemoved = state.adsRemoved,
            onDismiss = viewModel::dismissPhotoCreator,
            onSave = { name, shape, frameColorArgb, bitmap ->
                viewModel.saveCustomOrnamentFromBitmap(name, shape, frameColorArgb, bitmap)
            }
        )
    }

    if (state.showTreesSheet) {
        TreesManagerSheet(
            trees = state.trees,
            activeTreeId = state.activeTree.id,
            adsRemoved = state.adsRemoved,
            onDismiss = { viewModel.setShowTreesSheet(false) },
            onSelectTree = viewModel::switchTree,
            onCreateTree = viewModel::createNewTree,
            onDeleteTree = viewModel::deleteTree
        )
    }

    if (state.showStoreSheet) {
        val activity = context as? android.app.Activity
        StoreSheet(
            purchasedProductIds = state.purchasedProductIds,
            livePricesPln = state.livePricesPln,
            isBillingConnected = state.isBillingConnected,
            highlightedProductId = state.highlightedStoreProductId,
            onDismiss = viewModel::closeStore,
            onBuyProduct = { product -> viewModel.buyProduct(activity, product) },
            onRestorePurchases = viewModel::restorePurchases
        )
    }
}

@Composable
private fun TreeStageWrapper(
    state: ChoinkaUiState,
    treeGraphicsLayer: androidx.compose.ui.graphics.layer.GraphicsLayer,
    viewModel: ChoinkaViewModel,
    onShareCard: () -> Unit,
    bottomContentPadding: androidx.compose.ui.unit.Dp = 0.dp
) {
    Box(modifier = Modifier.fillMaxSize()) {
        // Capturable Tree Stage
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawWithContent {
                    treeGraphicsLayer.record {
                        this@drawWithContent.drawContent()
                    }
                    drawLayer(treeGraphicsLayer)
                }
        ) {
            TreeStage(
                tree = state.activeTree,
                placedOrnaments = state.placedOrnaments,
                lightStrands = state.lightStrands,
                customOrnaments = state.customOrnaments,
                activeTab = state.activeTab,
                lightDrawMode = state.lightDrawMode,
                activeLightPalette = state.selectedLightPalette,
                customLightColorArgb = state.customLightColorArgb,
                activeBulbSize = state.lightBulbSize,
                activeHasTinsel = state.lightHasTinsel,
                selectedPlacedOrnamentId = state.selectedPlacedOrnamentId,
                isShowcaseMode = state.isShowcaseMode,
                onTapTreePlaceOrnament = viewModel::placeOrnamentAt,
                onSelectPlacedOrnament = viewModel::selectPlacedOrnament,
                onMovePlacedOrnament = viewModel::movePlacedOrnament,
                onFinishDrawLightStrand = viewModel::addLightStrand,
                onTapAddSingleBulb = { x, y ->
                    viewModel.addLightStrand(listOf(com.example.model.NormalizedPoint(x, y)))
                },
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = bottomContentPadding)
            )
        }

        // Top Bar (Editing Mode)
        AnimatedVisibility(
            visible = !state.isShowcaseMode,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Tree Switcher Pill
                Surface(
                    onClick = { viewModel.setShowTreesSheet(true) },
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.86f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                    modifier = Modifier.testTag("tree_switcher_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Park,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = state.activeTree.name,
                            style = MaterialTheme.typography.titleSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.widthIn(max = 140.dp)
                        )
                        Icon(
                            imageVector = Icons.Default.ExpandMore,
                            contentDescription = "Zmień choinkę",
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                // Quick Action Cluster
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.86f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = viewModel::toggleLights,
                            modifier = Modifier.testTag("toggle_lights_button")
                        ) {
                            Icon(
                                imageVector = if (state.activeTree.lightsOn) {
                                    Icons.Filled.Lightbulb
                                } else {
                                    Icons.Outlined.Lightbulb
                                },
                                contentDescription = if (state.activeTree.lightsOn) {
                                    "Wyłącz lampki"
                                } else {
                                    "Włącz lampki"
                                },
                                tint = if (state.activeTree.lightsOn) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        }
                        IconButton(
                            onClick = viewModel::magicSprinkle,
                            modifier = Modifier.testTag("magic_sprinkle_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoFixHigh,
                                contentDescription = "Udekoruj automatycznie"
                            )
                        }
                        IconButton(
                            onClick = viewModel::clearCurrentTree,
                            modifier = Modifier.testTag("clear_tree_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.DeleteSweep,
                                contentDescription = "Wyczyść choinkę"
                            )
                        }
                        IconButton(
                            onClick = { viewModel.openStore() },
                            modifier = Modifier.testTag("open_store_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.ShoppingBag,
                                contentDescription = "Sklep PLN",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        IconButton(
                            onClick = { viewModel.toggleShowcaseMode(true) },
                            modifier = Modifier.testTag("showcase_mode_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Visibility,
                                contentDescription = "Tryb prezentacji"
                            )
                        }
                    }
                }
            }
        }

        // Floating Selected Ornament Controls OR Contextual Hint Pill
        AnimatedVisibility(
            visible = !state.isShowcaseMode,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = bottomContentPadding + 8.dp, start = 16.dp, end = 16.dp)
        ) {
            if (state.selectedPlacedOrnamentId != null) {
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                    tonalElevation = 8.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { viewModel.scaleSelectedOrnament(-0.15f) }) {
                            Icon(Icons.Default.ZoomOut, contentDescription = "Zmniejsz ozdobę")
                        }
                        IconButton(onClick = { viewModel.scaleSelectedOrnament(0.15f) }) {
                            Icon(Icons.Default.ZoomIn, contentDescription = "Powiększ ozdobę")
                        }
                        IconButton(onClick = { viewModel.rotateSelectedOrnament(-15f) }) {
                            Icon(Icons.AutoMirrored.Filled.RotateLeft, contentDescription = "Obróć ozdobę")
                        }
                        IconButton(onClick = viewModel::duplicateSelectedOrnament) {
                            Icon(Icons.Default.ContentCopy, contentDescription = "Duplikuj ozdobę")
                        }
                        IconButton(
                            onClick = viewModel::deleteSelectedOrnament,
                            modifier = Modifier.testTag("delete_selected_ornament_button")
                        ) {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = "Usuń ozdobę",
                                tint = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }
                }
            } else {
                val hintText = when (state.activeTab) {
                    StudioTab.Ornaments, StudioTab.Custom ->
                        "Dotknij choinki, aby powiesić ozdobę, lub ją przeciągnij"
                    StudioTab.Lights ->
                        if (state.lightDrawMode == LightDrawMode.DRAG_STRAND) {
                            "Przeciągnij palcem po gałązkach, aby rozwiesić lampki"
                        } else {
                            "Dotykaj choinki, aby przypiąć pojedyncze światełka"
                        }
                    StudioTab.TreeStyle ->
                        "Zmień gatunek drzewka, gwiazdę i zimową scenerię"
                }
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color.Black.copy(alpha = 0.56f)
                ) {
                    Text(
                        text = hintText,
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White.copy(alpha = 0.92f),
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                    )
                }
            }
        }

        // Showcase Mode Greeting & Share Overlay
        AnimatedVisibility(
            visible = state.isShowcaseMode,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Wesołych Świąt!",
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = state.activeTree.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White.copy(alpha = 0.88f)
                    )
                }

                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        onClick = { viewModel.toggleShowcaseMode(false) },
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Wróć do edycji", fontWeight = FontWeight.SemiBold)
                        }
                    }

                    Surface(
                        onClick = onShareCard,
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Udostępnij", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
