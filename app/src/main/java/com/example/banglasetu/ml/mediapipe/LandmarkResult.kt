package com.example.banglasetu.ml.mediapipe

import com.google.mediapipe.tasks.vision.handlandmarker.HandLandmarkerResult

data class LandmarkResult(
    val results: List<HandLandmarkerResult>,
    val inferenceTime: Long,
    val inputImageHeight: Int,
    val inputImageWidth: Int,
    val rotationDegrees: Int = 0,
    val isFlipped: Boolean = false,
    val currentLabelBen: String = "",
    val currentLabelEng: String = "",
    val confidence: Float = 0f
)
