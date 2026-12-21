package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.DocumentScanner
import androidx.compose.material.icons.rounded.FlashOff
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.R
import com.example.data.ScanMode
import java.io.File

@Composable
fun CameraScreen(
    scanMode: ScanMode,
    onModeChange: (ScanMode) -> Unit,
    createOutputFile: () -> File,
    onCapturedFile: (File) -> Unit,
    onPickFromGallery: () -> Unit,
    onUseSampleFrame: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        )
    }
    var cameraError by remember { mutableStateOf<String?>(null) }
    var flashEnabled by remember { mutableStateOf(false) }
    var isCapturing by remember { mutableStateOf(false) }
    var boundCamera by remember { mutableStateOf<Camera?>(null) }
    val imageCapture = remember {
        ImageCapture.Builder()
            .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
            .build()
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
    }

    DisposableEffect(flashEnabled, boundCamera) {
        runCatching {
            boundCamera?.cameraControl?.enableTorch(flashEnabled)
        }
        onDispose { }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF071214))
    ) {
        if (hasCameraPermission && cameraError == null) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { ctx ->
                    val previewView = PreviewView(ctx).apply {
                        scaleType = PreviewView.ScaleType.FILL_CENTER
                    }
                    val future = ProcessCameraProvider.getInstance(ctx)
                    future.addListener({
                        runCatching {
                            val provider = future.get()
                            val preview = Preview.Builder().build().also {
                                it.setSurfaceProvider(previewView.surfaceProvider)
                            }
                            provider.unbindAll()
                            boundCamera = provider.bindToLifecycle(
                                lifecycleOwner,
                                CameraSelector.DEFAULT_BACK_CAMERA,
                                preview,
                                imageCapture
                            )
                        }.onFailure { err ->
                            cameraError = err.localizedMessage ?: "تعذّر تشغيل الكاميرا الخلفية على هذا الجهاز"
                        }
                    }, ContextCompat.getMainExecutor(ctx))
                    previewView
                }
            )
            OpticalViewfinderOverlay(mode = scanMode)
        } else {
            CameraUnavailableFallback(
                hasPermission = hasCameraPermission,
                errorMessage = cameraError,
                onRequestPermission = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                onPickFromGallery = onPickFromGallery,
                onUseSampleFrame = onUseSampleFrame
            )
        }

        // Top controls
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = Color.Black.copy(alpha = 0.48f),
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = "معاينة ذكية • اعرف",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }

                if (hasCameraPermission && cameraError == null) {
                    Surface(
                        color = Color.Black.copy(alpha = 0.48f),
                        shape = CircleShape
                    ) {
                        IconButton(
                            onClick = { flashEnabled = !flashEnabled },
                            modifier = Modifier.testTag("camera_flash_toggle")
                        ) {
                            Icon(
                                imageVector = if (flashEnabled) Icons.Rounded.FlashOn else Icons.Rounded.FlashOff,
                                contentDescription = if (flashEnabled) "إيقاف الفلاش" else "تشغيل الفلاش",
                                tint = if (flashEnabled) Color(0xFFF4B66A) else Color.White
                            )
                        }
                    }
                }
            }

            // Scan mode selector
            Surface(
                color = Color.Black.copy(alpha = 0.56f),
                shape = RoundedCornerShape(50)
            ) {
                Row(
                    modifier = Modifier.padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    ScanMode.entries.forEach { mode ->
                        val selected = scanMode == mode
                        Surface(
                            color = if (selected) Color(0xFFF4B66A) else Color.Transparent,
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .testTag("camera_mode_${mode.id}")
                                .clickable { onModeChange(mode) }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = if (mode == ScanMode.OCR) Icons.Rounded.DocumentScanner else Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = if (selected) Color(0xFF281600) else Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = mode.labelAr,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) Color(0xFF281600) else Color.White
                                )
                            }
                        }
                    }
                }
            }
        }

        // Bottom shutter & gallery controls
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(Color.Black.copy(alpha = 0.52f))
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = scanMode.hintAr,
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.88f),
                textAlign = TextAlign.Center
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Gallery picker
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Surface(
                        color = Color.White.copy(alpha = 0.16f),
                        shape = CircleShape,
                        modifier = Modifier
                            .size(52.dp)
                            .testTag("camera_gallery_button")
                            .clickable(onClick = onPickFromGallery)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.PhotoLibrary,
                                contentDescription = "اختر صورة من المعرض",
                                tint = Color.White
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "المعرض",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }

                // Shutter button
                Box(
                    modifier = Modifier
                        .size(78.dp)
                        .clip(CircleShape)
                        .border(3.5.dp, Color.White, CircleShape)
                        .padding(6.dp)
                        .clip(CircleShape)
                        .background(if (isCapturing) Color(0xFFF4B66A) else Color.White)
                        .testTag("camera_shutter_button")
                        .clickable(enabled = !isCapturing) {
                            if (hasCameraPermission && cameraError == null) {
                                isCapturing = true
                                val outputFile = createOutputFile()
                                val options = ImageCapture.OutputFileOptions.Builder(outputFile).build()
                                imageCapture.takePicture(
                                    options,
                                    ContextCompat.getMainExecutor(context),
                                    object : ImageCapture.OnImageSavedCallback {
                                        override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                                            isCapturing = false
                                            onCapturedFile(outputFile)
                                        }

                                        override fun onError(exception: ImageCaptureException) {
                                            isCapturing = false
                                            onUseSampleFrame()
                                        }
                                    }
                                )
                            } else {
                                onUseSampleFrame()
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CameraAlt,
                        contentDescription = "التقاط وتحليل الصورة",
                        tint = Color(0xFF095763),
                        modifier = Modifier.size(30.dp)
                    )
                }

                // Sample analysis button for quick preview
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Surface(
                        color = Color(0xFFF4B66A).copy(alpha = 0.25f),
                        shape = CircleShape,
                        modifier = Modifier
                            .size(52.dp)
                            .testTag("camera_sample_button")
                            .clickable(onClick = onUseSampleFrame)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = "تجربة تحليل نموذج",
                                tint = Color(0xFFF4B66A)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "تجربة",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }
            }
        }
    }
}

