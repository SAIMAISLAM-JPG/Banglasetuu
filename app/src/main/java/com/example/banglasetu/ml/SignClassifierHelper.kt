package com.example.banglasetu.ml

import android.content.Context
import com.google.mediapipe.tasks.components.containers.NormalizedLandmark
import org.tensorflow.lite.Interpreter
import java.io.FileInputStream
import java.nio.MappedByteBuffer
import java.nio.channels.FileChannel

class SignClassifierHelper(private val context: Context) {

    private var interpreter: Interpreter? = null
    private var labels = listOf<String>()

    init {
        // Initialize the TFLite interpreter and load labels when the app starts
        try {
            interpreter = Interpreter(loadModelFile())
            labels = loadLabels()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // Helper function to load the model.tflite file from assets
    private fun loadModelFile(): MappedByteBuffer {
        val fileDescriptor = context.assets.openFd("model.tflite")
        val inputStream = FileInputStream(fileDescriptor.fileDescriptor)
        val fileChannel = inputStream.channel
        val startOffset = fileDescriptor.startOffset
        val declaredLength = fileDescriptor.declaredLength
        return fileChannel.map(FileChannel.MapMode.READ_ONLY, startOffset, declaredLength)
    }

    // Helper function to load labels.txt from assets
    private fun loadLabels(): List<String> {
        return try {
            context.assets.open("labels.txt").bufferedReader().useLines { it.toList() }
        } catch (e: Exception) {
            emptyList()
        }
    }

    /**
     * Converts MediaPipe landmarks into a flat feature vector.
     * 21 landmarks * 3 coordinates (x, y, z) = 63 features.
     */
    fun extractFeatures(landmarks: List<NormalizedLandmark>): FloatArray {
        val features = FloatArray(63)
        for (i in 0 until minOf(landmarks.size, 21)) {
            features[i * 3] = landmarks[i].x()
            features[i * 3 + 1] = landmarks[i].y()
            features[i * 3 + 2] = landmarks[i].z()
        }
        return features
    }

    /**
     * This is the function called by your MediaPipe analyzer!
     * @param landmarks Array of 63 floats (x1, y1, z1, x2, y2, z2...)
     * @return The predicted Bangla Word String
     */
    fun classifySign(landmarks: FloatArray): String {
        if (interpreter == null || labels.isEmpty()) {
            return "Model not initialized"
        }

        // Your model expects a batch size of 1, and 63 input features
        val input = arrayOf(landmarks)
        
        // Output array will hold the confidence scores for each class
        val output = Array(1) { FloatArray(labels.size) }

        // Run inference!
        interpreter?.run(input, output)

        // Find the index with the highest confidence score
        val maxIndex = output[0].indices.maxByOrNull { output[0][it] } ?: -1

        return if (maxIndex != -1 && output[0][maxIndex] > 0.50) { // 50% confidence threshold
            labels[maxIndex]
        } else {
            "Searching for sign..."
        }
    }

    /**
     * Helper to bridge between MediaPipe landmarks and the classifier.
     * Used by HandLandmarkerHelper.
     */
    fun classify(landmarks: List<NormalizedLandmark>): ClassificationResult {
        if (landmarks.isEmpty()) return ClassificationResult("None", "...", 0f)
        
        val features = extractFeatures(landmarks)
        if (interpreter == null || labels.isEmpty()) {
            return ClassificationResult("Error", "ত্রুটি", 0f)
        }

        val input = arrayOf(features)
        val output = Array(1) { FloatArray(labels.size) }
        interpreter?.run(input, output)

        val maxIndex = output[0].indices.maxByOrNull { output[0][it] } ?: -1
        val confidence = if (maxIndex != -1) output[0][maxIndex] else 0f

        return if (maxIndex != -1 && confidence > 0.50) {
            val label = labels[maxIndex]
            // Note: If labels.txt contains numbers, you might want to map them to Bangla words here
            ClassificationResult(label, label, confidence)
        } else {
            ClassificationResult("Searching...", "খুঁজছি...", confidence)
        }
    }

    data class ClassificationResult(
        val engLabel: String,
        val benLabel: String,
        val confidence: Float
    )

    fun close() {
        interpreter?.close()
    }
}
