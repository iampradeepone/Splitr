package app.splitr.ui.screens

import app.splitr.ui.components.Dur
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.heading
import app.splitr.ui.theme.Radius

import app.splitr.str
import app.splitr.ui.theme.Art
import app.splitr.R
import androidx.compose.ui.res.stringResource
import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.zxing.BarcodeFormat
import com.google.zxing.BinaryBitmap
import com.google.zxing.DecodeHintType
import com.google.zxing.MultiFormatReader
import com.google.zxing.RGBLuminanceSource
import com.google.zxing.ResultPoint
import com.google.zxing.common.HybridBinarizer
import com.journeyapps.barcodescanner.BarcodeCallback
import com.journeyapps.barcodescanner.BarcodeResult
import com.journeyapps.barcodescanner.BarcodeView
import com.journeyapps.barcodescanner.DefaultDecoderFactory
import app.splitr.ui.components.ArrowSLogo
import app.splitr.ui.components.Ic
import app.splitr.ui.components.rememberLoop
import app.splitr.ui.components.rise
import app.splitr.ui.theme.C
import app.splitr.ui.theme.T
import app.splitr.ui.theme.ThemeState
import app.splitr.util.NearbySync
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val Scrim = Art.Scrim
private val Glass = Art.WhiteGlass20
private val GlassBorder = Art.WhiteRing

/**
 * "Scan QR Code": the live camera under a dimmed overlay with a clear scan window,
 * close and torch at the top, Upload from Gallery under the window, and a banner
 * at the bottom explaining what to scan and why.
 */
