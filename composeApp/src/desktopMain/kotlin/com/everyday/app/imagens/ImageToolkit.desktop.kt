package com.everyday.app.imagens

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
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlin.math.roundToInt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import org.jetbrains.skia.EncodedImageFormat
import org.jetbrains.skia.Image as SkiaImage

actual object ImageToolkit {
    actual suspend fun pickImages(): List<PickedImage> = withEdt {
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
            emptyList()
        } else {
            files.map { file ->
                PickedImage(
                    id = file.absolutePath,
                    displayName = file.name,
                    byteSize = file.length(),
                )
            }
        }
    }

    actual suspend fun processAndSave(
        images: List<PickedImage>,
        request: ProcessRequest,
        onProgress: (done: Int, total: Int) -> Unit,
    ): List<ProcessOutcome> {
        if (images.isEmpty()) return emptyList()
        val quality = coerceQuality(request.qualityPercent)
        return if (images.size == 1) {
            processSingle(images.first(), request, quality, onProgress)
        } else {
            processBatch(images, request, quality, onProgress)
        }
    }
}

private suspend fun processSingle(
    image: PickedImage,
    request: ProcessRequest,
    quality: Int,
    onProgress: (done: Int, total: Int) -> Unit,
): List<ProcessOutcome> {
    val encoded = withContext(Dispatchers.IO) {
        runCatching { encodePicked(image, request, quality) }
    }.getOrElse { error ->
        onProgress(1, 1)
        return listOf(
            ProcessOutcome.Failed(
                displayName = image.displayName,
                message = error.message ?: "Falha ao processar",
            ),
        )
    }

    val destination = withEdt {
        val dialog = FileDialog(null as Frame?, "Salvar imagem", FileDialog.SAVE)
        dialog.file = encoded.fileName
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
            destination.writeBytes(encoded.bytes)
            onProgress(1, 1)
            listOf(ProcessOutcome.Saved(pathLabel = destination.absolutePath))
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
    images: List<PickedImage>,
    request: ProcessRequest,
    quality: Int,
    onProgress: (done: Int, total: Int) -> Unit,
): List<ProcessOutcome> {
    val folder = withEdt {
        val chooser = JFileChooser()
        chooser.dialogTitle = "Escolher pasta de destino"
        chooser.fileSelectionMode = JFileChooser.DIRECTORIES_ONLY
        chooser.isAcceptAllFileFilterUsed = false
        val result = chooser.showSaveDialog(null)
        if (result == JFileChooser.APPROVE_OPTION) chooser.selectedFile else null
    } ?: return listOf(ProcessOutcome.Cancelled)

    val usedNames = folder.list()?.toMutableSet() ?: mutableSetOf()
    val outcomes = mutableListOf<ProcessOutcome>()

    images.forEachIndexed { index, image ->
        val outcome = withContext(Dispatchers.IO) {
            runCatching {
                val encoded = encodePicked(image, request, quality)
                val unique = uniqueFileName(encoded.fileName, usedNames)
                usedNames += unique
                val target = File(folder, unique)
                target.writeBytes(encoded.bytes)
                ProcessOutcome.Saved(pathLabel = target.absolutePath)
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
)

private fun encodePicked(
    image: PickedImage,
    request: ProcessRequest,
    quality: Int,
): EncodedImage {
    val file = File(image.id)
    require(file.isFile) { "Arquivo não encontrado: ${image.displayName}" }
    val source = decodeImage(file)
    val scaled = scaleImage(source, request.maxWidth)
    val sourceExt = file.extension.lowercase()
    val outputExt = request.format.fileExtension(sourceExt)
    val bytes = encodeImage(scaled, outputExt, quality)
    return EncodedImage(
        bytes = bytes,
        fileName = suggestedFileName(image.displayName, request.format),
    )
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

private suspend fun <T> withEdt(block: () -> T): T =
    suspendCancellableCoroutine { continuation ->
        val work = Runnable {
            try {
                continuation.resume(block())
            } catch (error: Throwable) {
                continuation.resumeWithException(error)
            }
        }
        if (SwingUtilities.isEventDispatchThread()) {
            work.run()
        } else {
            SwingUtilities.invokeLater(work)
        }
    }
