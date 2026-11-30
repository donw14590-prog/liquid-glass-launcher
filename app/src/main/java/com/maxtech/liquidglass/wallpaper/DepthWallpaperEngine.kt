package com.maxtech.liquidglass.wallpaper

import android.graphics.Bitmap
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.segmentation.subject.SubjectSegmentation
import com.google.mlkit.vision.segmentation.subject.SubjectSegmenterOptions
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

data class DepthWallpaperLayers(
    val background: Bitmap,
    val foregroundSubject: Bitmap?
)

class DepthWallpaperEngine {
    private val segmenter = SubjectSegmentation.getClient(
        SubjectSegmenterOptions.Builder()
            .enableForegroundBitmap()
            .build()
    )

    suspend fun extractDepthLayers(sourceBitmap: Bitmap): DepthWallpaperLayers =
        suspendCancellableCoroutine { continuation ->
            val image = InputImage.fromBitmap(sourceBitmap, 0)
            segmenter.process(image)
                .addOnSuccessListener { result ->
                    continuation.resume(
                        DepthWallpaperLayers(
                            background = sourceBitmap,
                            foregroundSubject = result.foregroundBitmap
                        )
                    )
                }
                .addOnFailureListener {
                    continuation.resume(DepthWallpaperLayers(sourceBitmap, null))
                }
        }
}
