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
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.everyday.app.platform.AndroidAppContext
import java.io.ByteArrayOutputStream
import kotlin.coroutines.resume
import kotlin.math.roundToInt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext

private val androidDecodeCache = mutableMapOf<String, Bitmap>()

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
                androidDecodeCache.keys.retainAll(picked.map { it.id }.toSet())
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

    actual suspend fun loadPreviews(
        images: List<PickedImage>,
        maxEdge: Int,
    ): List<ImagePreviewItem> {
        val resolver = AndroidAppContext.context.contentResolver
        return withContext(Dispatchers.IO) {
            images.mapNotNull { image ->
                runCatching {
                    val bitmap = cachedSource(resolver, image)
                    val preview = fitPreview(bitmap, maxEdge)
                    ImagePreviewItem(
                        source = image,
                        preview = preview.asImageBitmap(),
                    )
                }.getOrNull()
            }
        }
    }

    actual suspend fun livePreviews(
        images: List<PickedImage>,
        request: ProcessRequest,
        maxEdge: Int,
    ): List<LivePreview> {
        val resolver = AndroidAppContext.context.contentResolver
        val quality = coerceQuality(request.qualityPercent)
        return withContext(Dispatchers.IO) {
            images.mapNotNull { image ->
                runCatching {
                    val uri = Uri.parse(image.id)
                    val source = cachedSource(resolver, image)
                    val originalPreview = fitPreview(source, maxEdge).asImageBitmap()
                    val scaled = scaleBitmap(source, request.maxWidth)
                    val previewBase = fitPreview(scaled, maxEdge)
                    val sourceExt = sourceExtension(image.displayName, resolver.getType(uri))
                    val outputExt = request.format.fileExtension(sourceExt)
                    val previewBytes = encodeBitmap(previewBase, outputExt, quality)
                    val processedPreview = decodeBytesToImageBitmap(previewBytes, maxEdge)
                        ?: previewBase.asImageBitmap()
                    LivePreview(
                        source = image,
                        originalPreview = originalPreview,
                        processedPreview = processedPreview,
                    )
                }.getOrNull()
            }
        }
    }

    actual suspend fun processImages(
        images: List<PickedImage>,
        request: ProcessRequest,
        onProgress: (done: Int, total: Int) -> Unit,
    ): List<ProcessResult> {
        val resolver = AndroidAppContext.context.contentResolver
        val quality = coerceQuality(request.qualityPercent)
        val results = mutableListOf<ProcessResult>()
        images.forEachIndexed { index, image ->
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val uri = Uri.parse(image.id)
                    val sourceBitmap = cachedSource(resolver, image)
                    val originalPreview = fitPreview(sourceBitmap, 720).asImageBitmap()
                    val scaled = scaleBitmap(sourceBitmap, request.maxWidth)
                    val sourceExt = sourceExtension(image.displayName, resolver.getType(uri))
                    val outputExt = request.format.fileExtension(sourceExt)
                    val bytes = encodeBitmap(scaled, outputExt, quality)
                    val processedPreview = decodeBytesToImageBitmap(bytes, 720)
                        ?: fitPreview(scaled, 720).asImageBitmap()
                    ProcessResult.Success(
                        ProcessedImage(
                            source = image,
                            fileName = suggestedFileName(image.displayName, request.format),
                            mimeType = mimeForExtension(outputExt),
                            bytes = bytes,
                            originalPreview = originalPreview,
                            processedPreview = processedPreview,
                        ),
                    )
                }.getOrElse { error ->
                    ProcessResult.Failed(
                        displayName = image.displayName,
                        message = error.message ?: "Falha ao processar",
                    )
                }
            }
            results += result
            onProgress(index + 1, images.size)
        }
        return results
    }

    actual suspend fun saveProcessed(
        images: List<ProcessedImage>,
        onProgress: (done: Int, total: Int) -> Unit,
    ): List<ProcessOutcome> {
        if (images.isEmpty()) return emptyList()
        val activity = AndroidAppContext.requireActivity()
        return if (images.size == 1) {
            saveSingle(activity, images.first(), onProgress)
        } else {
            saveBatch(activity, images, onProgress)
        }
    }
}

private suspend fun saveSingle(
    activity: ComponentActivity,
    image: ProcessedImage,
    onProgress: (done: Int, total: Int) -> Unit,
): List<ProcessOutcome> {
    val destination = createDocumentUri(
        activity = activity,
        mimeType = image.mimeType,
        suggestedName = image.fileName,
    ) ?: return listOf(ProcessOutcome.Cancelled)

    return withContext(Dispatchers.IO) {
        runCatching {
            activity.contentResolver.openOutputStream(destination)?.use { stream ->
                stream.write(image.bytes)
            } ?: error("Não foi possível gravar o arquivo")
            onProgress(1, 1)
            listOf(ProcessOutcome.Saved(pathLabel = image.fileName))
        }.getOrElse { error ->
            onProgress(1, 1)
            listOf(
                ProcessOutcome.Failed(
                    displayName = image.source.displayName,
                    message = error.message ?: "Falha ao salvar",
                ),
            )
        }
    }
}

private suspend fun saveBatch(
    activity: ComponentActivity,
    images: List<ProcessedImage>,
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
                val unique = uniqueFileName(image.fileName, usedNames)
                usedNames += unique
                val created = DocumentsContract.createDocument(
                    activity.contentResolver,
                    parentDoc,
                    image.mimeType,
                    unique,
                ) ?: error("Não foi possível criar $unique")
                activity.contentResolver.openOutputStream(created)?.use { stream ->
                    stream.write(image.bytes)
                } ?: error("Não foi possível gravar $unique")
                ProcessOutcome.Saved(pathLabel = unique)
            }.getOrElse { error ->
                ProcessOutcome.Failed(
                    displayName = image.source.displayName,
                    message = error.message ?: "Falha ao salvar",
                )
            }
        }
        outcomes += outcome
        onProgress(index + 1, images.size)
    }
    return outcomes
}

private fun cachedSource(resolver: ContentResolver, image: PickedImage): Bitmap {
    androidDecodeCache[image.id]?.let { return it }
    val decoded = decodeBitmap(resolver, Uri.parse(image.id))
        ?: error("Não foi possível ler ${image.displayName}")
    androidDecodeCache[image.id] = decoded
    return decoded
}

private fun scaleBitmap(bitmap: Bitmap, maxWidth: MaxWidth): Bitmap {
    val width = targetWidth(bitmap.width, maxWidth)
    if (width >= bitmap.width) return bitmap
    val height = (bitmap.height * (width.toFloat() / bitmap.width.toFloat()))
        .roundToInt()
        .coerceAtLeast(1)
    return Bitmap.createScaledBitmap(bitmap, width, height, true)
}

private fun fitPreview(bitmap: Bitmap, maxEdge: Int): Bitmap {
    val longest = maxOf(bitmap.width, bitmap.height)
    if (longest <= maxEdge) return bitmap
    val scale = maxEdge.toFloat() / longest.toFloat()
    val width = (bitmap.width * scale).roundToInt().coerceAtLeast(1)
    val height = (bitmap.height * scale).roundToInt().coerceAtLeast(1)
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

private fun decodeBytesToImageBitmap(bytes: ByteArray, maxEdge: Int): ImageBitmap? {
    val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size) ?: return null
    val preview = fitPreview(bitmap, maxEdge)
    return preview.asImageBitmap()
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
