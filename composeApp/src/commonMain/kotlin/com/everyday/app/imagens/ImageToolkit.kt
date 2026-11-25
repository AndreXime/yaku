package com.everyday.app.imagens

import androidx.compose.ui.graphics.ImageBitmap

data class PickedImage(
    val id: String,
    val displayName: String,
    val byteSize: Long,
)

data class ProcessRequest(
    val qualityPercent: Int,
    val maxWidth: MaxWidth,
    val format: OutputFormat,
)

data class ImagePreviewItem(
    val source: PickedImage,
    val preview: ImageBitmap,
)

data class LivePreview(
    val source: PickedImage,
    val originalPreview: ImageBitmap,
    val processedPreview: ImageBitmap,
)

data class ProcessedImage(
    val source: PickedImage,
    val fileName: String,
    val mimeType: String,
    val bytes: ByteArray,
    val originalPreview: ImageBitmap,
    val processedPreview: ImageBitmap,
)

sealed class ProcessResult {
    data class Success(val image: ProcessedImage) : ProcessResult()
    data class Failed(val displayName: String, val message: String) : ProcessResult()
}

sealed class ProcessOutcome {
    data class Saved(val pathLabel: String) : ProcessOutcome()
    data class Failed(val displayName: String, val message: String) : ProcessOutcome()
    data object Cancelled : ProcessOutcome()
}

expect object ImageToolkit {
    suspend fun pickImages(): List<PickedImage>

    suspend fun loadPreviews(
        images: List<PickedImage>,
        maxEdge: Int = 720,
    ): List<ImagePreviewItem>

    /** Preview rápido (thumbnail) para atualizar a UI em tempo real. */
    suspend fun livePreviews(
        images: List<PickedImage>,
        request: ProcessRequest,
        maxEdge: Int = 512,
    ): List<LivePreview>

    suspend fun processImages(
        images: List<PickedImage>,
        request: ProcessRequest,
        onProgress: (done: Int, total: Int) -> Unit,
    ): List<ProcessResult>

    suspend fun saveProcessed(
        images: List<ProcessedImage>,
        onProgress: (done: Int, total: Int) -> Unit,
    ): List<ProcessOutcome>
}
