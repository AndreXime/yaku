package com.everyday.app.imagens

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import java.awt.FileDialog
import java.awt.Frame
import java.awt.Graphics2D
import java.awt.Image
import java.awt.RenderingHints
import java.awt.image.BufferedImage
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import javax.imageio.IIOImage
import javax.imageio.ImageIO
import javax.imageio.ImageWriteParam
import javax.imageio.ImageWriter
import javax.swing.JFileChooser
import javax.swing.SwingUtilities
import kotlin.math.roundToInt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jetbrains.skia.EncodedImageFormat
import org.jetbrains.skia.Image as SkiaImage

private val desktopDecodeCache = mutableMapOf<String, BufferedImage>()

actual object ImageToolkit {
    actual suspend fun pickImages(): List<PickedImage> = onEdt {
        val dialog = FileDialog(null as Frame?, "Escolher imagens", FileDialog.LOAD)
        dialog.isMultipleMode = true
        dialog.setFilenameFilter { _, name ->
            val lower = name.lowercase()
            lower.endsWith(".png") ||
                lower.endsWith(".jpg") ||
                lower.endsWith(".jpeg") ||
                lower.endsWith(".webp") ||
                lower.endsWith(".bmp") ||
                lower.endsWith(".gif")
        }
        dialog.isVisible = true
        val files = dialog.files
        if (files.isNullOrEmpty()) {
            desktopDecodeCache.clear()
            emptyList()
        } else {
            val picked = files.map { file ->
                PickedImage(
                    id = file.absolutePath,
                    displayName = file.name,
                    byteSize = file.length(),
                )
            }
            desktopDecodeCache.keys.retainAll(picked.map { it.id }.toSet())
            picked
        }
    }

    actual suspend fun loadPreviews(
        images: List<PickedImage>,
        maxEdge: Int,
    ): List<ImagePreviewItem> = withContext(Dispatchers.IO) {
        images.mapNotNull { image ->
            runCatching {
                val source = cachedSource(image)
                val preview = fitPreview(source, maxEdge)
                ImagePreviewItem(
                    source = image,
                    preview = bufferedToImageBitmap(preview),
                )
            }.getOrNull()
        }
    }

    actual suspend fun livePreviews(
        images: List<PickedImage>,
        request: ProcessRequest,
        maxEdge: Int,
    ): List<LivePreview> = withContext(Dispatchers.IO) {
        val quality = coerceQuality(request.qualityPercent)
        images.mapNotNull { image ->
            runCatching {
                val source = cachedSource(image)
                val originalPreview = bufferedToImageBitmap(fitPreview(source, maxEdge))
                val scaled = scaleImage(source, request.maxWidth)
                val previewBase = fitPreview(scaled, maxEdge)
                val sourceExt = File(image.id).extension.lowercase()
                val outputExt = request.format.fileExtension(sourceExt)
                val previewBytes = encodeImage(previewBase, outputExt, quality)
                val processedPreview = bytesToImageBitmap(previewBytes)
                    ?: bufferedToImageBitmap(previewBase)
                LivePreview(
                    source = image,
                    originalPreview = originalPreview,
                    processedPreview = processedPreview,
                )
            }.getOrNull()
        }
    }

    actual suspend fun processImages(
        images: List<PickedImage>,
        request: ProcessRequest,
        onProgress: (done: Int, total: Int) -> Unit,
    ): List<ProcessResult> {
        val quality = coerceQuality(request.qualityPercent)
        val results = mutableListOf<ProcessResult>()
        images.forEachIndexed { index, image ->
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val file = File(image.id)
                    require(file.isFile) { "Arquivo não encontrado: ${image.displayName}" }
                    val source = cachedSource(image)
                    val originalPreview = bufferedToImageBitmap(fitPreview(source, 720))
                    val scaled = scaleImage(source, request.maxWidth)
                    val sourceExt = file.extension.lowercase()
                    val outputExt = request.format.fileExtension(sourceExt)
                    val bytes = encodeImage(scaled, outputExt, quality)
                    val processedPreview = bytesToImageBitmap(bytes)
                        ?: bufferedToImageBitmap(fitPreview(scaled, 720))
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
        return if (images.size == 1) {
            saveSingle(images.first(), onProgress)
        } else {
            saveBatch(images, onProgress)
        }
    }
}

private suspend fun saveSingle(
    image: ProcessedImage,
    onProgress: (done: Int, total: Int) -> Unit,
): List<ProcessOutcome> {
    val destination = onEdt {
        val dialog = FileDialog(null as Frame?, "Salvar imagem", FileDialog.SAVE)
        dialog.file = image.fileName
        dialog.isVisible = true
        val dir = dialog.directory
        val name = dialog.file
        if (dir.isNullOrBlank() || name.isNullOrBlank()) {
            null
        } else {
            File(dir, name)
        }
    } ?: return listOf(ProcessOutcome.Cancelled)

    return withContext(Dispatchers.IO) {
        runCatching {
            destination.writeBytes(image.bytes)
            onProgress(1, 1)
            listOf(ProcessOutcome.Saved(pathLabel = destination.absolutePath))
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
    images: List<ProcessedImage>,
    onProgress: (done: Int, total: Int) -> Unit,
): List<ProcessOutcome> {
    val folder = onEdt {
        val chooser = JFileChooser()
        chooser.dialogTitle = "Escolher pasta de destino"
        chooser.fileSelectionMode = JFileChooser.DIRECTORIES_ONLY
        chooser.isAcceptAllFileFilterUsed = false
        val result = chooser.showOpenDialog(null)
        if (result == JFileChooser.APPROVE_OPTION) chooser.selectedFile else null
    } ?: return listOf(ProcessOutcome.Cancelled)

    val usedNames = folder.list()?.toMutableSet() ?: mutableSetOf()
    val outcomes = mutableListOf<ProcessOutcome>()
    images.forEachIndexed { index, image ->
        val outcome = withContext(Dispatchers.IO) {
            runCatching {
                val unique = uniqueFileName(image.fileName, usedNames)
                usedNames += unique
                val target = File(folder, unique)
                target.writeBytes(image.bytes)
                ProcessOutcome.Saved(pathLabel = target.absolutePath)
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

private fun cachedSource(image: PickedImage): BufferedImage {
    desktopDecodeCache[image.id]?.let { return it }
    val file = File(image.id)
    require(file.isFile) { "Arquivo não encontrado: ${image.displayName}" }
    val decoded = decodeImage(file)
    desktopDecodeCache[image.id] = decoded
    return decoded
}

private fun decodeImage(file: File): BufferedImage {
    ImageIO.read(file)?.let { return it }
    val bytes = file.readBytes()
    val skia = SkiaImage.makeFromEncoded(bytes)
        ?: error("Não foi possível ler ${file.name}")
    val pngData = skia.encodeToData(EncodedImageFormat.PNG)
        ?: error("Falha ao decodificar ${file.name}")
    return ImageIO.read(ByteArrayInputStream(pngData.bytes))
        ?: error("Falha ao converter ${file.name}")
}

private fun scaleImage(source: BufferedImage, maxWidth: MaxWidth): BufferedImage {
    val width = targetWidth(source.width, maxWidth)
    if (width >= source.width) return source
    val height = (source.height * (width.toFloat() / source.width.toFloat()))
        .roundToInt()
        .coerceAtLeast(1)
    val scaled = source.getScaledInstance(width, height, Image.SCALE_SMOOTH)
    val output = BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB)
    val graphics = output.createGraphics()
    graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR)
    graphics.drawImage(scaled, 0, 0, null)
    graphics.dispose()
    return output
}

private fun fitPreview(source: BufferedImage, maxEdge: Int): BufferedImage {
    val longest = maxOf(source.width, source.height)
    if (longest <= maxEdge) return source
    val scale = maxEdge.toFloat() / longest.toFloat()
    val width = (source.width * scale).roundToInt().coerceAtLeast(1)
    val height = (source.height * scale).roundToInt().coerceAtLeast(1)
    val scaled = source.getScaledInstance(width, height, Image.SCALE_SMOOTH)
    val output = BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB)
    val graphics = output.createGraphics()
    graphics.drawImage(scaled, 0, 0, null)
    graphics.dispose()
    return output
}

private fun encodeImage(image: BufferedImage, extension: String, quality: Int): ByteArray {
    return when (extension.lowercase()) {
        "jpg", "jpeg" -> encodeJpeg(image, quality)
        "webp" -> encodeWebp(image, quality)
        else -> {
            val stream = ByteArrayOutputStream()
            if (!ImageIO.write(ensureArgb(image), "png", stream)) {
                error("Falha ao codificar PNG")
            }
            stream.toByteArray()
        }
    }
}

private fun encodeJpeg(image: BufferedImage, quality: Int): ByteArray {
    val rgb = flattenToRgb(image)
    val writers = ImageIO.getImageWritersByFormatName("jpg")
    require(writers.hasNext()) { "Encoder JPEG indisponível" }
    val writer: ImageWriter = writers.next()
    val stream = ByteArrayOutputStream()
    ImageIO.createImageOutputStream(stream).use { output ->
        writer.output = output
        val param = writer.defaultWriteParam
        if (param.canWriteCompressed()) {
            param.compressionMode = ImageWriteParam.MODE_EXPLICIT
            param.compressionQuality = (quality.coerceIn(0, 100) / 100f)
        }
        writer.write(null, IIOImage(rgb, null, null), param)
        writer.dispose()
    }
    return stream.toByteArray()
}

private fun encodeWebp(image: BufferedImage, quality: Int): ByteArray {
    val pngStream = ByteArrayOutputStream()
    if (!ImageIO.write(ensureArgb(image), "png", pngStream)) {
        error("Falha ao preparar WebP")
    }
    val skia = SkiaImage.makeFromEncoded(pngStream.toByteArray())
        ?: error("Falha ao preparar WebP")
    val data = skia.encodeToData(EncodedImageFormat.WEBP, quality.coerceIn(0, 100))
        ?: error("Encoder WebP indisponível")
    return data.bytes
}

private fun flattenToRgb(source: BufferedImage): BufferedImage {
    val rgb = BufferedImage(source.width, source.height, BufferedImage.TYPE_INT_RGB)
    val graphics: Graphics2D = rgb.createGraphics()
    graphics.color = java.awt.Color.WHITE
    graphics.fillRect(0, 0, source.width, source.height)
    graphics.drawImage(source, 0, 0, null)
    graphics.dispose()
    return rgb
}

private fun ensureArgb(source: BufferedImage): BufferedImage {
    if (source.type == BufferedImage.TYPE_INT_ARGB) return source
    val argb = BufferedImage(source.width, source.height, BufferedImage.TYPE_INT_ARGB)
    val graphics = argb.createGraphics()
    graphics.drawImage(source, 0, 0, null)
    graphics.dispose()
    return argb
}

private fun bufferedToImageBitmap(image: BufferedImage): ImageBitmap {
    val stream = ByteArrayOutputStream()
    ImageIO.write(ensureArgb(image), "png", stream)
    return bytesToImageBitmap(stream.toByteArray())
        ?: error("Falha ao criar preview")
}

private fun bytesToImageBitmap(bytes: ByteArray): ImageBitmap? {
    val skia = SkiaImage.makeFromEncoded(bytes) ?: return null
    return skia.toComposeImageBitmap()
}

private fun mimeForExtension(extension: String): String = when (extension.lowercase()) {
    "jpg", "jpeg" -> "image/jpeg"
    "webp" -> "image/webp"
    "png" -> "image/png"
    "gif" -> "image/gif"
    "bmp" -> "image/bmp"
    else -> "application/octet-stream"
}

private suspend fun <T> onEdt(block: () -> T): T = withContext(Dispatchers.IO) {
    var result: Result<T>? = null
    SwingUtilities.invokeAndWait {
        result = runCatching(block)
    }
    result!!.getOrThrow()
}
