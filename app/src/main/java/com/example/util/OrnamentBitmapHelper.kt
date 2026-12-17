package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import kotlin.math.min

object OrnamentBitmapHelper {

    suspend fun saveCustomBitmapToFile(
        context: Context,
        bitmap: Bitmap,
        fileNamePrefix: String = "ornament"
    ): String = withContext(Dispatchers.IO) {
        val dir = File(context.filesDir, "custom_ornaments").apply { mkdirs() }
        val file = File(dir, "${fileNamePrefix}_${System.currentTimeMillis()}.png")
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        file.absolutePath
    }

    suspend fun copyPhotoUriToSquareBitmap(
        context: Context,
        uri: Uri,
        targetSizePx: Int = 512
    ): Bitmap? = withContext(Dispatchers.IO) {
        runCatching {
            val rawBitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                val source = ImageDecoder.createSource(context.contentResolver, uri)
                ImageDecoder.decodeBitmap(source) { decoder, _, _ ->
                    decoder.isMutableRequired = true
                }
            } else {
                @Suppress("DEPRECATION")
                MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
            }
            val minDim = min(rawBitmap.width, rawBitmap.height)
            val cropX = (rawBitmap.width - minDim) / 2
            val cropY = (rawBitmap.height - minDim) / 2
            val square = Bitmap.createBitmap(rawBitmap, cropX, cropY, minDim, minDim)
            val scaled = Bitmap.createScaledBitmap(square, targetSizePx, targetSizePx, true)
            if (square !== rawBitmap) square.recycle()
            if (rawBitmap !== scaled) rawBitmap.recycle()
            scaled
        }.getOrNull()
    }

    fun loadBitmapFromPath(path: String): Bitmap? {
        return runCatching {
            BitmapFactory.decodeFile(path)
        }.getOrNull()
    }

    suspend fun shareBitmapAsCard(
        context: Context,
        bitmap: Bitmap,
        chooserTitle: String
    ) {
        val uri = withContext(Dispatchers.IO) {
            val cacheDir = File(context.cacheDir, "shared_trees").apply { mkdirs() }
            val outFile = File(cacheDir, "choinka_kartka_${System.currentTimeMillis()}.png")
            FileOutputStream(outFile).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
            FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                outFile
            )
        }
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, "Wesołych Świąt! Zobacz moją udekorowaną choinkę!")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(intent, chooserTitle)
        chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(chooser)
    }
}
