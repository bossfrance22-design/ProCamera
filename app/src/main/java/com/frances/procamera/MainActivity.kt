package com.frances.procamera

import android.Manifest
import android.annotation.SuppressLint
import android.content.ActivityNotFoundException
import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.hardware.camera2.CameraMetadata
import android.hardware.camera2.CaptureRequest
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.util.Size
import android.view.OrientationEventListener
import android.view.Surface
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.camera2.interop.Camera2CameraControl
import androidx.camera.camera2.interop.Camera2CameraInfo
import androidx.camera.camera2.interop.CaptureRequestOptions
import androidx.camera.camera2.interop.ExperimentalCamera2Interop
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.FocusMeteringAction
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.MirrorMode
import androidx.camera.core.Preview
import androidx.camera.core.UseCase
import androidx.camera.core.resolutionselector.AspectRatioStrategy
import androidx.camera.core.resolutionselector.ResolutionSelector
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.video.FallbackStrategy
import androidx.camera.video.MediaStoreOutputOptions
import androidx.camera.video.Quality
import androidx.camera.video.QualitySelector
import androidx.camera.video.Recorder
import androidx.camera.video.Recording
import androidx.camera.video.VideoCapture
import androidx.camera.video.VideoRecordEvent
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size as GeoSize
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                CameraScreen()
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Data
// ---------------------------------------------------------------------------

enum class CameraRatio(
    val label: String,
    val portraitRatio: Float,
    val strategy: AspectRatioStrategy
) {
    R4_3("4:3", 3f / 4f, AspectRatioStrategy.RATIO_4_3_FALLBACK_AUTO_STRATEGY),
    R16_9("16:9", 9f / 16f, AspectRatioStrategy.RATIO_16_9_FALLBACK_AUTO_STRATEGY)
}

enum class VideoQ(val label: String, val quality: Quality) {
    HD("720p", Quality.HD),
    FHD("1080p", Quality.FHD)
}

enum class WbOption(val label: String, val mode: Int) {
    AUTO("Auto", CameraMetadata.CONTROL_AWB_MODE_AUTO),
    DAYLIGHT("Daylight", CameraMetadata.CONTROL_AWB_MODE_DAYLIGHT),
    CLOUDY("Cloudy", CameraMetadata.CONTROL_AWB_MODE_CLOUDY_DAYLIGHT),
    SHADE("Shade", CameraMetadata.CONTROL_AWB_MODE_SHADE),
    TUNGSTEN("Tungsten", CameraMetadata.CONTROL_AWB_MODE_INCANDESCENT),
    FLUORESCENT("Fluorescent", CameraMetadata.CONTROL_AWB_MODE_FLUORESCENT)
}

enum class FlashOption(val label: String) {
    OFF("Off"),
    AUTO("Auto"),
    ON("On"),
    TORCH("Torch")
}

enum class GridOption(val label: String) {
    OFF("Off"),
    THIRDS("3x3"),
    GRID4("4x4"),
    GOLDEN("Golden"),
    CROSS("Center")
}

// Which popup is open (only one at a time)
enum class Panel { NONE, RATIO, FLASH, TIMER, GRID, PRO, ZOOM }

// The icons we draw ourselves
enum class Ico {
    RATIO_4_3, RATIO_16_9, BOLT, BOLT_OFF, TORCH, TIMER, TIMER_OFF,
    GRID, PRO, FLIP, PAUSE, PLAY, INFO
}

// How much the icons are turned to stay upright when the phone is rotated
val LocalDeviceRotation = compositionLocalOf { 0f }

// The most recent photo/video, shown as the thumbnail
data class LastMedia(val uri: Uri, val isVideo: Boolean)

// One physical (or logical) rear/front camera = one "lens" for the zoom control.
// relative = how much this lens zooms compared with the main lens (1.0 = main).
// zoomMin/zoomMax = the zoom range of this camera on its own.
data class LensInfo(
    val cameraId: String,
    val equivMm: Float,
    val relative: Float,
    val zoomMin: Float,
    val zoomMax: Float,
    val megapixels: Float
) {
    // The part of the overall zoom axis (relative to the main lens) this camera covers
    val segMin: Float get() = relative * zoomMin
    val segMax: Float get() = relative * zoomMax
}

// A quick-jump button on the zoom panel
data class ZoomStop(val z: Float, val label: String)

// isoT and shutterT are slider positions from 0 to 1 (converted to real values later)
data class ManualSettings(
    val manualExposure: Boolean = false,
    val isoT: Float = 0.25f,
    val shutterT: Float = 0.5f,
    val manualFocus: Boolean = false,
    val focusDiopters: Float = 0f,
    val awbMode: Int = CameraMetadata.CONTROL_AWB_MODE_AUTO
)

// What the phone's camera can actually do
class ManualCaps(
    val manualSensor: Boolean,
    val isoLo: Int,
    val isoHi: Int,
    val expLo: Long,
    val expHi: Long,
    val minFocus: Float
) {
    val manualFocus: Boolean get() = minFocus > 0f

    fun isoAt(t: Float): Int =
        lerpLog(isoLo.toDouble(), isoHi.toDouble(), t).roundToInt().coerceIn(isoLo, isoHi)

    fun shutterAt(t: Float): Long =
        lerpLog(expLo.toDouble(), expHi.toDouble(), t).toLong().coerceIn(expLo, expHi)
}

fun lerpLog(lo: Double, hi: Double, t: Float): Double {
    val l = max(lo, 1.0)
    return l * (max(hi, l) / l).pow(t.toDouble())
}

fun formatShutter(ns: Long): String {
    val sec = ns / 1_000_000_000.0
    return if (sec >= 0.4) "%.1f s".format(sec) else "1/${(1.0 / sec).roundToInt()} s"
}

fun formatFocus(diopters: Float): String {
    if (diopters < 0.05f) return "far (infinity)"
    val cm = 100f / diopters
    return if (cm >= 100f) "%.1f m".format(cm / 100f) else "%.0f cm".format(cm)
}

// Reads an enum saved in SharedPreferences (falls back to the default)
inline fun <reified T : Enum<T>> SharedPreferences.getEnum(key: String, default: T): T {
    val name = getString(key, null) ?: return default
    return enumValues<T>().firstOrNull { it.name == name } ?: default
}

// Flash modes that make sense for the current camera / mode
fun normalizeFlash(f: FlashOption, front: Boolean, video: Boolean): FlashOption = when {
    video -> if (!front && f == FlashOption.TORCH) FlashOption.TORCH else FlashOption.OFF
    front -> if (f == FlashOption.OFF) FlashOption.OFF else FlashOption.ON
    else -> f
}

fun flashLabel(f: FlashOption, video: Boolean): String = when (f) {
    FlashOption.OFF -> "Off"
    FlashOption.AUTO -> "Auto"
    FlashOption.ON -> "On"
    FlashOption.TORCH -> if (video) "Light" else "Torch"
}

@OptIn(ExperimentalCamera2Interop::class)
fun readManualCaps(camera: Camera): ManualCaps {
    val info = Camera2CameraInfo.from(camera.cameraInfo)
    val caps = info.getCameraCharacteristic(CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES)
        ?.toList() ?: emptyList()
    val iso = info.getCameraCharacteristic(CameraCharacteristics.SENSOR_INFO_SENSITIVITY_RANGE)
    val exp = info.getCameraCharacteristic(CameraCharacteristics.SENSOR_INFO_EXPOSURE_TIME_RANGE)
    val minFocus =
        info.getCameraCharacteristic(CameraCharacteristics.LENS_INFO_MINIMUM_FOCUS_DISTANCE) ?: 0f

    val hasManualSensor =
        CameraMetadata.REQUEST_AVAILABLE_CAPABILITIES_MANUAL_SENSOR in caps &&
                iso != null && exp != null

    // Keep shutter between ~1/8000 s and 1 s so the slider stays useful
    val expLo = max(exp?.lower ?: 1_000_000L, 125_000L)
    val expHi = max(expLo, min(exp?.upper ?: 1_000_000L, 1_000_000_000L))

    return ManualCaps(
        manualSensor = hasManualSensor,
        isoLo = iso?.lower ?: 100,
        isoHi = max(iso?.upper ?: 100, iso?.lower ?: 100),
        expLo = expLo,
        expHi = expHi,
        minFocus = minFocus
    )
}

// Sends the manual settings to the camera (applies to preview, photos AND video)
@OptIn(ExperimentalCamera2Interop::class)
fun applyManualSettings(camera: Camera, s: ManualSettings) {
    val caps = readManualCaps(camera)
    val b = CaptureRequestOptions.Builder()

    if (s.manualExposure && caps.manualSensor) {
        b.setCaptureRequestOption(
            CaptureRequest.CONTROL_AE_MODE, CameraMetadata.CONTROL_AE_MODE_OFF
        )
        b.setCaptureRequestOption(CaptureRequest.SENSOR_SENSITIVITY, caps.isoAt(s.isoT))
        b.setCaptureRequestOption(CaptureRequest.SENSOR_EXPOSURE_TIME, caps.shutterAt(s.shutterT))
    }

    if (s.manualFocus && caps.manualFocus) {
        b.setCaptureRequestOption(
            CaptureRequest.CONTROL_AF_MODE, CameraMetadata.CONTROL_AF_MODE_OFF
        )
        b.setCaptureRequestOption(CaptureRequest.LENS_FOCUS_DISTANCE, s.focusDiopters)
    }

    b.setCaptureRequestOption(CaptureRequest.CONTROL_AWB_MODE, s.awbMode)

    Camera2CameraControl.from(camera.cameraControl).setCaptureRequestOptions(b.build())
}