@Composable
fun ScanScreen(onClose: () -> Unit, onCode: (String) -> Unit, onFile: () -> Unit = {}) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val lifecycle = LocalLifecycleOwner.current.lifecycle

    fun hasCamera() = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
    var cameraOk by remember { mutableStateOf(hasCamera()) }
    var asked by rememberSaveable { mutableStateOf(false) }
    var requestingCamera by rememberSaveable { mutableStateOf(false) }
    // Android only stops asking after two real "Don't allow"s. A prompt closed with Back isn't one,
    // so "Open settings" is offered only once the system has really blocked the prompt: after a
    // refusal that followed an earlier one, or when the answer comes back without a prompt at all.
    val permissionPrefs = remember { context.getSharedPreferences("permissions", android.content.Context.MODE_PRIVATE) }
    var cameraBlocked by rememberSaveable { mutableStateOf(false) }
    var askedAt by rememberSaveable { mutableLongStateOf(0L) }
    val askCamera = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        requestingCamera = false
        cameraOk = hasCamera()
        val rationale = (context as? android.app.Activity)?.shouldShowRequestPermissionRationale(Manifest.permission.CAMERA) == true
        if (rationale) permissionPrefs.edit().putBoolean("camera_refused_once", true).apply()
        val instant = android.os.SystemClock.elapsedRealtime() - askedAt < 300
        cameraBlocked = !granted && !rationale && (instant || permissionPrefs.getBoolean("camera_refused_once", false))
    }
    fun requestCamera() {
        asked = true
        requestingCamera = true
        askedAt = android.os.SystemClock.elapsedRealtime()
        askCamera.launch(Manifest.permission.CAMERA)
    }
    // No prompt on opening: the page says why first, and Allow camera asks (D1)
    DisposableEffect(lifecycle) {
        val observer = LifecycleEventObserver { _, event -> if (event == Lifecycle.Event.ON_RESUME) cameraOk = hasCamera() }
        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer) }
    }

    val hasFlash = remember { context.packageManager.hasSystemFeature(PackageManager.FEATURE_CAMERA_FLASH) }
    var torch by remember { mutableStateOf(false) }
    var done by remember { mutableStateOf(false) }
    var notice by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    var window by remember { mutableStateOf<Rect?>(null) }
    var origin by remember { mutableStateOf(Offset.Zero) }

    LaunchedEffect(notice) { if (notice != null) { delay(2600); notice = null } }

    fun handle(text: String?) {
        if (done) return
        val joinCode = text?.let { NearbySync.parseQr(it) }
        when {
            text == null -> notice = str(R.string.no_qr_code_found_in_the)
            joinCode != null -> {
                done = true
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                onCode(joinCode)
            }
            text.startsWith("upi:", ignoreCase = true) -> notice = str(R.string.thats_a_payment_qr_scan_a)
            else -> notice = str(R.string.not_a_splitr_group_code_try)
        }
    }

    val pickImage = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) scope.launch {
            busy = true
            val text = withContext(Dispatchers.Default) { decodeQrImage(context, uri) }
            busy = false
            handle(text)
        }
    }

    val view = LocalView.current
    DisposableEffect(Unit) {
        val bars = (view.context as? android.app.Activity)?.window?.let { WindowCompat.getInsetsController(it, view) }
        bars?.isAppearanceLightStatusBars = false
        onDispose { bars?.isAppearanceLightStatusBars = !ThemeState.dark }
    }

    val handleLatest by rememberUpdatedState<(String?) -> Unit>(::handle)
    val barcodeView = remember(context) {
        BarcodeView(context).apply {
            decoderFactory = DefaultDecoderFactory(listOf(BarcodeFormat.QR_CODE))
        }
    }
    DisposableEffect(barcodeView) {
        var disposed = false
        barcodeView.decodeContinuous(object : BarcodeCallback {
            override fun barcodeResult(result: BarcodeResult) {
                if (!disposed) handleLatest(result.text)
            }
            override fun possibleResultPoints(resultPoints: MutableList<ResultPoint>) {}
        })
        onDispose {
            disposed = true
            barcodeView.stopDecoding()
        }
    }
    DisposableEffect(lifecycle, cameraOk, barcodeView) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> if (cameraOk) barcodeView.resume()
                Lifecycle.Event.ON_PAUSE -> barcodeView.pause()
                else -> {}
            }
        }
        lifecycle.addObserver(observer)
        if (cameraOk && lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) barcodeView.resume()
        onDispose {
            lifecycle.removeObserver(observer)
            runCatching { barcodeView.setTorch(false) }
            barcodeView.pause()
        }
    }
    LaunchedEffect(torch, cameraOk) { if (cameraOk) runCatching { barcodeView.setTorch(torch) } }

    Box(Modifier.fillMaxSize().background(Color.Black)) {
        if (cameraOk) AndroidView({ barcodeView }, Modifier.fillMaxSize())

        val sweep by rememberLoop(Dur.Ambient, "scanSweep")
        Canvas(
            Modifier.fillMaxSize().onGloballyPositioned { origin = it.positionInRoot() }
                .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen },
        ) {
            drawRect(Scrim)
            val w = window?.translate(-origin) ?: return@Canvas
            val r = CornerRadius(28.dp.toPx())
            drawRoundRect(Color.Transparent, w.topLeft, w.size, r, blendMode = BlendMode.Clear)
            val arm = 34.dp.toPx()
            val stroke = Stroke(4.dp.toPx(), cap = StrokeCap.Round)
            val c = C.BrassOnInk
            val rad = 28.dp.toPx()
            fun corner(x: Float, y: Float, sx: Float, sy: Float) {
                val path = androidx.compose.ui.graphics.Path().apply {
                    moveTo(x, y + sy * arm)
                    lineTo(x, y + sy * rad)
                    quadraticTo(x, y, x + sx * rad, y)
                    lineTo(x + sx * arm, y)
                }
                drawPath(path, c, style = stroke)
            }
            corner(w.left, w.top, 1f, 1f)
            corner(w.right, w.top, -1f, 1f)
            corner(w.left, w.bottom, 1f, -1f)
            corner(w.right, w.bottom, -1f, -1f)
            if (cameraOk && !done) {
                val inset = 18.dp.toPx()
                val t = if (sweep < 0.5f) sweep * 2 else (1 - sweep) * 2
                val y = w.top + inset + (w.height - inset * 2) * t
                drawRect(
                    Brush.verticalGradient(listOf(Color.Transparent, C.OwedOnInk.copy(alpha = 0.28f)), startY = y - 48.dp.toPx(), endY = y),
                    Offset(w.left + inset, y - 48.dp.toPx()), Size(w.width - inset * 2, 48.dp.toPx()),
                )
                drawLine(C.OwedOnInk, Offset(w.left + inset, y), Offset(w.right - inset, y), 2.dp.toPx(), cap = StrokeCap.Round)
            }
        }

        Column(Modifier.fillMaxSize()) {
            // Top bar: close, title, torch (centered via Box)
            Box(
                Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 12.dp, vertical = 8.dp),
            ) {
                GlassButton(Ic.Close, str(R.string.close_scanner), modifier = Modifier.align(Alignment.CenterStart), onClick = onClose)
                Text(
                    stringResource(R.string.join_a_group), style = T.heading.copy(fontSize = 16.sp, color = C.OnCamera),
                    textAlign = TextAlign.Center, modifier = Modifier.align(Alignment.Center),
                )
                if (hasFlash && cameraOk) {
                    GlassButton(
                        if (torch) Ic.Bolt else Ic.BoltOff,
                        if (torch) str(R.string.turn_flashlight_off) else str(R.string.turn_flashlight_on),
                        on = torch,
                        modifier = Modifier.align(Alignment.CenterEnd),
                    ) { torch = !torch }
                }
            }

            BoxWithConstraints(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                val compact = maxHeight < 420.dp
                val side = minOf(maxWidth * (if (compact) 0.45f else 0.72f), maxHeight * (if (compact) 0.46f else 0.56f), 300.dp)
                Column(
                    modifier = if (cameraOk) Modifier else Modifier.widthIn(max = 360.dp).verticalScroll(rememberScrollState()).padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    if (cameraOk) {
                        Box(Modifier.size(side).onGloballyPositioned { window = it.boundsInRoot() })
                    } else {
                        val needsSettings = asked && !requestingCamera && cameraBlocked
                        Icon(Ic.QrIcon, null, tint = C.OnCamera.copy(alpha = 0.8f), modifier = Modifier.size(36.dp))
                        Text(
                            stringResource(if (asked) R.string.camera_permission_required else R.string.scan_your_friends_code), style = T.bodyStrong.copy(color = C.OnCamera),
                            textAlign = TextAlign.Center, modifier = Modifier.padding(top = 12.dp),
                        )
                        Text(
                            stringResource(if (asked) R.string.grant_camera_access_to_scan_qr else R.string.camera_only_reads_the_code),
                            style = T.small.copy(color = C.OnCameraMuted),
                            textAlign = TextAlign.Center, modifier = Modifier.padding(top = 4.dp),
                        )
                        GlassPill(str(if (needsSettings) R.string.open_settings else R.string.allow_camera), null, Modifier.padding(top = 12.dp)) {
                            if (needsSettings) {
                                context.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", context.packageName, null)))
                            } else requestCamera()
                        }
                    }
                    if (busy || cameraOk) {
                        Text(
                            if (busy) str(R.string.scanning_image) else str(R.string.point_at_the_qr_on_your_friends_phone),
                            style = T.body.copy(color = C.OnInkMuted),
                            textAlign = TextAlign.Center, modifier = Modifier.padding(top = if (compact) 8.dp else 20.dp),
                        )
                    }

                }
                androidx.compose.animation.AnimatedVisibility(
                    notice != null,
                    enter = fadeIn() + slideInVertically { -it / 2 }, exit = fadeOut() + slideOutVertically { -it / 2 },
                    modifier = Modifier.align(Alignment.TopCenter).padding(top = 8.dp, start = 24.dp, end = 24.dp),
                ) {
                    Row(
                        Modifier.clip(RoundedCornerShape(999.dp)).background(C.Ember).padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Ic.Info, null, tint = C.OnCamera, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(notice.orEmpty(), style = T.label.copy(color = C.OnCamera))
                    }
                }
            }

            // "No camera handy?" on a paper sheet: open a group file, or a QR saved in photos (the canvas)
            ScanBanner(
                onFile = onFile,
                onPhoto = { pickImage.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
            )
        }
    }
}

