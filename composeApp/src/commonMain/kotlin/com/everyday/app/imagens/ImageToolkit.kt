package com.everyday.app.imagens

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

sealed class ProcessOutcome {
    data class Saved(val pathLabel: String) : ProcessOutcome()
    data class Failed(val displayName: String, val message: String) : ProcessOutcome()
    data object Cancelled : ProcessOutcome()
}

expect object ImageToolkit {
    suspend fun pickImages(): List<PickedImage>

    suspend fun processAndSave(
        images: List<PickedImage>,
        request: ProcessRequest,
        onProgress: (done: Int, total: Int) -> Unit,
    ): List<ProcessOutcome>
}