// Exposure compensation (the simple +/- brightness slider)
fun applyEv(camera: Camera, index: Int) {
    val st = camera.cameraInfo.exposureState
    if (!st.isExposureCompensationSupported) return
    val r = st.exposureCompensationRange
    camera.cameraControl.setExposureCompensationIndex(index.coerceIn(r.lower, r.upper))
}

// Back camera flash: Off / Auto / On (fires with the photo) / Torch (stays lit)
fun applyFlash(camera: Camera, imageCapture: ImageCapture?, option: FlashOption) {
    if (!camera.cameraInfo.hasFlashUnit()) return
    imageCapture?.flashMode = when (option) {
        FlashOption.AUTO -> ImageCapture.FLASH_MODE_AUTO
        FlashOption.ON -> ImageCapture.FLASH_MODE_ON
        else -> ImageCapture.FLASH_MODE_OFF
    }
    camera.cameraControl.enableTorch(option == FlashOption.TORCH)
}

// Used for the front camera "screen flash". -1f gives control back to the system.
fun setScreenBrightness(context: Context, value: Float) {
    val window = (context as? ComponentActivity)?.window ?: return
    val lp = window.attributes
    lp.screenBrightness = value
    window.attributes = lp
}

// ---------------------------------------------------------------------------
// Lenses (ultrawide / main / telephoto / periscope)
// ---------------------------------------------------------------------------

@OptIn(ExperimentalCamera2Interop::class)
fun cameraIdOf(camera: Camera): String = Camera2CameraInfo.from(camera.cameraInfo).cameraId

// Looks at every camera CameraX can use and works out what each lens is.
@OptIn(ExperimentalCamera2Interop::class)
fun discoverLenses(provider: ProcessCameraProvider, front: Boolean): List<LensInfo> {
    val wanted = if (front)
        CameraCharacteristics.LENS_FACING_FRONT
    else
        CameraCharacteristics.LENS_FACING_BACK

    val raw = ArrayList<LensInfo>()

    for (info in provider.availableCameraInfos) {
        val c2 = Camera2CameraInfo.from(info)
        if (c2.getCameraCharacteristic(CameraCharacteristics.LENS_FACING) != wanted) continue

        val focals =
            c2.getCameraCharacteristic(CameraCharacteristics.LENS_INFO_AVAILABLE_FOCAL_LENGTHS)
                ?: continue
        val sensor =
            c2.getCameraCharacteristic(CameraCharacteristics.SENSOR_INFO_PHYSICAL_SIZE) ?: continue
        val pixels = c2.getCameraCharacteristic(CameraCharacteristics.SENSOR_INFO_PIXEL_ARRAY_SIZE)
        val mp = if (pixels != null) pixels.width.toFloat() * pixels.height / 1_000_000f else 0f

        // Focal length in "35 mm equivalent", using the lens closest to a normal main lens (25 mm)
        val crop = 43.27f / hypot(sensor.width, sensor.height)
        val equiv = focals.map { it * crop }.minByOrNull { abs(ln(it / 25f)) } ?: continue

        val zr = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            c2.getCameraCharacteristic(CameraCharacteristics.CONTROL_ZOOM_RATIO_RANGE)
        } else null
        val maxDigital =
            c2.getCameraCharacteristic(CameraCharacteristics.SCALER_AVAILABLE_MAX_DIGITAL_ZOOM)
                ?: 1f

        raw.add(
            LensInfo(
                cameraId = c2.cameraId,
                equivMm = equiv,
                relative = 1f,
                zoomMin = zr?.lower ?: 1f,
                zoomMax = zr?.upper ?: maxDigital,
                megapixels = mp
            )
        )
    }

    // Ignore tiny helper cameras (2 MP macro / depth sensors)
    val usable = raw.filter { it.megapixels >= 2.5f }.ifEmpty { raw }

    // The "main" lens is the one closest to a normal 25 mm view. Zoom 1.0x = main.
    val main = usable.minByOrNull { abs(ln(it.equivMm / 25f)) } ?: return emptyList()

    val withRelative = usable
        .map {
            it.copy(relative = if (it.cameraId == main.cameraId) 1f else it.equivMm / main.equivMm)
        }
        .sortedBy { it.relative }

    // If two cameras look the same, keep the one that can zoom more
    val result = ArrayList<LensInfo>()
    for (lens in withRelative) {
        val last = result.lastOrNull()
        if (last != null && lens.relative / last.relative < 1.08f) {
            if (lens.segMax / lens.segMin > last.segMax / last.segMin) {
                result[result.size - 1] = lens
            }
        } else {
            result.add(lens)
        }
    }
    return result
}

// Chooses which camera should be running for a given zoom level
fun pickLens(lenses: List<LensInfo>, z: Float): LensInfo? {
    if (lenses.isEmpty()) return null
    val inRange = lenses.filter { z >= it.segMin * 0.99f && z <= it.segMax * 1.01f }
    val pool = inRange.ifEmpty { lenses }

    // A camera that already covers wide angles (0.5x / 0.6x) switches lenses by itself
    pool.filter { it.zoomMin < 0.99f }.maxByOrNull { it.segMax }?.let { return it }

    // Otherwise: the most zoomed-in lens that doesn't need to zoom "out"
    val notTooWide = pool.filter { it.relative <= z * 1.02f }
    return notTooWide.maxByOrNull { it.relative } ?: pool.minByOrNull { it.relative }
}

// Snap numbers like 2.8 to the names phones use (3x), if they're close
fun niceZoom(v: Float): Float {
    val nice = listOf(0.5f, 0.6f, 1f, 2f, 3f, 4f, 5f, 6f, 8f, 10f)
    val n = nice.minByOrNull { abs(ln(v / it)) } ?: return v
    return if (abs(ln(v / n)) < 0.1f) n else (v * 10f).roundToInt() / 10f
}

fun formatZoom(v: Float): String =
    if (abs(v - v.roundToInt()) < 0.05f) "${v.roundToInt()}x" else "%.1fx".format(v)

fun buildStops(lenses: List<LensInfo>, gMin: Float, gMax: Float): List<ZoomStop> {
    val stops = ArrayList<ZoomStop>()

    fun add(z: Float, labelValue: Float) {
        if (z < gMin * 0.99f || z > gMax * 1.01f) return
        if (stops.any { abs(ln(it.z / z)) < 0.12f }) return
        stops.add(ZoomStop(z.coerceIn(gMin, gMax), formatZoom(labelValue)))
    }

    add(1f, 1f)
    lenses.forEach { add(it.relative, niceZoom(it.relative)) }
    if (gMin < 0.95f) add(gMin, niceZoom(gMin))
    listOf(2f, 5f, 10f, 20f, 50f).forEach { add(it, it) }

    return stops.sortedBy { it.z }
}

// The slider works on a log scale so 0.5x -> 1x feels the same as 5x -> 10x
fun zoomToT(z: Float, gMin: Float, gMax: Float): Float {
    if (gMax <= gMin) return 0f
    return (ln(z / gMin) / ln(gMax / gMin)).coerceIn(0f, 1f)
}

fun zoomFromT(t: Float, gMin: Float, gMax: Float): Float = gMin * (gMax / gMin).pow(t)

fun lensSummary(lenses: List<LensInfo>): String {
    val sb = StringBuilder("=== ProCamera lenses (used by the zoom control) ===\n")
    if (lenses.isEmpty()) sb.appendLine("none detected")
    lenses.forEach {
        sb.appendLine(
            "Camera ${it.cameraId}: ~%.0f mm equiv, %.2fx vs main, own zoom %.1f-%.1f, %.1f MP, covers %.2fx-%.2fx"
                .format(
                    it.equivMm, it.relative, it.zoomMin, it.zoomMax,
                    it.megapixels, it.segMin, it.segMax
                )
        )
    }
    return sb.toString()
}

// Picks the camera to open: default front/back, or one specific lens by id
@OptIn(ExperimentalCamera2Interop::class)
fun buildSelector(useFront: Boolean, lensId: String?): CameraSelector {
    val base = if (useFront)
        CameraSelector.DEFAULT_FRONT_CAMERA
    else
        CameraSelector.DEFAULT_BACK_CAMERA
    if (lensId == null) return base

    return CameraSelector.Builder()
        .requireLensFacing(
            if (useFront) CameraSelector.LENS_FACING_FRONT else CameraSelector.LENS_FACING_BACK
        )
        .addCameraFilter { infos -> infos.filter { Camera2CameraInfo.from(it).cameraId == lensId } }
        .build()
}

// ---------------------------------------------------------------------------
// Main screen
// ---------------------------------------------------------------------------