@Composable
private fun ScanBanner(onFile: () -> Unit, onPhoto: () -> Unit) {
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)).background(C.Porcelain)
            .navigationBarsPadding().padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 24.dp),
    ) {
        Text(stringResource(R.string.no_camera_handy), style = T.label.copy(fontWeight = FontWeight.SemiBold), modifier = Modifier.semantics { heading() })
        Column(Modifier.padding(top = 10.dp).fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(C.Surface)) {
            JoinOption(Ic.File, str(R.string.open_a_group_file), str(R.string.sent_on_whatsapp_or_email), onFile)
            Box(Modifier.fillMaxWidth().height(1.dp).background(C.Line))
            JoinOption(Ic.Image, str(R.string.choose_from_photos), str(R.string.a_screenshot_of_the_qr), onPhoto)
        }
    }
}

@Composable
private fun JoinOption(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, sub: String, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onClick).padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(40.dp).clip(CircleShape).background(C.Stone), contentAlignment = Alignment.Center) {
            Icon(icon, null, tint = C.Ink, modifier = Modifier.size(18.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = T.bodyStrong.copy(fontSize = 14.sp))
            Text(sub, style = T.small.copy(color = C.Muted))
        }
        Icon(Ic.ChevronRight, null, tint = C.Faint, modifier = Modifier.size(16.dp))
    }
}

