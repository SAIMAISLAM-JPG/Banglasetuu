package com.example.banglasetu.ui

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Cameraswitch
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.example.banglasetu.ml.mediapipe.HandLandmarkerHelper
import com.example.banglasetu.ml.mediapipe.LandmarkOverlay
import com.example.banglasetu.ml.mediapipe.LandmarkResult
import java.util.concurrent.Executors

@Composable
fun CameraScreen(viewModel: DetectionViewModel, onBack: () -> Unit) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val cameraProviderFuture = remember { ProcessCameraProvider.getInstance(context) }
    val backgroundExecutor = remember { Executors.newSingleThreadExecutor() }

    var landmarkResult by remember { mutableStateOf<LandmarkResult?>(null) }
    var lastAddedSign by remember { mutableStateOf("") }
    var stabilityCounter by remember { mutableStateOf(0) }
    var cameraSelector by remember { mutableStateOf(CameraSelector.DEFAULT_BACK_CAMERA) }

    LaunchedEffect(landmarkResult) {
        val currentSign = landmarkResult?.currentLabelEng ?: ""
        if (currentSign.isNotEmpty()) {
            if (currentSign == lastAddedSign) {
                stabilityCounter++
                if (stabilityCounter == 15) {
                    viewModel.addDetection(
                        landmarkResult!!.currentLabelEng,
                        landmarkResult!!.currentLabelBen,
                        landmarkResult!!.confidence
                    )
                }
            } else {
                lastAddedSign = currentSign
                stabilityCounter = 0
            }
        }
    }

    val handLandmarkerHelper = remember {
        try {
            HandLandmarkerHelper(
                context = context,
                handLandmarkerHelperListener = object : HandLandmarkerHelper.LandmarkerListener {
                    override fun onError(error: String) {
                        android.util.Log.e("BanglaSetu", "MediaPipe Error: $error")
                    }
                    override fun onResults(resultBundle: LandmarkResult) {
                        landmarkResult = resultBundle
                    }
                }
            )
        } catch (e: Throwable) {
            android.util.Log.e("BanglaSetu", "MediaPipe init failed", e)
            null
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            handLandmarkerHelper?.clear()
            backgroundExecutor.shutdown()
        }
    }

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA)
                    == PackageManager.PERMISSION_GRANTED
        )
    }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { granted -> hasCameraPermission = granted }
    )

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) launcher.launch(Manifest.permission.CAMERA)
    }

    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {

        if (hasCameraPermission) {

            // KEY FIX: Wrap PreviewView + LandmarkOverlay together in the SAME Box.
            // This ensures the overlay canvas has IDENTICAL bounds to the preview surface.
            // Previously the overlay was on the outer Box (full screen) while the
            // PreviewView was a sibling — so their coordinate spaces didn't match.
            Box(
                modifier = Modifier.fillMaxSize()
            ) {
                AndroidView(
                    factory = { ctx ->
                        PreviewView(ctx).apply {
                            scaleType = PreviewView.ScaleType.FILL_CENTER
                            android.util.Log.d("SCALE_CHECK", "ScaleType set to: $scaleType")  // add this
                        }
                    },
                    update = { previewView ->
                        val executor = ContextCompat.getMainExecutor(context)
                        cameraProviderFuture.addListener({
                            val cameraProvider = cameraProviderFuture.get()

                            val resolutionSelector =
                                androidx.camera.core.resolutionselector.ResolutionSelector.Builder()
                                    .setAspectRatioStrategy(
                                        androidx.camera.core.resolutionselector.AspectRatioStrategy
                                            .RATIO_4_3_FALLBACK_AUTO_STRATEGY
                                    )
                                    .build()

                            val preview = Preview.Builder()
                                .setResolutionSelector(resolutionSelector)
                                .build().also {
                                    it.setSurfaceProvider(previewView.surfaceProvider)
                                }

                            val imageAnalyzer = ImageAnalysis.Builder()
                                .setResolutionSelector(resolutionSelector)
                                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                                .setOutputImageFormat(ImageAnalysis.OUTPUT_IMAGE_FORMAT_RGBA_8888)
                                .build()
                                .also {
                                    it.setAnalyzer(backgroundExecutor) { imageProxy ->
                                        handLandmarkerHelper?.detectLiveStream(
                                            imageProxy,
                                            cameraSelector == CameraSelector.DEFAULT_FRONT_CAMERA
                                        )
                                    }
                                }

                            try {
                                cameraProvider.unbindAll()
                                cameraProvider.bindToLifecycle(
                                    lifecycleOwner,
                                    cameraSelector,
                                    preview,
                                    imageAnalyzer
                                )
                            } catch (e: Exception) {
                                android.util.Log.e("CameraScreen", "Binding failed", e)
                            }
                        }, executor)
                    },
                    modifier = Modifier.fillMaxSize()
                )

                // Overlay is now scoped to the same Box as PreviewView,
                // so its canvas size == PreviewView size. No offset mismatch.
                LandmarkOverlay(
                    results = landmarkResult,
                    modifier = Modifier.fillMaxSize()
                )
            }

        } else {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Camera permission is required", color = Color.White)
                Spacer(modifier = Modifier.height(16.dp))
                Button(onClick = { launcher.launch(Manifest.permission.CAMERA) }) {
                    Text("Grant Permission")
                }
            }
        }

        // UI controls float above everything on the outer Box
        IconButton(
            onClick = onBack,
            modifier = Modifier.align(Alignment.TopStart).padding(16.dp)
        ) {
            Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
        }

        if (hasCameraPermission) {
            IconButton(
                onClick = {
                    cameraSelector = if (cameraSelector == CameraSelector.DEFAULT_BACK_CAMERA)
                        CameraSelector.DEFAULT_FRONT_CAMERA
                    else
                        CameraSelector.DEFAULT_BACK_CAMERA
                },
                modifier = Modifier.align(Alignment.TopEnd).padding(16.dp)
            ) {
                Icon(Icons.Default.Cameraswitch, contentDescription = "Switch Camera", tint = Color.White)
            }

            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 48.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.Black.copy(0.7f))
                        .padding(horizontal = 24.dp, vertical = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            "Detected Sign:",
                            color = Color.White.copy(alpha = 0.7f),
                            fontSize = 14.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            landmarkResult?.currentLabelBen?.ifEmpty { "--" } ?: "--",
                            color = Color(0xFFFFD54F),
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                if (landmarkResult?.currentLabelEng?.isNotEmpty() == true) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            "English: ${landmarkResult?.currentLabelEng}",
                            color = Color.White.copy(alpha = 0.7f),
                            fontSize = 16.sp
                        )
                        Text(
                            "Confidence: ${(landmarkResult!!.confidence * 100).toInt()}%",
                            color = Color.Green.copy(alpha = 0.7f),
                            fontSize = 12.sp,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    "ক্যামেরা সামনে হাত রাখুন",
                    color = Color.White.copy(alpha = 0.6f),
                    fontSize = 12.sp
                )
            }
        }
    }
}