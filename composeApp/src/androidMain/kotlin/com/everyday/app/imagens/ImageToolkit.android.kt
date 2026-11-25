package com.everyday.app.imagens

import android.content.ContentResolver
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.provider.DocumentsContract
import android.provider.OpenableColumns
import androidx.activity.ComponentActivity
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import com.everyday.app.platform.AndroidAppContext
import java.io.ByteArrayOutputStream
import kotlin.coroutines.resume
import kotlin.math.roundToInt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext

actual object ImageToolkit {
    actual suspend fun pickImages(): List<PickedImage> {
        val activity = AndroidAppContext.requireActivity()
        return suspendCancellableCoroutine { continuation ->
            val key = "everyday_pick_${System.nanoTime()}"
            var launcher: ActivityResultLauncher<PickVisualMediaRequest>? = null
            launcher = activity.activityResultRegistry.register(
                key,
                ActivityResultContracts.PickMultipleVisualMedia(),
            ) { uris ->
                launcher?.unregister()
                if (!continuation.isActive) return@register
                val resolver = activity.contentResolver
                val picked = uris.map { uri ->
                    PickedImage(
                        id = uri.toString(),
                        displayName = queryDisplayName(resolver, uri),
                        byteSize = querySize(resolver, uri),
                    )
                }
                continuation.resume(picked)
            }
            continuation.invokeOnCancellation {
                runCatching { launcher?.unregister() }
            }
            launcher.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
            )
        }
    }

    actual suspend fun processAndSave(
        images: List<PickedImage>,
        request: ProcessRequest,
        onProgress: (done: Int, total: Int) -> Unit,
    ): List<ProcessOutcome> {
        if (images.isEmpty()) return emptyList()
        val activity = AndroidAppContext.requireActivity()
        val quality = coerceQuality(request.qualityPercent)

        return if (images.size == 1) {
            processSingle(activity, images.first(), request, quality, onProgress)
        } else {
            processBatch(activity, images, request, quality, onProgress)
        }
    }
}

private suspend fun processSingle(
    activity: ComponentActivity,
    image: PickedImage,
    request: ProcessRequest,
    quality: Int,
    onProgress: (done: Int, total: Int) -> Unit,
): List<ProcessOutcome> {
    val encoded = withContext(Dispatchers.IO) {
        runCatching { encodePicked(activity.contentResolver, image, request, quality) }
    }.getOrElse { error ->
        onProgress(1, 1)
        return listOf(
            ProcessOutcome.Failed(
                displayName = image.displayName,
                message = error.message ?: "Falha ao processar",
            ),
        )
    }

    val destination = createDocumentUri(
        activity = activity,
        mimeType = encoded.mimeType,
        suggestedName = encoded.fileName,
    ) ?: return listOf(ProcessOutcome.Cancelled)

    return withContext(Dispatchers.IO) {
        runCatching {
            activity.contentResolver.openOutputStream(destination)?.use { stream ->
                stream.write(encoded.bytes)
            } ?: error("Não foi possível gravar o arquivo")
            onProgress(1, 1)
            listOf(ProcessOutcome.Saved(pathLabel = encoded.fileName))
        }.getOrElse { error ->
            onProgress(1, 1)
            listOf(
                ProcessOutcome.Failed(
                    displayName = image.displayName,
                    message = error.message ?: "Falha ao salvar",
                ),
            )
        }
    }
}

private suspend fun processBatch(
    activity: ComponentActivity,
    images: List<PickedImage>,
    request: ProcessRequest,
    quality: Int,
    onProgress: (done: Int, total: Int) -> Unit,
): List<ProcessOutcome> {
    val treeUri = openDocumentTree(activity) ?: return listOf(ProcessOutcome.Cancelled)
    val parentDoc = DocumentsContract.buildDocumentUriUsingTree(
        treeUri,
        DocumentsContract.getTreeDocumentId(treeUri),
    )
    val usedNames = mutableSetOf<String>()
    val outcomes = mutableListOf<ProcessOutcome>()

    images.forEachIndexed { index, image ->
        val outcome = withContext(Dispatchers.IO) {
            runCatching {
                val encoded = encodePicked(activity.contentResolver, image, request, quality)
                val unique = uniqueFileName(encoded.fileName, usedNames)
                usedNames += unique
                val created = DocumentsContract.createDocument(
                    activity.contentResolver,
                    parentDoc,
                    encoded.mimeType,
                    unique,
                ) ?: error("Não foi possível criar $unique")
                activity.contentResolver.openOutputStream(created)?.use { stream ->
                    stream.write(encoded.bytes)
                } ?: error("Não foi possível gravar $unique")
                ProcessOutcome.Saved(pathLabel = unique)
            }.getOrElse { error ->
                ProcessOutcome.Failed(
                    displayName = image.displayName,
                    message = error.message ?: "Falha ao processar",
                )
            }
        }
        outcomes += outcome
        onProgress(index + 1, images.size)
    }
    return outcomes
}

private data class EncodedImage(
    val bytes: ByteArray,
    val fileName: String,
    val mimeType: String,
)

