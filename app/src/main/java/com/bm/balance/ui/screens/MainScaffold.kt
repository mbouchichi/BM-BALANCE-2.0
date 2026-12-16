package com.bm.balance.ui.screens

import android.Manifest
import android.app.Activity
import android.app.DatePickerDialog
import android.content.ActivityNotFoundException
import android.os.Build
import androidx.compose.runtime.DisposableEffect
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.bm.balance.data.PrefsStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import android.graphics.Matrix
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas as AndroidCanvas
import android.graphics.Color as AndroidColor
import android.graphics.Paint as AndroidPaint
import android.graphics.Path as AndroidPath
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.CloudUpload
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.DocumentScanner
import androidx.compose.material.icons.outlined.Fingerprint
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Label
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Restore
import androidx.compose.material.icons.outlined.RotateRight
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.key
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.fragment.app.FragmentActivity
import com.bm.balance.AdvanceStats
import com.bm.balance.MainViewModel
import com.bm.balance.R
import com.bm.balance.data.AdvanceEntity
import com.bm.balance.data.CategoryEntity
import com.bm.balance.data.ClientEntity
import com.bm.balance.data.ExpenseEntity
import com.bm.balance.data.SettlementTxEntity
import com.bm.balance.drive.GoogleDriveManager
import com.bm.balance.ocr.ReceiptOcrParser
import com.bm.balance.pdf.PdfReportGenerator
import com.bm.balance.ui.components.ThinQCard
import com.bm.balance.ui.components.ThinQDateField
import com.bm.balance.ui.components.ThinQField
import com.bm.balance.ui.components.ThinQDashedEmptyCard
import com.bm.balance.ui.components.ThinQDialogButtons
import com.bm.balance.ui.components.ThinQListRow
import com.bm.balance.ui.components.ThinQSectionLabel
import com.bm.balance.ui.components.ThinQSegmentedControl
import com.bm.balance.ui.components.fmtDh
import com.bm.balance.ui.components.fmtDmy
import com.bm.balance.ui.theme.AccentFocusBorder
import com.bm.balance.ui.theme.AccentIndigo
import com.bm.balance.ui.theme.AccentIndigoSolid
import com.bm.balance.ui.theme.AccentPeriwinkle
import com.bm.balance.ui.theme.CategoryChartPalette
import com.bm.balance.ui.theme.DividerHairline
import com.bm.balance.ui.theme.OledBlack
import com.bm.balance.ui.theme.StatusAmber
import com.bm.balance.ui.theme.StatusCoral
import com.bm.balance.ui.theme.StatusDestructive
import com.bm.balance.ui.theme.SurfaceButtonMuted
import com.bm.balance.ui.theme.SurfaceCard
import com.bm.balance.ui.theme.SurfaceDialog
import com.bm.balance.ui.theme.SurfaceInput
import com.bm.balance.ui.theme.SurfaceInset
import com.bm.balance.ui.theme.TextMuted
import com.bm.balance.ui.theme.TextPrimary
import com.bm.balance.ui.theme.TextSecondary
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.documentscanner.GmsDocumentScannerOptions
import com.google.mlkit.vision.documentscanner.GmsDocumentScanning
import com.google.mlkit.vision.documentscanner.GmsDocumentScanningResult
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import java.time.LocalDate
import java.util.Locale
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.roundToInt

private fun copyUriToInternalFile(context: Context, uri: Uri, subDir: String, prefix: String): String? {
    return try {
        val dir = File(context.filesDir, subDir).apply { mkdirs() }
        val outFile = File(dir, "${prefix}_${System.currentTimeMillis()}.jpg")
        context.contentResolver.openInputStream(uri)?.use { input ->
            FileOutputStream(outFile).use { output -> input.copyTo(output) }
        }
        outFile.absolutePath
    } catch (_: Exception) {
        null
    }
}

private fun rotateImageFile90(path: String): Boolean {
    return try {
        val file = File(path)
        if (!file.exists()) return false
        val bmp = BitmapFactory.decodeFile(path) ?: return false
        val matrix = Matrix().apply { postRotate(90f) }
        val rotated = Bitmap.createBitmap(bmp, 0, 0, bmp.width, bmp.height, matrix, true)
        FileOutputStream(file).use { out ->
            rotated.compress(Bitmap.CompressFormat.JPEG, 92, out)
        }
        if (rotated !== bmp) bmp.recycle()
        rotated.recycle()
        true
    } catch (_: Exception) {
        false
    }
}

private fun createTempPhotoUri(context: Context, prefix: String): Pair<Uri, File> {
    val dir = File(context.cacheDir, "camera").apply { mkdirs() }
    val file = File(dir, "${prefix}_${System.currentTimeMillis()}.jpg")
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    return uri to file
}

private fun showAndroidDatePicker(context: Context, currentIso: String, onPicked: (String) -> Unit) {
    val parsed = runCatching { LocalDate.parse(currentIso) }.getOrElse { LocalDate.now() }
    DatePickerDialog(
        context,
        android.R.style.Theme_DeviceDefault_Dialog_Alert,
        { _, year, month, day ->
            val iso = String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, day)
            onPicked(iso)
        },
        parsed.year,
        parsed.monthValue - 1,
        parsed.dayOfMonth
    ).show()
}

private fun runMlKitOcrOnFile(file: File, onResult: (Double?, String?, String?) -> Unit) {
    try {
        val bmp = BitmapFactory.decodeFile(file.absolutePath)
        if (bmp == null) {
            onResult(null, null, null)
            return
        }
        val image = InputImage.fromBitmap(bmp, 0)
        val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
        recognizer.process(image)
            .addOnSuccessListener { visionText ->
                val p = ReceiptOcrParser.parse(visionText.text)
                onResult(p.amount, p.dateIso, p.categoryKey)
            }
            .addOnFailureListener {
                onResult(null, null, null)
            }
    } catch (_: Exception) {
        onResult(null, null, null)
    }
}

private fun launchBiometricPrompt(
    activity: FragmentActivity,
    onSuccess: () -> Unit,
    onError: (String) -> Unit
) {
    val manager = BiometricManager.from(activity)
    val canAuth = manager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.BIOMETRIC_WEAK)
    if (canAuth != BiometricManager.BIOMETRIC_SUCCESS) {
        onError("Biométrie indisponible sur cet appareil.")
        return
    }
    val executor = ContextCompat.getMainExecutor(activity)
    val prompt = BiometricPrompt(
        activity,
        executor,
        object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                super.onAuthenticationSucceeded(result)
                onSuccess()
            }
            override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                super.onAuthenticationError(errorCode, errString)
                onError(errString.toString())
            }
        }
    )
    val info = BiometricPrompt.PromptInfo.Builder()
        .setTitle("Déverrouiller BM-BALANCE")
        .setSubtitle("Confirme ton identité")
        .setNegativeButtonText("Code PIN")
        .build()
    prompt.authenticate(info)
}

@Composable
private fun thinQFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = AccentFocusBorder,
    unfocusedBorderColor = Color.White.copy(alpha = 0.14f),
    focusedContainerColor = SurfaceInput,
    unfocusedContainerColor = SurfaceInput,
    focusedTextColor = TextPrimary,
    unfocusedTextColor = TextPrimary,
    focusedLabelColor = AccentPeriwinkle,
    unfocusedLabelColor = TextMuted
)

@Composable
private fun LocalBitmapImage(path: String, modifier: Modifier, contentDescription: String, cacheKey: Int = 0) {
    val bmp = remember(path, cacheKey) {
        if (path.isNotBlank() && File(path).exists()) {
            val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(path, opts)
            var sample = 1
            while (opts.outWidth / sample > 1280 || opts.outHeight / sample > 1280) sample *= 2
            BitmapFactory.decodeFile(path, BitmapFactory.Options().apply { inSampleSize = sample })
        } else null
    }
    if (bmp != null) {
        Image(
            bitmap = bmp.asImageBitmap(),
            contentDescription = contentDescription,
            modifier = modifier,
            contentScale = ContentScale.Crop
        )
    }
}

@Composable
private fun EmvChipAndWaves(modifier: Modifier = Modifier) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        Canvas(modifier = Modifier.size(width = 36.dp, height = 26.dp)) {
            drawRoundRect(
                brush = Brush.linearGradient(listOf(Color(0xFFD2D8E2), Color(0xFF9EA6B2), Color(0xFFC8CFD9))),
                cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
            )
            drawRoundRect(
                color = Color(0x553B424D),
                cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                style = Stroke(width = 1.dp.toPx())
            )
            val lc = Color(0x663B424D)
            drawLine(lc, Offset(size.width * 0.34f, 0f), Offset(size.width * 0.34f, size.height), strokeWidth = 1.dp.toPx())
            drawLine(lc, Offset(size.width * 0.66f, 0f), Offset(size.width * 0.66f, size.height), strokeWidth = 1.dp.toPx())
            drawLine(lc, Offset(0f, size.height * 0.5f), Offset(size.width * 0.34f, size.height * 0.5f), strokeWidth = 1.dp.toPx())
            drawLine(lc, Offset(size.width * 0.66f, size.height * 0.5f), Offset(size.width, size.height * 0.5f), strokeWidth = 1.dp.toPx())
        }
        Spacer(Modifier.width(10.dp))
        Canvas(modifier = Modifier.size(18.dp)) {
            val c = Color.White.copy(alpha = 0.55f)
            drawArc(c, -45f, 90f, false, style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round), size = size * 0.45f, topLeft = Offset(0f, size.height * 0.27f))
            drawArc(c, -45f, 90f, false, style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round), size = size * 0.72f, topLeft = Offset(0f, size.height * 0.14f))
            drawArc(c, -45f, 90f, false, style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round), size = size, topLeft = Offset.Zero)
        }
    }
}

private fun cardGradientAndBorder(advance: AdvanceEntity, st: AdvanceStats): Pair<List<Color>, Color> {
    val isOver = st.rest < -0.005
    val isReady = !isOver && abs(st.rest) < 0.01 && st.missingTickets == 0
    return when {
        isOver -> listOf(Color(0xFF69231F), Color(0xFF411615), Color(0xFF230D0E)) to Color(0x66F87171)
        isReady -> listOf(Color(0xFF165E40), Color(0xFF0D3B28), Color(0xFF072116)) to Color(0x664ADE80)
        advance.theme == "titanium" -> listOf(Color(0xFF3A424E), Color(0xFF20252D), Color(0xFF13171D)) to Color(0x38FFFFFF)
        advance.theme == "amethyst" -> listOf(Color(0xFF42296E), Color(0xFF261742), Color(0xFF130B22)) to Color(0x55C084FC)
        advance.theme == "bronze" -> listOf(Color(0xFF523B26), Color(0xFF312216), Color(0xFF19110B)) to Color(0x55F5B951)
        else -> listOf(Color(0xFF1B2D6B), Color(0xFF12204D), Color(0xFF0C1430)) to Color(0x556B8AFF)
    }
}


@Composable
private fun ThinQClosePill(onClick: () -> Unit, text: String = "Fermer") {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(Color.White.copy(alpha = 0.09f))
            .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(999.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 11.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(Icons.Outlined.Close, contentDescription = text, tint = Color.White.copy(alpha = 0.9f), modifier = Modifier.size(14.dp))
        Text(text, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = Color.White.copy(alpha = 0.9f))
    }
}

@Composable
private fun ThinQDialogHeader(title: String, onClose: () -> Unit, closeText: String = "Fermer") {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Color.White, maxLines = 1, modifier = Modifier.weight(1f).padding(end = 8.dp))
        ThinQClosePill(onClick = onClose, text = closeText)
    }
}

@Composable
private fun MetalAdvanceCard(
    advance: AdvanceEntity,
    st: AdvanceStats,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val isClosed = advance.status == "closed"
    val isOver = st.rest < -0.005
    val isReady = !isClosed && !isOver && abs(st.rest) < 0.01 && st.missingTickets == 0
    val (gradient, borderColor) = cardGradientAndBorder(advance, st)
    val badgeText = when {
        isOver -> "Dépassement : ${fmtDh(abs(st.rest))}"
        isClosed -> "✓ Soldée"
        isReady -> "✓ Prête à solder"
        st.missingTickets > 0 -> if (st.missingTickets == 1) "1 dépense sans ticket" else "${st.missingTickets} dépenses sans ticket"
        else -> "✓ Tous les tickets prêts"
    }
    val badgeColor = when {
        isOver -> Color(0xFFFCA5A5)
        isClosed -> Color(0xFFD1FAE5)
        isReady -> Color(0xFF4ADE80)
        st.missingTickets > 0 -> Color(0xFFFDE68A)
        else -> Color(0xFF86EFAC)
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(Brush.linearGradient(gradient))
            .border(1.dp, borderColor, RoundedCornerShape(22.dp))
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val center = Offset(size.width * 0.90f, size.height * 0.16f)
            val ringStroke = Stroke(width = 1.dp.toPx())
            val maxR = size.width * 1.15f
            val step = 18.dp.toPx()
            var r = 16.dp.toPx()
            while (r < maxR) {
                drawCircle(
                    color = Color.White.copy(alpha = 0.055f),
                    radius = r,
                    center = center,
                    style = ringStroke
                )
                r += step
            }
        }
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 15.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    if (isClosed) "AVANCE SOLDÉE" else "AVANCE EN COURS",
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White.copy(alpha = 0.72f),
                    letterSpacing = 0.8.sp
                )
                Text(
                    "N° ${advance.ref}",
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White.copy(alpha = 0.92f)
                )
            }
            Spacer(Modifier.height(10.dp))
            EmvChipAndWaves()
            Spacer(Modifier.height(10.dp))
            Text("Reçue le ${fmtDmy(advance.dateIso)}", fontSize = 11.sp, color = Color.White.copy(alpha = 0.65f))
            Spacer(Modifier.height(1.dp))
            Text(fmtDh(advance.amount), fontSize = 25.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(Color.Black.copy(alpha = 0.30f))
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                if (isOver) {
                    Icon(Icons.Outlined.WarningAmber, contentDescription = null, tint = badgeColor, modifier = Modifier.size(13.dp))
                }
                Text(badgeText, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = badgeColor, maxLines = 1)
            }
        }
    }
}

private data class ExpensePrefill(
    val advanceId: Long,
    val amount: Double? = null,
    val dateIso: String? = null,
    val categoryKey: String? = null,
    val receiptPath: String? = null,
    val hasTicket: Boolean = true
)