@Composable
private fun OpticalViewfinderOverlay(mode: ScanMode) {
    val transition = rememberInfiniteTransition(label = "scanLine")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scanProgress"
    )

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        val boxWidth = if (mode == ScanMode.OCR) 290.dp else 250.dp
        val boxHeight = if (mode == ScanMode.OCR) 190.dp else 250.dp
        Canvas(
            modifier = Modifier
                .width(boxWidth)
                .height(boxHeight)
        ) {
            val corner = 34.dp.toPx()
            val stroke = 4.dp.toPx()
            val color = Color(0xFFF4B66A)
            val w = size.width
            val h = size.height

            // Top-left
            drawLine(color, Offset(0f, 0f), Offset(corner, 0f), stroke, StrokeCap.Round)
            drawLine(color, Offset(0f, 0f), Offset(0f, corner), stroke, StrokeCap.Round)
            // Top-right
            drawLine(color, Offset(w, 0f), Offset(w - corner, 0f), stroke, StrokeCap.Round)
            drawLine(color, Offset(w, 0f), Offset(w, corner), stroke, StrokeCap.Round)
            // Bottom-left
            drawLine(color, Offset(0f, h), Offset(corner, h), stroke, StrokeCap.Round)
            drawLine(color, Offset(0f, h), Offset(0f, h - corner), stroke, StrokeCap.Round)
            // Bottom-right
            drawLine(color, Offset(w, h), Offset(w - corner, h), stroke, StrokeCap.Round)
            drawLine(color, Offset(w, h), Offset(w, h - corner), stroke, StrokeCap.Round)

            // Moving laser line
            val y = h * progress
            drawLine(
                color = Color(0xAA66D3E0),
                start = Offset(14.dp.toPx(), y),
                end = Offset(w - 14.dp.toPx(), y),
                strokeWidth = 2.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
private fun CameraUnavailableFallback(
    hasPermission: Boolean,
    errorMessage: String?,
    onRequestPermission: () -> Unit,
    onPickFromGallery: () -> Unit,
    onUseSampleFrame: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            color = Color(0xFF0E3E47),
            shape = CircleShape,
            modifier = Modifier.size(92.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.CameraAlt,
                    contentDescription = null,
                    tint = Color(0xFFF4B66A),
                    modifier = Modifier.size(44.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(18.dp))
        Text(
            text = if (!hasPermission) stringResource(R.string.camera_permission_title) else "الكاميرا غير متوفرة حالياً",
            style = MaterialTheme.typography.headlineSmall,
            color = Color.White,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = if (!hasPermission) {
                stringResource(R.string.camera_permission_body)
            } else {
                errorMessage ?: "يمكنك اختيار صورة من معرض هاتفك أو تجربة تحليل صورة نموذجية."
            },
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White.copy(alpha = 0.78f),
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(22.dp))
        if (!hasPermission) {
            Button(
                onClick = onRequestPermission,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("camera_grant_permission_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFF4B66A),
                    contentColor = Color(0xFF281600)
                )
            ) {
                Text(stringResource(R.string.camera_permission_grant))
            }
            Spacer(modifier = Modifier.height(10.dp))
        }
        OutlinedButton(
            onClick = onPickFromGallery,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, tint = Color.White)
            Spacer(modifier = Modifier.width(8.dp))
            Text(stringResource(R.string.action_pick_gallery), color = Color.White)
        }
        Spacer(modifier = Modifier.height(10.dp))
        OutlinedButton(
            onClick = onUseSampleFrame,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = Color(0xFFF4B66A))
            Spacer(modifier = Modifier.width(8.dp))
            Text("تجربة تحليل نموذج جاهز", color = Color(0xFFF4B66A))
        }
    }
}