@Composable
private fun BannerPoint(icon: ImageVector, label: String, modifier: Modifier) {
    Column(
        modifier.fillMaxHeight().clip(RoundedCornerShape(Radius.md)).background(C.EvergreenTint).padding(horizontal = 8.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center,
    ) {
        Icon(icon, null, tint = C.Evergreen, modifier = Modifier.size(16.dp))
        Text(
            label, style = T.caption.copy(lineHeight = 14.sp, fontWeight = FontWeight.SemiBold, color = C.Ink),
            textAlign = TextAlign.Center, maxLines = 2, modifier = Modifier.padding(top = 4.dp),
        )
    }
}

@Composable
private fun GlassButton(icon: ImageVector, description: String, on: Boolean = false, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val bg by animateColorAsState(if (on) C.BrassOnInk else Glass, label = "glass")
    Box(modifier.size(48.dp), contentAlignment = Alignment.Center) {
        Box(
            Modifier.minimumInteractiveComponentSize().size(44.dp).clip(CircleShape).background(bg).border(1.dp, GlassBorder, CircleShape)
                .clickable(role = Role.Button, onClickLabel = description, onClick = onClick),
            contentAlignment = Alignment.Center,
        ) { Icon(icon, description, tint = if (on) C.OnBrass else Color.White, modifier = Modifier.size(20.dp)) }
    }
}

@Composable
private fun GlassPill(label: String, icon: ImageVector?, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Row(
        modifier.height(48.dp).clip(RoundedCornerShape(999.dp)).background(Glass).border(1.dp, GlassBorder, RoundedCornerShape(999.dp))
            .clickable(role = Role.Button, onClick = onClick).padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Icon(icon, null, tint = C.OnCamera, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(12.dp))
        }
        Text(label, style = T.labelLarge.copy(color = C.OnCamera))
    }
}

private fun decodeQrImage(context: Context, uri: Uri): String? = runCatching {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
    var sample = 1
    while (maxOf(bounds.outWidth, bounds.outHeight) / sample > 1600) sample *= 2
    val bmp = context.contentResolver.openInputStream(uri)?.use {
        BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = sample })
    } ?: return@runCatching null
    val reader = MultiFormatReader().apply {
        setHints(mapOf(DecodeHintType.POSSIBLE_FORMATS to listOf(BarcodeFormat.QR_CODE), DecodeHintType.TRY_HARDER to true))
    }
    val candidates = listOf(bmp, android.graphics.Bitmap.createScaledBitmap(bmp, (bmp.width / 2).coerceAtLeast(1), (bmp.height / 2).coerceAtLeast(1), true))
    for (b in candidates) {
        val pixels = IntArray(b.width * b.height)
        b.getPixels(pixels, 0, b.width, 0, 0, b.width, b.height)
        val source = RGBLuminanceSource(b.width, b.height, pixels)
        val text = runCatching { reader.decodeWithState(BinaryBitmap(HybridBinarizer(source))).text }.getOrNull()
            ?: runCatching { reader.decodeWithState(BinaryBitmap(HybridBinarizer(source.invert()))).text }.getOrNull()
        reader.reset()
        if (text != null) return@runCatching text
    }
    null
}.getOrNull()