@Composable
fun BmBalanceMainScreen(vm: MainViewModel, onToggleFlagSecure: (Boolean) -> Unit) {
    val context = LocalContext.current
    val activity = context as? FragmentActivity
    val scope = rememberCoroutineScope()

    val prefsOrNull by vm.prefsState.collectAsState()
    val dataReady by vm.dataReady.collectAsState()
    if (prefsOrNull == null || !dataReady) {
        Box(modifier = Modifier.fillMaxSize().background(OledBlack), contentAlignment = Alignment.Center) {
            Image(
                painter = painterResource(R.mipmap.ic_launcher_foreground),
                contentDescription = "BM-BALANCE",
                modifier = Modifier.size(72.dp).clip(RoundedCornerShape(20.dp)).background(Color(0xFF0B0E11))
            )
        }
        return
    }
    val prefs = prefsOrNull!!

    val advances by vm.advances.collectAsState()
    val expenses by vm.expenses.collectAsState()
    val settlements by vm.settlements.collectAsState()
    val categories by vm.categories.collectAsState()
    val clients by vm.clients.collectAsState()
    val toastMsg by vm.toastMessage.collectAsState()

    var isLocked by remember { mutableStateOf(prefs.pinEnabled || prefs.bioEnabled) }
    var lastPausedAt by remember { mutableStateOf(0L) }
    var showOnboarding by rememberSaveable { mutableStateOf(!prefs.onboarded) }
    var showQuickAdd by remember { mutableStateOf(false) }
    var showNotifications by remember { mutableStateOf(false) }

    val notifPermLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, prefs.pinEnabled, prefs.bioEnabled) {
        val obs = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_STOP -> lastPausedAt = System.currentTimeMillis()
                Lifecycle.Event.ON_START -> {
                    if ((prefs.pinEnabled || prefs.bioEnabled) && lastPausedAt > 0L && System.currentTimeMillis() - lastPausedAt > 30_000L) {
                        isLocked = true
                    }
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(obs)
        onDispose { lifecycleOwner.lifecycle.removeObserver(obs) }
    }

    LaunchedEffect(Unit) {
        if (prefs.hidePreview) onToggleFlagSecure(true)
        if (isLocked && prefs.bioEnabled && activity != null) {
            launchBiometricPrompt(activity, onSuccess = { isLocked = false }, onError = {})
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    LaunchedEffect(toastMsg) {
        if (toastMsg != null) {
            Toast.makeText(context, toastMsg, Toast.LENGTH_SHORT).show()
            vm.clearToast()
        }
    }

    if (isLocked) {
        LockScreen(
            expectedPin = prefs.pinCode,
            pinEnabled = prefs.pinEnabled,
            bioEnabled = prefs.bioEnabled,
            onUnlock = { isLocked = false },
            onRequestBio = {
                if (activity != null) {
                    launchBiometricPrompt(activity, onSuccess = { isLocked = false }, onError = { vm.showToast(it) })
                }
            }
        )
        return
    }

    var savedPage by rememberSaveable { mutableIntStateOf(0) }
    val pagerState = rememberPagerState(initialPage = savedPage, pageCount = { 4 })
    LaunchedEffect(pagerState.currentPage) { savedPage = pagerState.currentPage }
    var detailAdvId by rememberSaveable { mutableStateOf<Long?>(null) }
    var showNewAdvance by remember { mutableStateOf(false) }
    var editingAdvance by remember { mutableStateOf<AdvanceEntity?>(null) }
    var expensePrefill by remember { mutableStateOf<ExpensePrefill?>(null) }
    var editingExpense by remember { mutableStateOf<ExpenseEntity?>(null) }
    var detailExpense by remember { mutableStateOf<ExpenseEntity?>(null) }
    var scannerTargetAdvId by remember { mutableStateOf<Long?>(null) }
    var showSettlementForAdv by remember { mutableStateOf<AdvanceEntity?>(null) }
    var showSettings by remember { mutableStateOf(false) }
    var showCategories by remember { mutableStateOf(false) }
    var showClients by remember { mutableStateOf(false) }
    var showSecurity by remember { mutableStateOf(false) }
    var showDriveDialog by remember { mutableStateOf(false) }
    var showLocalBackupDialog by remember { mutableStateOf(false) }
    var bilanCatAll by rememberSaveable { mutableStateOf(false) }
    var showAbout by remember { mutableStateOf(false) }
    var showIdentity by remember { mutableStateOf(false) }
    var showTrash by remember { mutableStateOf(false) }
    var zoomPhotoPath by remember { mutableStateOf<String?>(null) }
    var advListTab by rememberSaveable { mutableIntStateOf(0) }
    var advSearchQuery by rememberSaveable { mutableStateOf("") }
    var bilanTab by rememberSaveable { mutableIntStateOf(2) }
    var currentHomeAdvId by rememberSaveable { mutableStateOf<Long?>(null) }

    BackHandler(enabled = detailAdvId != null) {
        detailAdvId = null
    }

    val backupExportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("*/*")
    ) { uri: Uri? -> uri?.let { vm.exportBackup(it) } }

    val backupImportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? -> uri?.let { vm.importBackup(it) } }

    val driveSignInLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val account = GoogleDriveManager.extractAccountFromIntent(result.data)
        if (account != null) {
            scope.launch { vm.prefsStore.setDriveState(true, account.email.orEmpty()) }
            vm.showToast("Google Drive connecté (${account.email}).")
        } else {
            vm.showToast("Connexion Google annulée.")
        }
    }

    fun shareFile(file: File, mime: String) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mime
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        try {
            context.startActivity(Intent.createChooser(intent, "Partager"))
        } catch (_: ActivityNotFoundException) {
            vm.showToast("Aucune application disponible pour partager ce fichier.")
        }
    }

    val detailAdv = detailAdvId?.let { id -> advances.find { it.id == id } }

    Scaffold(
        containerColor = OledBlack,
        bottomBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.Transparent)
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(999.dp))
                        .background(Color(0xEB161B21))
                        .border(1.dp, Color(0x1AFFFFFF), RoundedCornerShape(999.dp))
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val items = listOf(
                        Triple(0, "Accueil", Icons.Outlined.Home),
                        Triple(1, "Avances", Icons.Outlined.CreditCard),
                        Triple(2, "Bilan", Icons.Outlined.Assessment),
                        Triple(3, "Menu", Icons.Outlined.Menu)
                    )
                    items.forEach { (idx, label, icon) ->
                        val active = detailAdv == null && pagerState.currentPage == idx
                        Column(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(if (active) Color(0x284F6EF7) else Color.Transparent)
                                .clickable {
                                    detailAdvId = null
                                    scope.launch { pagerState.animateScrollToPage(idx) }
                                }
                                .padding(horizontal = 14.dp, vertical = 5.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(icon, contentDescription = label, tint = if (active) Color.White else TextMuted, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.height(2.dp))
                            Text(label, fontSize = 11.sp, fontWeight = if (active) FontWeight.Bold else FontWeight.Normal, color = if (active) Color.White else TextMuted)
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        if (detailAdv != null) {
            AdvanceDetailScreen(
                advance = detailAdv,
                vm = vm,
                expenses = expenses.filter { it.advanceId == detailAdv.id && it.deletedAt == null },
                settlements = settlements.filter { it.advanceId == detailAdv.id },
                categories = categories,
                modifier = Modifier
                    .fillMaxSize()
                    .background(OledBlack)
                    .padding(innerPadding),
                onBack = { detailAdvId = null },
                onEdit = { editingAdvance = detailAdv },
                onAddExpense = { expensePrefill = ExpensePrefill(advanceId = detailAdv.id) },
                onScanExpense = { scannerTargetAdvId = detailAdv.id },
                onOpenExpense = { detailExpense = it },
                onAddSettlement = { showSettlementForAdv = detailAdv },
                onZoomPhoto = { zoomPhotoPath = it },
                onGeneratePdf = {
                    val advExps = expenses.filter { it.advanceId == detailAdv.id && it.deletedAt == null }
                    val advTxs = settlements.filter { it.advanceId == detailAdv.id }
                    val labels = categories.associate { it.key to it.label }
                    scope.launch {
                        val file = withContext(Dispatchers.IO) {
                            PdfReportGenerator.generateReleveDeFrais(context, detailAdv, advExps, advTxs, prefs, labels)
                        }
                        shareFile(file, "application/pdf")
                    }
                },
                onGenerateJustif = {
                    val advExps = expenses.filter { it.advanceId == detailAdv.id && it.deletedAt == null }
                    val hasAnyPhoto = advExps.any { it.hasTicket && !it.receiptPhotoPath.isNullOrBlank() && File(it.receiptPhotoPath).exists() }
                    if (!hasAnyPhoto) {
                        vm.showToast("Aucune photo de ticket enregistrée sur cette avance.")
                    } else {
                        val labels = categories.associate { it.key to it.label }
                        scope.launch {
                            val file = withContext(Dispatchers.IO) {
                                PdfReportGenerator.generateJustificatifsPdf(context, detailAdv, advExps, labels)
                            }
                            shareFile(file, "application/pdf")
                        }
                    }
                }
            )
        } else {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(OledBlack)
            ) { page ->
                val openAdvs = advances.filter { it.status == "open" }
                val closedAdvs = advances.filter { it.status == "closed" }
                val liveExps = expenses.filter { it.deletedAt == null }
                val trashExps = expenses.filter { it.deletedAt != null }
                val catMap = categories.associateBy { it.key }
                val totalIOwe = closedAdvs.map { vm.statsFor(it).rest }.filter { it > 0.0 }.sum()
                val totalOwed = closedAdvs.map { vm.statsFor(it).rest }.filter { it < 0.0 }.sumOf { -it }
                val totalMissing = liveExps.count { !it.hasTicket }

                when (page) {
                    0 -> {
                        // ACCUEIL
                        val cardPagerState = rememberPagerState(pageCount = { maxOf(1, openAdvs.size) })
                        val safeIdx = if (openAdvs.isEmpty()) 0 else cardPagerState.currentPage.coerceIn(0, openAdvs.lastIndex)
                        val activeHomeAdv = openAdvs.getOrNull(safeIdx)
                        LaunchedEffect(activeHomeAdv?.id) {
                            if (activeHomeAdv != null) currentHomeAdvId = activeHomeAdv.id
                        }
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(Color(0xFF101936), Color(0xFF060A16), OledBlack),
                                        endY = 520f
                                    )
                                )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val firstName = prefs.fullName.trim().split(" ").firstOrNull().orEmpty()
                                Text(
                                    if (firstName.isNotBlank()) "Bonjour, $firstName" else "BM-BALANCE",
                                    fontSize = 23.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(onClick = { showQuickAdd = true }) {
                                        Icon(Icons.Outlined.Add, contentDescription = "Ajouter", tint = Color.White)
                                    }
                                    Box {
                                        IconButton(onClick = {
                                            showNotifications = true
                                        }) {
                                            Icon(Icons.Outlined.Notifications, contentDescription = "Notifications", tint = Color.White)
                                        }
                                        if (totalMissing > 0) {
                                            Box(
                                                modifier = Modifier
                                                    .align(Alignment.TopEnd)
                                                    .offset(x = (-6).dp, y = 6.dp)
                                                    .size(18.dp)
                                                    .clip(CircleShape)
                                                    .background(Color(0xFFEF4444)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    if (totalMissing > 9) "9+" else "$totalMissing",
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color.White
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                            LazyColumn(
                                modifier = Modifier.fillMaxWidth().weight(1f),
                                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 14.dp)
                            ) {

                            if (openAdvs.isEmpty()) {
                                item {
                                    ThinQSectionLabel("Avances en cours")
                                    ThinQDashedEmptyCard(
                                        message = "Ajoute une avance pour suivre tes dépenses, scanner tes tickets et générer tes relevés PDF.",
                                        buttonLabel = "+ Nouvelle avance",
                                        onAction = { showNewAdvance = true }
                                    )
                                }
                            } else {
                                val active = activeHomeAdv ?: openAdvs.first()
                                val st = vm.statsFor(active)

                                item {
                                    // Dedicated swipeable Metal Card carousel (does NOT hijack tab navigation!)
                                    HorizontalPager(
                                        state = cardPagerState,
                                        pageSpacing = 12.dp,
                                        modifier = Modifier.fillMaxWidth()
                                    ) { cardIdx ->
                                        val adv = openAdvs[cardIdx]
                                        MetalAdvanceCard(
                                            advance = adv,
                                            st = vm.statsFor(adv),
                                            onClick = { detailAdvId = adv.id }
                                        )
                                    }

                                    if (openAdvs.size > 1) {
                                        Spacer(Modifier.height(10.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.Center,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(28.dp)
                                                    .clip(CircleShape)
                                                    .background(SurfaceCard)
                                                    .clickable {
                                                        val prev = if (safeIdx > 0) safeIdx - 1 else openAdvs.lastIndex
                                                        scope.launch { cardPagerState.animateScrollToPage(prev) }
                                                    },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text("‹", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                            }
                                            Spacer(Modifier.width(10.dp))
                                            openAdvs.forEachIndexed { i, _ ->
                                                Box(
                                                    modifier = Modifier
                                                        .padding(horizontal = 3.dp)
                                                        .size(width = if (i == safeIdx) 18.dp else 7.dp, height = 7.dp)
                                                        .clip(RoundedCornerShape(999.dp))
                                                        .background(if (i == safeIdx) AccentIndigo else Color.White.copy(alpha = 0.25f))
                                                        .clickable { scope.launch { cardPagerState.animateScrollToPage(i) } }
                                                )
                                            }
                                            Spacer(Modifier.width(6.dp))
                                            Text("${safeIdx + 1} / ${openAdvs.size}", fontSize = 11.5.sp, color = TextMuted)
                                            Spacer(Modifier.width(10.dp))
                                            Box(
                                                modifier = Modifier
                                                    .size(28.dp)
                                                    .clip(CircleShape)
                                                    .background(SurfaceCard)
                                                    .clickable {
                                                        val nxt = if (safeIdx < openAdvs.lastIndex) safeIdx + 1 else 0
                                                        scope.launch { cardPagerState.animateScrollToPage(nxt) }
                                                    },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text("›", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                    Spacer(Modifier.height(14.dp))
                                }

                                item {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        ThinQCard(modifier = Modifier.weight(1f).clickable { expensePrefill = ExpensePrefill(advanceId = active.id) }) {
                                            Column(modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp, horizontal = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                                Box(modifier = Modifier.size(34.dp).clip(RoundedCornerShape(11.dp)).background(Color(0x296B8AFF)), contentAlignment = Alignment.Center) {
                                                    Icon(Icons.Outlined.Add, contentDescription = null, tint = AccentIndigo, modifier = Modifier.size(19.dp))
                                                }
                                                Spacer(Modifier.height(6.dp))
                                                Text("Nouvelle dépense", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
                                            }
                                        }
                                        ThinQCard(modifier = Modifier.weight(1f).clickable { scannerTargetAdvId = active.id }) {
                                            Column(modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp, horizontal = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                                Box(modifier = Modifier.size(34.dp).clip(RoundedCornerShape(11.dp)).background(Color(0x295EA8FF)), contentAlignment = Alignment.Center) {
                                                    Icon(Icons.Outlined.DocumentScanner, contentDescription = null, tint = Color(0xFF5EA8FF), modifier = Modifier.size(18.dp))
                                                }
                                                Spacer(Modifier.height(6.dp))
                                                Text("Scanner un ticket", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
                                            }
                                        }
                                    }
                                }

                                item {
                                    ThinQSectionLabel("Soldes (avances soldées)")
                                    ThinQCard {
                                        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                                            Column(modifier = Modifier.weight(1f).clickable { bilanTab = 0; scope.launch { pagerState.animateScrollToPage(2) } }.padding(end = 10.dp)) {
                                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                                    Text("À restituer", fontSize = 12.sp, color = TextMuted)
                                                    Text("›", fontSize = 14.sp, color = TextMuted)
                                                }
                                                Spacer(Modifier.height(3.dp))
                                                Text(fmtDh(totalIOwe), fontSize = 15.5.sp, fontWeight = FontWeight.Bold, color = AccentIndigo)
                                            }
                                            Box(modifier = Modifier.width(1.dp).height(34.dp).background(DividerHairline))
                                            Column(modifier = Modifier.weight(1f).clickable { bilanTab = 1; scope.launch { pagerState.animateScrollToPage(2) } }.padding(start = 12.dp)) {
                                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                                    Text("À récupérer", fontSize = 12.sp, color = TextMuted)
                                                    Text("›", fontSize = 14.sp, color = TextMuted)
                                                }
                                                Spacer(Modifier.height(3.dp))
                                                Text(fmtDh(totalOwed), fontSize = 15.5.sp, fontWeight = FontWeight.Bold, color = if (totalOwed > 0) StatusCoral else TextMuted)
                                            }
                                        }
                                    }
                                }

                                item {
                                    val recent = liveExps.filter { it.advanceId == active.id }.take(5)
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(top = 14.dp, bottom = 7.dp, start = 2.dp, end = 2.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("Dernières dépenses · N° ${active.ref}", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextMuted)
                                        Text("Ouvrir ›", fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, color = AccentPeriwinkle, modifier = Modifier.clickable { detailAdvId = active.id })
                                    }
                                    ThinQCard {
                                        if (recent.isEmpty()) {
                                            Text("Aucune dépense sur cette avance.", color = TextMuted, fontSize = 13.sp, modifier = Modifier.padding(16.dp))
                                        } else {
                                            recent.forEachIndexed { idx, exp ->
                                                val cat = catMap[exp.categoryKey]
                                                ThinQListRow(
                                                    iconBg = SurfaceInput,
                                                    iconContent = { Text(cat?.icon ?: "🧾", fontSize = 17.sp) },
                                                    title = exp.motif.ifBlank { cat?.label ?: "Dépense" },
                                                    subtitle = "${fmtDmy(exp.dateIso)}${if (exp.clientName.isNotBlank()) " · ${exp.clientName}" else ""}${if (!exp.hasTicket) " · Sans ticket" else ""}",
                                                    trailingText = "-${fmtDh(exp.amount)}",
                                                    trailingColor = if (exp.hasTicket) TextPrimary else StatusAmber,
                                                    showDivider = idx < recent.lastIndex,
                                                    onClick = { detailExpense = exp }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                            }
                        }
                    }

                    1 -> {
                        // AVANCES (#15 mockup: divider, progress bars, closed check icon, Reste/À récupérer/Soldée)
                        LazyColumn(
                            modifier = Modifier.fillMaxSize().background(OledBlack),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)
                        ) {
                            item {
                                Row(modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text("Avances", fontSize = 23.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                    Box(modifier = Modifier.size(34.dp).clip(CircleShape).background(SurfaceCard).clickable { showNewAdvance = true }, contentAlignment = Alignment.Center) {
                                        Icon(Icons.Outlined.Add, contentDescription = "Nouvelle avance", tint = Color.White, modifier = Modifier.size(20.dp))
                                    }
                                }
                                ThinQCard {
                                    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 14.dp, horizontal = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Row(modifier = Modifier.weight(1f).clickable { bilanTab = 0; scope.launch { pagerState.animateScrollToPage(2) } }, verticalAlignment = Alignment.CenterVertically) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text("À restituer", fontSize = 11.5.sp, color = TextMuted)
                                                Spacer(Modifier.height(2.dp))
                                                Text(fmtDh(totalIOwe), fontSize = 15.5.sp, fontWeight = FontWeight.Bold, color = AccentIndigo)
                                            }
                                            Text("›", fontSize = 18.sp, color = TextMuted, modifier = Modifier.padding(end = 10.dp))
                                        }
                                        Box(modifier = Modifier.width(1.dp).height(34.dp).background(DividerHairline))
                                        Row(modifier = Modifier.weight(1f).clickable { bilanTab = 1; scope.launch { pagerState.animateScrollToPage(2) } }.padding(start = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text("À récupérer", fontSize = 11.5.sp, color = TextMuted)
                                                Spacer(Modifier.height(2.dp))
                                                Text(fmtDh(totalOwed), fontSize = 15.5.sp, fontWeight = FontWeight.Bold, color = if (totalOwed > 0) StatusCoral else TextMuted)
                                            }
                                            Text("›", fontSize = 18.sp, color = TextMuted)
                                        }
                                    }
                                }
                                Spacer(Modifier.height(10.dp))
                                OutlinedTextField(
                                    value = advSearchQuery,
                                    onValueChange = { advSearchQuery = it },
                                    placeholder = { Text("Rechercher N°, client, lieu…", fontSize = 13.sp, color = TextMuted) },
                                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null, tint = TextMuted, modifier = Modifier.size(18.dp)) },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = thinQFieldColors(),
                                    shape = RoundedCornerShape(14.dp),
                                    singleLine = true
                                )
                                Spacer(Modifier.height(10.dp))
                                ThinQSegmentedControl(
                                    options = listOf("En cours (${openAdvs.size})", "Soldées (${closedAdvs.size})"),
                                    selectedIndex = advListTab,
                                    onSelect = { advListTab = it }
                                )
                            }
                            item {
                                val base = if (advListTab == 0) openAdvs else closedAdvs
                                val q = advSearchQuery.trim().lowercase(Locale.ROOT)
                                val list = if (q.isEmpty()) base else base.filter { adv ->
                                    adv.ref.lowercase(Locale.ROOT).contains(q) ||
                                        liveExps.any { it.advanceId == adv.id && (it.clientName.lowercase(Locale.ROOT).contains(q) || it.motif.lowercase(Locale.ROOT).contains(q)) }
                                }
                                ThinQSectionLabel(if (advListTab == 0) "Cartes actives" else "Cartes soldées")
                                if (list.isEmpty()) {
                                    ThinQDashedEmptyCard(
                                        message = if (q.isNotEmpty()) "Aucun résultat pour « $advSearchQuery »." else if (advListTab == 0) "Aucune avance en cours." else "Aucune avance soldée.",
                                        buttonLabel = "+ Nouvelle avance",
                                        onAction = { showNewAdvance = true }
                                    )
                                } else {
                                    ThinQCard {
                                        list.forEachIndexed { idx, adv ->
                                            val st = vm.statsFor(adv)
                                            val isClosed = adv.status == "closed"
                                            val isOver = st.rest < -0.005
                                            val isReady = !isClosed && !isOver && abs(st.rest) < 0.01 && st.missingTickets == 0
                                            val icoColor = when {
                                                isClosed -> TextMuted
                                                isOver -> StatusCoral
                                                isReady -> Color(0xFF4ADE80)
                                                adv.theme == "amethyst" -> Color(0xFFC084FC)
                                                adv.theme == "bronze" -> Color(0xFFF5B951)
                                                adv.theme == "titanium" -> TextSecondary
                                                else -> AccentIndigo
                                            }
                                            val barColor = when {
                                                isClosed -> if (isOver) StatusCoral else TextMuted
                                                isOver -> StatusCoral
                                                isReady -> Color(0xFF4ADE80)
                                                else -> AccentIndigo
                                            }
                                            val pct = if (adv.amount > 0.0) (st.spent / adv.amount).toFloat().coerceIn(0f, 1f) else 0f
                                            val statusLbl = when {
                                                isClosed -> if (isOver) "À récupérer" else "Soldée"
                                                isOver -> "À récupérer"
                                                isReady -> "Prête"
                                                else -> "Reste"
                                            }
                                            Column(modifier = Modifier.fillMaxWidth().clickable { detailAdvId = adv.id }.padding(horizontal = 14.dp, vertical = 12.dp)) {
                                                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                                    Box(modifier = Modifier.size(38.dp).clip(RoundedCornerShape(11.dp)).background(if (isClosed) SurfaceInput else icoColor.copy(alpha = 0.16f)), contentAlignment = Alignment.Center) {
                                                        Icon(if (isClosed) Icons.Outlined.Check else Icons.Outlined.CreditCard, contentDescription = null, tint = icoColor, modifier = Modifier.size(18.dp))
                                                    }
                                                    Spacer(Modifier.width(12.dp))
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text("Avance N° ${adv.ref}", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary, maxLines = 1)
                                                        Text("${fmtDmy(adv.dateIso)} · ${st.count} op.${if (st.missingTickets > 0 && !isClosed) " · ${st.missingTickets} sans ticket" else ""}", fontSize = 11.5.sp, color = if (st.missingTickets > 0 && !isClosed) StatusAmber else TextMuted, maxLines = 1)
                                                    }
                                                    Column(horizontalAlignment = Alignment.End) {
                                                        Text(fmtDh(abs(st.rest)), fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = if (isOver) StatusCoral else if (isReady) Color(0xFF4ADE80) else TextPrimary)
                                                        Text(statusLbl, fontSize = 10.5.sp, color = if (isOver) StatusCoral else if (isReady) Color(0xFF4ADE80) else TextMuted)
                                                    }
                                                    Spacer(Modifier.width(6.dp))
                                                    Text("›", fontSize = 18.sp, color = TextMuted)
                                                }
                                                Spacer(Modifier.height(8.dp))
                                                Box(modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(999.dp)).background(SurfaceInset)) {
                                                    Box(modifier = Modifier.fillMaxWidth(if (pct > 0f) pct.coerceAtLeast(0.03f) else 0f).fillMaxHeight().clip(RoundedCornerShape(999.dp)).background(barColor))
                                                }
                                            }
                                            if (idx < list.lastIndex) HorizontalDivider(color = DividerHairline, thickness = 1.dp, modifier = Modifier.padding(horizontal = 14.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }

                    2 -> {
                        // BILAN (#20 mockup: 3 distinct tabs + all liveExps for category breakdown)
                        val oweList = closedAdvs.filter { vm.statsFor(it).rest > 0.005 }
                        val owedList = closedAdvs.filter { vm.statsFor(it).rest < -0.005 }
                        val restitutionTxs = settlements.filter { it.type == "restitution" }
                        val reimbursementTxs = settlements.filter { it.type == "reimbursement" }
                        val advMap = advances.associateBy { it.id }
                        val closedIds = closedAdvs.map { it.id }.toSet()
                        val catSourceExps = if (bilanCatAll) liveExps else liveExps.filter { it.advanceId in closedIds }
                        val byCat = catSourceExps.groupBy { it.categoryKey }.mapValues { e -> e.value.sumOf { it.amount } }.entries.sortedByDescending { it.value }
                        val catTotal = byCat.sumOf { it.value }
                        val net = totalIOwe - totalOwed
                        val totalRestituted = restitutionTxs.sumOf { it.amount }
                        val totalReimbursed = reimbursementTxs.sumOf { it.amount }

                        LazyColumn(
                            modifier = Modifier.fillMaxSize().background(OledBlack),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)
                        ) {
                            item {
                                val screenTitle = when (bilanTab) { 0 -> "À restituer"; 1 -> "À récupérer"; else -> "Bilan" }
                                Text(screenTitle, fontSize = 23.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                Text("Avances soldées uniquement", fontSize = 12.sp, color = TextMuted)
                                Spacer(Modifier.height(12.dp))
                                ThinQSegmentedControl(
                                    options = listOf("À restituer (${oweList.size})", "À récupérer (${owedList.size})", "Bilan net"),
                                    selectedIndex = bilanTab,
                                    onSelect = { bilanTab = it }
                                )
                                Spacer(Modifier.height(12.dp))
                            }
                            when (bilanTab) {
                                0 -> {
                                    item {
                                        ThinQCard {
                                            Column(modifier = Modifier.padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                                Text("TOTAL À RESTITUER (SOLDÉES)", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextMuted)
                                                Spacer(Modifier.height(4.dp))
                                                Text(fmtDh(totalIOwe), fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = AccentIndigo)
                                                Spacer(Modifier.height(12.dp))
                                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                    Column(modifier = Modifier.weight(1f).clip(RoundedCornerShape(12.dp)).background(SurfaceInput).padding(vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                                        Text("AVANCES", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = TextMuted)
                                                        Text("${oweList.size}", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                                                    }
                                                    Column(modifier = Modifier.weight(1f).clip(RoundedCornerShape(12.dp)).background(SurfaceInput).padding(vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                                        Text("RESTITUTIONS", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = TextMuted)
                                                        Text(fmtDh(totalRestituted), fontSize = 14.sp, fontWeight = FontWeight.Bold, color = AccentPeriwinkle)
                                                    }
                                                }
                                                Spacer(Modifier.height(12.dp))
                                                Box(
                                                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(13.dp)).background(AccentIndigoSolid).clickable {
                                                        val pdfRows = oweList.map { "Avance #${it.ref} (${fmtDmy(it.dateIso)})" to vm.statsFor(it).rest }
                                                        scope.launch {
                                                            val f = withContext(Dispatchers.IO) { PdfReportGenerator.generateBilanPdf(context, "Reliquats à restituer", pdfRows, totalIOwe, prefs) }
                                                            shareFile(f, "application/pdf")
                                                        }
                                                    }.padding(vertical = 12.dp),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text("Générer le relevé PDF", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 13.5.sp)
                                                }
                                            }
                                        }
                                        ThinQSectionLabel("RELIQUATS À RENDRE (${oweList.size})")
                                        if (oweList.isEmpty()) {
                                            ThinQCard { Text("Aucun reliquat à restituer.", fontSize = 13.sp, color = TextMuted, modifier = Modifier.padding(16.dp)) }
                                        } else {
                                            ThinQCard {
                                                oweList.forEachIndexed { idx, adv ->
                                                    val rest = vm.statsFor(adv).rest
                                                    Row(modifier = Modifier.fillMaxWidth().clickable { detailAdvId = adv.id }.padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                                                        Column(modifier = Modifier.weight(1f)) {
                                                            Text("Avance #${adv.ref}", fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                                                            Text("Soldée · ${fmtDmy(adv.dateIso)}", fontSize = 11.5.sp, color = TextMuted)
                                                        }
                                                        Text(fmtDh(rest), fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = AccentIndigo, modifier = Modifier.padding(end = 10.dp))
                                                        Box(modifier = Modifier.clip(RoundedCornerShape(999.dp)).background(Color(0x284F6EF7)).clickable { showSettlementForAdv = adv }.padding(horizontal = 12.dp, vertical = 6.dp)) {
                                                            Text("Restituer", fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, color = AccentPeriwinkle)
                                                        }
                                                    }
                                                    if (idx < oweList.lastIndex) HorizontalDivider(color = DividerHairline, thickness = 1.dp, modifier = Modifier.padding(horizontal = 14.dp))
                                                }
                                            }
                                        }
                                        ThinQSectionLabel("RESTITUTIONS ENREGISTRÉES (${restitutionTxs.size})")
                                        if (restitutionTxs.isEmpty()) {
                                            ThinQCard { Text("Aucune restitution enregistrée.", fontSize = 13.sp, color = TextMuted, modifier = Modifier.padding(16.dp)) }
                                        } else {
                                            ThinQCard {
                                                restitutionTxs.forEachIndexed { idx, tx ->
                                                    val ref = advMap[tx.advanceId]?.ref ?: "?"
                                                    Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 11.dp), verticalAlignment = Alignment.CenterVertically) {
                                                        Column(modifier = Modifier.weight(1f)) {
                                                            Text("Avance #$ref · ${tx.mode}", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
                                                            Text(fmtDmy(tx.dateIso) + if (tx.notes.isNotBlank()) " · ${tx.notes}" else "", fontSize = 11.5.sp, color = TextMuted)
                                                        }
                                                        Text(fmtDh(tx.amount), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF4ADE80), modifier = Modifier.padding(end = 10.dp))
                                                        Box(modifier = Modifier.size(28.dp).clip(CircleShape).background(Color(0x28F87171)).clickable { vm.deleteSettlement(tx) }, contentAlignment = Alignment.Center) {
                                                            Icon(Icons.Outlined.Close, contentDescription = "Supprimer", tint = StatusCoral, modifier = Modifier.size(14.dp))
                                                        }
                                                    }
                                                    if (idx < restitutionTxs.lastIndex) HorizontalDivider(color = DividerHairline, thickness = 1.dp, modifier = Modifier.padding(horizontal = 14.dp))
                                                }
                                            }
                                        }
                                    }
                                }
                                1 -> {
                                    item {
                                        ThinQCard {
                                            Column(modifier = Modifier.padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                                Text("TOTAL À RÉCUPÉRER (SOLDÉES)", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextMuted)
                                                Spacer(Modifier.height(4.dp))
                                                Text(fmtDh(totalOwed), fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = StatusCoral)
                                                Spacer(Modifier.height(12.dp))
                                                Box(
                                                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(13.dp)).background(AccentIndigoSolid).clickable {
                                                        val pdfRows = owedList.map { "Avance #${it.ref} (${fmtDmy(it.dateIso)})" to vm.statsFor(it).rest }
                                                        scope.launch {
                                                            val f = withContext(Dispatchers.IO) { PdfReportGenerator.generateBilanPdf(context, "Dépassements à récupérer", pdfRows, -totalOwed, prefs) }
                                                            shareFile(f, "application/pdf")
                                                        }
                                                    }.padding(vertical = 12.dp),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text("Générer le relevé PDF", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 13.5.sp)
                                                }
                                            }
                                        }
                                        ThinQSectionLabel("DÉPASSEMENTS À RÉCUPÉRER (${owedList.size})")
                                        if (owedList.isEmpty()) {
                                            ThinQCard { Text("Aucun dépassement à récupérer.", fontSize = 13.sp, color = TextMuted, modifier = Modifier.padding(16.dp)) }
                                        } else {
                                            ThinQCard {
                                                owedList.forEachIndexed { idx, adv ->
                                                    val owed = -vm.statsFor(adv).rest
                                                    Row(modifier = Modifier.fillMaxWidth().clickable { detailAdvId = adv.id }.padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                                                        Column(modifier = Modifier.weight(1f)) {
                                                            Text("Avance #${adv.ref}", fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                                                            Text("Soldée · ${fmtDmy(adv.dateIso)}", fontSize = 11.5.sp, color = TextMuted)
                                                        }
                                                        Text(fmtDh(owed), fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = StatusCoral, modifier = Modifier.padding(end = 10.dp))
                                                        Box(modifier = Modifier.clip(RoundedCornerShape(999.dp)).background(Color(0x28F87171)).clickable { showSettlementForAdv = adv }.padding(horizontal = 12.dp, vertical = 6.dp)) {
                                                            Text("Rembourser", fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, color = StatusCoral)
                                                        }
                                                    }
                                                    if (idx < owedList.lastIndex) HorizontalDivider(color = DividerHairline, thickness = 1.dp, modifier = Modifier.padding(horizontal = 14.dp))
                                                }
                                            }
                                        }
                                        ThinQSectionLabel("REMBOURSEMENTS REÇUS (${reimbursementTxs.size})")
                                        if (reimbursementTxs.isEmpty()) {
                                            ThinQCard { Text("Aucun remboursement enregistré.", fontSize = 13.sp, color = TextMuted, modifier = Modifier.padding(16.dp)) }
                                        } else {
                                            ThinQCard {
                                                reimbursementTxs.forEachIndexed { idx, tx ->
                                                    val ref = advMap[tx.advanceId]?.ref ?: "?"
                                                    Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 11.dp), verticalAlignment = Alignment.CenterVertically) {
                                                        Column(modifier = Modifier.weight(1f)) {
                                                            Text("Avance #$ref · ${tx.mode}", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
                                                            Text(fmtDmy(tx.dateIso) + if (tx.notes.isNotBlank()) " · ${tx.notes}" else "", fontSize = 11.5.sp, color = TextMuted)
                                                        }
                                                        Text(fmtDh(tx.amount), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF4ADE80), modifier = Modifier.padding(end = 10.dp))
                                                        Box(modifier = Modifier.size(28.dp).clip(CircleShape).background(Color(0x28F87171)).clickable { vm.deleteSettlement(tx) }, contentAlignment = Alignment.Center) {
                                                            Icon(Icons.Outlined.Close, contentDescription = "Supprimer", tint = StatusCoral, modifier = Modifier.size(14.dp))
                                                        }
                                                    }
                                                    if (idx < reimbursementTxs.lastIndex) HorizontalDivider(color = DividerHairline, thickness = 1.dp, modifier = Modifier.padding(horizontal = 14.dp))
                                                }
                                            }
                                        }
                                    }
                                }
                                else -> {
                                    item {
                                        ThinQCard {
                                            Column(modifier = Modifier.padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                                Text(if (net >= 0) "BALANCE NETTE · À RESTITUER" else "BALANCE NETTE · À RÉCUPÉRER", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextMuted)
                                                Spacer(Modifier.height(4.dp))
                                                Text(fmtDh(abs(net)), fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = if (net >= 0) AccentIndigo else StatusCoral)
                                                Spacer(Modifier.height(12.dp))
                                                ThinQDialogButtons(
                                                    cancelText = "Bilan PDF",
                                                    confirmText = "Export CSV",
                                                    onCancel = {
                                                        val pdfRows = closedAdvs.map { "Avance #${it.ref} (${fmtDmy(it.dateIso)})" to vm.statsFor(it).rest }
                                                        scope.launch {
                                                            val f = withContext(Dispatchers.IO) { PdfReportGenerator.generateBilanPdf(context, "Bilan des avances soldées", pdfRows, net, prefs) }
                                                            shareFile(f, "application/pdf")
                                                        }
                                                    },
                                                    onConfirm = {
                                                        val labels = catMap.mapValues { it.value.label }
                                                        scope.launch {
                                                            val f = withContext(Dispatchers.IO) { PdfReportGenerator.exportCsv(context, advances, expenses, labels, settledOnly = true) }
                                                            shareFile(f, "text/csv")
                                                        }
                                                    }
                                                )
                                            }
                                        }
                                        Spacer(Modifier.height(12.dp))
                                        ThinQCard {
                                            Column(modifier = Modifier.padding(16.dp)) {
                                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                                    Text("Répartition par catégorie", fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                                        Box(
                                                            modifier = Modifier
                                                                .clip(RoundedCornerShape(999.dp))
                                                                .background(SurfaceInput)
                                                                .border(1.dp, DividerHairline, RoundedCornerShape(999.dp))
                                                                .clickable { bilanCatAll = !bilanCatAll }
                                                                .padding(horizontal = 8.dp, vertical = 3.dp)
                                                        ) {
                                                            Text(if (bilanCatAll) "Toutes" else "Soldées", fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold, color = AccentPeriwinkle)
                                                        }
                                                        Text(fmtDh(catTotal), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                                                    }
                                                }
                                                Spacer(Modifier.height(10.dp))
                                                if (catTotal <= 0.0) {
                                                    Text("Aucune dépense enregistrée pour le moment.", fontSize = 12.sp, color = TextMuted)
                                                } else {
                                                    Row(modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(999.dp)).background(SurfaceInset), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                                        byCat.forEachIndexed { idx, (_, sum) ->
                                                            Box(modifier = Modifier.weight((sum / catTotal).toFloat().coerceAtLeast(0.02f)).fillMaxHeight().background(CategoryChartPalette[idx % CategoryChartPalette.size]))
                                                        }
                                                    }
                                                    Spacer(Modifier.height(12.dp))
                                                    byCat.forEachIndexed { idx, (key, sum) ->
                                                        val segColor = CategoryChartPalette[idx % CategoryChartPalette.size]
                                                        val pct = ((sum / catTotal) * 100.0).roundToInt()
                                                        Column(modifier = Modifier.padding(vertical = 4.dp)) {
                                                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                                    Box(modifier = Modifier.size(9.dp).clip(CircleShape).background(segColor))
                                                                    Spacer(Modifier.width(8.dp))
                                                                    Text(catMap[key]?.label ?: key, fontSize = 13.sp, color = TextSecondary)
                                                                }
                                                                Text("${fmtDh(sum)}  $pct %", fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                                                            }
                                                            Spacer(Modifier.height(4.dp))
                                                            Box(modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(999.dp)).background(SurfaceInset)) {
                                                                Box(modifier = Modifier.fillMaxWidth((sum / catTotal).toFloat().coerceIn(0.02f, 1f)).fillMaxHeight().background(segColor))
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                        ThinQSectionLabel("RELIQUATS À RENDRE (${oweList.size})")
                                        if (oweList.isEmpty()) {
                                            ThinQCard { Text("Aucun reliquat à rendre.", fontSize = 13.sp, color = TextMuted, modifier = Modifier.padding(16.dp)) }
                                        } else {
                                            ThinQCard {
                                                oweList.forEachIndexed { idx, adv ->
                                                    ThinQListRow(
                                                        iconBg = Color(0x284F6EF7),
                                                        iconContent = { Icon(Icons.Outlined.CreditCard, contentDescription = null, tint = AccentIndigo, modifier = Modifier.size(18.dp)) },
                                                        title = "Avance #${adv.ref}",
                                                        subtitle = fmtDmy(adv.dateIso),
                                                        trailingText = fmtDh(vm.statsFor(adv).rest),
                                                        trailingColor = AccentIndigo,
                                                        showDivider = idx < oweList.lastIndex,
                                                        onClick = { detailAdvId = adv.id }
                                                    )
                                                }
                                            }
                                        }
                                        ThinQSectionLabel("DÉPASSEMENTS À RÉCUPÉRER (${owedList.size})")
                                        if (owedList.isEmpty()) {
                                            ThinQCard { Text("Aucun dépassement à récupérer.", fontSize = 13.sp, color = TextMuted, modifier = Modifier.padding(16.dp)) }
                                        } else {
                                            ThinQCard {
                                                owedList.forEachIndexed { idx, adv ->
                                                    ThinQListRow(
                                                        iconBg = Color(0x28F87171),
                                                        iconContent = { Icon(Icons.Outlined.CreditCard, contentDescription = null, tint = StatusCoral, modifier = Modifier.size(18.dp)) },
                                                        title = "Avance #${adv.ref}",
                                                        subtitle = fmtDmy(adv.dateIso),
                                                        trailingText = fmtDh(-vm.statsFor(adv).rest),
                                                        trailingColor = StatusCoral,
                                                        showDivider = idx < owedList.lastIndex,
                                                        onClick = { detailAdvId = adv.id }
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    else -> {
                        // MENU (proper icons — NO '#' Tag icons!)
                        LazyColumn(
                            modifier = Modifier.fillMaxSize().background(OledBlack),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)
                        ) {
                            item {
                                Row(modifier = Modifier.fillMaxWidth().padding(bottom = 14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text("Menu", fontSize = 23.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                    IconButton(onClick = { showSettings = true }) {
                                        Icon(Icons.Outlined.Settings, contentDescription = "Réglages", tint = Color.White)
                                    }
                                }
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    ThinQCard(modifier = Modifier.weight(1f).clickable { showIdentity = true }) {
                                        Column(modifier = Modifier.fillMaxWidth().padding(vertical = 15.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                            Box(modifier = Modifier.size(38.dp).clip(RoundedCornerShape(12.dp)).background(Color(0x296B8AFF)), contentAlignment = Alignment.Center) {
                                                Icon(Icons.Outlined.Person, contentDescription = null, tint = AccentPeriwinkle, modifier = Modifier.size(21.dp))
                                            }
                                            Spacer(Modifier.height(7.dp))
                                            Text("Identité & signature", fontSize = 12.5.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
                                        }
                                    }
                                    ThinQCard(modifier = Modifier.weight(1f).clickable { showClients = true }) {
                                        Column(modifier = Modifier.fillMaxWidth().padding(vertical = 15.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                            Box(modifier = Modifier.size(38.dp).clip(RoundedCornerShape(12.dp)).background(Color(0x295EA8FF)), contentAlignment = Alignment.Center) {
                                                Icon(Icons.Outlined.Group, contentDescription = null, tint = Color(0xFF5EA8FF), modifier = Modifier.size(21.dp))
                                            }
                                            Spacer(Modifier.height(7.dp))
                                            Text("Clients (${clients.size})", fontSize = 12.5.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
                                        }
                                    }
                                }
                            }
                            item {
                                ThinQSectionLabel("Sauvegarde & données")
                                ThinQCard {
                                    ThinQListRow(
                                        iconBg = Color(0x284F6EF7),
                                        iconContent = { Icon(Icons.Outlined.CloudUpload, contentDescription = null, tint = AccentIndigo, modifier = Modifier.size(18.dp)) },
                                        title = "Google Drive",
                                        subtitle = if (prefs.driveConnected) prefs.driveEmail else "Non connecté",
                                        trailingText = if (prefs.driveConnected) "Connecté" else "Connecter",
                                        trailingColor = AccentIndigo,
                                        onClick = { showDriveDialog = true }
                                    )
                                    ThinQListRow(
                                        iconBg = Color(0x282DD4BF),
                                        iconContent = { Icon(Icons.Outlined.Save, contentDescription = null, tint = Color(0xFF2DD4BF), modifier = Modifier.size(18.dp)) },
                                        title = "Sauvegarde sur téléphone",
                                        subtitle = "Enregistrer ou restaurer une copie",
                                        onClick = { showLocalBackupDialog = true }
                                    )
                                    ThinQListRow(
                                        iconBg = Color(0x28F87171),
                                        iconContent = { Icon(Icons.Outlined.DeleteOutline, contentDescription = null, tint = StatusCoral, modifier = Modifier.size(18.dp)) },
                                        title = "Corbeille",
                                        subtitle = "${trashExps.size} élément(s)",
                                        showDivider = false,
                                        onClick = { showTrash = true }
                                    )
                                }
                                Spacer(Modifier.height(22.dp))
                                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                                    Text("BM-BALANCE · Version 2.0.1", fontSize = 11.5.sp, color = TextMuted)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // --- DIALOGS ---

    if (showLocalBackupDialog) {
        Dialog(onDismissRequest = { showLocalBackupDialog = false }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(SurfaceDialog)
                    .border(1.dp, DividerHairline, RoundedCornerShape(24.dp))
                    .padding(20.dp)
            ) {
                ThinQDialogHeader(title = "Sauvegarde sur téléphone", onClose = { showLocalBackupDialog = false })
                Spacer(Modifier.height(12.dp))
                Text(
                    "Enregistre une archive .zip complète (avances, dépenses et photos) sur ton téléphone, ou restaure une sauvegarde existante.",
                    fontSize = 13.sp,
                    color = TextSecondary
                )
                Spacer(Modifier.height(14.dp))
                ThinQDialogButtons(
                    cancelText = "Restaurer",
                    confirmText = "Enregistrer (.zip)",
                    onCancel = {
                        showLocalBackupDialog = false
                        backupImportLauncher.launch(arrayOf("application/zip", "application/json", "*/*"))
                    },
                    onConfirm = {
                        showLocalBackupDialog = false
                        backupExportLauncher.launch("BM-BALANCE-sauvegarde.zip")
                    }
                )
            }
        }
    }

    if (showNotifications) {
        val openMissingAdvs = advances.filter { it.status == "open" && vm.statsFor(it).missingTickets > 0 }
        val closedOwedAdvs = advances.filter { it.status == "closed" && vm.statsFor(it).rest < -0.005 }
        val closedOweAdvs = advances.filter { it.status == "closed" && vm.statsFor(it).rest > 0.005 }
        val totalOwedNotif = closedOwedAdvs.sumOf { -vm.statsFor(it).rest }
        val totalOweNotif = closedOweAdvs.sumOf { vm.statsFor(it).rest }
        val trashCountNotif = expenses.count { it.deletedAt != null }
        val notifCount = openMissingAdvs.size + (if (closedOwedAdvs.isNotEmpty()) 1 else 0) + (if (closedOweAdvs.isNotEmpty()) 1 else 0) + (if (trashCountNotif > 0) 1 else 0)
        Dialog(onDismissRequest = { showNotifications = false }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(SurfaceDialog)
                    .border(1.dp, DividerHairline, RoundedCornerShape(24.dp))
                    .padding(20.dp)
            ) {
                ThinQDialogHeader(title = "Notifications ($notifCount)", onClose = { showNotifications = false })
                Spacer(Modifier.height(12.dp))
                if (notifCount == 0) {
                    Text("Tout est à jour ! Aucune alerte en attente.", fontSize = 13.5.sp, color = TextMuted)
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(SurfaceInput)
                    ) {
                        var rendered = 0
                        val hasNextAfter: (Int) -> Boolean = { idx -> idx < notifCount - 1 }
                        openMissingAdvs.forEach { adv ->
                            val mc = vm.statsFor(adv).missingTickets
                            Row(
                                modifier = Modifier.fillMaxWidth().clickable { showNotifications = false; detailAdvId = adv.id }.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(modifier = Modifier.size(9.dp).clip(CircleShape).background(StatusAmber))
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("$mc ticket(s) manquant(s) · #${adv.ref}", fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                                    Text("Justificatif requis avant de solder l'avance", fontSize = 11.5.sp, color = TextMuted)
                                }
                                Text("›", fontSize = 18.sp, color = Color.White.copy(alpha = 0.45f))
                            }
                            if (hasNextAfter(rendered)) HorizontalDivider(color = DividerHairline, thickness = 1.dp, modifier = Modifier.padding(horizontal = 14.dp))
                            rendered++
                        }
                        if (closedOwedAdvs.isNotEmpty()) {
                            Row(
                                modifier = Modifier.fillMaxWidth().clickable { showNotifications = false; bilanTab = 1; scope.launch { pagerState.animateScrollToPage(2) } }.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(modifier = Modifier.size(9.dp).clip(CircleShape).background(StatusCoral))
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("À récupérer : ${fmtDh(totalOwedNotif)}", fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                                    Text("${closedOwedAdvs.size} avance(s) soldée(s) en dépassement", fontSize = 11.5.sp, color = TextMuted)
                                }
                                Text("›", fontSize = 18.sp, color = Color.White.copy(alpha = 0.45f))
                            }
                            if (hasNextAfter(rendered)) HorizontalDivider(color = DividerHairline, thickness = 1.dp, modifier = Modifier.padding(horizontal = 14.dp))
                            rendered++
                        }
                        if (closedOweAdvs.isNotEmpty()) {
                            Row(
                                modifier = Modifier.fillMaxWidth().clickable { showNotifications = false; bilanTab = 0; scope.launch { pagerState.animateScrollToPage(2) } }.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(modifier = Modifier.size(9.dp).clip(CircleShape).background(AccentIndigo))
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("À restituer : ${fmtDh(totalOweNotif)}", fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                                    Text("${closedOweAdvs.size} avance(s) soldée(s) avec reliquat", fontSize = 11.5.sp, color = TextMuted)
                                }
                                Text("›", fontSize = 18.sp, color = Color.White.copy(alpha = 0.45f))
                            }
                            if (hasNextAfter(rendered)) HorizontalDivider(color = DividerHairline, thickness = 1.dp, modifier = Modifier.padding(horizontal = 14.dp))
                            rendered++
                        }
                        if (trashCountNotif > 0) {
                            Row(
                                modifier = Modifier.fillMaxWidth().clickable { showNotifications = false; showTrash = true }.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(modifier = Modifier.size(9.dp).clip(CircleShape).background(TextMuted))
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Corbeille : $trashCountNotif élément(s)", fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                                    Text("Suppression automatique après 15 jours", fontSize = 11.5.sp, color = TextMuted)
                                }
                                Text("›", fontSize = 18.sp, color = Color.White.copy(alpha = 0.45f))
                            }
                        }
                    }
                }
            }
        }
    }

    if (showQuickAdd) {
        Dialog(onDismissRequest = { showQuickAdd = false }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(SurfaceDialog)
                    .border(1.dp, DividerHairline, RoundedCornerShape(24.dp))
                    .padding(20.dp)
            ) {
                ThinQDialogHeader(title = "Ajouter", onClose = { showQuickAdd = false })
                Spacer(Modifier.height(14.dp))
                ThinQCard(
                    modifier = Modifier.clickable {
                        showQuickAdd = false
                        editingAdvance = null
                        showNewAdvance = true
                    }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier.size(36.dp).clip(RoundedCornerShape(12.dp)).background(Color(0x296B8AFF)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Outlined.Add, contentDescription = null, tint = AccentIndigo, modifier = Modifier.size(20.dp))
                        }
                        Text("Nouvelle avance", fontSize = 14.5.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                    }
                }
                Spacer(Modifier.height(10.dp))
                ThinQCard {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    showQuickAdd = false
                                    val targetId = currentHomeAdvId ?: advances.firstOrNull { it.status == "open" }?.id
                                    if (targetId != null) {
                                        editingExpense = null
                                        expensePrefill = ExpensePrefill(advanceId = targetId)
                                    } else {
                                        vm.showToast("Crée d'abord une avance.")
                                    }
                                }
                                .padding(horizontal = 14.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier.size(36.dp).clip(RoundedCornerShape(12.dp)).background(Color(0x296B8AFF)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Outlined.CreditCard, contentDescription = null, tint = AccentPeriwinkle, modifier = Modifier.size(19.dp))
                            }
                            Text("Nouvelle dépense", fontSize = 14.5.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                        }
                        HorizontalDivider(color = DividerHairline, thickness = 1.dp, modifier = Modifier.padding(start = 62.dp, end = 14.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    showQuickAdd = false
                                    val targetId = currentHomeAdvId ?: advances.firstOrNull { it.status == "open" }?.id
                                    if (targetId != null) {
                                        scannerTargetAdvId = targetId
                                    } else {
                                        vm.showToast("Crée d'abord une avance.")
                                    }
                                }
                                .padding(horizontal = 14.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier.size(36.dp).clip(RoundedCornerShape(12.dp)).background(Color(0x292DD4BF)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Outlined.DocumentScanner, contentDescription = null, tint = Color(0xFF2DD4BF), modifier = Modifier.size(19.dp))
                            }
                            Text("Scanner un ticket", fontSize = 14.5.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                        }
                    }
                }
            }
        }
    }

    if (showOnboarding) {
        IdentityDialog(
            title = "Bienvenue sur BM-BALANCE",
            initialName = prefs.fullName,
            initialCompany = prefs.companyName,
            initialLogoPath = prefs.logoPath,
            initialSignaturePath = prefs.signaturePath,
            isOnboarding = true,
            onDismiss = {
                scope.launch { vm.prefsStore.setOnboarded(true) }
                showOnboarding = false
            },
            onSave = { name, company, logo, sig ->
                scope.launch {
                    vm.prefsStore.saveIdentity(name, company, onboarded = true)
                    if (logo != prefs.logoPath) vm.prefsStore.setLogoPath(logo)
                    if (sig != prefs.signaturePath) vm.prefsStore.setSignaturePath(sig)
                }
                showOnboarding = false
            }
        )
    }

    if (showIdentity) {
        IdentityDialog(
            title = "Identité & signature",
            initialName = prefs.fullName,
            initialCompany = prefs.companyName,
            initialLogoPath = prefs.logoPath,
            initialSignaturePath = prefs.signaturePath,
            isOnboarding = false,
            onDismiss = { showIdentity = false },
            onSave = { name, company, logo, sig ->
                scope.launch {
                    vm.prefsStore.saveIdentity(name, company, onboarded = true)
                    vm.prefsStore.setLogoPath(logo)
                    vm.prefsStore.setSignaturePath(sig)
                }
                showIdentity = false
                vm.showToast("Identité enregistrée.")
            }
        )
    }

    if (showSettings) {
        Dialog(onDismissRequest = { showSettings = false }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).clip(RoundedCornerShape(24.dp)).background(SurfaceDialog).border(1.dp, DividerHairline, RoundedCornerShape(24.dp)).padding(18.dp)) {
                ThinQDialogHeader(title = "Réglages", onClose = { showSettings = false })
                Spacer(Modifier.height(10.dp))
                ThinQSectionLabel("Sécurité")
                Column(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(SurfaceInput)) {
                    val secActive = prefs.pinEnabled || prefs.bioEnabled
                    val secSub = when {
                        prefs.pinEnabled && prefs.bioEnabled -> "PIN + Empreinte actifs"
                        prefs.pinEnabled -> "Code PIN actif"
                        prefs.bioEnabled -> "Empreinte active"
                        else -> "Désactivé"
                    }
                    ThinQListRow(
                        iconBg = Color(0x28FBBF24),
                        iconContent = { Icon(Icons.Outlined.Lock, contentDescription = null, tint = StatusAmber, modifier = Modifier.size(18.dp)) },
                        title = "PIN & Biométrie",
                        subtitle = secSub,
                        trailingText = if (secActive) "ON" else "OFF",
                        trailingColor = if (secActive) AccentIndigo else TextMuted,
                        onClick = { showSecurity = true }
                    )
                    ThinQListRow(
                        iconBg = Color(0x2894A3B8),
                        iconContent = { Icon(Icons.Outlined.VisibilityOff, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(18.dp)) },
                        title = "Masquer l'aperçu",
                        subtitle = "Flouter l'app dans le multitâche",
                        trailingText = if (prefs.hidePreview) "ON" else "OFF",
                        trailingColor = if (prefs.hidePreview) AccentIndigo else TextMuted,
                        showDivider = false,
                        onClick = {
                            val next = !prefs.hidePreview
                            scope.launch { vm.prefsStore.setHidePreview(next) }
                            onToggleFlagSecure(next)
                        }
                    )
                }
                ThinQSectionLabel("Personnalisation")
                Column(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(SurfaceInput)) {
                    Row(
                        modifier = Modifier.fillMaxWidth().clickable { showCategories = true }.padding(horizontal = 16.dp, vertical = 13.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.size(36.dp).clip(RoundedCornerShape(11.dp)).background(Color(0x286B8AFF)), contentAlignment = Alignment.Center) {
                            Icon(Icons.Outlined.Label, contentDescription = null, tint = AccentIndigo, modifier = Modifier.size(18.dp))
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                            Text("Catégories", fontSize = 14.5.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
                            Text("${categories.size} catégorie(s) · ajouter, modifier, supprimer", fontSize = 12.sp, color = TextMuted)
                        }
                        Text("›", fontSize = 18.sp, color = Color.White.copy(alpha = 0.42f))
                    }
                }
                ThinQSectionLabel("Application")
                Column(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(SurfaceInput)) {
                    ThinQListRow(
                        iconBg = Color(0x289D6BFF),
                        iconContent = { Icon(Icons.Outlined.Refresh, contentDescription = null, tint = Color(0xFFC084FC), modifier = Modifier.size(18.dp)) },
                        title = "Configuration initiale",
                        subtitle = "Revoir l'assistant de démarrage",
                        onClick = { showSettings = false; showOnboarding = true }
                    )
                    ThinQListRow(
                        iconBg = Color(0x282DD4BF),
                        iconContent = { Icon(Icons.Outlined.Info, contentDescription = null, tint = Color(0xFF2DD4BF), modifier = Modifier.size(18.dp)) },
                        title = "À propos de BM-BALANCE",
                        subtitle = "Version 2.0.1",
                        showDivider = false,
                        onClick = { showAbout = true }
                    )
                }
            }
        }
    }

    if (showDriveDialog) {
        val lastAccount = remember(prefs.driveConnected) { GoogleDriveManager.getLastSignedInAccount(context) }
        Dialog(onDismissRequest = { showDriveDialog = false }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).clip(RoundedCornerShape(24.dp)).background(SurfaceDialog).border(1.dp, DividerHairline, RoundedCornerShape(24.dp)).padding(20.dp)) {
                ThinQDialogHeader(title = "Google Drive", onClose = { showDriveDialog = false })
                Spacer(Modifier.height(8.dp))
                if (prefs.driveConnected && lastAccount != null) {
                    Text("Connecté : ${lastAccount.email ?: prefs.driveEmail}", fontSize = 13.sp, color = Color(0xFF4ADE80))
                    Spacer(Modifier.height(14.dp))
                    ThinQDialogButtons(
                        cancelText = "Restaurer",
                        confirmText = "Sauvegarder",
                        onCancel = { vm.restoreBackupFromDrive(lastAccount); showDriveDialog = false },
                        onConfirm = { vm.uploadBackupToDrive(lastAccount); showDriveDialog = false }
                    )
                    Spacer(Modifier.height(8.dp))
                    ActionPillButton("Déconnecter", Color(0xFF23262C), StatusDestructive, Modifier.fillMaxWidth()) {
                        GoogleDriveManager.buildSignInClient(context).signOut()
                        scope.launch { vm.prefsStore.setDriveState(false, "") }
                        showDriveDialog = false
                        vm.showToast("Google Drive déconnecté.")
                    }
                } else {
                    Text(
                        "Connecte ton compte Google pour sauvegarder et restaurer tes avances, dépenses et justificatifs sur ton Drive personnel.",
                        fontSize = 13.sp,
                        color = TextSecondary,
                        lineHeight = 19.sp
                    )
                    Spacer(Modifier.height(16.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Brush.horizontalGradient(listOf(AccentIndigo, AccentIndigoSolid)))
                            .clickable {
                                val signInIntent = GoogleDriveManager.buildSignInClient(context).signInIntent
                                driveSignInLauncher.launch(signInIntent)
                            }
                            .padding(vertical = 13.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Continuer avec Google", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }
            }
        }
    }

    scannerTargetAdvId?.let { advId ->
        ReceiptScannerDialog(
            onDismiss = { scannerTargetAdvId = null },
            onScanned = { amount, dateIso, catKey, path ->
                scannerTargetAdvId = null
                expensePrefill = ExpensePrefill(
                    advanceId = advId,
                    amount = amount,
                    dateIso = dateIso,
                    categoryKey = catKey,
                    receiptPath = path,
                    hasTicket = true
                )
            }
        )
    }

    if (showClients) {
        ClientsManagerDialog(clients = clients, onDismiss = { showClients = false }, onAdd = { vm.addClient(it) }, onUpdate = { cl, n -> vm.updateClient(cl, n) }, onDelete = { vm.deleteClient(it) })
    }

    if (showSecurity) {
        SecurityDialog(
            initialPinEnabled = prefs.pinEnabled,
            initialPinCode = prefs.pinCode,
            initialBioEnabled = prefs.bioEnabled,
            initialHidePreview = prefs.hidePreview,
            onDismiss = { showSecurity = false },
            onSave = { pinOn, code, bioOn ->
                scope.launch { vm.prefsStore.setSecurity(pinOn, code, bioOn) }
            },
            onToggleHidePreview = { next ->
                scope.launch { vm.prefsStore.setHidePreview(next) }
                onToggleFlagSecure(next)
            },
            onTestLock = {
                showSecurity = false
                showSettings = false
                isLocked = true
            }
        )
    }

    if (showCategories) {
        CategoriesManagerDialog(categories = categories, expenses = expenses.filter { it.deletedAt == null }, onDismiss = { showCategories = false }, onSave = { vm.upsertCategory(it) }, onDelete = { vm.deleteCategory(it) })
    }

    if (showAbout) {
        AboutDialog(onDismiss = { showAbout = false })
    }

    if (showTrash) {
        val trashExps = expenses.filter { it.deletedAt != null }
        Dialog(onDismissRequest = { showTrash = false }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).clip(RoundedCornerShape(24.dp)).background(SurfaceDialog).border(1.dp, DividerHairline, RoundedCornerShape(24.dp)).padding(20.dp)) {
                ThinQDialogHeader(title = "Corbeille", onClose = { showTrash = false })
                Spacer(Modifier.height(2.dp))
                Text("Suppression automatique après 15 jours", fontSize = 11.5.sp, color = TextMuted)
                Spacer(Modifier.height(12.dp))
                if (trashExps.isEmpty()) {
                    Text("La corbeille est vide.", color = TextMuted, fontSize = 13.sp)
                } else {
                    Column(modifier = Modifier.fillMaxWidth().heightIn(max = 300.dp).verticalScroll(rememberScrollState())) {
                        trashExps.forEachIndexed { idx, e ->
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                val trashCat = categories.find { it.key == e.categoryKey }?.label ?: e.categoryKey
                                val trashAdvRef = advances.find { it.id == e.advanceId }?.ref
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${fmtDh(e.amount)} · $trashCat", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("${fmtDmy(e.dateIso)}${if (trashAdvRef != null) " · Avance #$trashAdvRef" else ""}${if (e.motif.isNotBlank()) " · ${e.motif}" else ""}", color = TextMuted, fontSize = 11.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(SurfaceButtonMuted)
                                        .clickable { vm.restoreFromTrash(e) }
                                        .padding(horizontal = 16.dp, vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("Restaurer", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                }
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(CircleShape)
                                        .background(Color(0x28F87171))
                                        .clickable { vm.deletePermanently(e) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Outlined.Close, contentDescription = "Supprimer", tint = StatusCoral, modifier = Modifier.size(14.dp))
                                }
                            }
                            if (idx < trashExps.lastIndex) HorizontalDivider(color = DividerHairline, thickness = 1.dp)
                        }
                    }
                }
            }
        }
    }

    if (showNewAdvance || editingAdvance != null) {
        AdvanceEditorDialog(
            vm = vm,
            existing = editingAdvance,
            onDismiss = { showNewAdvance = false; editingAdvance = null },
            onZoomPhoto = { zoomPhotoPath = it }
        )
    }

    if (expensePrefill != null || editingExpense != null) {
        val targetAdvId = editingExpense?.advanceId ?: expensePrefill?.advanceId ?: currentHomeAdvId
        val targetAdv = advances.find { it.id == targetAdvId } ?: advances.firstOrNull()
        if (targetAdv == null) {
            expensePrefill = null
            editingExpense = null
            vm.showToast("Crée d'abord une avance.")
        } else {
            ExpenseEditorDialog(
                advance = targetAdv,
                categories = categories,
                clients = clients,
                existing = editingExpense,
                prefill = expensePrefill,
                onDismiss = { expensePrefill = null; editingExpense = null },
                onSave = {
                    vm.saveExpense(it)
                    expensePrefill = null
                    editingExpense = null
                }
            )
        }
    }

    detailExpense?.let { exp ->
        val cat = categories.find { it.key == exp.categoryKey }
        val parentAdv = advances.find { it.id == exp.advanceId }
        val isParentClosed = parentAdv?.status == "closed"
        Dialog(onDismissRequest = { detailExpense = null }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).clip(RoundedCornerShape(24.dp)).background(SurfaceDialog).border(1.dp, DividerHairline, RoundedCornerShape(24.dp)).padding(20.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) { ThinQClosePill(onClick = { detailExpense = null }) }
                Row(modifier = Modifier.fillMaxWidth().padding(top = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(44.dp).clip(RoundedCornerShape(13.dp)).background(SurfaceButtonMuted), contentAlignment = Alignment.Center) {
                        Text(cat?.icon ?: "🧾", fontSize = 21.sp)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(exp.motif.ifBlank { cat?.label ?: "Dépense" }, fontSize = 16.5.sp, fontWeight = FontWeight.Bold, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text("${cat?.label ?: exp.categoryKey} · ${fmtDmy(exp.dateIso)}", fontSize = 12.sp, color = TextMuted)
                    }
                }
                Spacer(Modifier.height(16.dp))
                Column(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(SurfaceInput)) {
                    Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp)) {
                        Text("Montant", fontSize = 11.5.sp, color = TextMuted)
                        Spacer(Modifier.height(2.dp))
                        Text(fmtDh(exp.amount), fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                    }
                    HorizontalDivider(color = DividerHairline, thickness = 1.dp)
                    Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp)) {
                        Text("Client", fontSize = 11.5.sp, color = TextMuted)
                        Spacer(Modifier.height(2.dp))
                        Text(exp.clientName.ifBlank { "—" }, fontSize = 13.5.sp, color = TextSecondary, fontWeight = FontWeight.Medium)
                    }
                    HorizontalDivider(color = DividerHairline, thickness = 1.dp)
                    Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp)) {
                        Text("Justificatif", fontSize = 11.5.sp, color = TextMuted)
                        Spacer(Modifier.height(2.dp))
                        Text(
                            if (!exp.receiptPhotoPath.isNullOrBlank()) "Ticket joint" else if (exp.hasTicket) "Ticket reçu" else "Sans ticket",
                            fontSize = 13.5.sp,
                            color = if (!exp.receiptPhotoPath.isNullOrBlank() || exp.hasTicket) AccentPeriwinkle else StatusAmber,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
                if (isParentClosed) {
                    if (!exp.receiptPhotoPath.isNullOrBlank()) {
                        Box(
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Brush.horizontalGradient(listOf(AccentIndigo, AccentIndigoSolid))).clickable { zoomPhotoPath = exp.receiptPhotoPath }.padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Voir photo", fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                        Spacer(Modifier.height(8.dp))
                    }
                    Text("Avance soldée · dépense en lecture seule", fontSize = 11.5.sp, color = TextMuted, modifier = Modifier.align(Alignment.CenterHorizontally))
                } else {
                    ThinQDialogButtons(
                        cancelText = "Modifier",
                        confirmText = if (!exp.receiptPhotoPath.isNullOrBlank()) "Voir photo" else if (exp.hasTicket) "Sans ticket" else "Marquer reçu",
                        onCancel = { editingExpense = exp; detailExpense = null },
                        onConfirm = {
                            if (!exp.receiptPhotoPath.isNullOrBlank()) {
                                zoomPhotoPath = exp.receiptPhotoPath
                            } else {
                                vm.saveExpense(exp.copy(hasTicket = !exp.hasTicket))
                                detailExpense = null
                            }
                        }
                    )
                    Spacer(Modifier.height(8.dp))
                    Box(
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Color(0xFF23262C)).clickable { vm.moveToTrash(exp); detailExpense = null }.padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Mettre à la corbeille", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = StatusDestructive)
                    }
                }
            }
        }
    }

    showSettlementForAdv?.let { adv ->
        val st = vm.statsFor(adv)
        SettlementDialog(
            advance = adv,
            suggestedType = if (st.rest < 0.0) "reimbursement" else "restitution",
            suggestedAmount = abs(st.rest),
            onDismiss = { showSettlementForAdv = null },
            onSave = { tx -> vm.addSettlement(tx); showSettlementForAdv = null }
        )
    }

    zoomPhotoPath?.let { path ->
        var rotVersion by remember(path) { mutableIntStateOf(0) }
        Dialog(onDismissRequest = { zoomPhotoPath = null }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).clip(RoundedCornerShape(22.dp)).background(SurfaceDialog).border(1.dp, DividerHairline, RoundedCornerShape(22.dp)).padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                ThinQDialogHeader(title = "Aperçu justificatif", onClose = { zoomPhotoPath = null })
                Spacer(Modifier.height(10.dp))
                key(rotVersion) {
                    LocalBitmapImage(path = path, modifier = Modifier.fillMaxWidth().height(380.dp).clip(RoundedCornerShape(14.dp)), contentDescription = "Aperçu", cacheKey = rotVersion)
                }
                Spacer(Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0x286B8AFF))
                            .clickable {
                                if (rotateImageFile90(path)) {
                                    rotVersion++
                                    vm.showToast("Image pivotée de 90°.")
                                }
                            }
                            .padding(vertical = 11.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Outlined.RotateRight, contentDescription = null, tint = AccentPeriwinkle, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Pivoter 90°", fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, color = AccentPeriwinkle)
                    }
                    ActionPillButton("Fermer", SurfaceButtonMuted, TextPrimary, Modifier.weight(1f)) { zoomPhotoPath = null }
                }
            }
        }
    }
}

@Composable
private fun LockScreen(
    expectedPin: String,
    pinEnabled: Boolean,
    bioEnabled: Boolean,
    onUnlock: () -> Unit,
    onRequestBio: () -> Unit
) {
    var input by remember { mutableStateOf("") }
    var error by remember { mutableStateOf(false) }
    var failedAttempts by remember { mutableIntStateOf(0) }
    var lockedUntilMs by remember { mutableStateOf(0L) }

    Column(
        modifier = Modifier.fillMaxSize().background(OledBlack).padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            painter = painterResource(R.mipmap.ic_launcher_foreground),
            contentDescription = "BM-BALANCE",
            modifier = Modifier.size(72.dp).clip(RoundedCornerShape(20.dp)).background(Color(0xFF0B0E11))
        )
        Spacer(Modifier.height(14.dp))
        Text("BM-BALANCE", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color.White)
        Text("Application verrouillée", fontSize = 13.sp, color = TextMuted)
        Spacer(Modifier.height(24.dp))

        if (pinEnabled && expectedPin.isNotBlank()) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                repeat(4) { i ->
                    Box(
                        modifier = Modifier
                            .size(14.dp)
                            .clip(CircleShape)
                            .background(if (i < input.length) AccentIndigo else Color.White.copy(alpha = 0.2f))
                    )
                }
            }
            if (error) {
                Spacer(Modifier.height(8.dp))
                val msg = if (System.currentTimeMillis() < lockedUntilMs) "Trop d'essais. Patiente 30 s." else "Code PIN incorrect"
                Text(msg, fontSize = 12.sp, color = StatusCoral)
            }
            Spacer(Modifier.height(20.dp))
            val submitPin = {
                val now = System.currentTimeMillis()
                if (now < lockedUntilMs) {
                    error = true
                    input = ""
                } else if (PrefsStore.verifyPin(expectedPin, input)) {
                    failedAttempts = 0
                    onUnlock()
                } else {
                    failedAttempts++
                    if (failedAttempts >= 5) lockedUntilMs = now + 30_000L
                    error = true
                    input = ""
                }
            }
            val keys = listOf(listOf("1", "2", "3"), listOf("4", "5", "6"), listOf("7", "8", "9"), listOf("⌫", "0", "OK"))
            keys.forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.padding(vertical = 6.dp)) {
                    row.forEach { key ->
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(SurfaceCard)
                                .clickable {
                                    error = false
                                    when (key) {
                                        "⌫" -> if (input.isNotEmpty()) input = input.dropLast(1)
                                        "OK" -> submitPin()
                                        else -> if (input.length < 4) {
                                            input += key
                                            if (input.length == 4) submitPin()
                                        }
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(key, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                        }
                    }
                }
            }
        }
        if (bioEnabled) {
            Spacer(Modifier.height(18.dp))
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(SurfaceButtonMuted)
                    .clickable(onClick = onRequestBio)
                    .padding(horizontal = 18.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Outlined.Fingerprint, contentDescription = null, tint = AccentIndigo, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text("Déverrouiller par empreinte", fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
            }
        }
    }
}

@Composable
private fun ReceiptScannerDialog(
    onDismiss: () -> Unit,
    onScanned: (Double?, String?, String?, String?) -> Unit
) {
    val context = LocalContext.current
    val activity = context as? FragmentActivity
    var pendingFile by remember { mutableStateOf<File?>(null) }
    var scanning by remember { mutableStateOf(false) }

    fun processFile(file: File) {
        scanning = true
        val dir = File(context.filesDir, "receipts").apply { mkdirs() }
        val saved = if (file.parentFile?.absolutePath == dir.absolutePath) {
            file
        } else {
            File(dir, "ticket_${System.currentTimeMillis()}.jpg").also { file.copyTo(it, overwrite = true) }
        }
        runMlKitOcrOnFile(saved) { amt, dt, cat ->
            scanning = false
            onScanned(amt, dt, cat, saved.absolutePath)
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { ok ->
        if (ok) pendingFile?.let { processFile(it) }
    }
    val docScannerLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val scanResult = GmsDocumentScanningResult.fromActivityResultIntent(result.data)
            val uri = scanResult?.pages?.firstOrNull()?.imageUri
            if (uri != null) {
                copyUriToInternalFile(context, uri, "receipts", "ticket")?.let { path ->
                    processFile(File(path))
                }
            }
        }
    }
    val permLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            val (uri, file) = createTempPhotoUri(context, "ticket")
            pendingFile = file
            cameraLauncher.launch(uri)
        }
    }
    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let {
            copyUriToInternalFile(context, it, "receipts", "ticket")?.let { path ->
                processFile(File(path))
            }
        }
    }

    fun launchSmartScanner() {
        val fallbackCamera = {
            val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
            if (granted) {
                val (uri, file) = createTempPhotoUri(context, "ticket")
                pendingFile = file
                cameraLauncher.launch(uri)
            } else {
                permLauncher.launch(Manifest.permission.CAMERA)
            }
        }
        if (activity != null) {
            runCatching {
                val options = GmsDocumentScannerOptions.Builder()
                    .setGalleryImportAllowed(false)
                    .setPageLimit(1)
                    .setResultFormats(GmsDocumentScannerOptions.RESULT_FORMAT_JPEG)
                    .setScannerMode(GmsDocumentScannerOptions.SCANNER_MODE_FULL)
                    .build()
                GmsDocumentScanning.getClient(options)
                    .getStartScanIntent(activity)
                    .addOnSuccessListener { intentSender ->
                        docScannerLauncher.launch(IntentSenderRequest.Builder(intentSender).build())
                    }
                    .addOnFailureListener { fallbackCamera() }
            }.onFailure { fallbackCamera() }
        } else {
            fallbackCamera()
        }
    }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).clip(RoundedCornerShape(24.dp)).background(SurfaceDialog).border(1.dp, DividerHairline, RoundedCornerShape(24.dp)).padding(20.dp)) {
            ThinQDialogHeader(title = "Scanner un ticket", onClose = onDismiss)
            Spacer(Modifier.height(8.dp))
            Text(
                if (scanning) "Lecture automatique OCR en cours…" else "Recadrage et rotation automatiques du ticket pour pré-remplir le montant et la date.",
                fontSize = 12.5.sp,
                color = TextMuted
            )
            Spacer(Modifier.height(14.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                    modifier = Modifier.weight(1f).clip(RoundedCornerShape(14.dp)).background(SurfaceButtonMuted).clickable { galleryLauncher.launch("image/*") }.padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Galerie", color = AccentPeriwinkle, fontWeight = FontWeight.SemiBold, fontSize = 13.5.sp)
                }
                Box(
                    modifier = Modifier.weight(1f).clip(RoundedCornerShape(14.dp)).background(Brush.horizontalGradient(listOf(AccentIndigo, AccentIndigoSolid))).clickable { launchSmartScanner() }.padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Photographier", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
                }
            }
        }
    }
}

@Composable
private fun DetailInfoRow(label: String, value: String, valueColor: Color, showDivider: Boolean) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 11.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(label, fontSize = 12.5.sp, color = TextMuted)
            Text(value, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold, color = valueColor)
        }
        if (showDivider) HorizontalDivider(color = DividerHairline, thickness = 1.dp)
    }
}

@Composable
private fun AdvanceDetailScreen(
    advance: AdvanceEntity,
    vm: MainViewModel,
    expenses: List<ExpenseEntity>,
    settlements: List<SettlementTxEntity>,
    categories: List<CategoryEntity>,
    modifier: Modifier = Modifier,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onAddExpense: () -> Unit,
    onScanExpense: () -> Unit,
    onOpenExpense: (ExpenseEntity) -> Unit,
    onAddSettlement: () -> Unit,
    onZoomPhoto: (String) -> Unit,
    onGeneratePdf: () -> Unit,
    onGenerateJustif: () -> Unit
) {
    val st = vm.statsFor(advance)
    val isClosed = advance.status == "closed"
    val catMap = categories.associateBy { it.key }
    var filterMissingOnly by remember { mutableStateOf(false) }
    val shown = if (filterMissingOnly) expenses.filter { !it.hasTicket } else expenses

    LazyColumn(modifier = modifier, contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)) {
        item {
            Row(modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(36.dp).clip(CircleShape).background(SurfaceCard).clickable(onClick = onBack), contentAlignment = Alignment.Center) {
                        Text("‹", fontSize = 22.sp, color = Color.White)
                    }
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text("Avance #${advance.ref}", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        Text("${if (!isClosed) "En cours" else "Soldée"} · Reçue le ${fmtDmy(advance.dateIso)}", fontSize = 12.sp, color = TextMuted)
                    }
                }
                if (!isClosed) {
                    Box(modifier = Modifier.clip(RoundedCornerShape(999.dp)).background(SurfaceCard).border(1.dp, DividerHairline, RoundedCornerShape(999.dp)).clickable(onClick = onEdit).padding(horizontal = 13.dp, vertical = 6.dp)) {
                        Text("Modifier", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                    }
                }
            }
            MetalAdvanceCard(advance = advance, st = st)
            Spacer(Modifier.height(10.dp))
        }

        // 3-column stat grid matching the validated mockup
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatTile("DÉPENSÉ", fmtDh(st.spent), TextPrimary, Modifier.weight(1f))
                StatTile(
                    if (st.rest < 0) "À RÉCUPÉRER" else "RESTE",
                    fmtDh(abs(st.rest)),
                    if (st.rest < 0) StatusCoral else Color(0xFF4ADE80),
                    Modifier.weight(1f)
                )
                StatTile("SANS TICKET", "${st.missingTickets}", if (st.missingTickets > 0) StatusAmber else Color(0xFF4ADE80), Modifier.weight(1f))
            }
            Spacer(Modifier.height(10.dp))
        }

        // Action tiles (icon above label) — locked when closed
        item {
            if (!isClosed) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Column(
                        modifier = Modifier.weight(1f).clip(RoundedCornerShape(14.dp)).background(AccentIndigoSolid).clickable(onClick = onAddExpense).padding(vertical = 11.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Outlined.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(19.dp))
                        Spacer(Modifier.height(3.dp))
                        Text("Dépense", fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                    }
                    Column(
                        modifier = Modifier.weight(1f).clip(RoundedCornerShape(14.dp)).background(SurfaceCard).border(1.dp, DividerHairline, RoundedCornerShape(14.dp)).clickable(onClick = onScanExpense).padding(vertical = 11.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Outlined.DocumentScanner, contentDescription = null, tint = AccentPeriwinkle, modifier = Modifier.size(19.dp))
                        Spacer(Modifier.height(3.dp))
                        Text("Scanner", fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                    }
                    Column(
                        modifier = Modifier.weight(1f).clip(RoundedCornerShape(14.dp)).background(SurfaceCard).border(1.dp, DividerHairline, RoundedCornerShape(14.dp)).clickable { vm.toggleAdvanceStatus(advance) }.padding(vertical = 11.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Outlined.Check, contentDescription = null, tint = Color(0xFF4ADE80), modifier = Modifier.size(19.dp))
                        Spacer(Modifier.height(3.dp))
                        Text("Solder", fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF4ADE80))
                    }
                }
            } else {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Column(
                        modifier = Modifier.weight(1f).clip(RoundedCornerShape(14.dp)).background(SurfaceCard).border(1.dp, DividerHairline, RoundedCornerShape(14.dp)).clickable { vm.toggleAdvanceStatus(advance) }.padding(vertical = 11.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Outlined.Refresh, contentDescription = null, tint = StatusAmber, modifier = Modifier.size(19.dp))
                        Spacer(Modifier.height(3.dp))
                        Text("Rouvrir", fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, color = StatusAmber)
                    }
                    if (st.rest < -0.005) {
                        Column(
                            modifier = Modifier.weight(1f).clip(RoundedCornerShape(14.dp)).background(Color(0x28F87171)).border(1.dp, StatusCoral.copy(alpha = 0.4f), RoundedCornerShape(14.dp)).clickable(onClick = onAddSettlement).padding(vertical = 11.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Outlined.Restore, contentDescription = null, tint = StatusCoral, modifier = Modifier.size(19.dp))
                            Spacer(Modifier.height(3.dp))
                            Text("Rembourser", fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, color = StatusCoral)
                        }
                    } else if (st.rest > 0.005) {
                        Column(
                            modifier = Modifier.weight(1f).clip(RoundedCornerShape(14.dp)).background(Color(0x284F6EF7)).border(1.dp, AccentIndigo.copy(alpha = 0.4f), RoundedCornerShape(14.dp)).clickable(onClick = onAddSettlement).padding(vertical = 11.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Outlined.Restore, contentDescription = null, tint = AccentPeriwinkle, modifier = Modifier.size(19.dp))
                            Spacer(Modifier.height(3.dp))
                            Text("Restituer", fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, color = AccentPeriwinkle)
                        }
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.weight(1f).clip(RoundedCornerShape(12.dp)).background(SurfaceCard).border(1.dp, DividerHairline, RoundedCornerShape(12.dp)).clickable(onClick = onGeneratePdf).padding(vertical = 10.dp, horizontal = 10.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Outlined.Description, contentDescription = null, tint = AccentPeriwinkle, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Relevé PDF", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                }
                Row(
                    modifier = Modifier.weight(1f).clip(RoundedCornerShape(12.dp)).background(SurfaceCard).border(1.dp, DividerHairline, RoundedCornerShape(12.dp)).clickable(onClick = onGenerateJustif).padding(vertical = 10.dp, horizontal = 10.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Outlined.Image, contentDescription = null, tint = AccentPeriwinkle, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Justificatifs (${expenses.count { it.hasTicket && !it.receiptPhotoPath.isNullOrBlank() }})", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary, maxLines = 1)
                }
            }
        }

        // Bon d'avance signé card with camera icon square
        item {
            Spacer(Modifier.height(10.dp))
            ThinQCard(modifier = Modifier.clickable {
                if (!advance.bonPhotoPath.isNullOrBlank()) onZoomPhoto(advance.bonPhotoPath) else if (!isClosed) onEdit()
            }) {
                Row(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(38.dp).clip(RoundedCornerShape(11.dp)).background(Color(0x284F6EF7)), contentAlignment = Alignment.Center) {
                        Icon(Icons.Outlined.PhotoCamera, contentDescription = null, tint = AccentPeriwinkle, modifier = Modifier.size(18.dp))
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Bon d'avance signé", fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                        Text(if (advance.bonPhotoPath.isNullOrBlank()) "Ajouter la photo du bon reçu" else "Appuyer pour agrandir", fontSize = 12.sp, color = TextMuted)
                    }
                    Text(if (advance.bonPhotoPath.isNullOrBlank() && !isClosed) "+" else "›", fontSize = 20.sp, color = AccentPeriwinkle)
                }
            }
        }

        item {
            Spacer(Modifier.height(14.dp))
            Text("Tickets & dépenses", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(if (!filterMissingOnly) Color(0x334F6EF7) else SurfaceCard)
                        .border(1.dp, if (!filterMissingOnly) AccentFocusBorder else DividerHairline, RoundedCornerShape(999.dp))
                        .clickable { filterMissingOnly = false }
                        .padding(horizontal = 14.dp, vertical = 7.dp)
                ) {
                    Text("Toutes (${expenses.size})", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = if (!filterMissingOnly) Color.White else TextSecondary)
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(if (filterMissingOnly) Color(0x33F59E0B) else SurfaceCard)
                        .border(1.dp, if (filterMissingOnly) StatusAmber else DividerHairline, RoundedCornerShape(999.dp))
                        .clickable { filterMissingOnly = true }
                        .padding(horizontal = 14.dp, vertical = 7.dp)
                ) {
                    Text("Non justifiés (${st.missingTickets})", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = if (filterMissingOnly) StatusAmber else TextSecondary)
                }
            }
            Spacer(Modifier.height(10.dp))
            ThinQCard {
                if (shown.isEmpty()) {
                    Text("Aucune dépense affichée.", fontSize = 13.sp, color = TextMuted, modifier = Modifier.padding(16.dp))
                } else {
                    shown.forEachIndexed { idx, exp ->
                        val cat = catMap[exp.categoryKey]
                        ThinQListRow(
                            iconBg = SurfaceInput,
                            iconContent = { Text(cat?.icon ?: "🧾", fontSize = 17.sp) },
                            title = exp.motif.ifBlank { cat?.label ?: "Dépense" },
                            subtitle = "${fmtDmy(exp.dateIso)}${if (exp.clientName.isNotBlank()) " · ${exp.clientName}" else ""} · ${if (exp.hasTicket) "Ticket OK" else "À justifier"}",
                            trailingText = "-${fmtDh(exp.amount)}",
                            trailingColor = if (exp.hasTicket) TextPrimary else StatusAmber,
                            showDivider = idx < shown.lastIndex,
                            onClick = { onOpenExpense(exp) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatTile(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.clip(RoundedCornerShape(14.dp)).background(SurfaceCard).padding(vertical = 10.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(label, fontSize = 9.5.sp, fontWeight = FontWeight.Bold, color = TextMuted)
        Spacer(Modifier.height(2.dp))
        Text(value, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = color, maxLines = 1)
    }
}

@Composable
private fun ActionPillButton(text: String, bg: Color, fg: Color, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier = modifier.clip(RoundedCornerShape(12.dp)).background(bg).clickable(onClick = onClick).padding(vertical = 10.dp, horizontal = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, color = fg, maxLines = 1)
    }
}

@Composable
private fun SettlementDialog(
    advance: AdvanceEntity,
    suggestedType: String,
    suggestedAmount: Double,
    onDismiss: () -> Unit,
    onSave: (SettlementTxEntity) -> Unit
) {
    var type by remember { mutableStateOf(suggestedType) }
    var amountStr by remember { mutableStateOf(if (suggestedAmount > 0.0) String.format(Locale.US, "%.2f", suggestedAmount) else "") }
    var mode by remember { mutableStateOf("Espèces") }
    var notes by remember { mutableStateOf("") }
    val colors = thinQFieldColors()

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).clip(RoundedCornerShape(24.dp)).background(SurfaceDialog).border(1.dp, DividerHairline, RoundedCornerShape(24.dp)).padding(20.dp)) {
            ThinQDialogHeader(title = "Règlement · #${advance.ref}", onClose = onDismiss)
            Spacer(Modifier.height(10.dp))
            ThinQSegmentedControl(
                options = listOf("Restitution", "Remboursement"),
                selectedIndex = if (type == "restitution") 0 else 1,
                onSelect = { type = if (it == 0) "restitution" else "reimbursement" }
            )
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(value = amountStr, onValueChange = { amountStr = it }, label = { Text("Montant (DH)") }, modifier = Modifier.fillMaxWidth(), colors = colors, shape = RoundedCornerShape(13.dp), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true)
            Spacer(Modifier.height(8.dp))
            ThinQSegmentedControl(options = listOf("Espèces", "Virement", "Chèque"), selectedIndex = when (mode) { "Virement" -> 1; "Chèque" -> 2; else -> 0 }, onSelect = { mode = listOf("Espèces", "Virement", "Chèque")[it] })
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Note (optionnel)") }, modifier = Modifier.fillMaxWidth(), colors = colors, shape = RoundedCornerShape(13.dp), singleLine = true)
            Spacer(Modifier.height(14.dp))
            ThinQDialogButtons(
                confirmText = "Enregistrer",
                onCancel = onDismiss,
                onConfirm = {
                    val amt = amountStr.replace(",", ".").toDoubleOrNull() ?: return@ThinQDialogButtons
                    if (amt <= 0.0) return@ThinQDialogButtons
                    onSave(SettlementTxEntity(advanceId = advance.id, type = type, amount = amt, dateIso = LocalDate.now().toString(), mode = mode, notes = notes.trim()))
                }
            )
        }
    }
}

@Composable
private fun IdentityDialog(
    title: String,
    initialName: String,
    initialCompany: String,
    initialLogoPath: String,
    initialSignaturePath: String,
    isOnboarding: Boolean,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String) -> Unit
) {
    val context = LocalContext.current
    var name by remember { mutableStateOf(initialName) }
    var comp by remember { mutableStateOf(initialCompany) }
    var logoPath by remember { mutableStateOf(initialLogoPath) }
    var sigPath by remember { mutableStateOf(initialSignaturePath) }
    var showSigPad by remember { mutableStateOf(false) }
    var showSigChooser by remember { mutableStateOf(false) }

    val logoPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let { copyUriToInternalFile(context, it, "identity", "logo")?.let { p -> logoPath = p } }
    }
    val sigPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let { copyUriToInternalFile(context, it, "identity", "sig")?.let { p -> sigPath = p } }
    }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).clip(RoundedCornerShape(24.dp)).background(SurfaceDialog).border(1.dp, DividerHairline, RoundedCornerShape(24.dp)).verticalScroll(rememberScrollState()).padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            if (isOnboarding) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) { ThinQClosePill(onClick = onDismiss) }
                Spacer(Modifier.height(4.dp))
                Image(painter = painterResource(R.mipmap.ic_launcher_foreground), contentDescription = "BM-BALANCE", modifier = Modifier.size(64.dp).clip(RoundedCornerShape(18.dp)).background(Color(0xFF0B0E11)))
                Spacer(Modifier.height(10.dp))
                Text("Bienvenue sur BM-BALANCE", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Spacer(Modifier.height(3.dp))
                Text("Configuration rapide · 100 % hors ligne", fontSize = 12.5.sp, color = TextMuted)
            } else {
                ThinQDialogHeader(title = title, onClose = onDismiss)
            }
            Spacer(Modifier.height(16.dp))
            ThinQField(label = "Nom complet", value = name, onValueChange = { name = it }, placeholder = "Ex. Prénom Nom")
            Spacer(Modifier.height(10.dp))
            ThinQField(label = "Société (affichée uniquement sur les PDF)", value = comp, onValueChange = { comp = it }, placeholder = "Ex. Nom de la société")
            Spacer(Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Column(
                    modifier = Modifier.weight(1f).clip(RoundedCornerShape(14.dp)).background(SurfaceInput).border(1.dp, DividerHairline, RoundedCornerShape(14.dp)).clickable { logoPicker.launch("image/*") }.padding(vertical = 12.dp, horizontal = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(if (logoPath.isBlank()) "Logo société" else "Logo ajouté ✓", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                    Text("jpeg, jpg, png", fontSize = 10.5.sp, color = TextMuted)
                }
                Column(
                    modifier = Modifier.weight(1f).clip(RoundedCornerShape(14.dp)).background(SurfaceInput).border(1.dp, DividerHairline, RoundedCornerShape(14.dp)).clickable { showSigChooser = true }.padding(vertical = 12.dp, horizontal = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(if (sigPath.isBlank()) "Ta signature" else "Signature ajoutée ✓", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                    Text("Galerie ou doigt", fontSize = 10.5.sp, color = TextMuted)
                }
            }
            if (logoPath.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    LocalBitmapImage(logoPath, Modifier.size(48.dp).clip(RoundedCornerShape(10.dp)), "Logo")
                    Text("Retirer le logo", fontSize = 11.5.sp, color = StatusDestructive, modifier = Modifier.clickable { logoPath = "" })
                }
            }
            if (sigPath.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Box(modifier = Modifier.fillMaxWidth().height(56.dp).clip(RoundedCornerShape(12.dp)).background(Color.White).padding(4.dp), contentAlignment = Alignment.Center) {
                    LocalBitmapImage(sigPath, Modifier.fillMaxSize(), "Signature")
                }
                Text("Effacer la signature", fontSize = 11.5.sp, color = StatusDestructive, modifier = Modifier.padding(top = 4.dp).clickable { sigPath = "" })
            }
            Spacer(Modifier.height(16.dp))
            if (isOnboarding) {
                Box(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Brush.horizontalGradient(listOf(Color(0xFF5673F8), AccentIndigoSolid))).clickable { onSave(name, comp, logoPath, sigPath) }.padding(vertical = 13.dp), contentAlignment = Alignment.Center) {
                    Text("Commencer", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
                Spacer(Modifier.height(8.dp))
                Text("Configurer plus tard", color = TextMuted, fontSize = 12.sp, modifier = Modifier.clickable(onClick = onDismiss).padding(6.dp))
            } else {
                ThinQDialogButtons(cancelText = "Annuler", confirmText = "Sauvegarder", onCancel = onDismiss, onConfirm = { onSave(name, comp, logoPath, sigPath) })
            }
        }
    }

    if (showSigChooser) {
        Dialog(onDismissRequest = { showSigChooser = false }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp).clip(RoundedCornerShape(22.dp)).background(SurfaceDialog).border(1.dp, DividerHairline, RoundedCornerShape(22.dp)).padding(18.dp)) {
                ThinQDialogHeader(title = "Ta signature", onClose = { showSigChooser = false })
                Spacer(Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ActionPillButton("Image galerie", SurfaceInput, AccentPeriwinkle, Modifier.weight(1f)) {
                        showSigChooser = false
                        sigPicker.launch("image/*")
                    }
                    ActionPillButton("Signer au doigt", AccentIndigoSolid, Color.White, Modifier.weight(1f)) {
                        showSigChooser = false
                        showSigPad = true
                    }
                }
            }
        }
    }

    if (showSigPad) {
        SignaturePadDialog(onDismiss = { showSigPad = false }, onSaveBitmap = { bmp ->
            val dir = File(context.filesDir, "identity").apply { mkdirs() }
            val out = File(dir, "sig_${System.currentTimeMillis()}.png")
            FileOutputStream(out).use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
            sigPath = out.absolutePath
            showSigPad = false
        })
    }
}

