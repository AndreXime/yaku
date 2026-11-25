package com.everyday.app.imagens

actual object ImageToolkit {
    actual suspend fun pickImages(): List<PickedImage> = emptyList()

    actual suspend fun processAndSave(
        images: List<PickedImage>,
        request: ProcessRequest,
        onProgress: (done: Int, total: Int) -> Unit,
    ): List<ProcessOutcome> = emptyList()
}
