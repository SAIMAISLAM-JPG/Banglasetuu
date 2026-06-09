package com.example.banglasetu.ml.mediapipe

import android.content.Context
import android.graphics.Bitmap
import android.os.SystemClock
import android.util.Log
import androidx.camera.core.ImageProxy
import com.example.banglasetu.ml.SignClassifierHelper
import com.google.mediapipe.framework.image.BitmapImageBuilder
import com.google.mediapipe.framework.image.MPImage
import com.google.mediapipe.tasks.core.BaseOptions
import com.google.mediapipe.tasks.core.Delegate
import com.google.mediapipe.tasks.vision.core.RunningMode
import com.google.mediapipe.tasks.vision.handlandmarker.HandLandmarker
import com.google.mediapipe.tasks.vision.handlandmarker.HandLandmarkerResult
import java.util.concurrent.ConcurrentHashMap

class HandLandmarkerHelper(
    val context: Context,
    val minHandDetectionConfidence: Float = 0.5f,
    val minHandPresenceConfidence: Float = 0.5f,
    val maxNumHands: Int = 1,
    var handLandmarkerHelperListener: LandmarkerListener? = null
) {

    private var handLandmarker: HandLandmarker? = null
    private val signClassifier = SignClassifierHelper(context)

    private val frameMetadataCache = ConcurrentHashMap<Long, FrameMetadata>()
    data class FrameMetadata(
        val rotation: Int,
        val isFlipped: Boolean,
        val imageWidth: Int,   // NEW: actual pixel width of the bitmap sent to MediaPipe
        val imageHeight: Int   // NEW: actual pixel height of the bitmap sent to MediaPipe
    )

    init {
        setupHandLandmarker()
    }

    private fun setupHandLandmarker() {
        val baseOptionBuilder = BaseOptions.builder()
            .setDelegate(Delegate.CPU)
            .setModelAssetPath("hand_landmarker.task")

        try {
            val options = HandLandmarker.HandLandmarkerOptions.builder()
                .setBaseOptions(baseOptionBuilder.build())
                .setMinHandDetectionConfidence(minHandDetectionConfidence)
                .setMinHandPresenceConfidence(minHandPresenceConfidence)
                .setNumHands(maxNumHands)
                .setRunningMode(RunningMode.LIVE_STREAM)
                .setResultListener(this::returnLivestreamResult)
                .setErrorListener(this::returnLivestreamError)
                .build()

            handLandmarker = HandLandmarker.createFromOptions(context, options)
        } catch (e: Exception) {
            Log.e("HandLandmarkerHelper", "MediaPipe init failed", e)
        }
    }

    private fun imageProxyToBitmap(imageProxy: ImageProxy): Bitmap {
        val plane = imageProxy.planes[0]
        val buffer = plane.buffer
        val rowStride = plane.rowStride
        val width = imageProxy.width
        val height = imageProxy.height

        buffer.rewind()

        return if (rowStride == width * 4) {
            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            bitmap.copyPixelsFromBuffer(buffer)
            bitmap
        } else {
            val fullWidth = rowStride / 4
            val bitmapWithStride = Bitmap.createBitmap(fullWidth, height, Bitmap.Config.ARGB_8888)
            bitmapWithStride.copyPixelsFromBuffer(buffer)
            Bitmap.createBitmap(bitmapWithStride, 0, 0, width, height)
        }
    }

    fun detectLiveStream(imageProxy: ImageProxy, isFrontCamera: Boolean) {
        val landmarker = handLandmarker ?: run {
            imageProxy.close()
            return
        }

        val frameTime = SystemClock.uptimeMillis()
        val rotationDegrees = imageProxy.imageInfo.rotationDegrees

        // FIX #1: Store the ACTUAL bitmap dimensions (before rotation).
        // ImageProxy.width/height are always in the sensor's native orientation.
        val imageWidth = imageProxy.width
        val imageHeight = imageProxy.height

        frameMetadataCache[frameTime] = FrameMetadata(
            rotation = rotationDegrees,
            isFlipped = isFrontCamera,
            imageWidth = imageWidth,
            imageHeight = imageHeight
        )

        try {
            val bitmap = imageProxyToBitmap(imageProxy)
            val mpImage = BitmapImageBuilder(bitmap).build()
            landmarker.detectAsync(mpImage, frameTime)
        } catch (e: Exception) {
            Log.e("HandLandmarkerHelper", "Detection error", e)
            frameMetadataCache.remove(frameTime)
        } finally {
            imageProxy.close()
        }
    }

    private fun returnLivestreamResult(result: HandLandmarkerResult, input: MPImage) {
        val timestamp = result.timestampMs()
        val metadata = frameMetadataCache.remove(timestamp)
            ?: FrameMetadata(0, false, input.width, input.height)

        val count = result.landmarks().size
        var ben = ""
        var eng = ""
        var conf = 0f

        if (count > 0) {
            val landmarks = result.landmarks()[0]
            val classification = signClassifier.classify(landmarks)
            eng = classification.engLabel
            ben = classification.benLabel
            conf = classification.confidence
        }

        handLandmarkerHelperListener?.onResults(
            LandmarkResult(
                results = listOf(result),
                inferenceTime = 0L,
                inputImageHeight = metadata.imageHeight,
                inputImageWidth = metadata.imageWidth,
                rotationDegrees = metadata.rotation,
                isFlipped = metadata.isFlipped,
                currentLabelBen = ben,
                currentLabelEng = eng,
                confidence = conf
            )
        )
    }

    private fun returnLivestreamError(error: RuntimeException) {
        Log.e("HandLandmarkerHelper", "MediaPipe error: ${error.message}")
    }

    fun clear() {
        handLandmarker?.close()
        handLandmarker = null
        signClassifier.close()
        frameMetadataCache.clear()
    }

    interface LandmarkerListener {
        fun onError(error: String)
        fun onResults(resultBundle: LandmarkResult)
    }
}