@Composable
private fun SignaturePadDialog(onDismiss: () -> Unit, onSaveBitmap: (Bitmap) -> Unit) {
    val strokes = remember { mutableStateListOf<List<Offset>>() }
    var currentStroke by remember { mutableStateOf<List<Offset>>(emptyList()) }
    var canvasSize by remember { mutableStateOf(IntSize(600, 300)) }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).clip(RoundedCornerShape(24.dp)).background(SurfaceDialog).border(1.dp, DividerHairline, RoundedCornerShape(24.dp)).padding(18.dp)) {
            ThinQDialogHeader(title = "Dessine ta signature", onClose = onDismiss)
            Spacer(Modifier.height(10.dp))
            Box(
                modifier = Modifier.fillMaxWidth().height(180.dp).clip(RoundedCornerShape(14.dp)).background(Color.White).onSizeChanged { canvasSize = it }.pointerInput(Unit) {
                    detectDragGestures(
                        onDragStart = { start -> currentStroke = listOf(start) },
                        onDrag = { change, _ -> change.consume(); currentStroke = currentStroke + change.position },
                        onDragEnd = { if (currentStroke.isNotEmpty()) strokes.add(currentStroke); currentStroke = emptyList() }
                    )
                }
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    (strokes + listOf(currentStroke)).forEach { pts ->
                        if (pts.size > 1) {
                            val path = Path().apply { moveTo(pts.first().x, pts.first().y); pts.drop(1).forEach { lineTo(it.x, it.y) } }
                            drawPath(path, color = Color(0xFF111827), style = Stroke(width = 6f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                        }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            ThinQDialogButtons(
                cancelText = "Effacer",
                confirmText = "Valider",
                onCancel = { strokes.clear(); currentStroke = emptyList() },
                onConfirm = {
                    val bmp = Bitmap.createBitmap(max(canvasSize.width, 300), max(canvasSize.height, 150), Bitmap.Config.ARGB_8888)
                    val c = AndroidCanvas(bmp)
                    c.drawColor(AndroidColor.WHITE)
                    val paint = AndroidPaint(AndroidPaint.ANTI_ALIAS_FLAG).apply { color = AndroidColor.rgb(17, 24, 39); style = AndroidPaint.Style.STROKE; strokeWidth = 6f; strokeCap = AndroidPaint.Cap.ROUND; strokeJoin = AndroidPaint.Join.ROUND }
                    strokes.forEach { pts ->
                        if (pts.size > 1) {
                            val p = AndroidPath().apply { moveTo(pts.first().x, pts.first().y); pts.drop(1).forEach { lineTo(it.x, it.y) } }
                            c.drawPath(p, paint)
                        }
                    }
                    onSaveBitmap(bmp)
                }
            )
        }
    }
}

@Composable
private fun ClientsManagerDialog(clients: List<ClientEntity>, onDismiss: () -> Unit, onAdd: (String) -> Unit, onUpdate: (ClientEntity, String) -> Unit, onDelete: (ClientEntity) -> Unit) {
    var newName by remember { mutableStateOf("") }
    var editingClient by remember { mutableStateOf<ClientEntity?>(null) }
    var editName by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).clip(RoundedCornerShape(24.dp)).background(SurfaceDialog).border(1.dp, DividerHairline, RoundedCornerShape(24.dp)).padding(20.dp)) {
            ThinQDialogHeader(title = "Clients (${clients.size})", onClose = onDismiss)
            Spacer(Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
                ThinQField(label = "Nouveau client / lieu", value = newName, onValueChange = { newName = it }, placeholder = "Ex. Agence Centre", modifier = Modifier.weight(1f))
                Spacer(Modifier.width(8.dp))
                Box(
                    modifier = Modifier.height(48.dp).clip(RoundedCornerShape(13.dp)).background(AccentIndigoSolid).clickable {
                        if (newName.isNotBlank()) { onAdd(newName.trim()); newName = "" }
                    }.padding(horizontal = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("+ Ajouter", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                }
            }
            Spacer(Modifier.height(14.dp))
            Text("Clients enregistrés (${clients.size})", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TextMuted)
            Spacer(Modifier.height(8.dp))
            if (clients.isEmpty()) {
                Text("Aucun client enregistré.", color = TextMuted, fontSize = 13.sp, modifier = Modifier.padding(vertical = 10.dp))
            } else {
                Column(
                    modifier = Modifier.fillMaxWidth().heightIn(max = 280.dp).clip(RoundedCornerShape(16.dp)).background(SurfaceInput).verticalScroll(rememberScrollState())
                ) {
                    clients.forEachIndexed { idx, cl ->
                        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(cl.name, color = TextPrimary, fontSize = 14.sp, modifier = Modifier.weight(1f))
                            Box(
                                modifier = Modifier.clip(RoundedCornerShape(999.dp)).background(SurfaceCard).border(1.dp, DividerHairline, RoundedCornerShape(999.dp)).clickable {
                                    editingClient = cl
                                    editName = cl.name
                                }.padding(horizontal = 11.dp, vertical = 5.dp)
                            ) {
                                Text("Modifier", fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                            }
                            Spacer(Modifier.width(8.dp))
                            Box(modifier = Modifier.size(30.dp).clip(CircleShape).background(Color(0x28F87171)).clickable { onDelete(cl) }, contentAlignment = Alignment.Center) {
                                Icon(Icons.Outlined.Close, contentDescription = "Supprimer", tint = StatusCoral, modifier = Modifier.size(15.dp))
                            }
                        }
                        if (idx < clients.lastIndex) HorizontalDivider(color = DividerHairline, thickness = 1.dp, modifier = Modifier.padding(horizontal = 14.dp))
                    }
                }
            }
        }
    }

    editingClient?.let { target ->
        Dialog(onDismissRequest = { editingClient = null }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp).clip(RoundedCornerShape(22.dp)).background(SurfaceDialog).border(1.dp, DividerHairline, RoundedCornerShape(22.dp)).padding(20.dp)) {
                ThinQDialogHeader(title = "Modifier le client", onClose = { editingClient = null })
                Spacer(Modifier.height(12.dp))
                ThinQField(label = "Nom du client", value = editName, onValueChange = { editName = it }, placeholder = "Nom")
                Spacer(Modifier.height(14.dp))
                ThinQDialogButtons(
                    cancelText = "Annuler",
                    confirmText = "Enregistrer",
                    onCancel = { editingClient = null },
                    onConfirm = {
                        if (editName.isNotBlank()) onUpdate(target, editName.trim())
                        editingClient = null
                    }
                )
            }
        }
    }
}

