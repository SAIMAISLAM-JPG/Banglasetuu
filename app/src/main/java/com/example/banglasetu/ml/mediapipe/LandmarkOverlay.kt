package com.example.banglasetu.ml.mediapipe

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import com.google.mediapipe.tasks.vision.handlandmarker.HandLandmarker

@Composable
fun LandmarkOverlay(
    results: LandmarkResult?,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.fillMaxSize()) {

        if (results == null || results.results.isEmpty()) return@Canvas

        val isFlipped = results.isFlipped
        val rotationDegrees = results.rotationDegrees

        // Determine if landscape sensor-native image is rotated to portrait
        val isRotated = rotationDegrees == 90 || rotationDegrees == 270
        val frameWidth = if (isRotated) results.inputImageHeight else results.inputImageWidth
        val frameHeight = if (isRotated) results.inputImageWidth else results.inputImageHeight

        // Avoid division by zero
        val scale = if (frameWidth > 0 && frameHeight > 0) {
            val scaleX = size.width / frameWidth.toFloat()
            val scaleY = size.height / frameHeight.toFloat()
            maxOf(scaleX, scaleY)
        } else {
            1.0f
        }

        val scaledWidth = frameWidth * scale
        val scaledHeight = frameHeight * scale
        val offsetX = (size.width - scaledWidth) / 2f
        val offsetY = (size.height - scaledHeight) / 2f

        results.results.forEach { handResult ->
            handResult.landmarks().forEach { landmarks ->

                fun mapPoint(normX: Float, normY: Float): Offset {
                    // 1. Rotate coordinates based on screen rotation relative to sensor native orientation
                    var rotX = normX
                    var rotY = normY

                    when (rotationDegrees) {
                        90 -> {
                            rotX = 1f - normY
                            rotY = normX
                        }
                        180 -> {
                            rotX = 1f - normX
                            rotY = 1f - normY
                        }
                        270 -> {
                            rotX = normY
                            rotY = 1f - normX
                        }
                    }

                    // 2. Mirror horizontally if front camera is used (mirrored preview)
                    if (isFlipped) {
                        rotX = 1f - rotX
                    }

                    // 3. Map to full-screen PreviewView bounds (applying FILL_CENTER scale and crop offsets)
                    val x = offsetX + (rotX * scaledWidth)
                    val y = offsetY + (rotY * scaledHeight)
                    return Offset(x, y)
                }

                HandLandmarker.HAND_CONNECTIONS.forEach { connection ->
                    val start = landmarks[connection.start()]
                    val end = landmarks[connection.end()]
                    drawLine(
                        color = Color.White,
                        start = mapPoint(start.x(), start.y()),
                        end = mapPoint(end.x(), end.y()),
                        strokeWidth = 6f,
                        cap = StrokeCap.Round
                    )
                }

                landmarks.forEach { landmark ->
                    drawCircle(
                        color = Color(0xFFFFD54F),
                        radius = 8f,
                        center = mapPoint(landmark.x(), landmark.y())
                    )
                }
            }
        }
    }
}