private fun encodePicked(
    resolver: ContentResolver,
    image: PickedImage,
    request: ProcessRequest,
    quality: Int,
): EncodedImage {
    val uri = Uri.parse(image.id)
    val sourceBitmap = decodeBitmap(resolver, uri)
        ?: error("Não foi possível ler ${image.displayName}")
    val scaled = scaleBitmap(sourceBitmap, request.maxWidth)
    val sourceExt = sourceExtension(image.displayName, resolver.getType(uri))
    val outputExt = request.format.fileExtension(sourceExt)
    val bytes = encodeBitmap(scaled, outputExt, quality)
    if (scaled !== sourceBitmap) {
        scaled.recycle()
    }
    sourceBitmap.recycle()
    return EncodedImage(
        bytes = bytes,
        fileName = suggestedFileName(image.displayName, request.format),
        mimeType = mimeForExtension(outputExt),
    )
}

private fun scaleBitmap(bitmap: Bitmap, maxWidth: MaxWidth): Bitmap {
    val width = targetWidth(bitmap.width, maxWidth)
    if (width >= bitmap.width) return bitmap
    val height = (bitmap.height * (width.toFloat() / bitmap.width.toFloat()))
        .roundToInt()
        .coerceAtLeast(1)
    return Bitmap.createScaledBitmap(bitmap, width, height, true)
}

private fun decodeBitmap(resolver: ContentResolver, uri: Uri): Bitmap? {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        val source = ImageDecoder.createSource(resolver, uri)
        ImageDecoder.decodeBitmap(source) { decoder, _, _ ->
            decoder.isMutableRequired = true
        }
    } else {
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) }
    }
}

private fun encodeBitmap(bitmap: Bitmap, extension: String, quality: Int): ByteArray {
    val stream = ByteArrayOutputStream()
    val ok = when (extension) {
        "jpg", "jpeg" -> flattenToRgb(bitmap).compress(Bitmap.CompressFormat.JPEG, quality, stream)
        "webp" -> {
            val format = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                Bitmap.CompressFormat.WEBP_LOSSY
            } else {
                @Suppress("DEPRECATION")
                Bitmap.CompressFormat.WEBP
            }
            bitmap.compress(format, quality, stream)
        }
        else -> bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
    }
    if (!ok) error("Falha ao codificar.$extension")
    return stream.toByteArray()
}

private fun flattenToRgb(source: Bitmap): Bitmap {
    if (source.config == Bitmap.Config.RGB_565 || !source.hasAlpha()) {
        return source
    }
    val flat = Bitmap.createBitmap(source.width, source.height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(flat)
    canvas.drawColor(Color.WHITE)
    canvas.drawBitmap(source, 0f, 0f, null)
    return flat
}

private fun mimeForExtension(extension: String): String = when (extension.lowercase()) {
    "jpg", "jpeg" -> "image/jpeg"
    "webp" -> "image/webp"
    "png" -> "image/png"
    "gif" -> "image/gif"
    "bmp" -> "image/bmp"
    else -> "application/octet-stream"
}

private fun sourceExtension(displayName: String, mimeType: String?): String {
    val fromName = displayName.substringAfterLast('.', missingDelimiterValue = "")
    if (fromName.isNotBlank() && fromName != displayName) {
        return fromName.lowercase()
    }
    return when (mimeType) {
        "image/jpeg" -> "jpg"
        "image/png" -> "png"
        "image/webp" -> "webp"
        "image/gif" -> "gif"
        "image/bmp" -> "bmp"
        else -> "png"
    }
}

private fun queryDisplayName(resolver: ContentResolver, uri: Uri): String {
    resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
        if (cursor.moveToFirst()) {
            val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (index >= 0) {
                val name = cursor.getString(index)
                if (!name.isNullOrBlank()) return name
            }
        }
    }
    return uri.lastPathSegment?.substringAfterLast('/') ?: "imagem"
}

private fun querySize(resolver: ContentResolver, uri: Uri): Long {
    resolver.query(uri, arrayOf(OpenableColumns.SIZE), null, null, null)?.use { cursor ->
        if (cursor.moveToFirst()) {
            val index = cursor.getColumnIndex(OpenableColumns.SIZE)
            if (index >= 0 && !cursor.isNull(index)) {
                return cursor.getLong(index)
            }
        }
    }
    return 0L
}

private suspend fun createDocumentUri(
    activity: ComponentActivity,
    mimeType: String,
    suggestedName: String,
): Uri? = suspendCancellableCoroutine { continuation ->
    val key = "everyday_create_${System.nanoTime()}"
    var launcher: ActivityResultLauncher<String>? = null
    launcher = activity.activityResultRegistry.register(
        key,
        ActivityResultContracts.CreateDocument(mimeType),
    ) { uri ->
        launcher?.unregister()
        if (continuation.isActive) {
            continuation.resume(uri)
        }
    }
    continuation.invokeOnCancellation {
        runCatching { launcher?.unregister() }
    }
    launcher.launch(suggestedName)
}

private suspend fun openDocumentTree(activity: ComponentActivity): Uri? =
    suspendCancellableCoroutine { continuation ->
        val key = "everyday_tree_${System.nanoTime()}"
        var launcher: ActivityResultLauncher<Uri?>? = null
        launcher = activity.activityResultRegistry.register(
            key,
            ActivityResultContracts.OpenDocumentTree(),
        ) { uri ->
            launcher?.unregister()
            if (continuation.isActive) {
                continuation.resume(uri)
            }
        }
        continuation.invokeOnCancellation {
            runCatching { launcher?.unregister() }
        }
        launcher.launch(null)
    }