@Composable
private fun SecurityDialog(
    initialPinEnabled: Boolean,
    initialPinCode: String,
    initialBioEnabled: Boolean,
    initialHidePreview: Boolean,
    onDismiss: () -> Unit,
    onSave: (Boolean, String, Boolean) -> Unit,
    onToggleHidePreview: (Boolean) -> Unit,
    onTestLock: () -> Unit
) {
    var pinEnabled by remember { mutableStateOf(initialPinEnabled) }
    var pinCode by remember { mutableStateOf("") }
    var bioEnabled by remember { mutableStateOf(initialBioEnabled) }
    val ctx = LocalContext.current
    var hidePreview by remember { mutableStateOf(initialHidePreview) }
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).clip(RoundedCornerShape(24.dp)).background(SurfaceDialog).border(1.dp, DividerHairline, RoundedCornerShape(24.dp)).padding(20.dp)) {
            ThinQDialogHeader(title = "PIN & Biométrie", onClose = onDismiss)
            Spacer(Modifier.height(12.dp))
            Text(if (pinEnabled) "Modifier le code PIN (4 chiffres)" else "Définir un code PIN (4 chiffres)", fontSize = 12.sp, color = TextMuted)
            Spacer(Modifier.height(6.dp))
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = pinCode,
                    onValueChange = { if (it.length <= 4 && it.all(Char::isDigit)) pinCode = it },
                    placeholder = { Text("••••", color = TextMuted) },
                    modifier = Modifier.weight(1f),
                    colors = thinQFieldColors(),
                    shape = RoundedCornerShape(13.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true
                )
                Spacer(Modifier.width(8.dp))
                Box(
                    modifier = Modifier.height(50.dp).clip(RoundedCornerShape(13.dp)).background(AccentIndigoSolid).clickable {
                        if (pinCode.length == 4) {
                            pinEnabled = true
                            onSave(true, pinCode, bioEnabled)
                        }
                    }.padding(horizontal = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(if (pinEnabled) "Changer" else "Activer", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                }
            }
            Spacer(Modifier.height(14.dp))
            HorizontalDivider(color = DividerHairline, thickness = 1.dp)
            Row(
                modifier = Modifier.fillMaxWidth().clickable {
                    if (!pinEnabled) {
                        Toast.makeText(ctx, "Définis d'abord un code PIN à 4 chiffres.", Toast.LENGTH_SHORT).show()
                    } else {
                        bioEnabled = !bioEnabled
                        onSave(true, "", bioEnabled)
                    }
                }.padding(vertical = 13.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Empreinte / visage", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                    Text("Déverrouillage rapide (repli sur PIN)", fontSize = 11.5.sp, color = TextMuted)
                }
                Text(if (bioEnabled) "ON" else "OFF", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (bioEnabled) AccentPeriwinkle else TextMuted)
            }
            HorizontalDivider(color = DividerHairline, thickness = 1.dp)
            Row(
                modifier = Modifier.fillMaxWidth().clickable {
                    hidePreview = !hidePreview
                    onToggleHidePreview(hidePreview)
                }.padding(vertical = 13.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Bloquer les captures d'écran", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                    Text(if (hidePreview) "Activé (FLAG_SECURE)" else "Désactivé par défaut", fontSize = 11.5.sp, color = TextMuted)
                }
                Text(if (hidePreview) "ON" else "OFF", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (hidePreview) AccentPeriwinkle else TextMuted)
            }
            Spacer(Modifier.height(14.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                    modifier = Modifier.weight(1f).clip(RoundedCornerShape(13.dp)).background(SurfaceInput).border(1.dp, DividerHairline, RoundedCornerShape(13.dp)).clickable(onClick = onTestLock).padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Tester le verrou", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                }
                Box(
                    modifier = Modifier.weight(1f).clip(RoundedCornerShape(13.dp)).background(Color(0x2AF87171)).clickable {
                        pinEnabled = false
                        bioEnabled = false
                        pinCode = ""
                        onSave(false, "", false)
                        onDismiss()
                    }.padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Désactiver", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = StatusCoral)
                }
            }
        }
    }
}