@Composable
fun CameraScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current

    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                    PackageManager.PERMISSION_GRANTED
        )
    }

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> hasPermission = granted }

    val audioLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (!granted) {
            Toast.makeText(
                context,
                "No microphone permission: videos will have no sound",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    LaunchedEffect(Unit) {
        if (!hasPermission) launcher.launch(Manifest.permission.CAMERA)
    }

    if (hasPermission) {
        val prefs = remember {
            context.getSharedPreferences("procamera_settings", Context.MODE_PRIVATE)
        }

        // ----- Settings that are remembered between launches -----
        var ratio by remember { mutableStateOf(prefs.getEnum("ratio", CameraRatio.R4_3)) }
        var videoQ by remember { mutableStateOf(prefs.getEnum("videoQ", VideoQ.FHD)) }
        var isVideo by remember { mutableStateOf(prefs.getBoolean("isVideo", false)) }
        var useFront by remember { mutableStateOf(prefs.getBoolean("useFront", false)) }
        var timerSecs by remember { mutableIntStateOf(prefs.getInt("timerSecs", 0)) }
        var grid by remember { mutableStateOf(prefs.getEnum("grid", GridOption.OFF)) }
        var flash by remember {
            mutableStateOf(
                normalizeFlash(prefs.getEnum("flash", FlashOption.OFF), useFront, isVideo)
            )
        }
        var evIndex by remember { mutableFloatStateOf(prefs.getFloat("evIndex", 0f)) }
        var manual by remember {
            mutableStateOf(
                ManualSettings(
                    manualExposure = prefs.getBoolean("m_exp", false),
                    isoT = prefs.getFloat("m_iso", 0.25f),
                    shutterT = prefs.getFloat("m_shutter", 0.5f),
                    manualFocus = prefs.getBoolean("m_focus", false),
                    focusDiopters = prefs.getFloat("m_focusD", 0f),
                    awbMode = prefs.getInt("m_awb", CameraMetadata.CONTROL_AWB_MODE_AUTO)
                )
            )
        }

        // ----- Basic state -----
        var showInfo by remember { mutableStateOf(false) }
        var openPanel by remember { mutableStateOf(Panel.NONE) }
        var imageCapture by remember { mutableStateOf<ImageCapture?>(null) }
        var camera by remember { mutableStateOf<Camera?>(null) }
        var previewRef by remember { mutableStateOf<PreviewView?>(null) }
        var screenFlashing by remember { mutableStateOf(false) }

        // ----- Phone rotation (photos/videos are saved rotated to match) -----
        var deviceRotation by remember { mutableIntStateOf(Surface.ROTATION_0) }
        val iconRotation by animateFloatAsState(
            targetValue = when (deviceRotation) {
                Surface.ROTATION_270 -> -90f
                Surface.ROTATION_90 -> 90f
                else -> 0f
            },
            animationSpec = tween(250),
            label = "iconRotation"
        )

        // ----- Zoom / lenses -----
        // zoom = overall zoom, where 1.0 = the main lens (0.5 = ultrawide, 3.0 = a 3x lens ...)
        var zoom by remember { mutableFloatStateOf(1f) }
        var lenses by remember { mutableStateOf<List<LensInfo>>(emptyList()) }
        var lensId by remember { mutableStateOf<String?>(null) }      // camera we ask for
        var activeCamId by remember { mutableStateOf<String?>(null) } // camera that is running
        var switching by remember { mutableStateOf(false) }
        var zoomAnimJob by remember { mutableStateOf<Job?>(null) }

        // ----- Video state -----
        var videoCapture by remember { mutableStateOf<VideoCapture<Recorder>?>(null) }
        var recording by remember { mutableStateOf<Recording?>(null) }
        var isRecording by remember { mutableStateOf(false) }
        var isPaused by remember { mutableStateOf(false) }
        var recordSeconds by remember { mutableIntStateOf(0) }

        // ----- Tap to focus, timer, burst, gallery -----
        var focusTap by remember { mutableStateOf<Offset?>(null) }
        var focusNonce by remember { mutableIntStateOf(0) }
        var countdown by remember { mutableIntStateOf(0) }
        var timerJob by remember { mutableStateOf<Job?>(null) }
        var bursting by remember { mutableStateOf(false) }
        var burstCount by remember { mutableIntStateOf(0) }
        var burstJob by remember { mutableStateOf<Job?>(null) }
        var shutterDragPx by remember { mutableFloatStateOf(0f) }
        var lastMedia by remember { mutableStateOf<LastMedia?>(null) }

        // ----- Transition animation state (blur / flip) -----
        var freeze by remember { mutableStateOf<ImageBitmap?>(null) }
        var flipping by remember { mutableStateOf(false) }
        var transitionJob by remember { mutableStateOf<Job?>(null) }
        var failsafeJob by remember { mutableStateOf<Job?>(null) }
        val freezeAlpha = remember { Animatable(0f) }
        val freezeBlur = remember { Animatable(0f) }
        val flipAngle = remember { Animatable(0f) }

        // Video is always shown/recorded in 16:9
        val shownRatio = if (isVideo) CameraRatio.R16_9 else ratio
        val animatedRatio by animateFloatAsState(
            targetValue = shownRatio.portraitRatio,
            animationSpec = tween(350),
            label = "ratio"
        )
        val shutterOffset by animateFloatAsState(
            targetValue = shutterDragPx,
            animationSpec = tween(50),
            label = "shutterDrag"
        )
        val hasFlashUnit = camera?.cameraInfo?.hasFlashUnit() == true
        val flashAvailable = if (isVideo) hasFlashUnit else (useFront || hasFlashUnit)

        // Overall zoom range (used by the zoom panel)
        val gMin = lenses.minOfOrNull { it.segMin }
            ?: camera?.cameraInfo?.zoomState?.value?.minZoomRatio ?: 1f
        val gMax = (lenses.maxOfOrNull { it.segMax }
            ?: camera?.cameraInfo?.zoomState?.value?.maxZoomRatio ?: 1f).coerceAtMost(100f)
        val stops = remember(lenses, gMin, gMax) { buildStops(lenses, gMin, gMax) }

        // ----- Effects -----

        // Remember the settings for next time
        LaunchedEffect(
            ratio, videoQ, isVideo, useFront, timerSecs, grid, flash, evIndex, manual
        ) {
            prefs.edit()
                .putString("ratio", ratio.name)
                .putString("videoQ", videoQ.name)
                .putBoolean("isVideo", isVideo)
                .putBoolean("useFront", useFront)
                .putInt("timerSecs", timerSecs)
                .putString("grid", grid.name)
                .putString("flash", flash.name)
                .putFloat("evIndex", evIndex)
                .putBoolean("m_exp", manual.manualExposure)
                .putFloat("m_iso", manual.isoT)
                .putFloat("m_shutter", manual.shutterT)
                .putBoolean("m_focus", manual.manualFocus)
                .putFloat("m_focusD", manual.focusDiopters)
                .putInt("m_awb", manual.awbMode)
                .apply()
        }

        // Recording timer (stops counting while paused)
        LaunchedEffect(isRecording) {
            recordSeconds = 0
            while (isRecording) {
                delay(1000)
                if (!isPaused) recordSeconds++
            }
        }

        // Load the latest photo/video once at start
        LaunchedEffect(Unit) {
            lastMedia = withContext(Dispatchers.IO) { queryLatestMedia(context) }
        }

        // Find out which lenses this phone has (again whenever front/back changes)
        LaunchedEffect(useFront) {
            lenses = withContext(Dispatchers.IO) {
                try {
                    val provider = ProcessCameraProvider.getInstance(context).get()
                    discoverLenses(provider, useFront)
                } catch (e: Exception) {
                    emptyList()
                }
            }
        }

        // Ask for the microphone when we are in video mode
        LaunchedEffect(isVideo) {
            if (isVideo && ContextCompat.checkSelfPermission(
                    context, Manifest.permission.RECORD_AUDIO
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                audioLauncher.launch(Manifest.permission.RECORD_AUDIO)
            }
        }

        // Watch how the phone is held (the screen stays portrait, the output rotates)
        DisposableEffect(Unit) {
            val listener = object : OrientationEventListener(context) {
                override fun onOrientationChanged(orientation: Int) {
                    if (orientation == ORIENTATION_UNKNOWN) return
                    deviceRotation = when (orientation) {
                        in 45..134 -> Surface.ROTATION_270
                        in 135..224 -> Surface.ROTATION_180
                        in 225..314 -> Surface.ROTATION_90
                        else -> Surface.ROTATION_0
                    }
                }
            }
            listener.enable()
            onDispose { listener.disable() }
        }

        // Tell the camera how the phone is held, so files are saved with the same rotation
        LaunchedEffect(deviceRotation, imageCapture, videoCapture) {
            imageCapture?.targetRotation = deviceRotation
            if (!isRecording) videoCapture?.targetRotation = deviceRotation
        }

        // ----- Actions -----

        fun togglePanel(p: Panel) {
            openPanel = if (openPanel == p) Panel.NONE else p
        }

        // Freeze the current frame and blur it (and flip it, if switching cameras)
        // BEFORE the camera restarts. Call this right before changing ratio/camera/mode/lens.
        fun beginTransition(flip: Boolean) {
            timerJob?.cancel()
            countdown = 0
            val bmp = previewRef?.bitmap ?: return
            freeze = bmp.asImageBitmap()
            flipping = flip
            transitionJob?.cancel()
            transitionJob = scope.launch {
                freezeAlpha.snapTo(1f)
                flipAngle.snapTo(0f)
                freezeBlur.snapTo(0f)
                launch { freezeBlur.animateTo(if (flip) 10f else 22f, tween(220)) }
                if (flip) flipAngle.animateTo(90f, tween(220, easing = FastOutLinearInEasing))
            }
            // Safety net: never leave the frozen frame on screen forever
            failsafeJob?.cancel()
            failsafeJob = scope.launch {
                delay(3500)
                freezeAlpha.animateTo(0f, tween(200))
                freeze = null
                flipping = false
            }
        }

        // Sets the overall zoom. If another lens fits better, switches to that lens.
        fun applyZoom(requested: Float) {
            val lo = lenses.minOfOrNull { it.segMin }
                ?: camera?.cameraInfo?.zoomState?.value?.minZoomRatio ?: 1f
            val hi = (lenses.maxOfOrNull { it.segMax }
                ?: camera?.cameraInfo?.zoomState?.value?.maxZoomRatio ?: 1f).coerceAtMost(100f)

            val active = lenses.firstOrNull { it.cameraId == activeCamId }
            var z = requested.coerceIn(lo, max(lo, hi))
            // A recording can't change lens halfway through, so stay inside the current lens
            if (isRecording && active != null) z = z.coerceIn(active.segMin, active.segMax)
            zoom = z

            val cam = camera ?: return
            val target = pickLens(lenses, z)

            if (!isRecording && target != null && active != null &&
                target.cameraId != active.cameraId
            ) {
                if (!switching) {
                    switching = true
                    beginTransition(false)
                    lensId = target.cameraId
                    // Safety: never get stuck in "switching"
                    scope.launch {
                        delay(4000)
                        switching = false
                    }
                }
                return
            }

            val rel = active?.relative ?: 1f
            val state = cam.cameraInfo.zoomState.value
            val camMin = state?.minZoomRatio ?: 1f
            val camMax = state?.maxZoomRatio ?: 1f
            cam.cameraControl.setZoomRatio((z / rel).coerceIn(camMin, max(camMin, camMax)))
        }

        // Smoothly glide the zoom to a target (used by the quick-jump buttons)
        fun animateZoomTo(target: Float) {
            zoomAnimJob?.cancel()
            val start = zoom
            if (abs(target - start) < 0.01f) return
            zoomAnimJob = scope.launch {
                Animatable(0f).animateTo(1f, tween(300)) {
                    applyZoom(start * (target / start).pow(value))
                }
            }
        }

        // One photo, or start recording
        fun doCapture() {
            if (isVideo) {
                val vc = videoCapture ?: return
                if (!isRecording) {
                    vc.targetRotation = deviceRotation
                    recording = startRecording(context, vc) { uri ->
                        isRecording = false
                        isPaused = false
                        recording = null
                        if (uri != null) lastMedia = LastMedia(uri, true)
                    }
                    isRecording = true
                    isPaused = false
                }
            } else {
                val cap = imageCapture ?: return
                if (useFront && flash == FlashOption.ON) {
                    // Screen flash: light up the screen, wait, shoot, restore
                    scope.launch {
                        screenFlashing = true
                        setScreenBrightness(context, 1f)
                        delay(400)
                        takePhoto(context, cap, mirror = true) { uri ->
                            screenFlashing = false
                            setScreenBrightness(context, -1f)
                            if (uri != null) lastMedia = LastMedia(uri, false)
                        }
                    }
                } else {
                    takePhoto(context, cap, mirror = useFront) { uri ->
                        if (uri != null) lastMedia = LastMedia(uri, false)
                    }
                }
            }
        }

        // A normal tap on the shutter (handles cancel, stop, timer and single shots)
        fun onShutterTap() {
            when {
                // Tapping during a countdown cancels it
                countdown > 0 -> {
                    timerJob?.cancel()
                    countdown = 0
                }
                // Stop an ongoing recording right away
                isVideo && isRecording -> recording?.stop()
                // Self-timer
                timerSecs > 0 -> {
                    timerJob = scope.launch {
                        for (i in timerSecs downTo 1) {
                            countdown = i
                            delay(1000)
                        }
                        countdown = 0
                        doCapture()
                    }
                }
                else -> doCapture()
            }
        }

        // Burst: keep taking photos, one after another, until the finger is released
        fun startBurst() {
            val cap = imageCapture ?: return
            if (isVideo || countdown > 0 || bursting) return
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            bursting = true
            burstCount = 0
            burstJob?.cancel()
            burstJob = scope.launch {
                while (isActive) {
                    val uri = takePhotoSuspend(context, cap, mirror = useFront)
                    if (uri != null) {
                        burstCount++
                        lastMedia = LastMedia(uri, false)
                    } else {
                        delay(150)
                    }
                }
            }
        }

        fun stopBurst() {
            burstJob?.cancel()
            burstJob = null
            bursting = false
            if (burstCount > 0) {
                Toast.makeText(context, "Burst: $burstCount photos saved", Toast.LENGTH_SHORT)
                    .show()
            }
            burstCount = 0
        }

        fun togglePause() {
            val rec = recording ?: return
            if (isPaused) {
                rec.resume()
                isPaused = false
            } else {
                rec.pause()
                isPaused = true
            }
        }

        // ================= SCREEN =================
        CompositionLocalProvider(LocalDeviceRotation provides iconRotation) {
            Box(Modifier.fillMaxSize().background(Color.Black)) {

                // ----- PREVIEW AREA -----
                // Everything in here shares the same size, so tap positions line up.
                Box(
                    Modifier
                        .align(Alignment.Center)
                        .fillMaxWidth()
                        .aspectRatio(animatedRatio)
                ) {
                    CameraPreview(
                        ratio = shownRatio,
                        useFront = useFront,
                        isVideo = isVideo,
                        videoQuality = videoQ,
                        lensId = lensId,
                        modifier = Modifier.fillMaxSize(),
                        onCameraReady = { cam, photo, video, pv ->
                            camera = cam
                            imageCapture = photo
                            videoCapture = video
                            previewRef = pv
                            activeCamId = cameraIdOf(cam)
                            focusTap = null
                            // Give the freshly started camera your remembered settings
                            applyEv(cam, evIndex.roundToInt())
                            applyManualSettings(cam, manual)
                            applyFlash(cam, photo, flash)
                            applyZoom(zoom)
                        },
                        onStreaming = { pv ->
                            // The new camera is showing frames: reveal it
                            failsafeJob?.cancel()
                            switching = false
                            if (freeze != null) {
                                scope.launch {
                                    transitionJob?.join()
                                    if (flipping) {
                                        // Swing the new camera's first frame into view
                                        pv.bitmap?.let { freeze = it.asImageBitmap() }
                                        flipAngle.snapTo(-90f)
                                        freezeBlur.snapTo(10f)
                                        launch { freezeBlur.animateTo(0f, tween(240)) }
                                        flipAngle.animateTo(
                                            0f,
                                            tween(240, easing = LinearOutSlowInEasing)
                                        )
                                        freezeAlpha.animateTo(0f, tween(120))
                                    } else {
                                        launch { freezeBlur.animateTo(0f, tween(300)) }
                                        freezeAlpha.animateTo(0f, tween(300))
                                    }
                                    freeze = null
                                    flipping = false
                                    flipAngle.snapTo(0f)
                                }
                            }
                            // If the zoom moved while we were switching lens, catch up now
                            applyZoom(zoom)
                        }
                    )

                    // Grid lines
                    GridOverlay(grid, Modifier.fillMaxSize())

                    // Touch layer: tap to focus + pinch to zoom
                    Box(
                        Modifier
                            .fillMaxSize()
                            .pointerInput(Unit) {
                                detectTapGestures { offset ->
                                    val cam = camera ?: return@detectTapGestures
                                    val pv = previewRef ?: return@detectTapGestures
                                    val point = pv.meteringPointFactory
                                        .createPoint(offset.x, offset.y)
                                    val action = FocusMeteringAction.Builder(
                                        point,
                                        FocusMeteringAction.FLAG_AF or FocusMeteringAction.FLAG_AE
                                    ).setAutoCancelDuration(3, TimeUnit.SECONDS).build()
                                    if (cam.cameraInfo.isFocusMeteringSupported(action)) {
                                        cam.cameraControl.startFocusAndMetering(action)
                                    }
                                    focusTap = offset
                                    focusNonce++
                                }
                            }
                            .pointerInput(Unit) {
                                detectTransformGestures { _, _, zoomChange, _ ->
                                    zoomAnimJob?.cancel()
                                    applyZoom(zoom * zoomChange)
                                }
                            }
                    )

                    // Focus ring
                    focusTap?.let { FocusRing(center = it, nonce = focusNonce) }

                    // Frozen / blurred / flipping frame used for transitions
                    freeze?.let { bmp ->
                        Image(
                            bitmap = bmp,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    alpha = freezeAlpha.value
                                    rotationY = flipAngle.value
                                    cameraDistance = 12f * density
                                }
                                .blur(freezeBlur.value.dp, BlurredEdgeTreatment.Rectangle)
                        )
                    }
                }

                // White screen used as the front camera flash
                if (screenFlashing) {
                    Box(Modifier.fillMaxSize().background(Color.White))
                }

                // ----- BOTTOM CONTROLS -----

                // Gallery thumbnail (bottom left)
                GalleryThumb(
                    media = lastMedia,
                    onClick = { lastMedia?.let { openMedia(context, it) } },
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .navigationBarsPadding()
                        .padding(start = 24.dp, bottom = 34.dp)
                        .size(56.dp)
                )

                // Flip camera (bottom right) - becomes Pause / Resume while recording
                if (isRecording) {
                    RoundIconButton(
                        icon = if (isPaused) Ico.PLAY else Ico.PAUSE,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .navigationBarsPadding()
                            .padding(end = 24.dp, bottom = 34.dp)
                            .size(56.dp)
                    ) { togglePause() }
                } else {
                    RoundIconButton(
                        icon = Ico.FLIP,
                        enabled = countdown == 0 && !bursting,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .navigationBarsPadding()
                            .padding(end = 24.dp, bottom = 34.dp)
                            .size(56.dp)
                    ) {
                        openPanel = Panel.NONE
                        beginTransition(true)
                        // The other side of the phone has different lenses: start fresh
                        zoom = 1f
                        lensId = null
                        activeCamId = null
                        lenses = emptyList()
                        switching = false
                        flash = normalizeFlash(flash, !useFront, isVideo)
                        useFront = !useFront
                    }
                }

                // Photo / Video selector
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(bottom = 108.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SmallButton(
                        label = "Photo",
                        active = !isVideo,
                        enabled = !isRecording && countdown == 0 && !bursting
                    ) {
                        if (isVideo) {
                            beginTransition(false)
                            flash = normalizeFlash(flash, useFront, false)
                            isVideo = false
                        }
                    }
                    SmallButton(
                        label = "Video",
                        active = isVideo,
                        enabled = !isRecording && countdown == 0 && !bursting
                    ) {
                        if (!isVideo) {
                            beginTransition(false)
                            flash = normalizeFlash(flash, useFront, true)
                            isVideo = true
                        }
                    }
                }

                // Zoom button (just above Photo / Video): shows the current zoom
                if (gMax > gMin * 1.05f) {
                    SmallButton(
                        label = formatZoom(zoom),
                        active = openPanel == Panel.ZOOM,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .navigationBarsPadding()
                            .padding(bottom = 152.dp)
                    ) {
                        togglePanel(Panel.ZOOM)
                    }
                }

                // Hint for burst mode
                if (!isVideo && !bursting && !isRecording) {
                    Text(
                        text = "››",
                        color = Color.White.copy(alpha = 0.45f),
                        fontSize = 22.sp,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .navigationBarsPadding()
                            .padding(bottom = 48.dp)
                            .offset(x = 62.dp)
                    )
                }

                // Shutter: tap = photo / record. Slide right and hold = burst.
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(24.dp)
                        .size(76.dp)
                        .pointerInput(isVideo) {
                            awaitEachGesture {
                                val down = awaitFirstDown()
                                val threshold = 40.dp.toPx()
                                val maxDrag = 64.dp.toPx()
                                var started = false
                                var finished = false

                                while (!finished) {
                                    val event = awaitPointerEvent()
                                    val change = event.changes.firstOrNull { it.id == down.id }
                                        ?: break
                                    val dx = change.position.x - down.position.x

                                    if (!isVideo && dx > 0f) {
                                        shutterDragPx = dx.coerceAtMost(maxDrag)
                                        if (!started && dx > threshold) {
                                            started = true
                                            startBurst()
                                        }
                                    }
                                    change.consume()
                                    if (!change.pressed) finished = true
                                }

                                shutterDragPx = 0f
                                if (started) stopBurst() else onShutterTap()
                            }
                        }
                ) {
                    val innerPad = if (isRecording) 22.dp else 7.dp
                    val innerShape = if (isRecording) RoundedCornerShape(8.dp) else CircleShape
                    val fillColor = when {
                        isVideo -> Color.Red
                        bursting -> Color(0xFFFFB300)
                        else -> Color.White
                    }

                    Box(
                        Modifier
                            .fillMaxSize()
                            .offset { IntOffset(shutterOffset.roundToInt(), 0) }
                            .border(4.dp, Color.White, CircleShape)
                            .padding(innerPad)
                            .clip(innerShape)
                            .background(fillColor)
                    )
                }

                // ----- OUTSIDE-TAP LAYER: tapping anywhere else closes the open popup -----
                if (openPanel != Panel.NONE) {
                    Box(
                        Modifier
                            .fillMaxSize()
                            .pointerInput(Unit) {
                                detectTapGestures { openPanel = Panel.NONE }
                            }
                    )
                }

                // Zoom popup (lens buttons + slider)
                AnimatedVisibility(
                    visible = openPanel == Panel.ZOOM,
                    enter = slideInVertically(initialOffsetY = { it / 2 }) + fadeIn(),
                    exit = slideOutVertically(targetOffsetY = { it / 2 }) + fadeOut(),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(bottom = 196.dp)
                        .fillMaxWidth()
                ) {
                    ZoomPanel(
                        zoom = zoom,
                        gMin = gMin,
                        gMax = gMax,
                        stops = stops,
                        onSlide = {
                            zoomAnimJob?.cancel()
                            applyZoom(it)
                        },
                        onJump = { animateZoomTo(it) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // Camera info screen (tap anywhere on it to close)
                if (showInfo) {
                    Text(
                        text = remember(lenses) {
                            buildCameraInfo(context) + "\n" + lensSummary(lenses)
                        },
                        color = Color.White,
                        fontSize = 12.sp,
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.88f))
                            .pointerInput(Unit) { detectTapGestures { showInfo = false } }
                            .statusBarsPadding()
                            .padding(top = 76.dp, start = 12.dp, end = 12.dp)
                            .verticalScroll(rememberScrollState())
                    )
                }

                // ----- TOP TOOLBAR -----
                Row(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    ToolButton(
                        icon = if (!isVideo && ratio == CameraRatio.R4_3)
                            Ico.RATIO_4_3
                        else
                            Ico.RATIO_16_9,
                        badge = if (isVideo) videoQ.label else ratio.label,
                        open = openPanel == Panel.RATIO,
                        enabled = !isRecording
                    ) { togglePanel(Panel.RATIO) }

                    ToolButton(
                        icon = when (flash) {
                            FlashOption.OFF -> Ico.BOLT_OFF
                            FlashOption.TORCH -> Ico.TORCH
                            else -> Ico.BOLT
                        },
                        badge = flashLabel(flash, isVideo),
                        open = openPanel == Panel.FLASH,
                        highlight = flash != FlashOption.OFF,
                        enabled = flashAvailable
                    ) { togglePanel(Panel.FLASH) }

                    ToolButton(
                        icon = if (timerSecs == 0) Ico.TIMER_OFF else Ico.TIMER,
                        badge = if (timerSecs == 0) "Off" else "${timerSecs}s",
                        open = openPanel == Panel.TIMER,
                        highlight = timerSecs > 0
                    ) { togglePanel(Panel.TIMER) }

                    ToolButton(
                        icon = Ico.GRID,
                        badge = grid.label,
                        open = openPanel == Panel.GRID,
                        highlight = grid != GridOption.OFF
                    ) { togglePanel(Panel.GRID) }

                    ToolButton(
                        icon = Ico.PRO,
                        badge = "Pro",
                        open = openPanel == Panel.PRO,
                        highlight = manual.manualExposure || manual.manualFocus ||
                                manual.awbMode != CameraMetadata.CONTROL_AWB_MODE_AUTO ||
                                evIndex.roundToInt() != 0
                    ) { togglePanel(Panel.PRO) }

                    ToolButton(
                        icon = Ico.INFO,
                        badge = "Info",
                        open = showInfo
                    ) {
                        openPanel = Panel.NONE
                        showInfo = !showInfo
                    }
                }

                // ----- TOP POPUPS -----

                // Ratio (photo) or video quality
                TopPopup(openPanel == Panel.RATIO) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (isVideo) {
                            VideoQ.entries.forEach { q ->
                                OptionChip(Ico.RATIO_16_9, q.label, q == videoQ) {
                                    if (q != videoQ) {
                                        beginTransition(false)
                                        videoQ = q
                                    }
                                    openPanel = Panel.NONE
                                }
                            }
                        } else {
                            CameraRatio.entries.forEach { r ->
                                OptionChip(
                                    icon = if (r == CameraRatio.R4_3) Ico.RATIO_4_3 else Ico.RATIO_16_9,
                                    label = r.label,
                                    selected = r == ratio
                                ) {
                                    if (r != ratio) {
                                        beginTransition(false)
                                        ratio = r
                                    }
                                    openPanel = Panel.NONE
                                }
                            }
                        }
                    }
                }

                // Flash
                TopPopup(openPanel == Panel.FLASH) {
                    val options = when {
                        isVideo -> listOf(FlashOption.OFF, FlashOption.TORCH)
                        useFront -> listOf(FlashOption.OFF, FlashOption.ON)
                        else -> listOf(
                            FlashOption.OFF, FlashOption.AUTO, FlashOption.ON, FlashOption.TORCH
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        options.forEach { opt ->
                            OptionChip(
                                icon = when (opt) {
                                    FlashOption.OFF -> Ico.BOLT_OFF
                                    FlashOption.TORCH -> Ico.TORCH
                                    else -> Ico.BOLT
                                },
                                label = flashLabel(opt, isVideo),
                                selected = opt == flash
                            ) {
                                flash = opt
                                if (!useFront) {
                                    camera?.let { applyFlash(it, imageCapture, opt) }
                                }
                                openPanel = Panel.NONE
                            }
                        }
                    }
                }

                // Timer
                TopPopup(openPanel == Panel.TIMER) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(0 to "Off", 3 to "3 s", 10 to "10 s").forEach { (secs, label) ->
                            OptionChip(
                                icon = if (secs == 0) Ico.TIMER_OFF else Ico.TIMER,
                                label = label,
                                selected = timerSecs == secs
                            ) {
                                timerSecs = secs
                                openPanel = Panel.NONE
                            }
                        }
                    }
                }

                // Grid
                TopPopup(openPanel == Panel.GRID) {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        GridOption.entries.forEach { g ->
                            OptionChip(Ico.GRID, g.label, g == grid) {
                                grid = g
                                openPanel = Panel.NONE
                            }
                        }
                    }
                }

                // Pro controls
                TopPopup(openPanel == Panel.PRO) {
                    camera?.let { cam ->
                        ProControls(
                            camera = cam,
                            evIndex = evIndex,
                            onEvIndexChange = { evIndex = it },
                            manual = manual,
                            onManualChange = { new ->
                                manual = new
                                applyManualSettings(cam, new)
                            },
                            onReset = {
                                evIndex = 0f
                                manual = ManualSettings()
                                applyEv(cam, 0)
                                applyManualSettings(cam, ManualSettings())
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                // ----- STATUS TEXT -----

                // Recording timer (top center, under the toolbar)
                if (isRecording) {
                    Text(
                        text = (if (isPaused) "PAUSED  " else "● REC  ") +
                                "%02d:%02d".format(recordSeconds / 60, recordSeconds % 60),
                        color = if (isPaused) Color(0xFFFFB300) else Color.Red,
                        fontSize = 16.sp,
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .statusBarsPadding()
                            .padding(top = 76.dp)
                            .background(Color.Black.copy(alpha = 0.5f))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                // Big countdown number for the self-timer
                if (countdown > 0) {
                    AnimatedContent(
                        targetState = countdown,
                        modifier = Modifier.align(Alignment.Center),
                        transitionSpec = {
                            (scaleIn(initialScale = 1.8f) + fadeIn()) togetherWith
                                    (scaleOut(targetScale = 0.6f) + fadeOut())
                        },
                        label = "countdown"
                    ) { n ->
                        Text(
                            text = "$n",
                            color = Color.White,
                            fontSize = 96.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Burst counter
                if (bursting) {
                    Text(
                        text = "$burstCount",
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 72.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
            }
        }
    } else {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Camera permission is needed")
            Button(onClick = { launcher.launch(Manifest.permission.CAMERA) }) {
                Text("Grant permission")
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Icons and small reusable pieces
// ---------------------------------------------------------------------------

// All icons are drawn here, so no extra libraries are needed
@Composable
fun ToolIcon(
    kind: Ico,
    modifier: Modifier = Modifier,
    tint: Color = Color.White,
    iconSize: Dp = 22.dp
) {
    val rot = LocalDeviceRotation.current

    Canvas(
        modifier
            .size(iconSize)
            .graphicsLayer { rotationZ = rot }
    ) {
        val s = size.minDimension
        val sw = s * 0.09f
        val stroke = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round)

        fun p(x: Float, y: Float) = Offset(s * x, s * y)
        fun line(x1: Float, y1: Float, x2: Float, y2: Float) =
            drawLine(tint, p(x1, y1), p(x2, y2), sw, StrokeCap.Round)
        fun slash() = line(0.14f, 0.14f, 0.86f, 0.86f)
        fun poly(vararg pts: Pair<Float, Float>) {
            val path = Path()
            pts.forEachIndexed { i, (x, y) ->
                if (i == 0) path.moveTo(s * x, s * y) else path.lineTo(s * x, s * y)
            }
            path.close()
            drawPath(path, tint)
        }
        fun frame(left: Float, top: Float, w: Float, h: Float) = drawRoundRect(
            color = tint,
            topLeft = p(left, top),
            size = GeoSize(s * w, s * h),
            cornerRadius = CornerRadius(s * 0.08f),
            style = stroke
        )
        fun arrowArc(start: Float, sweep: Float) {
            drawArc(
                color = tint,
                startAngle = start,
                sweepAngle = sweep,
                useCenter = false,
                topLeft = p(0.2f, 0.2f),
                size = GeoSize(s * 0.6f, s * 0.6f),
                style = stroke
            )
            val a = Math.toRadians((start + sweep).toDouble())
            val r = s * 0.3f
            val tipX = s * 0.5f + r * cos(a).toFloat()
            val tipY = s * 0.5f + r * sin(a).toFloat()
            val tx = (-sin(a)).toFloat()
            val ty = cos(a).toFloat()
            val nx = cos(a).toFloat()
            val ny = sin(a).toFloat()
            val len = s * 0.13f
            val head = Path()
            head.moveTo(tipX + tx * len, tipY + ty * len)
            head.lineTo(tipX - nx * len * 0.75f, tipY - ny * len * 0.75f)
            head.lineTo(tipX + nx * len * 0.75f, tipY + ny * len * 0.75f)
            head.close()
            drawPath(head, tint)
        }

        when (kind) {
            Ico.BOLT, Ico.BOLT_OFF -> {
                poly(
                    0.58f to 0.06f, 0.26f to 0.56f, 0.47f to 0.56f,
                    0.40f to 0.94f, 0.76f to 0.40f, 0.54f to 0.40f
                )
                if (kind == Ico.BOLT_OFF) slash()
            }
            Ico.TORCH -> {
                drawCircle(tint, radius = s * 0.22f, center = p(0.5f, 0.36f), style = stroke)
                line(0.38f, 0.68f, 0.62f, 0.68f)
                line(0.40f, 0.80f, 0.60f, 0.80f)
                line(0.44f, 0.92f, 0.56f, 0.92f)
            }
            Ico.TIMER, Ico.TIMER_OFF -> {
                drawCircle(tint, radius = s * 0.34f, center = p(0.5f, 0.57f), style = stroke)
                line(0.40f, 0.07f, 0.60f, 0.07f)
                line(0.5f, 0.07f, 0.5f, 0.21f)
                line(0.5f, 0.57f, 0.5f, 0.38f)
                line(0.5f, 0.57f, 0.63f, 0.65f)
                if (kind == Ico.TIMER_OFF) slash()
            }
            Ico.GRID -> {
                frame(0.12f, 0.12f, 0.76f, 0.76f)
                line(0.373f, 0.12f, 0.373f, 0.88f)
                line(0.627f, 0.12f, 0.627f, 0.88f)
                line(0.12f, 0.373f, 0.88f, 0.373f)
                line(0.12f, 0.627f, 0.88f, 0.627f)
            }
            Ico.PRO -> {
                line(0.10f, 0.25f, 0.90f, 0.25f)
                line(0.10f, 0.50f, 0.90f, 0.50f)
                line(0.10f, 0.75f, 0.90f, 0.75f)
                drawCircle(tint, radius = s * 0.12f, center = p(0.34f, 0.25f))
                drawCircle(tint, radius = s * 0.12f, center = p(0.66f, 0.50f))
                drawCircle(tint, radius = s * 0.12f, center = p(0.45f, 0.75f))
            }
            Ico.RATIO_4_3 -> frame(0.08f, 0.185f, 0.84f, 0.63f)
            Ico.RATIO_16_9 -> frame(0.05f, 0.247f, 0.90f, 0.506f)
            Ico.FLIP -> {
                arrowArc(200f, 120f)
                arrowArc(20f, 120f)
            }
            Ico.PAUSE -> {
                drawRoundRect(
                    color = tint,
                    topLeft = p(0.27f, 0.18f),
                    size = GeoSize(s * 0.16f, s * 0.64f),
                    cornerRadius = CornerRadius(s * 0.04f)
                )
                drawRoundRect(
                    color = tint,
                    topLeft = p(0.57f, 0.18f),
                    size = GeoSize(s * 0.16f, s * 0.64f),
                    cornerRadius = CornerRadius(s * 0.04f)
                )
            }
            Ico.PLAY -> poly(0.30f to 0.16f, 0.30f to 0.84f, 0.84f to 0.50f)
            Ico.INFO -> {
                drawCircle(tint, radius = s * 0.38f, center = p(0.5f, 0.5f), style = stroke)
                drawCircle(tint, radius = s * 0.05f, center = p(0.5f, 0.30f))
                line(0.5f, 0.45f, 0.5f, 0.72f)
            }
        }
    }
}

// A button for the top toolbar: icon + small label under it
@Composable
fun ToolButton(
    icon: Ico,
    badge: String? = null,
    open: Boolean = false,
    highlight: Boolean = false,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .alpha(if (enabled) 1f else 0.35f)
            .clip(RoundedCornerShape(14.dp))
            .background(
                if (open) MaterialTheme.colorScheme.primary else Color.Black.copy(alpha = 0.5f)
            )
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 6.dp)
            .widthIn(min = 38.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        ToolIcon(icon, tint = if (highlight) Color(0xFFFFD54F) else Color.White)
        Text(text = badge ?: " ", color = Color.White, fontSize = 9.sp, maxLines = 1)
    }
}

// A round icon-only button (flip camera, pause)
@Composable
fun RoundIconButton(
    icon: Ico,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .alpha(if (enabled) 1f else 0.35f)
            .clip(CircleShape)
            .background(Color.Black.copy(alpha = 0.5f))
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        ToolIcon(icon, iconSize = 28.dp)
    }
}

// A choice inside a popup (icon + label)
@Composable
fun OptionChip(icon: Ico, label: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(if (selected) MaterialTheme.colorScheme.primary else Color.DarkGray)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        ToolIcon(icon, iconSize = 18.dp)
        Text(label, color = Color.White, fontSize = 12.sp)
    }
}

// A popup that slides down from under the toolbar
@Composable
fun BoxScope.TopPopup(visible: Boolean, content: @Composable () -> Unit) {
    AnimatedVisibility(
        visible = visible,
        enter = slideInVertically(initialOffsetY = { -it / 2 }) + fadeIn(),
        exit = slideOutVertically(targetOffsetY = { -it / 2 }) + fadeOut(),
        modifier = Modifier
            .align(Alignment.TopCenter)
            .statusBarsPadding()
            .padding(top = 74.dp, start = 8.dp, end = 8.dp)
    ) {
        Box(
            Modifier
                .clip(RoundedCornerShape(16.dp))
                .background(Color.Black.copy(alpha = 0.65f))
                .padding(10.dp)
        ) {
            content()
        }
    }
}

@Composable
fun SmallButton(
    label: String,
    active: Boolean = false,
    enabled: Boolean = true,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
        modifier = modifier.height(36.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (active) MaterialTheme.colorScheme.primary else Color.DarkGray
        )
    ) {
        Text(label, fontSize = 12.sp)
    }
}

// Lens buttons (0.5x, 1x, 3x ...) plus a smooth zoom slider
@Composable
fun ZoomPanel(
    zoom: Float,
    gMin: Float,
    gMax: Float,
    stops: List<ZoomStop>,
    onSlide: (Float) -> Unit,
    onJump: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color.Black.copy(alpha = 0.65f))
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            stops.forEach { s ->
                SmallButton(
                    label = s.label,
                    active = abs(ln(zoom / s.z)) < 0.06f
                ) {
                    onJump(s.z)
                }
            }
        }

        Slider(
            value = zoomToT(zoom, gMin, gMax),
            onValueChange = { t -> onSlide(zoomFromT(t, gMin, gMax)) }
        )

        Text(
            text = "Zoom ${formatZoom(zoom)}   (range ${formatZoom(gMin)} - ${formatZoom(gMax)})",
            color = Color.White,
            fontSize = 12.sp
        )
    }
}

// Yellow ring that pops in where you tapped to focus
@Composable
fun FocusRing(center: Offset, nonce: Int) {
    val scale = remember(nonce) { Animatable(1.6f) }
    val fade = remember(nonce) { Animatable(1f) }

    LaunchedEffect(nonce) {
        launch { scale.animateTo(1f, tween(250)) }
        delay(700)
        fade.animateTo(0f, tween(300))
    }

    val half = with(LocalDensity.current) { 32.dp.toPx() }

    Box(
        Modifier
            .offset { IntOffset((center.x - half).roundToInt(), (center.y - half).roundToInt()) }
            .size(64.dp)
            .graphicsLayer {
                scaleX = scale.value
                scaleY = scale.value
                alpha = fade.value
            }
            .border(2.dp, Color.Yellow, CircleShape)
    )
}

// Composition guide lines
@Composable
fun GridOverlay(option: GridOption, modifier: Modifier = Modifier) {
    Crossfade(
        targetState = option,
        modifier = modifier,
        animationSpec = tween(250),
        label = "grid"
    ) { opt ->
        Canvas(Modifier.fillMaxSize()) {
            val color = Color.White.copy(alpha = 0.65f)
            val sw = 1.dp.toPx()
            val w = size.width
            val h = size.height

            fun vLine(f: Float) = drawLine(color, Offset(w * f, 0f), Offset(w * f, h), sw)
            fun hLine(f: Float) = drawLine(color, Offset(0f, h * f), Offset(w, h * f), sw)

            when (opt) {
                GridOption.OFF -> {}
                GridOption.THIRDS -> {
                    vLine(1f / 3f); vLine(2f / 3f)
                    hLine(1f / 3f); hLine(2f / 3f)
                }
                GridOption.GRID4 -> {
                    for (i in 1..3) {
                        vLine(i / 4f)
                        hLine(i / 4f)
                    }
                }
                GridOption.GOLDEN -> {
                    vLine(0.382f); vLine(0.618f)
                    hLine(0.382f); hLine(0.618f)
                }
                GridOption.CROSS -> {
                    val arm = 18.dp.toPx()
                    drawLine(color, Offset(w / 2 - arm, h / 2), Offset(w / 2 + arm, h / 2), sw)
                    drawLine(color, Offset(w / 2, h / 2 - arm), Offset(w / 2, h / 2 + arm), sw)
                }
            }
        }
    }
}

// Small preview of your last photo/video. Tap to open it.
@Composable
fun GalleryThumb(media: LastMedia?, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val context = LocalContext.current

    val bitmap by produceState<ImageBitmap?>(initialValue = null, media?.uri) {
        value = if (media == null) {
            null
        } else {
            withContext(Dispatchers.IO) {
                try {
                    context.contentResolver
                        .loadThumbnail(media.uri, Size(256, 256), null)
                        .asImageBitmap()
                } catch (e: Exception) {
                    null
                }
            }
        }
    }

    // Little "pop" whenever a new photo/video arrives
    val pop = remember { Animatable(1f) }
    LaunchedEffect(media?.uri) {
        pop.snapTo(0.6f)
        pop.animateTo(1f, spring(dampingRatio = 0.5f, stiffness = 300f))
    }

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = pop.value
                scaleY = pop.value
            }
            .clip(RoundedCornerShape(12.dp))
            .background(Color.DarkGray)
            .border(2.dp, Color.White, RoundedCornerShape(12.dp))
            .clickable(enabled = media != null, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        bitmap?.let {
            Image(
                bitmap = it,
                contentDescription = "Last capture",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
        if (media?.isVideo == true) {
            Text("▶", color = Color.White, fontSize = 18.sp)
        }
    }
}

// ---------------------------------------------------------------------------
// Camera preview
// ---------------------------------------------------------------------------

@Composable
fun CameraPreview(
    ratio: CameraRatio,
    useFront: Boolean,
    isVideo: Boolean,
    videoQuality: VideoQ,
    lensId: String?,
    modifier: Modifier = Modifier,
    onCameraReady: (Camera, ImageCapture?, VideoCapture<Recorder>?, PreviewView) -> Unit,
    onStreaming: (PreviewView) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = context as ComponentActivity

    // key(...) rebuilds the camera whenever any of these change
    key(ratio, useFront, isVideo, videoQuality, lensId) {
        AndroidView(
            modifier = modifier,
            factory = { ctx ->
                val previewView = PreviewView(ctx).apply {
                    scaleType = PreviewView.ScaleType.FIT_CENTER
                }
                val providerFuture = ProcessCameraProvider.getInstance(ctx)

                providerFuture.addListener({
                    val provider = providerFuture.get()

                    val selector = ResolutionSelector.Builder()
                        .setAspectRatioStrategy(ratio.strategy)
                        .build()

                    val preview = Preview.Builder()
                        .setResolutionSelector(selector)
                        .build()
                        .also { it.setSurfaceProvider(previewView.surfaceProvider) }

                    provider.unbindAll()

                    var photoCase: ImageCapture? = null
                    var videoCase: VideoCapture<Recorder>? = null
                    val useCases: Array<UseCase>

                    if (isVideo) {
                        // VIDEO MODE: preview + video recorder
                        val recorder = Recorder.Builder()
                            .setQualitySelector(
                                QualitySelector.from(
                                    videoQuality.quality,
                                    FallbackStrategy.lowerQualityOrHigherThan(videoQuality.quality)
                                )
                            )
                            .build()

                        val vc = VideoCapture.Builder(recorder)
                            .setMirrorMode(MirrorMode.MIRROR_MODE_ON_FRONT_ONLY)
                            .build()

                        videoCase = vc
                        useCases = arrayOf(preview, vc)
                    } else {
                        // PHOTO MODE: preview + photo capture
                        val ic = ImageCapture.Builder()
                            .setResolutionSelector(selector)
                            .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                            .build()

                        photoCase = ic
                        useCases = arrayOf(preview, ic)
                    }

                    // Try the requested lens; if this phone refuses, use the default camera
                    val camera = try {
                        provider.bindToLifecycle(
                            lifecycleOwner,
                            buildSelector(useFront, lensId),
                            *useCases
                        )
                    } catch (e: IllegalArgumentException) {
                        provider.bindToLifecycle(
                            lifecycleOwner,
                            buildSelector(useFront, null),
                            *useCases
                        )
                    }

                    onCameraReady(camera, photoCase, videoCase, previewView)

                    // Tell the screen when the first real frame arrives
                    var notified = false
                    previewView.previewStreamState.observe(lifecycleOwner) { state ->
                        if (state == PreviewView.StreamState.STREAMING && !notified) {
                            notified = true
                            onStreaming(previewView)
                        }
                    }
                }, ContextCompat.getMainExecutor(ctx))

                previewView
            }
        )
    }
}

// ---------------------------------------------------------------------------
// Pro panel
// ---------------------------------------------------------------------------

@Composable
fun ProLabel(text: String) {
    Text(text = text, color = Color.White, fontSize = 12.sp)
}

@Composable
fun SwitchRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = label,
            color = Color.White,
            fontSize = 13.sp,
            modifier = Modifier.weight(1f)
        )
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
fun ProControls(
    camera: Camera,
    evIndex: Float,
    onEvIndexChange: (Float) -> Unit,
    manual: ManualSettings,
    onManualChange: (ManualSettings) -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier
) {
    val caps = remember(camera) { readManualCaps(camera) }

    val evState = camera.cameraInfo.exposureState
    val evRange = evState.exposureCompensationRange
    val evStep = evState.exposureCompensationStep.toFloat()

    Column(
        modifier = modifier
            .heightIn(max = 320.dp)
            .verticalScroll(rememberScrollState())
    ) {
        // ----- Exposure -----
        if (caps.manualSensor) {
            SwitchRow("Manual exposure (ISO + shutter)", manual.manualExposure) {
                onManualChange(manual.copy(manualExposure = it))
            }
        }

        if (manual.manualExposure && caps.manualSensor) {
            ProLabel("ISO: ${caps.isoAt(manual.isoT)}")
            Slider(
                value = manual.isoT,
                onValueChange = { onManualChange(manual.copy(isoT = it)) }
            )
            ProLabel("Shutter: ${formatShutter(caps.shutterAt(manual.shutterT))}")
            Slider(
                value = manual.shutterT,
                onValueChange = { onManualChange(manual.copy(shutterT = it)) }
            )
        } else if (evState.isExposureCompensationSupported) {
            ProLabel("Exposure: %+.1f EV".format(evIndex.roundToInt() * evStep))
            Slider(
                value = evIndex,
                onValueChange = {
                    onEvIndexChange(it)
                    applyEv(camera, it.roundToInt())
                },
                valueRange = evRange.lower.toFloat()..evRange.upper.toFloat(),
                steps = evRange.upper - evRange.lower - 1
            )
        }

        // ----- Focus -----
        if (caps.manualFocus) {
            SwitchRow("Manual focus", manual.manualFocus) {
                onManualChange(manual.copy(manualFocus = it))
            }
            if (manual.manualFocus) {
                ProLabel("Focus: ${formatFocus(manual.focusDiopters)}   (left = far, right = near)")
                Slider(
                    value = manual.focusDiopters,
                    onValueChange = { onManualChange(manual.copy(focusDiopters = it)) },
                    valueRange = 0f..caps.minFocus
                )
            }
        }

        // ----- White balance -----
        ProLabel("White balance")
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            WbOption.entries.forEach { wb ->
                Button(
                    onClick = { onManualChange(manual.copy(awbMode = wb.mode)) },
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                    modifier = Modifier.height(32.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (manual.awbMode == wb.mode)
                            MaterialTheme.colorScheme.primary
                        else
                            Color.DarkGray
                    )
                ) {
                    Text(wb.label, fontSize = 12.sp)
                }
            }
        }

        // ----- Reset -----
        SmallButton(
            label = "Reset to auto",
            modifier = Modifier.padding(top = 8.dp)
        ) { onReset() }
    }
}

// ---------------------------------------------------------------------------
// Camera info screen
// ---------------------------------------------------------------------------

fun buildCameraInfo(context: Context): String {
    val manager = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
    val sb = StringBuilder()

    for (id in manager.cameraIdList) {
        val c = manager.getCameraCharacteristics(id)

        val facing = when (c.get(CameraCharacteristics.LENS_FACING)) {
            CameraCharacteristics.LENS_FACING_BACK -> "BACK"
            CameraCharacteristics.LENS_FACING_FRONT -> "FRONT"
            else -> "EXTERNAL"
        }
        val level = when (c.get(CameraCharacteristics.INFO_SUPPORTED_HARDWARE_LEVEL)) {
            CameraMetadata.INFO_SUPPORTED_HARDWARE_LEVEL_LEGACY -> "LEGACY"
            CameraMetadata.INFO_SUPPORTED_HARDWARE_LEVEL_LIMITED -> "LIMITED"
            CameraMetadata.INFO_SUPPORTED_HARDWARE_LEVEL_FULL -> "FULL"
            CameraMetadata.INFO_SUPPORTED_HARDWARE_LEVEL_3 -> "LEVEL_3"
            CameraMetadata.INFO_SUPPORTED_HARDWARE_LEVEL_EXTERNAL -> "EXTERNAL"
            else -> "unknown"
        }

        val caps = c.get(CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES)?.toList()
            ?: emptyList()
        val manualSensor = CameraMetadata.REQUEST_AVAILABLE_CAPABILITIES_MANUAL_SENSOR in caps
        val manualPost =
            CameraMetadata.REQUEST_AVAILABLE_CAPABILITIES_MANUAL_POST_PROCESSING in caps
        val raw = CameraMetadata.REQUEST_AVAILABLE_CAPABILITIES_RAW in caps

        val iso = c.get(CameraCharacteristics.SENSOR_INFO_SENSITIVITY_RANGE)
        val exp = c.get(CameraCharacteristics.SENSOR_INFO_EXPOSURE_TIME_RANGE)
        val minFocus = c.get(CameraCharacteristics.LENS_INFO_MINIMUM_FOCUS_DISTANCE)
        val evRange = c.get(CameraCharacteristics.CONTROL_AE_COMPENSATION_RANGE)
        val evStep = c.get(CameraCharacteristics.CONTROL_AE_COMPENSATION_STEP)
        val awb = c.get(CameraCharacteristics.CONTROL_AWB_AVAILABLE_MODES)?.toList()
        val flash = c.get(CameraCharacteristics.FLASH_INFO_AVAILABLE)
        val zoom = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            c.get(CameraCharacteristics.CONTROL_ZOOM_RATIO_RANGE)
        } else null
        val focals = c.get(CameraCharacteristics.LENS_INFO_AVAILABLE_FOCAL_LENGTHS)?.toList()
        val sensorSize = c.get(CameraCharacteristics.SENSOR_INFO_PHYSICAL_SIZE)
        val pixels = c.get(CameraCharacteristics.SENSOR_INFO_PIXEL_ARRAY_SIZE)
        val physical = c.physicalCameraIds

        sb.appendLine("=== Camera $id ($facing) ===")
        sb.appendLine("Hardware level: $level")
        sb.appendLine("Hidden physical lenses inside it: $physical")
        sb.appendLine("Focal lengths (mm): $focals, sensor (mm): $sensorSize, pixels: $pixels")
        sb.appendLine("MANUAL_SENSOR (ISO/shutter): $manualSensor")
        sb.appendLine("MANUAL_POST_PROCESSING (manual WB): $manualPost")
        sb.appendLine("RAW: $raw")
        sb.appendLine("ISO range: $iso")
        sb.appendLine("Shutter range (ns): $exp")
        sb.appendLine("Min focus distance (diopters, 0 = fixed focus): $minFocus")
        sb.appendLine("Exposure comp range: $evRange, step: $evStep")
        sb.appendLine("White balance modes: $awb")
        sb.appendLine("Flash: $flash")
        sb.appendLine("Zoom range: $zoom")
        sb.appendLine()
    }
    return sb.toString()
}

// ---------------------------------------------------------------------------
// Taking photos
// ---------------------------------------------------------------------------

fun takePhoto(
    context: Context,
    imageCapture: ImageCapture,
    mirror: Boolean = false,
    toast: Boolean = true,
    onDone: (Uri?) -> Unit = {}
) {
    val name = SimpleDateFormat("yyyyMMdd_HHmmss_SSS", Locale.US)
        .format(System.currentTimeMillis())

    val values = ContentValues().apply {
        put(MediaStore.MediaColumns.DISPLAY_NAME, "IMG_$name")
        put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg")
        put(MediaStore.MediaColumns.RELATIVE_PATH, "Pictures/ProCamera")
    }

    // For selfies: flip the saved photo so it matches the mirrored preview
    val metadata = ImageCapture.Metadata().apply { isReversedHorizontal = mirror }

    val output = ImageCapture.OutputFileOptions.Builder(
        context.contentResolver,
        MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
        values
    ).setMetadata(metadata).build()

    imageCapture.takePicture(
        output,
        ContextCompat.getMainExecutor(context),
        object : ImageCapture.OnImageSavedCallback {
            override fun onImageSaved(result: ImageCapture.OutputFileResults) {
                if (toast) {
                    Toast.makeText(context, "Saved to Pictures/ProCamera", Toast.LENGTH_SHORT)
                        .show()
                }
                onDone(result.savedUri)
            }

            override fun onError(exc: ImageCaptureException) {
                if (toast) {
                    Toast.makeText(context, "Failed: ${exc.message}", Toast.LENGTH_LONG).show()
                }
                onDone(null)
            }
        }
    )
}

// Same as takePhoto, but waits until the photo is saved (used by burst mode)
suspend fun takePhotoSuspend(
    context: Context,
    imageCapture: ImageCapture,
    mirror: Boolean
): Uri? = suspendCancellableCoroutine { cont ->
    takePhoto(context, imageCapture, mirror = mirror, toast = false) { uri ->
        if (cont.isActive) cont.resume(uri)
    }
}

// ---------------------------------------------------------------------------
// Recording video
// ---------------------------------------------------------------------------

@SuppressLint("MissingPermission")
fun startRecording(
    context: Context,
    videoCapture: VideoCapture<Recorder>,
    onFinished: (Uri?) -> Unit
): Recording {
    val name = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US)
        .format(System.currentTimeMillis())

    val values = ContentValues().apply {
        put(MediaStore.MediaColumns.DISPLAY_NAME, "VID_$name")
        put(MediaStore.MediaColumns.MIME_TYPE, "video/mp4")
        put(MediaStore.MediaColumns.RELATIVE_PATH, "Movies/ProCamera")
    }

    val output = MediaStoreOutputOptions.Builder(
        context.contentResolver,
        MediaStore.Video.Media.EXTERNAL_CONTENT_URI
    ).setContentValues(values).build()

    var pending = videoCapture.output.prepareRecording(context, output)

    // Only record sound if the microphone permission was granted
    if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
        PackageManager.PERMISSION_GRANTED
    ) {
        pending = pending.withAudioEnabled()
    }

    return pending.start(ContextCompat.getMainExecutor(context)) { event ->
        if (event is VideoRecordEvent.Finalize) {
            if (event.hasError()) {
                Toast.makeText(
                    context,
                    "Recording failed (error ${event.error})",
                    Toast.LENGTH_LONG
                ).show()
                onFinished(null)
            } else {
                Toast.makeText(context, "Video saved to Movies/ProCamera", Toast.LENGTH_SHORT)
                    .show()
                onFinished(event.outputResults.outputUri)
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Gallery helpers
// ---------------------------------------------------------------------------

// Finds the newest photo or video saved by this app
fun queryLatestMedia(context: Context): LastMedia? {
    fun latest(collection: Uri, pathPrefix: String, isVideo: Boolean): Pair<LastMedia, Long>? {
        val projection = arrayOf(MediaStore.MediaColumns._ID, MediaStore.MediaColumns.DATE_ADDED)
        val selection = "${MediaStore.MediaColumns.RELATIVE_PATH} LIKE ?"
        val args = arrayOf("$pathPrefix%")
        val order = "${MediaStore.MediaColumns.DATE_ADDED} DESC"

        context.contentResolver.query(collection, projection, selection, args, order)?.use { c ->
            if (c.moveToFirst()) {
                val id = c.getLong(0)
                val added = c.getLong(1)
                return Pair(LastMedia(ContentUris.withAppendedId(collection, id), isVideo), added)
            }
        }
        return null
    }

    val photo = latest(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, "Pictures/ProCamera", false)
    val video = latest(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, "Movies/ProCamera", true)
    return listOfNotNull(photo, video).maxByOrNull { it.second }?.first
}

// Opens a photo/video in the phone's Gallery (or any app that can show it)
fun openMedia(context: Context, media: LastMedia) {
    val intent = Intent(Intent.ACTION_VIEW).apply {
        setDataAndType(media.uri, if (media.isVideo) "video/*" else "image/*")
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    try {
        context.startActivity(intent)
    } catch (e: ActivityNotFoundException) {
        Toast.makeText(context, "No app found to open this", Toast.LENGTH_SHORT).show()
    }
}