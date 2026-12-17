package com.example.billing

import android.app.Activity
import android.content.Context
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import com.example.model.StoreCatalog
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.math.min

sealed interface BillingEvent {
    data class PurchaseVerified(val productId: String, val purchaseToken: String) : BillingEvent
    data class PurchasePending(val productId: String) : BillingEvent
    data class Message(val text: String) : BillingEvent
}

class BillingManager(context: Context) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val _productDetails = MutableStateFlow<Map<String, ProductDetails>>(emptyMap())
    val productDetails: StateFlow<Map<String, ProductDetails>> = _productDetails.asStateFlow()

    private val _isBillingConnected = MutableStateFlow(false)
    val isBillingConnected: StateFlow<Boolean> = _isBillingConnected.asStateFlow()

    private val _events = MutableSharedFlow<BillingEvent>(extraBufferCapacity = 16)
    val events: SharedFlow<BillingEvent> = _events.asSharedFlow()

    private var retryAttempts = 0

    private val purchasesUpdatedListener = PurchasesUpdatedListener { billingResult, purchases ->
        when (billingResult.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                purchases?.forEach { handlePurchase(it) }
            }
            BillingClient.BillingResponseCode.USER_CANCELED -> {
                scope.launch { _events.emit(BillingEvent.Message("Zakup anulowany")) }
            }
            BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED -> {
                restorePurchases()
            }
            else -> {
                scope.launch {
                    _events.emit(BillingEvent.Message("Błąd płatności Google Play (${billingResult.responseCode})"))
                }
            }
        }
    }

    private val billingClient: BillingClient = BillingClient.newBuilder(context.applicationContext)
        .setListener(purchasesUpdatedListener)
        .enablePendingPurchases(
            PendingPurchasesParams.newBuilder()
                .enableOneTimeProducts()
                .build()
        )
        .build()

    init {
        startConnection()
    }

    private fun startConnection() {
        if (billingClient.isReady) return
        billingClient.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(billingResult: BillingResult) {
                if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                    retryAttempts = 0
                    _isBillingConnected.value = true
                    queryCatalogDetails()
                    restorePurchases()
                } else {
                    _isBillingConnected.value = false
                }
            }

            override fun onBillingServiceDisconnected() {
                _isBillingConnected.value = false
                retryWithBackoff()
            }
        })
    }

    private fun retryWithBackoff() {
        if (retryAttempts >= 4) return
        retryAttempts++
        val delayMs = min(1000L * (1 shl retryAttempts), 16_000L)
        scope.launch {
            delay(delayMs)
            startConnection()
        }
    }

    fun queryCatalogDetails() {
        if (!billingClient.isReady) return
        val productList = StoreCatalog.products.map { item ->
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(item.productId)
                .setProductType(BillingClient.ProductType.INAPP)
                .build()
        }
        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(productList)
            .build()

        billingClient.queryProductDetailsAsync(params) { billingResult, detailsList ->
            if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                _productDetails.value = detailsList.associateBy { it.productId }
            }
        }
    }

    fun restorePurchases() {
        if (!billingClient.isReady) {
            startConnection()
            return
        }
        val params = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.INAPP)
            .build()
        billingClient.queryPurchasesAsync(params) { billingResult, purchases ->
            if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                purchases.forEach { handlePurchase(it) }
            }
        }
    }

    fun hasPlayStoreProduct(productId: String): Boolean {
        return billingClient.isReady && _productDetails.value.containsKey(productId)
    }

    fun launchPurchase(activity: Activity, productId: String): Boolean {
        if (!billingClient.isReady) return false
        val details = _productDetails.value[productId] ?: return false
        val productDetailsParams = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(details)
            .build()
        val flowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(productDetailsParams))
            .build()
        val result = billingClient.launchBillingFlow(activity, flowParams)
        return result.responseCode == BillingClient.BillingResponseCode.OK
    }

    private fun handlePurchase(purchase: Purchase) {
        when (purchase.purchaseState) {
            Purchase.PurchaseState.PURCHASED -> {
                if (!purchase.isAcknowledged) {
                    val ackParams = AcknowledgePurchaseParams.newBuilder()
                        .setPurchaseToken(purchase.purchaseToken)
                        .build()
                    billingClient.acknowledgePurchase(ackParams) { ackResult ->
                        if (ackResult.responseCode == BillingClient.BillingResponseCode.OK) {
                            emitVerifiedPurchase(purchase)
                        }
                    }
                } else {
                    emitVerifiedPurchase(purchase)
                }
            }
            Purchase.PurchaseState.PENDING -> {
                purchase.products.forEach { productId ->
                    scope.launch { _events.emit(BillingEvent.PurchasePending(productId)) }
                }
            }
            else -> Unit
        }
    }

    private fun emitVerifiedPurchase(purchase: Purchase) {
        purchase.products.forEach { productId ->
            scope.launch {
                _events.emit(
                    BillingEvent.PurchaseVerified(
                        productId = productId,
                        purchaseToken = purchase.purchaseToken
                    )
                )
            }
        }
    }

    fun destroy() {
        billingClient.endConnection()
    }
}