@Composable
private fun AdvanceEditorDialog(
    vm: MainViewModel,
    existing: AdvanceEntity?,
    onDismiss: () -> Unit,
    onZoomPhoto: (String) -> Unit
) {
    val context = LocalContext.current
    val today = vm.todayIso()
    var dateIso by remember { mutableStateOf(existing?.dateIso ?: today) }
    var ref by remember { mutableStateOf(existing?.ref ?: vm.suggestUniqueRef(today)) }
    var amountStr by remember { mutableStateOf(existing?.amount?.let { String.format(Locale.US, "%.2f", it) } ?: "") }
    var theme by remember { mutableStateOf(existing?.theme ?: vm.nextCardTheme()) }
    var bonPath by remember { mutableStateOf(existing?.bonPhotoPath) }
    var pendingCamFile by remember { mutableStateOf<File?>(null) }
    var showDatePicker by remember { mutableStateOf(false) }

    val dup = vm.isRefTaken(ref, existing?.id ?: -1L)

    val galleryPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let { copyUriToInternalFile(context, it, "bons", "bon")?.let { p -> bonPath = p } }
    }
    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { ok ->
        if (ok) {
            pendingCamFile?.let { f ->
                val dir = File(context.filesDir, "bons").apply { mkdirs() }
                val dest = File(dir, "bon_${System.currentTimeMillis()}.jpg")
                f.copyTo(dest, overwrite = true)
                bonPath = dest.absolutePath
            }
        }
    }
    val permLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            val (uri, f) = createTempPhotoUri(context, "bon")
            pendingCamFile = f
            cameraLauncher.launch(uri)
        } else {
            vm.showToast("Permission caméra refusée.")
        }
    }

    if (showDatePicker) {
        ThinQDatePickerDialog(initialIso = dateIso, onDismiss = { showDatePicker = false }) { picked ->
            dateIso = picked
            if (existing == null) ref = vm.suggestUniqueRef(picked)
            showDatePicker = false
        }
    }
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).clip(RoundedCornerShape(24.dp)).background(SurfaceDialog).border(1.dp, DividerHairline, RoundedCornerShape(24.dp)).verticalScroll(rememberScrollState()).padding(20.dp)) {
            ThinQDialogHeader(title = if (existing == null) "Nouvelle avance" else "Modifier l'avance #${existing.ref}", onClose = onDismiss)
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(value = ref, onValueChange = { ref = it }, label = { Text("AVANCE N° (unique)") }, isError = dup, supportingText = if (dup) ({ Text("Ce numéro existe déjà.", color = StatusCoral) }) else null, modifier = Modifier.fillMaxWidth(), colors = thinQFieldColors(), shape = RoundedCornerShape(13.dp), singleLine = true)
            Spacer(Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Top) {
                ThinQField(
                    label = "Montant (DH)",
                    value = amountStr,
                    onValueChange = { amountStr = it },
                    placeholder = "0.00",
                    keyboardType = KeyboardType.Decimal,
                    modifier = Modifier.weight(1f)
                )
                ThinQDateField(
                    label = "Date",
                    valueText = fmtDmy(dateIso),
                    onClick = { showDatePicker = true },
                    modifier = Modifier.weight(1f),
                    trailingIcon = {
                        Icon(Icons.Outlined.CalendarToday, contentDescription = null, tint = AccentPeriwinkle, modifier = Modifier.size(16.dp))
                    }
                )
            }

            Spacer(Modifier.height(10.dp))
            Text("Bon d'avance signé (optionnel)", fontSize = 12.sp, color = TextMuted)
            Spacer(Modifier.height(6.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier.weight(1f).clip(RoundedCornerShape(12.dp)).background(SurfaceInput).border(1.dp, DividerHairline, RoundedCornerShape(12.dp)).clickable {
                        val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
                        if (granted) {
                            val (uri, f) = createTempPhotoUri(context, "bon")
                            pendingCamFile = f
                            cameraLauncher.launch(uri)
                        } else {
                            permLauncher.launch(Manifest.permission.CAMERA)
                        }
                    }.padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.PhotoCamera, contentDescription = null, tint = AccentPeriwinkle, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Photographier", fontSize = 12.sp, color = TextPrimary)
                    }
                }
                Box(modifier = Modifier.weight(1f).clip(RoundedCornerShape(12.dp)).background(SurfaceInput).border(1.dp, DividerHairline, RoundedCornerShape(12.dp)).clickable { galleryPicker.launch("image/*") }.padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
                    Text("Joindre image", fontSize = 12.sp, color = TextPrimary)
                }
            }
            if (!bonPath.isNullOrBlank()) {
                Spacer(Modifier.height(8.dp))
                LocalBitmapImage(bonPath!!, Modifier.fillMaxWidth().height(110.dp).clip(RoundedCornerShape(12.dp)).clickable { onZoomPhoto(bonPath!!) }, "Bon d'avance")
            }
            Spacer(Modifier.height(14.dp))
            ThinQDialogButtons(
                confirmText = if (existing == null) "Créer" else "Sauvegarder",
                onCancel = onDismiss,
                onConfirm = {
                    val amt = amountStr.replace(",", ".").toDoubleOrNull()
                    if (ref.isBlank() || amt == null || amt <= 0.0 || dup) { vm.showToast("Numéro et montant valide requis."); return@ThinQDialogButtons }
                    val model = (existing ?: AdvanceEntity(ref = ref.trim(), amount = amt, dateIso = dateIso)).copy(ref = ref.trim(), amount = amt, dateIso = dateIso, theme = theme, bonPhotoPath = bonPath)
                    vm.saveAdvance(model) { ok -> if (ok) onDismiss() }
                }
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ExpenseEditorDialog(
    advance: AdvanceEntity,
    categories: List<CategoryEntity>,
    clients: List<ClientEntity>,
    existing: ExpenseEntity?,
    prefill: ExpensePrefill?,
    onDismiss: () -> Unit,
    onSave: (ExpenseEntity) -> Unit
) {
    val context = LocalContext.current
    var catKey by remember { mutableStateOf(existing?.categoryKey ?: prefill?.categoryKey ?: categories.firstOrNull()?.key ?: "carbu") }
    var amountStr by remember { mutableStateOf(existing?.amount?.let { String.format(Locale.US, "%.2f", it) } ?: prefill?.amount?.let { String.format(Locale.US, "%.2f", it) } ?: "") }
    var dateIso by remember { mutableStateOf(existing?.dateIso ?: prefill?.dateIso ?: advance.dateIso) }
    var client by remember { mutableStateOf(existing?.clientName ?: "") }
    var motif by remember { mutableStateOf(existing?.motif ?: "") }
    var hasTicket by remember { mutableStateOf(existing?.hasTicket ?: prefill?.hasTicket ?: true) }
    val receiptPath = existing?.receiptPhotoPath ?: prefill?.receiptPath
    var showExpDatePicker by remember { mutableStateOf(false) }
    val amountFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        if (existing == null && prefill?.amount == null) {
            amountFocus.requestFocus()
        }
    }

    if (showExpDatePicker) {
        ThinQDatePickerDialog(initialIso = dateIso, onDismiss = { showExpDatePicker = false }) { picked ->
            dateIso = picked
            showExpDatePicker = false
        }
    }
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 84.dp),
            contentAlignment = Alignment.Center
        ) {
        Column(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(SurfaceDialog).border(1.dp, DividerHairline, RoundedCornerShape(24.dp)).verticalScroll(rememberScrollState()).padding(20.dp)) {
            ThinQDialogHeader(title = if (existing == null) "Nouvelle dépense" else "Modifier la dépense", onClose = onDismiss)
            Text("Avance #${advance.ref}", fontSize = 12.sp, color = TextMuted, modifier = Modifier.padding(top = 2.dp))
            if (!receiptPath.isNullOrBlank()) {
                Spacer(Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFF0B0D11))
                        .border(1.dp, DividerHairline, RoundedCornerShape(14.dp))
                ) {
                    LocalBitmapImage(receiptPath, Modifier.fillMaxWidth().height(150.dp), "Justificatif scanné")
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Top) {
                ThinQField(
                    label = "Montant (DH)",
                    value = amountStr,
                    onValueChange = { amountStr = it },
                    placeholder = "0.00",
                    keyboardType = KeyboardType.Decimal,
                    modifier = Modifier.weight(1f).focusRequester(amountFocus)
                )
                ThinQDateField(
                    label = "Date",
                    valueText = fmtDmy(dateIso),
                    onClick = { showExpDatePicker = true },
                    modifier = Modifier.weight(1f),
                    trailingIcon = {
                        Icon(Icons.Outlined.CalendarToday, contentDescription = null, tint = AccentPeriwinkle, modifier = Modifier.size(16.dp))
                    }
                )
            }
            Spacer(Modifier.height(10.dp))
            Text("Catégorie", fontSize = 11.5.sp, color = TextMuted)
            Spacer(Modifier.height(6.dp))
            Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                categories.forEach { cat ->
                    val sel = cat.key == catKey
                    Box(modifier = Modifier.clip(RoundedCornerShape(999.dp)).background(if (sel) Color(0x334F6EF7) else SurfaceInput).border(1.dp, if (sel) AccentFocusBorder else DividerHairline, RoundedCornerShape(999.dp)).clickable { catKey = cat.key }.padding(horizontal = 12.dp, vertical = 7.dp)) {
                        Text("${cat.icon} ${cat.label}", fontSize = 12.sp, color = if (sel) Color.White else TextSecondary, maxLines = 1)
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            ThinQField(label = "Motif", value = motif, onValueChange = { motif = it }, placeholder = "Ex. Plein gasoil autoroute")
            Spacer(Modifier.height(8.dp))
            ThinQField(label = "Client / Lieu", value = client, onValueChange = { client = it }, placeholder = "Ex. Nom du client ou lieu")
            val matchingClients = remember(client, clients) {
                val q = client.trim()
                if (q.isEmpty()) emptyList()
                else clients.filter {
                    it.name.contains(q, ignoreCase = true) && !it.name.equals(q, ignoreCase = true)
                }.sortedByDescending { it.name.startsWith(q, ignoreCase = true) }.take(5)
            }
            if (matchingClients.isNotEmpty()) {
                Spacer(Modifier.height(4.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(SurfaceInput)
                        .border(1.dp, DividerHairline, RoundedCornerShape(12.dp))
                ) {
                    matchingClients.forEachIndexed { idx, cl ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { client = cl.name }
                                .padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(cl.name, fontSize = 13.sp, color = TextPrimary)
                        }
                        if (idx < matchingClients.lastIndex) {
                            HorizontalDivider(color = DividerHairline, thickness = 1.dp)
                        }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.clip(RoundedCornerShape(999.dp)).background(SurfaceInput).border(1.dp, DividerHairline, RoundedCornerShape(999.dp)).padding(horizontal = 12.dp, vertical = 7.dp)) {
                    Text("#${advance.ref}", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TextSecondary)
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(if (hasTicket) Color(0x264ADE80) else Color(0x26F59E0B))
                        .border(1.dp, if (hasTicket) Color(0xFF4ADE80) else StatusAmber, RoundedCornerShape(999.dp))
                        .clickable { hasTicket = !hasTicket }
                        .padding(horizontal = 12.dp, vertical = 7.dp)
                ) {
                    Text(if (hasTicket) "✓ Ticket reçu" else "Sans ticket", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = if (hasTicket) Color(0xFF4ADE80) else StatusAmber)
                }
            }
            Spacer(Modifier.height(14.dp))
            ThinQDialogButtons(
                cancelText = "Annuler",
                confirmText = "Enregistrer",
                onCancel = onDismiss,
                onConfirm = {
                    val amt = amountStr.replace(",", ".").toDoubleOrNull() ?: return@ThinQDialogButtons
                    if (amt <= 0.0) return@ThinQDialogButtons
                    val model = (existing ?: ExpenseEntity(advanceId = advance.id, dateIso = dateIso, categoryKey = catKey, amount = amt))
                        .copy(dateIso = dateIso, categoryKey = catKey, amount = amt, clientName = client.trim(), motif = motif.trim(), hasTicket = hasTicket, receiptPhotoPath = receiptPath)
                    onSave(model)
                }
            )
        }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CategoriesManagerDialog(
    categories: List<CategoryEntity>,
    expenses: List<ExpenseEntity>,
    onDismiss: () -> Unit,
    onSave: (CategoryEntity) -> Unit,
    onDelete: (CategoryEntity) -> Unit
) {
    var editing by remember { mutableStateOf<CategoryEntity?>(null) }
    var adding by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var icon by remember { mutableStateOf("🏷️") }
    var manualIcon by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).clip(RoundedCornerShape(24.dp)).background(SurfaceDialog).border(1.dp, DividerHairline, RoundedCornerShape(24.dp)).padding(20.dp)) {
            if (adding || editing != null) {
                ThinQDialogHeader(title = if (editing != null) "Modifier la catégorie" else "Nouvelle catégorie", onClose = { adding = false; editing = null })
                Spacer(Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Icône", fontSize = 11.5.sp, color = TextMuted)
                        Spacer(Modifier.height(5.dp))
                        Box(modifier = Modifier.size(48.dp).clip(RoundedCornerShape(13.dp)).background(SurfaceInput).border(1.dp, DividerHairline, RoundedCornerShape(13.dp)), contentAlignment = Alignment.Center) {
                            Text(icon, fontSize = 22.sp)
                        }
                    }
                    ThinQField(
                        label = "Nom",
                        value = name,
                        onValueChange = { name = it; if (!manualIcon) icon = ReceiptOcrParser.suggestCategoryIcon(it) },
                        placeholder = "Ex. Péage",
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(12.dp))
                Text("Suggestions rapides", fontSize = 11.5.sp, color = TextMuted)
                Spacer(Modifier.height(6.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    ReceiptOcrParser.QUICK_ICONS.forEach { emo ->
                        val sel = emo == icon
                        Box(modifier = Modifier.size(38.dp).clip(RoundedCornerShape(10.dp)).background(if (sel) Color(0x334F6EF7) else SurfaceInput).border(1.dp, if (sel) AccentFocusBorder else DividerHairline, RoundedCornerShape(10.dp)).clickable { icon = emo; manualIcon = true }, contentAlignment = Alignment.Center) {
                            Text(emo, fontSize = 18.sp)
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
                ThinQDialogButtons(
                    cancelText = "Annuler",
                    confirmText = "Enregistrer",
                    onCancel = { adding = false; editing = null },
                    onConfirm = {
                        if (name.isBlank()) return@ThinQDialogButtons
                        val key = editing?.key ?: name.lowercase(Locale.ROOT).replace(Regex("[^a-z0-9]+"), "_").trim('_').ifEmpty { "cat_${System.currentTimeMillis()}" }
                        onSave(CategoryEntity(key = key, label = name.trim(), icon = icon, sortOrder = editing?.sortOrder ?: categories.size))
                        adding = false; editing = null
                    }
                )
            } else {
                ThinQDialogHeader(title = "Catégories", onClose = onDismiss)
                Text("Personnalise les catégories de dépenses", fontSize = 12.sp, color = TextMuted, modifier = Modifier.padding(top = 2.dp))
                Spacer(Modifier.height(12.dp))
                Column(modifier = Modifier.fillMaxWidth().heightIn(max = 320.dp).clip(RoundedCornerShape(16.dp)).background(SurfaceInput).verticalScroll(rememberScrollState())) {
                    categories.forEachIndexed { idx, cat ->
                        val cnt = expenses.count { it.categoryKey == cat.key }
                        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(36.dp).clip(RoundedCornerShape(10.dp)).background(SurfaceCard), contentAlignment = Alignment.Center) {
                                Text(cat.icon, fontSize = 18.sp)
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(cat.label, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                                Text("$cnt dépense(s)", fontSize = 11.5.sp, color = TextMuted)
                            }
                            Box(
                                modifier = Modifier.clip(RoundedCornerShape(999.dp)).background(SurfaceCard).border(1.dp, DividerHairline, RoundedCornerShape(999.dp)).clickable {
                                    editing = cat; name = cat.label; icon = cat.icon; manualIcon = true
                                }.padding(horizontal = 11.dp, vertical = 5.dp)
                            ) {
                                Text("Modifier", fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                            }
                            Spacer(Modifier.width(8.dp))
                            Box(modifier = Modifier.size(30.dp).clip(CircleShape).background(Color(0x28F87171)).clickable { onDelete(cat) }, contentAlignment = Alignment.Center) {
                                Icon(Icons.Outlined.Close, contentDescription = "Supprimer", tint = StatusCoral, modifier = Modifier.size(15.dp))
                            }
                        }
                        if (idx < categories.lastIndex) HorizontalDivider(color = DividerHairline, thickness = 1.dp, modifier = Modifier.padding(horizontal = 14.dp))
                    }
                }
                Spacer(Modifier.height(14.dp))
                ThinQDialogButtons(cancelText = "Retour", confirmText = "+ Ajouter", onCancel = onDismiss, onConfirm = { adding = true; name = ""; icon = "🏷️"; manualIcon = false })
            }
        }
    }
}

@Composable
private fun AboutDialog(onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).clip(RoundedCornerShape(24.dp)).background(SurfaceDialog).border(1.dp, DividerHairline, RoundedCornerShape(24.dp)).padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) { ThinQClosePill(onClick = onDismiss) }
            Image(painter = painterResource(R.mipmap.ic_launcher_foreground), contentDescription = "BM-BALANCE", modifier = Modifier.size(64.dp).clip(RoundedCornerShape(18.dp)).background(Color(0xFF0B0E11)))
            Spacer(Modifier.height(10.dp))
            Text("BM-BALANCE", fontSize = 21.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Version 2.0.1 ·", fontSize = 12.sp, color = TextMuted)
                Box(modifier = Modifier.clip(RoundedCornerShape(999.dp)).background(Color(0x286B8AFF)).padding(horizontal = 10.dp, vertical = 3.dp)) {
                    Text("100 % hors ligne", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = AccentPeriwinkle)
                }
            }
            Spacer(Modifier.height(8.dp))
            Text("Gestion personnelle des avances, tickets et relevés de frais.", fontSize = 12.5.sp, color = TextMuted)
            Spacer(Modifier.height(14.dp))
            Column(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(SurfaceInput)) {
                val rows = listOf(
                    Triple("Auteur", "BOUCHICHI Mohamed", AccentPeriwinkle),
                    Triple("Devise", "MAD / DH", TextMuted),
                    Triple("Langue", "Français", TextMuted),
                    Triple("Stockage", "Local sur téléphone", TextMuted),
                    Triple("Confidentialité", "Zéro pub · Zéro suivi", AccentPeriwinkle)
                )
                rows.forEachIndexed { idx, (label, value, vColor) ->
                    Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)) {
                        Text(label, fontSize = 13.sp, color = TextSecondary, fontWeight = FontWeight.Medium)
                        Text(value, fontSize = 12.sp, color = vColor, fontWeight = FontWeight.Normal)
                    }
                    if (idx < rows.lastIndex) HorizontalDivider(color = DividerHairline)
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val features = listOf(
                    Triple(Icons.Outlined.CreditCard, "Avances uniques", AccentIndigo),
                    Triple(Icons.Outlined.DocumentScanner, "Scan & Bons", AccentPeriwinkle),
                    Triple(Icons.Outlined.Description, "PDF A4", Color(0xFF2DD4BF))
                )
                features.forEach { (ico, lbl, col) ->
                    Column(
                        modifier = Modifier.weight(1f).clip(RoundedCornerShape(13.dp)).background(SurfaceInput).padding(vertical = 10.dp, horizontal = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(ico, contentDescription = null, tint = col, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.height(4.dp))
                        Text(lbl, fontSize = 10.5.sp, color = TextSecondary, fontWeight = FontWeight.Medium, maxLines = 1)
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            Text("© 2026 BM-BALANCE · Tous droits réservés", fontSize = 11.sp, color = TextMuted.copy(alpha = 0.7f))
        }
    }
}

@Composable
private fun ThinQDatePickerDialog(
    initialIso: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    val initialDate = remember(initialIso) { runCatching { LocalDate.parse(initialIso) }.getOrElse { LocalDate.now() } }
    var selectedDate by remember { mutableStateOf(initialDate) }
    var visibleMonth by remember { mutableStateOf(initialDate.withDayOfMonth(1)) }
    val monthNames = listOf("Janvier", "Février", "Mars", "Avril", "Mai", "Juin", "Juillet", "Août", "Septembre", "Octobre", "Novembre", "Décembre")
    val dayHeaders = listOf("L", "M", "M", "J", "V", "S", "D")
    val firstDayOffset = visibleMonth.dayOfWeek.value - 1
    val daysInMonth = visibleMonth.lengthOfMonth()

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(SurfaceDialog)
                .border(1.dp, DividerHairline, RoundedCornerShape(24.dp))
                .padding(20.dp)
        ) {
            ThinQDialogHeader(title = "Choisir une date", onClose = onDismiss)
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(SurfaceInput)
                    .border(1.dp, DividerHairline, RoundedCornerShape(14.dp))
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.size(32.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.08f)).clickable { visibleMonth = visibleMonth.minusMonths(1) },
                    contentAlignment = Alignment.Center
                ) { Text("‹", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold) }
                Text(
                    "${monthNames[visibleMonth.monthValue - 1]} ${visibleMonth.year}",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Box(
                    modifier = Modifier.size(32.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.08f)).clickable { visibleMonth = visibleMonth.plusMonths(1) },
                    contentAlignment = Alignment.Center
                ) { Text("›", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold) }
            }
            Spacer(Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth()) {
                dayHeaders.forEach { d ->
                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                        Text(d, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, color = TextMuted)
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
            val totalCells = ((firstDayOffset + daysInMonth + 6) / 7) * 7
            for (week in 0 until totalCells / 7) {
                Row(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
                    for (dow in 0..6) {
                        val dayNum = week * 7 + dow - firstDayOffset + 1
                        Box(modifier = Modifier.weight(1f).height(38.dp), contentAlignment = Alignment.Center) {
                            if (dayNum in 1..daysInMonth) {
                                val cellDate = visibleMonth.withDayOfMonth(dayNum)
                                val isSelected = cellDate == selectedDate
                                val isToday = cellDate == LocalDate.now()
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(if (isSelected) AccentIndigoSolid else Color.Transparent)
                                        .then(if (!isSelected && isToday) Modifier.border(1.dp, AccentPeriwinkle, CircleShape) else Modifier)
                                        .clickable { selectedDate = cellDate },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        "$dayNum",
                                        fontSize = 13.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) Color.White else TextPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            ThinQDialogButtons(
                cancelText = "Annuler",
                confirmText = "Valider",
                onCancel = onDismiss,
                onConfirm = {
                    val iso = String.format(Locale.US, "%04d-%02d-%02d", selectedDate.year, selectedDate.monthValue, selectedDate.dayOfMonth)
                    onConfirm(iso)
                }
            )
        }
    }
}

