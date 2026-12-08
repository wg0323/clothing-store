package com.clothingstore.app.ui

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.clothingstore.app.BuildConfig
import com.clothingstore.app.data.ApiException
import com.clothingstore.app.data.AppContainer
import com.clothingstore.app.data.QrScanResponse
import com.clothingstore.app.ui.theme.Danger
import com.clothingstore.app.ui.theme.Muted
import com.clothingstore.app.ui.theme.Paper
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import kotlinx.coroutines.launch
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScanScreen(
    container: AppContainer,
    nickname: String,
    onBack: () -> Unit,
    onDone: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> hasPermission = granted }

    var processing by remember { mutableStateOf(false) }
    var pendingTicket by remember { mutableStateOf<String?>(null) }
    var pendingInfo by remember { mutableStateOf<QrScanResponse?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var cooldownUntil by remember { mutableLongStateOf(0L) }
    var confirming by remember { mutableStateOf(false) }
    var sheetError by remember { mutableStateOf<String?>(null) }
    var manualInput by remember { mutableStateOf(false) }
    var manualText by remember { mutableStateOf("") }

    fun cancelPending() {
        val ticket = pendingTicket
        pendingTicket = null
        pendingInfo = null
        sheetError = null
        if (ticket != null) {
            scope.launch { runCatching { container.qrRepository.cancel(ticket) } }
        }
    }

    fun confirmPending() {
        val ticket = pendingTicket ?: return
        confirming = true
        sheetError = null
        scope.launch {
            try {
                container.qrRepository.confirm(ticket)
                Toast.makeText(context, "网页端已登录", Toast.LENGTH_SHORT).show()
                pendingTicket = null
                pendingInfo = null
                onDone()
            } catch (exception: ApiException) {
                sheetError = messageFor(exception)
            } catch (exception: Exception) {
                sheetError = "Cannot reach the server"
            } finally {
                confirming = false
            }
        }
    }

    fun handleRaw(raw: String) {
        if (processing || pendingTicket != null) {
            return
        }
        if (System.currentTimeMillis() < cooldownUntil) {
            return
        }
        val ticket = extractTicket(raw)
        if (ticket == null) {
            error = "This is not a SHOP.CO sign-in code"
            cooldownUntil = System.currentTimeMillis() + 2000
            return
        }
        processing = true
        error = null
        scope.launch {
            try {
                val info = container.qrRepository.scan(ticket, deviceName())
                pendingTicket = ticket
                pendingInfo = info
            } catch (exception: ApiException) {
                error = messageFor(exception)
                cooldownUntil = System.currentTimeMillis() + 2000
            } catch (exception: Exception) {
                error = "Cannot reach the server. Check the backend address."
                cooldownUntil = System.currentTimeMillis() + 2000
            } finally {
                processing = false
            }
        }
    }

    LaunchedEffect(Unit) {
        if (!hasPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        if (hasPermission) {
            CameraPreview(
                onQr = { raw -> handleRaw(raw) },
                modifier = Modifier.fillMaxSize()
            )
            ScanMask(modifier = Modifier.fillMaxSize())
            if (processing) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                    color = Color.White
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Camera access is needed to scan the sign-in code.",
                    color = Color.White,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(16.dp))
                Button(
                    onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = Color.Black
                    )
                ) {
                    Text("Allow camera")
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = "Close",
                    tint = Color.White
                )
            }
            Text(
                text = "Scan QR code",
                color = Color.White,
                style = MaterialTheme.typography.titleLarge
            )
            Spacer(Modifier.weight(1f))
            if (BuildConfig.DEBUG) {
                TextButton(onClick = { manualInput = true }) {
                    Text(text = "Manual", color = Color.White)
                }
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 32.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (error != null) {
                Text(
                    text = error!!,
                    color = Color(0xFFFFB4AB),
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(10.dp))
            }
            Text(
                text = "Point the camera at the QR code on the web sign-in page.",
                color = Color.White.copy(alpha = 0.85f),
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center
            )
        }
    }

    if (pendingTicket != null && pendingInfo != null) {
        ModalBottomSheet(
            onDismissRequest = { cancelPending() },
            sheetState = sheetState,
            containerColor = Paper
        ) {
            val info = pendingInfo!!
            Column(
                modifier = Modifier
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 32.dp)
            ) {
                Text(
                    text = "确认在网页端登录？",
                    style = MaterialTheme.typography.headlineMedium
                )
                Spacer(Modifier.height(16.dp))
                InfoRow("浏览器", info.webAgent)
                Spacer(Modifier.height(10.dp))
                InfoRow("IP", info.webIp)
                Spacer(Modifier.height(10.dp))
                InfoRow("账号", nickname)
                Spacer(Modifier.height(16.dp))
                Text(
                    text = "只有在你本人发起这次登录时才确认。二维码约 ${(info.expiresIn + 59) / 60} 分钟内有效。",
                    color = Muted,
                    style = MaterialTheme.typography.bodySmall
                )
                if (sheetError != null) {
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = sheetError!!,
                        color = Danger,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                Spacer(Modifier.height(20.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinePillButton(
                        text = "取消",
                        onClick = { cancelPending() },
                        modifier = Modifier.weight(1f)
                    )
                    PillButton(
                        text = "确认",
                        onClick = { confirmPending() },
                        modifier = Modifier.weight(1f),
                        loading = confirming
                    )
                }
            }
        }
    }

    if (manualInput) {
        AlertDialog(
            onDismissRequest = { manualInput = false },
            title = { Text("Sign-in code") },
            text = {
                OutlinedTextField(
                    value = manualText,
                    onValueChange = { manualText = it },
                    singleLine = true,
                    placeholder = { Text("http://.../login?qr=...") }
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    manualInput = false
                    handleRaw(manualText)
                }) { Text("Scan") }
            },
            dismissButton = {
                TextButton(onClick = { manualInput = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth()) {
        Text(
            text = label,
            color = Muted,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.width(80.dp)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun ScanMask(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val hole = size.minDimension * 0.62f
        val left = (size.width - hole) / 2f
        val top = (size.height - hole) / 2f
        val mask = Color.Black.copy(alpha = 0.55f)
        drawRect(mask, Offset.Zero, Size(size.width, top))
        drawRect(mask, Offset(0f, top + hole), Size(size.width, size.height - top - hole))
        drawRect(mask, Offset(0f, top), Size(left, hole))
        drawRect(mask, Offset(left + hole, top), Size(size.width - left - hole, hole))

        val stroke = 3.dp.toPx()
        val corner = 28.dp.toPx()
        val white = Color.White
        drawLine(white, Offset(left, top + corner), Offset(left, top), strokeWidth = stroke)
        drawLine(white, Offset(left, top), Offset(left + corner, top), strokeWidth = stroke)
        drawLine(white, Offset(left + hole - corner, top), Offset(left + hole, top), strokeWidth = stroke)
        drawLine(white, Offset(left + hole, top), Offset(left + hole, top + corner), strokeWidth = stroke)
        drawLine(white, Offset(left, top + hole - corner), Offset(left, top + hole), strokeWidth = stroke)
        drawLine(white, Offset(left, top + hole), Offset(left + corner, top + hole), strokeWidth = stroke)
        drawLine(
            white,
            Offset(left + hole - corner, top + hole),
            Offset(left + hole, top + hole),
            strokeWidth = stroke
        )
        drawLine(
            white,
            Offset(left + hole, top + hole - corner),
            Offset(left + hole, top + hole),
            strokeWidth = stroke
        )
    }
}

@Composable
private fun CameraPreview(onQr: (String) -> Unit, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val previewView = remember {
        PreviewView(context).apply { scaleType = PreviewView.ScaleType.FILL_CENTER }
    }
    val latestOnQr by rememberUpdatedState(onQr)
    val analyzer = remember { QrAnalyzer { raw -> latestOnQr(raw) } }

    DisposableEffect(Unit) {
        val providerFuture = ProcessCameraProvider.getInstance(context)
        val executor = Executors.newSingleThreadExecutor()
        providerFuture.addListener({
            val provider = providerFuture.get()
            val preview = Preview.Builder().build().also {
                it.setSurfaceProvider(previewView.surfaceProvider)
            }
            val analysis = ImageAnalysis.Builder()
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                .build()
            analysis.setAnalyzer(executor, analyzer)
            runCatching {
                provider.unbindAll()
                provider.bindToLifecycle(
                    lifecycleOwner,
                    CameraSelector.DEFAULT_BACK_CAMERA,
                    preview,
                    analysis
                )
            }
        }, ContextCompat.getMainExecutor(context))

        onDispose {
            runCatching {
                if (providerFuture.isDone) {
                    providerFuture.get().unbindAll()
                }
            }
            executor.shutdown()
            analyzer.close()
        }
    }

    AndroidView(factory = { previewView }, modifier = modifier)
}

private class QrAnalyzer(private val onQr: (String) -> Unit) : ImageAnalysis.Analyzer {

    private val scanner = BarcodeScanning.getClient(
        BarcodeScannerOptions.Builder()
            .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
            .build()
    )
    private val busy = AtomicBoolean(false)

    @OptIn(ExperimentalGetImage::class)
    override fun analyze(image: ImageProxy) {
        if (!busy.compareAndSet(false, true)) {
            image.close()
            return
        }
        val mediaImage = image.image
        if (mediaImage == null) {
            busy.set(false)
            image.close()
            return
        }
        val input = InputImage.fromMediaImage(mediaImage, image.imageInfo.rotationDegrees)
        scanner.process(input)
            .addOnSuccessListener { barcodes ->
                barcodes.firstOrNull()?.rawValue?.let(onQr)
            }
            .addOnCompleteListener {
                busy.set(false)
                image.close()
            }
    }

    fun close() {
        scanner.close()
    }
}

private fun extractTicket(raw: String): String? {
    val uri = runCatching { Uri.parse(raw) }.getOrNull() ?: return null
    return uri.getQueryParameter("qr")?.takeIf { it.isNotBlank() }
}

private fun deviceName(): String {
    val name = "${Build.MANUFACTURER} ${Build.MODEL} · Android ${Build.VERSION.RELEASE}"
    return name.take(64)
}

private fun messageFor(exception: ApiException): String = when (exception.code) {
    40100 -> "登录已过期，请重新登录"
    40400 -> "二维码已过期，请在网页端刷新"
    40901 -> "二维码状态已变化，请重新扫描"
    40902 -> "二维码已被其他账号扫描"
    42900 -> "尝试次数过多，请稍后再试"
    else -> exception.message
}
