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
import android.graphics.Bitmap
import android.graphics.ImageFormat
import android.graphics.SurfaceTexture
import android.hardware.camera2.CameraCaptureSession
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraDevice
import android.hardware.camera2.CameraManager
import android.hardware.camera2.CameraMetadata
import android.hardware.camera2.CaptureFailure
import android.hardware.camera2.CaptureResult
import android.hardware.camera2.CaptureRequest
import android.hardware.camera2.DngCreator
import android.hardware.camera2.TotalCaptureResult
import android.media.Image
import android.media.ImageReader
import android.media.MediaActionSound
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.HandlerThread
import android.os.Looper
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
import androidx.compose.foundation.combinedClickable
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
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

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

enum class RawSaveMode(val label: String) {
    OFF("Off"),
    RAW("RAW"),
    RAW_JPEG("RAW+JPEG")
}

enum class Panel { NONE, RATIO, FLASH, TIMER, GRID, RAW, PRO }

enum class Ico {
    RATIO_4_3, RATIO_16_9, BOLT, BOLT_OFF, TORCH, TIMER, TIMER_OFF,
    GRID, RAW, PRO, FLIP, PAUSE, PLAY, INFO
}

val LocalDeviceRotation = compositionLocalOf { 0f }

data class LastMedia(val uri: Uri, val isVideo: Boolean)

data class LensInfo(
    val cameraId: String,
    val equivMm: Float,
    val relative: Float,
    val zoomMin: Float,
    val zoomMax: Float,
    val megapixels: Float
) {
    val segMin: Float get() = relative * zoomMin
    val segMax: Float get() = relative * zoomMax
}

data class ZoomStop(val z: Float, val label: String)

data class ManualSettings(
    val manualExposure: Boolean = false,
    val isoT: Float = 0.25f,
    val shutterT: Float = 0.5f,
    val manualFocus: Boolean = false,
    val focusDiopters: Float = 0f,
    val focusPeaking: Boolean = false,
    val zebraStripes: Boolean = false,
    val aeAfLocked: Boolean = false,
    val awbMode: Int = CameraMetadata.CONTROL_AWB_MODE_AUTO
)

data class CameraPreset(
    val slot: Int,
    val title: String,
    val ratio: CameraRatio,
    val flash: FlashOption,
    val timerSecs: Int,
    val grid: GridOption,
    val showHistogram: Boolean,
    val rawMode: RawSaveMode,
    val zoom: Float,
    val evIndex: Float,
    val manual: ManualSettings
)

data class PeakingMap(
    val cols: Int = 0,
    val rows: Int = 0,
    val active: BooleanArray = BooleanArray(0)
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is PeakingMap) return false
        return cols == other.cols && rows == other.rows && active.contentEquals(other.active)
    }

    override fun hashCode(): Int {
        var result = cols
        result = 31 * result + rows
        result = 31 * result + active.contentHashCode()
        return result
    }
}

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

inline fun <reified T : Enum<T>> SharedPreferences.getEnum(key: String, default: T): T {
    val name = getString(key, null) ?: return default
    return enumValues<T>().firstOrNull { it.name == name } ?: default
}

fun savePreset(prefs: SharedPreferences, preset: CameraPreset) {
    val p = "preset_${preset.slot}_"
    prefs.edit()
        .putString("${p}title", preset.title)
        .putString("${p}ratio", preset.ratio.name)
        .putString("${p}flash", preset.flash.name)
        .putInt("${p}timer", preset.timerSecs)
        .putString("${p}grid", preset.grid.name)
        .putBoolean("${p}hist", preset.showHistogram)
        .putString("${p}raw", preset.rawMode.name)
        .putFloat("${p}zoom", preset.zoom)
        .putFloat("${p}ev", preset.evIndex)
        .putBoolean("${p}m_exp", preset.manual.manualExposure)
        .putFloat("${p}m_iso", preset.manual.isoT)
        .putFloat("${p}m_shutter", preset.manual.shutterT)
        .putBoolean("${p}m_focus", preset.manual.manualFocus)
        .putFloat("${p}m_focusD", preset.manual.focusDiopters)
        .putBoolean("${p}m_peaking", preset.manual.focusPeaking)
        .putBoolean("${p}m_zebra", preset.manual.zebraStripes)
        .putBoolean("${p}m_lock", preset.manual.aeAfLocked)
        .putInt("${p}m_awb", preset.manual.awbMode)
        .apply()
}

fun loadPreset(prefs: SharedPreferences, slot: Int, defaultTitle: String): CameraPreset {
    val p = "preset_${slot}_"
    return CameraPreset(
        slot = slot,
        title = prefs.getString("${p}title", defaultTitle) ?: defaultTitle,
        ratio = prefs.getEnum("${p}ratio", CameraRatio.R4_3),
        flash = prefs.getEnum("${p}flash", FlashOption.OFF),
        timerSecs = prefs.getInt("${p}timer", 0),
        grid = prefs.getEnum("${p}grid", GridOption.OFF),
        showHistogram = prefs.getBoolean("${p}hist", true),
        rawMode = prefs.getEnum("${p}raw", RawSaveMode.OFF),
        zoom = prefs.getFloat("${p}zoom", 1f),
        evIndex = prefs.getFloat("${p}ev", 0f),
        manual = ManualSettings(
            manualExposure = prefs.getBoolean("${p}m_exp", false),
            isoT = prefs.getFloat("${p}m_iso", 0.25f),
            shutterT = prefs.getFloat("${p}m_shutter", 0.5f),
            manualFocus = prefs.getBoolean("${p}m_focus", false),
            focusDiopters = prefs.getFloat("${p}m_focusD", 0f),
            focusPeaking = prefs.getBoolean("${p}m_peaking", false),
            zebraStripes = prefs.getBoolean("${p}m_zebra", false),
            aeAfLocked = prefs.getBoolean("${p}m_lock", false),
            awbMode = prefs.getInt("${p}m_awb", CameraMetadata.CONTROL_AWB_MODE_AUTO)
        )
    )
}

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

@OptIn(ExperimentalCamera2Interop::class)
fun isCameraRawSupported(context: Context, camId: String?): Boolean {
    if (camId == null) return false
    return try {
        val manager = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
        val c = manager.getCameraCharacteristics(camId)
        val caps = c.get(CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES)?.toList()
            ?: emptyList()
        val rawMap = c.get(CameraCharacteristics.SCALER_STREAM_CONFIGURATION_MAP)
            ?.getOutputSizes(ImageFormat.RAW_SENSOR)
        CameraMetadata.REQUEST_AVAILABLE_CAPABILITIES_RAW in caps &&
                rawMap != null && rawMap.isNotEmpty()
    } catch (_: Exception) {
        false
    }
}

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
    } else {
        b.setCaptureRequestOption(CaptureRequest.CONTROL_AE_LOCK, s.aeAfLocked)
    }

    if (s.manualFocus && caps.manualFocus) {
        b.setCaptureRequestOption(
            CaptureRequest.CONTROL_AF_MODE, CameraMetadata.CONTROL_AF_MODE_OFF
        )
        b.setCaptureRequestOption(CaptureRequest.LENS_FOCUS_DISTANCE, s.focusDiopters)
    } else if (s.aeAfLocked) {
        b.setCaptureRequestOption(
            CaptureRequest.CONTROL_AF_MODE, CameraMetadata.CONTROL_AF_MODE_OFF
        )
    }

    b.setCaptureRequestOption(CaptureRequest.CONTROL_AWB_MODE, s.awbMode)
    b.setCaptureRequestOption(CaptureRequest.CONTROL_AWB_LOCK, s.aeAfLocked)

    Camera2CameraControl.from(camera.cameraControl).setCaptureRequestOptions(b.build())
}

fun applyEv(camera: Camera, index: Int) {
    val st = camera.cameraInfo.exposureState
    if (!st.isExposureCompensationSupported) return
    val r = st.exposureCompensationRange
    camera.cameraControl.setExposureCompensationIndex(index.coerceIn(r.lower, r.upper))
}

fun applyFlash(camera: Camera, imageCapture: ImageCapture?, option: FlashOption) {
    if (!camera.cameraInfo.hasFlashUnit()) return
    imageCapture?.flashMode = when (option) {
        FlashOption.AUTO -> ImageCapture.FLASH_MODE_AUTO
        FlashOption.ON -> ImageCapture.FLASH_MODE_ON
        else -> ImageCapture.FLASH_MODE_OFF
    }
    camera.cameraControl.enableTorch(option == FlashOption.TORCH)
}

fun setScreenBrightness(context: Context, value: Float) {
    val window = (context as? ComponentActivity)?.window ?: return
    val lp = window.attributes
    lp.screenBrightness = value
    window.attributes = lp
}

// ---------------------------------------------------------------------------
// Histogram, Focus Peaking & Zebra Stripes computation
// ---------------------------------------------------------------------------

fun computeHistogramBins(bitmap: Bitmap): IntArray {
    val bins = IntArray(256)
    val w = bitmap.width
    val h = bitmap.height
    if (w <= 0 || h <= 0) return bins

    val stepX = max(1, w / 160)
    val stepY = max(1, h / 120)
    val pixels = IntArray(w)

    var y = 0
    while (y < h) {
        bitmap.getPixels(pixels, 0, w, 0, y, w, 1)
        var x = 0
        while (x < w) {
            val c = pixels[x]
            val r = (c ushr 16) and 0xFF
            val g = (c ushr 8) and 0xFF
            val b = c and 0xFF
            val luma = ((0.2126f * r) + (0.7152f * g) + (0.0722f * b))
                .roundToInt()
                .coerceIn(0, 255)
            bins[luma]++
            x += stepX
        }
        y += stepY
    }
    return bins
}

fun computeFocusPeakingMap(bitmap: Bitmap, edgeThreshold: Int = 26): PeakingMap {
    val srcW = bitmap.width
    val srcH = bitmap.height
    if (srcW <= 1 || srcH <= 1) return PeakingMap()

    val targetW = 160
    val scale = targetW.toFloat() / srcW.toFloat()
    val w = targetW
    val h = max(2, (srcH * scale).roundToInt())

    val scaled = Bitmap.createScaledBitmap(bitmap, w, h, true)
    val pixels = IntArray(w * h)
    scaled.getPixels(pixels, 0, w, 0, 0, w, h)
    if (scaled !== bitmap) scaled.recycle()

    val luma = IntArray(w * h)
    for (i in pixels.indices) {
        val c = pixels[i]
        val r = (c ushr 16) and 0xFF
        val g = (c ushr 8) and 0xFF
        val b = c and 0xFF
        luma[i] = ((0.2126f * r) + (0.7152f * g) + (0.0722f * b)).roundToInt()
    }

    val flags = BooleanArray(w * h)
    for (y in 0 until h - 1) {
        val rowOffset = y * w
        val nextRowOffset = (y + 1) * w
        for (x in 0 until w - 1) {
            val idx = rowOffset + x
            val cur = luma[idx]
            val dx = abs(cur - luma[idx + 1])
            val dy = abs(cur - luma[nextRowOffset + x])
            if (max(dx, dy) >= edgeThreshold) {
                flags[idx] = true
            }
        }
    }

    return PeakingMap(cols = w, rows = h, active = flags)
}

fun computeZebraMap(bitmap: Bitmap, lumaThreshold: Int = 242): PeakingMap {
    val srcW = bitmap.width
    val srcH = bitmap.height
    if (srcW <= 1 || srcH <= 1) return PeakingMap()

    val targetW = 160
    val scale = targetW.toFloat() / srcW.toFloat()
    val w = targetW
    val h = max(2, (srcH * scale).roundToInt())

    val scaled = Bitmap.createScaledBitmap(bitmap, w, h, true)
    val pixels = IntArray(w * h)
    scaled.getPixels(pixels, 0, w, 0, 0, w, h)
    if (scaled !== bitmap) scaled.recycle()

    val flags = BooleanArray(w * h)
    for (y in 0 until h) {
        val rowOffset = y * w
        for (x in 0 until w) {
            val idx = rowOffset + x
            val c = pixels[idx]
            val r = (c ushr 16) and 0xFF
            val g = (c ushr 8) and 0xFF
            val b = c and 0xFF
            val luma = ((0.2126f * r) + (0.7152f * g) + (0.0722f * b)).roundToInt()
            if (luma >= lumaThreshold && ((x + y) / 3) % 2 == 0) {
                flags[idx] = true
            }
        }
    }

    return PeakingMap(cols = w, rows = h, active = flags)
}

// ---------------------------------------------------------------------------
// Lenses (ultrawide / main / telephoto / periscope)
// ---------------------------------------------------------------------------

@OptIn(ExperimentalCamera2Interop::class)
fun cameraIdOf(camera: Camera): String = Camera2CameraInfo.from(camera.cameraInfo).cameraId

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

    val usable = raw.filter { it.megapixels >= 2.5f }.ifEmpty { raw }
    val main = usable.minByOrNull { abs(ln(it.equivMm / 25f)) } ?: return emptyList()

    val withRelative = usable
        .map {
            it.copy(relative = if (it.cameraId == main.cameraId) 1f else it.equivMm / main.equivMm)
        }
        .sortedBy { it.relative }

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

fun pickLens(lenses: List<LensInfo>, z: Float): LensInfo? {
    if (lenses.isEmpty()) return null
    val inRange = lenses.filter { z >= it.segMin * 0.99f && z <= it.segMax * 1.01f }
    val pool = inRange.ifEmpty { lenses }

    pool.filter { it.zoomMin < 0.99f }.maxByOrNull { it.segMax }?.let { return it }

    val notTooWide = pool.filter { it.relative <= z * 1.02f }
    return notTooWide.maxByOrNull { it.relative } ?: pool.minByOrNull { it.relative }
}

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

        val shutterSound = remember {
            MediaActionSound().apply {
                load(MediaActionSound.SHUTTER_CLICK)
            }
        }
        DisposableEffect(shutterSound) {
            onDispose { shutterSound.release() }
        }

        // ----- Settings that are remembered between launches -----
        var ratio by remember { mutableStateOf(prefs.getEnum("ratio", CameraRatio.R4_3)) }
        var videoQ by remember { mutableStateOf(prefs.getEnum("videoQ", VideoQ.FHD)) }
        var isVideo by remember { mutableStateOf(prefs.getBoolean("isVideo", false)) }
        var useFront by remember { mutableStateOf(prefs.getBoolean("useFront", false)) }
        var timerSecs by remember { mutableIntStateOf(prefs.getInt("timerSecs", 0)) }
        var grid by remember { mutableStateOf(prefs.getEnum("grid", GridOption.OFF)) }
        var showHistogram by remember { mutableStateOf(prefs.getBoolean("showHistogram", true)) }
        var rawMode by remember { mutableStateOf(prefs.getEnum("rawMode", RawSaveMode.OFF)) }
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
                    focusPeaking = prefs.getBoolean("m_peaking", false),
                    zebraStripes = prefs.getBoolean("m_zebra", false),
                    aeAfLocked = prefs.getBoolean("m_lock", false),
                    awbMode = prefs.getInt("m_awb", CameraMetadata.CONTROL_AWB_MODE_AUTO)
                )
            )
        }

        var presets by remember {
            mutableStateOf(
                listOf(
                    loadPreset(prefs, 1, "Preset 1"),
                    loadPreset(prefs, 2, "Preset 2"),
                    loadPreset(prefs, 3, "Preset 3")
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
        var flashAnimNonce by remember { mutableIntStateOf(0) }
        // RAW capture pauses CameraX for a moment; bumping cameraEpoch restarts the preview
        var rawBusy by remember { mutableStateOf(false) }
        var cameraEpoch by remember { mutableIntStateOf(0) }
        var histogramBins by remember { mutableStateOf(IntArray(256)) }
        var focusPeakingMap by remember { mutableStateOf(PeakingMap()) }
        var zebraMap by remember { mutableStateOf(PeakingMap()) }

        // ----- Phone rotation -----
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
        var zoom by remember { mutableFloatStateOf(1f) }
        var lenses by remember { mutableStateOf<List<LensInfo>>(emptyList()) }
        var lensId by remember { mutableStateOf<String?>(null) }
        var activeCamId by remember { mutableStateOf<String?>(null) }
        var switching by remember { mutableStateOf(false) }
        var zoomAnimJob by remember { mutableStateOf<Job?>(null) }

        val rawSupportedOnActive = remember(activeCamId, useFront, isVideo) {
            !isVideo && isCameraRawSupported(context, activeCamId)
        }
        val effectiveRawMode = if (rawSupportedOnActive) rawMode else RawSaveMode.OFF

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

        // ----- Transition animation state -----
        var freeze by remember { mutableStateOf<ImageBitmap?>(null) }
        var flipping by remember { mutableStateOf(false) }
        var transitionJob by remember { mutableStateOf<Job?>(null) }
        var failsafeJob by remember { mutableStateOf<Job?>(null) }
        val freezeAlpha = remember { Animatable(0f) }
        val freezeBlur = remember { Animatable(0f) }
        val flipAngle = remember { Animatable(0f) }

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

        val gMin = lenses.minOfOrNull { it.segMin }
            ?: camera?.cameraInfo?.zoomState?.value?.minZoomRatio ?: 1f
        val gMax = (lenses.maxOfOrNull { it.segMax }
            ?: camera?.cameraInfo?.zoomState?.value?.maxZoomRatio ?: 1f).coerceAtMost(100f)
        val stops = remember(lenses, gMin, gMax) { buildStops(lenses, gMin, gMax) }

        // ----- Effects -----

        LaunchedEffect(
            ratio, videoQ, isVideo, useFront, timerSecs, grid, showHistogram, rawMode, flash, evIndex, manual
        ) {
            prefs.edit()
                .putString("ratio", ratio.name)
                .putString("videoQ", videoQ.name)
                .putBoolean("isVideo", isVideo)
                .putBoolean("useFront", useFront)
                .putInt("timerSecs", timerSecs)
                .putString("grid", grid.name)
                .putBoolean("showHistogram", showHistogram)
                .putString("rawMode", rawMode.name)
                .putString("flash", flash.name)
                .putFloat("evIndex", evIndex)
                .putBoolean("m_exp", manual.manualExposure)
                .putFloat("m_iso", manual.isoT)
                .putFloat("m_shutter", manual.shutterT)
                .putBoolean("m_focus", manual.manualFocus)
                .putFloat("m_focusD", manual.focusDiopters)
                .putBoolean("m_peaking", manual.focusPeaking)
                .putBoolean("m_zebra", manual.zebraStripes)
                .putBoolean("m_lock", manual.aeAfLocked)
                .putInt("m_awb", manual.awbMode)
                .apply()
        }

        LaunchedEffect(showHistogram, isRecording) {
            while (showHistogram) {
                val bmp = previewRef?.bitmap
                if (bmp != null) {
                    val computed = withContext(Dispatchers.Default) {
                        computeHistogramBins(bmp)
                    }
                    histogramBins = computed
                }
                delay(250)
            }
        }

        LaunchedEffect(manual.focusPeaking, isRecording) {
            while (manual.focusPeaking) {
                val bmp = previewRef?.bitmap
                if (bmp != null) {
                    focusPeakingMap = withContext(Dispatchers.Default) {
                        computeFocusPeakingMap(bmp)
                    }
                }
                delay(150)
            }
            if (!manual.focusPeaking) {
                focusPeakingMap = PeakingMap()
            }
        }

        LaunchedEffect(manual.zebraStripes, isRecording) {
            while (manual.zebraStripes) {
                val bmp = previewRef?.bitmap
                if (bmp != null) {
                    zebraMap = withContext(Dispatchers.Default) {
                        computeZebraMap(bmp)
                    }
                }
                delay(160)
            }
            if (!manual.zebraStripes) {
                zebraMap = PeakingMap()
            }
        }

        LaunchedEffect(isRecording) {
            recordSeconds = 0
            while (isRecording) {
                delay(1000)
                if (!isPaused) recordSeconds++
            }
        }

        LaunchedEffect(Unit) {
            lastMedia = withContext(Dispatchers.IO) { queryLatestMedia(context) }
        }

        LaunchedEffect(useFront) {
            lenses = withContext(Dispatchers.IO) {
                try {
                    val provider = ProcessCameraProvider.getInstance(context).get()
                    discoverLenses(provider, useFront)
                } catch (_: Exception) {
                    emptyList()
                }
            }
        }

        LaunchedEffect(isVideo) {
            if (isVideo && ContextCompat.checkSelfPermission(
                    context, Manifest.permission.RECORD_AUDIO
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                audioLauncher.launch(Manifest.permission.RECORD_AUDIO)
            }
        }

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

        LaunchedEffect(deviceRotation, imageCapture, videoCapture) {
            imageCapture?.targetRotation = deviceRotation
            if (!isRecording) videoCapture?.targetRotation = deviceRotation
        }

        // ----- Actions -----

        fun togglePanel(p: Panel) {
            openPanel = if (openPanel == p) Panel.NONE else p
        }

        fun playShutterFeedback() {
            shutterSound.play(MediaActionSound.SHUTTER_CLICK)
            flashAnimNonce++
        }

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
            failsafeJob?.cancel()
            failsafeJob = scope.launch {
                delay(3500)
                freezeAlpha.animateTo(0f, tween(200))
                freeze = null
                flipping = false
            }
        }

        fun applyZoom(requested: Float) {
            val lo = lenses.minOfOrNull { it.segMin }
                ?: camera?.cameraInfo?.zoomState?.value?.minZoomRatio ?: 1f
            val hi = (lenses.maxOfOrNull { it.segMax }
                ?: camera?.cameraInfo?.zoomState?.value?.maxZoomRatio ?: 1f).coerceAtMost(100f)

            val active = lenses.firstOrNull { it.cameraId == activeCamId }
            var z = requested.coerceIn(lo, max(lo, hi))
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

        fun applyPresetToCamera(preset: CameraPreset) {
            if (preset.ratio != ratio) {
                beginTransition(false)
                ratio = preset.ratio
            }
            flash = normalizeFlash(preset.flash, useFront, isVideo)
            timerSecs = preset.timerSecs
            grid = preset.grid
            showHistogram = preset.showHistogram
            rawMode = preset.rawMode
            evIndex = preset.evIndex
            manual = preset.manual
            applyZoom(preset.zoom)
            camera?.let { cam ->
                applyEv(cam, preset.evIndex.roundToInt())
                applyManualSettings(cam, preset.manual)
                if (!useFront) applyFlash(cam, imageCapture, flash)
            }
            Toast.makeText(context, "Applied ${preset.title}", Toast.LENGTH_SHORT).show()
        }

        fun saveCurrentToPreset(slot: Int) {
            val updated = CameraPreset(
                slot = slot,
                title = "Preset $slot",
                ratio = ratio,
                flash = flash,
                timerSecs = timerSecs,
                grid = grid,
                showHistogram = showHistogram,
                rawMode = rawMode,
                zoom = zoom,
                evIndex = evIndex,
                manual = manual
            )
            savePreset(prefs, updated)
            presets = presets.map { if (it.slot == slot) updated else it }
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            Toast.makeText(context, "Saved ${updated.title}", Toast.LENGTH_SHORT).show()
        }

        fun capturePhotoWithRawMode(
            cap: ImageCapture,
            mode: RawSaveMode,
            mirror: Boolean,
            toast: Boolean = true,
            onDone: (Uri?) -> Unit
        ) {
            val targetCamId = activeCamId
            if (mode == RawSaveMode.RAW || mode == RawSaveMode.RAW_JPEG) {
                if (targetCamId != null && isCameraRawSupported(context, targetCamId)) {
                    if (rawBusy) return
                    rawBusy = true
                    scope.launch {
                        // Keep showing the last frame while the camera is handed over
                        previewRef?.bitmap?.let { bmp ->
                            transitionJob?.cancel()
                            failsafeJob?.cancel()
                            freeze = bmp.asImageBitmap()
                            flipping = false
                            freezeAlpha.snapTo(1f)
                            freezeBlur.snapTo(0f)
                            flipAngle.snapTo(0f)
                        }
                        // Safety net in case the preview never comes back
                        failsafeJob = scope.launch {
                            delay(25_000)
                            freezeAlpha.animateTo(0f, tween(200))
                            freeze = null
                            flipping = false
                            rawBusy = false
                        }

                        var savedUri: Uri? = null
                        try {
                            // Release the camera from CameraX so RAW capture can use it
                            ProcessCameraProvider.getInstance(context).get().unbindAll()
                            delay(250)
                            savedUri = captureRawAndOrJpeg(
                                context = context,
                                cameraId = targetCamId,
                                mode = mode,
                                manual = manual,
                                evIndex = evIndex.roundToInt(),
                                deviceRotation = deviceRotation,
                                toast = toast,
                                onShutter = {
                                    withContext(Dispatchers.Main) { playShutterFeedback() }
                                }
                            )
                        } finally {
                            // Restart the live preview (this also clears the frozen frame)
                            cameraEpoch++
                            rawBusy = false
                        }
                        onDone(savedUri)
                    }
                    return
                } else if (toast) {
                    Toast.makeText(
                        context,
                        "RAW not supported on this lens; saving JPEG",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
            playShutterFeedback()
            takePhoto(context, cap, mirror = mirror, toast = toast, onDone = onDone)
        }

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
                    scope.launch {
                        screenFlashing = true
                        setScreenBrightness(context, 1f)
                        delay(400)
                        capturePhotoWithRawMode(cap, effectiveRawMode, mirror = true) { uri ->
                            screenFlashing = false
                            setScreenBrightness(context, -1f)
                            if (uri != null) lastMedia = LastMedia(uri, false)
                        }
                    }
                } else {
                    capturePhotoWithRawMode(cap, effectiveRawMode, mirror = useFront) { uri ->
                        if (uri != null) lastMedia = LastMedia(uri, false)
                    }
                }
            }
        }

        fun onShutterTap() {
            when {
                // A RAW photo is still being taken: ignore extra taps
                rawBusy -> Unit
                countdown > 0 -> {
                    timerJob?.cancel()
                    countdown = 0
                }
                isVideo && isRecording -> recording?.stop()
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

        fun startBurst() {
            val cap = imageCapture ?: return
            if (isVideo || countdown > 0 || bursting || rawBusy) return
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            bursting = true
            burstCount = 0
            burstJob?.cancel()
            burstJob = scope.launch {
                while (isActive) {
                    playShutterFeedback()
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
                        epoch = cameraEpoch,
                        modifier = Modifier.fillMaxSize(),
                        onCameraReady = { cam, photo, video, pv ->
                            camera = cam
                            imageCapture = photo
                            videoCapture = video
                            previewRef = pv
                            activeCamId = cameraIdOf(cam)
                            focusTap = null
                            applyEv(cam, evIndex.roundToInt())
                            applyManualSettings(cam, manual)
                            applyFlash(cam, photo, flash)
                            applyZoom(zoom)
                        },
                        onStreaming = { pv ->
                            failsafeJob?.cancel()
                            switching = false
                            if (freeze != null) {
                                scope.launch {
                                    transitionJob?.join()
                                    if (flipping) {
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
                            applyZoom(zoom)
                        }
                    )

                    // Grid lines
                    GridOverlay(grid, Modifier.fillMaxSize())

                    // Focus peaking overlay
                    if (manual.focusPeaking) {
                        FocusPeakingOverlay(
                            peakingMap = focusPeakingMap,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    // Zebra stripes highlight warning overlay
                    if (manual.zebraStripes) {
                        ZebraStripesOverlay(
                            zebraMap = zebraMap,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    // Live histogram overlay
                    if (showHistogram) {
                        HistogramOverlay(
                            bins = histogramBins,
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(12.dp)
                                .size(width = 128.dp, height = 64.dp)
                        )
                    }

                    // Shutter flash animation overlay
                    ShutterFlashAnimation(
                        nonce = flashAnimNonce,
                        modifier = Modifier.fillMaxSize()
                    )

                    // Touch layer: tap to focus + pinch to zoom
                    Box(
                        Modifier
                            .fillMaxSize()
                            .pointerInput(manual.aeAfLocked) {
                                detectTapGestures { offset ->
                                    val cam = camera ?: return@detectTapGestures
                                    val pv = previewRef ?: return@detectTapGestures
                                    val point = pv.meteringPointFactory
                                        .createPoint(offset.x, offset.y)
                                    val builder = FocusMeteringAction.Builder(
                                        point,
                                        FocusMeteringAction.FLAG_AF or
                                                FocusMeteringAction.FLAG_AE or
                                                FocusMeteringAction.FLAG_AWB
                                    )
                                    if (manual.aeAfLocked) {
                                        builder.disableAutoCancel()
                                    } else {
                                        builder.setAutoCancelDuration(3, TimeUnit.SECONDS)
                                    }
                                    val action = builder.build()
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

                GalleryThumb(
                    media = lastMedia,
                    onClick = { lastMedia?.let { openMedia(context, it) } },
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .navigationBarsPadding()
                        .padding(start = 24.dp, bottom = 34.dp)
                        .size(56.dp)
                )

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
                        zoom = 1f
                        lensId = null
                        activeCamId = null
                        lenses = emptyList()
                        switching = false
                        flash = normalizeFlash(flash, !useFront, isVideo)
                        useFront = !useFront
                    }
                }

                // Modern zoom bar above Photo / Video with 30% opacity active circle
                if (gMax > gMin * 1.05f) {
                    ModernZoomBar(
                        zoom = zoom,
                        gMin = gMin,
                        gMax = gMax,
                        stops = stops,
                        onSelectZoom = { target ->
                            zoomAnimJob?.cancel()
                            animateZoomTo(target)
                        },
                        onScrubZoom = { scrubbed ->
                            zoomAnimJob?.cancel()
                            applyZoom(scrubbed)
                        },
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .navigationBarsPadding()
                            .padding(bottom = 148.dp)
                            .fillMaxWidth()
                    )
                }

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

                // ----- OUTSIDE-TAP LAYER -----
                if (openPanel != Panel.NONE) {
                    Box(
                        Modifier
                            .fillMaxSize()
                            .pointerInput(Unit) {
                                detectTapGestures { openPanel = Panel.NONE }
                            }
                    )
                }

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
                        .padding(horizontal = 6.dp, vertical = 6.dp),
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
                        icon = Ico.RAW,
                        badge = effectiveRawMode.label,
                        open = openPanel == Panel.RAW,
                        highlight = effectiveRawMode != RawSaveMode.OFF,
                        enabled = rawSupportedOnActive && !isRecording
                    ) { togglePanel(Panel.RAW) }

                    ToolButton(
                        icon = Ico.GRID,
                        badge = grid.label,
                        open = openPanel == Panel.GRID,
                        highlight = grid != GridOption.OFF || showHistogram
                    ) { togglePanel(Panel.GRID) }

                    ToolButton(
                        icon = Ico.PRO,
                        badge = "Pro",
                        open = openPanel == Panel.PRO,
                        highlight = manual.manualExposure || manual.manualFocus ||
                                manual.focusPeaking || manual.zebraStripes ||
                                manual.aeAfLocked ||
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

                TopPopup(openPanel == Panel.RAW) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        RawSaveMode.entries.forEach { mode ->
                            OptionChip(
                                icon = Ico.RAW,
                                label = mode.label,
                                selected = mode == rawMode
                            ) {
                                rawMode = mode
                                openPanel = Panel.NONE
                            }
                        }
                    }
                }

                TopPopup(openPanel == Panel.GRID) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
                        OptionChip(
                            icon = Ico.INFO,
                            label = if (showHistogram) "Histogram: On" else "Histogram: Off",
                            selected = showHistogram
                        ) {
                            showHistogram = !showHistogram
                        }
                    }
                }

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
                            presets = presets,
                            onApplyPreset = { applyPresetToCamera(it) },
                            onSavePreset = { saveCurrentToPreset(it) },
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

                if (manual.aeAfLocked && !isRecording) {
                    Text(
                        text = "AE / AF LOCKED",
                        color = Color(0xFFFFD54F),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .statusBarsPadding()
                            .padding(top = 68.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color.Black.copy(alpha = 0.65f))
                            .padding(horizontal = 10.dp, vertical = 3.dp)
                    )
                }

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
// Icons and reusable overlays
// ---------------------------------------------------------------------------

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
            Ico.RAW -> {
                frame(0.10f, 0.22f, 0.80f, 0.56f)
                line(0.28f, 0.62f, 0.28f, 0.38f)
                drawArc(
                    color = tint,
                    startAngle = -90f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = p(0.20f, 0.38f),
                    size = GeoSize(s * 0.18f, s * 0.14f),
                    style = stroke
                )
                line(0.52f, 0.62f, 0.62f, 0.38f)
                line(0.62f, 0.38f, 0.72f, 0.62f)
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

@Composable
fun FocusPeakingOverlay(
    peakingMap: PeakingMap,
    modifier: Modifier = Modifier,
    peakColor: Color = Color(0xFF00E5FF)
) {
    Canvas(modifier = modifier) {
        val cols = peakingMap.cols
        val rows = peakingMap.rows
        val flags = peakingMap.active
        if (cols <= 0 || rows <= 0 || flags.size != cols * rows) return@Canvas

        val cellW = size.width / cols.toFloat()
        val cellH = size.height / rows.toFloat()
        val dotW = max(1.5.dp.toPx(), cellW)
        val dotH = max(1.5.dp.toPx(), cellH)

        for (y in 0 until rows) {
            val rowOffset = y * cols
            val top = y * cellH
            for (x in 0 until cols) {
                if (flags[rowOffset + x]) {
                    drawRect(
                        color = peakColor.copy(alpha = 0.85f),
                        topLeft = Offset(x * cellW, top),
                        size = GeoSize(dotW, dotH)
                    )
                }
            }
        }
    }
}

@Composable
fun ZebraStripesOverlay(
    zebraMap: PeakingMap,
    modifier: Modifier = Modifier,
    stripeColor: Color = Color(0xFFFF5252)
) {
    Canvas(modifier = modifier) {
        val cols = zebraMap.cols
        val rows = zebraMap.rows
        val flags = zebraMap.active
        if (cols <= 0 || rows <= 0 || flags.size != cols * rows) return@Canvas

        val cellW = size.width / cols.toFloat()
        val cellH = size.height / rows.toFloat()

        for (y in 0 until rows) {
            val rowOffset = y * cols
            val top = y * cellH
            for (x in 0 until cols) {
                if (flags[rowOffset + x]) {
                    val left = x * cellW
                    drawLine(
                        color = stripeColor.copy(alpha = 0.8f),
                        start = Offset(left, top + cellH),
                        end = Offset(left + cellW, top),
                        strokeWidth = max(1.5.dp.toPx(), min(cellW, cellH) * 0.75f),
                        cap = StrokeCap.Round
                    )
                }
            }
        }
    }
}

@Composable
fun ShutterFlashAnimation(nonce: Int, modifier: Modifier = Modifier) {
    val flashAlpha = remember { Animatable(0f) }

    LaunchedEffect(nonce) {
        if (nonce > 0) {
            flashAlpha.snapTo(0.75f)
            flashAlpha.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 150)
            )
        }
    }

    if (flashAlpha.value > 0.005f) {
        Box(
            modifier = modifier.background(Color.White.copy(alpha = flashAlpha.value))
        )
    }
}

@Composable
fun HistogramOverlay(bins: IntArray, modifier: Modifier = Modifier) {
    Canvas(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(Color.Black.copy(alpha = 0.55f))
            .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(8.dp))
            .padding(4.dp)
    ) {
        if (bins.size != 256) return@Canvas
        val peak = bins.maxOrNull()?.coerceAtLeast(1) ?: 1
        val w = size.width
        val h = size.height
        val step = w / 255f

        val fillPath = Path().apply {
            moveTo(0f, h)
            for (i in 0 until 256) {
                val norm = (bins[i].toFloat() / peak).coerceIn(0f, 1f)
                val x = i * step
                val y = h - (norm * h * 0.92f)
                lineTo(x, y)
            }
            lineTo(w, h)
            close()
        }

        val strokePath = Path().apply {
            for (i in 0 until 256) {
                val norm = (bins[i].toFloat() / peak).coerceIn(0f, 1f)
                val x = i * step
                val y = h - (norm * h * 0.92f)
                if (i == 0) moveTo(x, y) else lineTo(x, y)
            }
        }

        drawPath(fillPath, color = Color.White.copy(alpha = 0.28f))
        drawPath(strokePath, color = Color.White.copy(alpha = 0.85f), style = Stroke(width = 1.2.dp.toPx()))
    }
}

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
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(24.dp))
            .padding(horizontal = 10.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        ToolIcon(icon, tint = if (highlight) Color(0xFFFFD54F) else Color.White)
        Text(text = badge ?: " ", color = Color.White, fontSize = 9.sp, maxLines = 1)
    }
}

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

@Composable
fun ModernZoomBar(
    zoom: Float,
    gMin: Float,
    gMax: Float,
    stops: List<ZoomStop>,
    onSelectZoom: (Float) -> Unit,
    onScrubZoom: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeStop = stops.minByOrNull { abs(ln(zoom / it.z)) }

    Column(
        modifier = modifier
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(Color.Black.copy(alpha = 0.45f))
            .padding(horizontal = 10.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier
                .horizontalScroll(rememberScrollState())
                .pointerInput(gMin, gMax) {
                    detectTapGestures { }
                },
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            stops.forEach { stop ->
                val isSelected = activeStop == stop && abs(ln(zoom / stop.z)) < 0.16f
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(
                            if (isSelected) Color.White.copy(alpha = 0.30f)
                            else Color.Transparent
                        )
                        .clickable { onSelectZoom(stop.z) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stop.label,
                        color = if (isSelected) Color.White else Color.White.copy(alpha = 0.82f),
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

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
                } catch (_: Exception) {
                    null
                }
            }
        }
    }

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
    epoch: Int,
    modifier: Modifier = Modifier,
    onCameraReady: (Camera, ImageCapture?, VideoCapture<Recorder>?, PreviewView) -> Unit,
    onStreaming: (PreviewView) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = context as ComponentActivity

    // epoch changes whenever the camera must be restarted (e.g. after a RAW capture)
    key(ratio, useFront, isVideo, videoQuality, lensId, epoch) {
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
                        val ic = ImageCapture.Builder()
                            .setResolutionSelector(selector)
                            .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                            .build()

                        photoCase = ic
                        useCases = arrayOf(preview, ic)
                    }

                    val camera = try {
                        provider.bindToLifecycle(
                            lifecycleOwner,
                            buildSelector(useFront, lensId),
                            *useCases
                        )
                    } catch (_: IllegalArgumentException) {
                        provider.bindToLifecycle(
                            lifecycleOwner,
                            buildSelector(useFront, null),
                            *useCases
                        )
                    }

                    onCameraReady(camera, photoCase, videoCase, previewView)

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

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun ProControls(
    camera: Camera,
    evIndex: Float,
    onEvIndexChange: (Float) -> Unit,
    manual: ManualSettings,
    onManualChange: (ManualSettings) -> Unit,
    presets: List<CameraPreset>,
    onApplyPreset: (CameraPreset) -> Unit,
    onSavePreset: (Int) -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier
) {
    val caps = remember(camera) { readManualCaps(camera) }

    val evState = camera.cameraInfo.exposureState
    val evRange = evState.exposureCompensationRange
    val evStep = evState.exposureCompensationStep.toFloat()

    Column(
        modifier = modifier
            .heightIn(max = 360.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        SwitchRow("AE / AF Lock", manual.aeAfLocked) {
            onManualChange(manual.copy(aeAfLocked = it))
        }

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

        SwitchRow("Focus peaking", manual.focusPeaking) {
            onManualChange(manual.copy(focusPeaking = it))
        }

        SwitchRow("Zebra stripes (highlights)", manual.zebraStripes) {
            onManualChange(manual.copy(zebraStripes = it))
        }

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

        ProLabel("Custom presets (tap = load, hold = save)")
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            presets.forEach { preset ->
                Box(
                    modifier = Modifier
                        .height(32.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.DarkGray)
                        .combinedClickable(
                            onClick = { onApplyPreset(preset) },
                            onLongClick = { onSavePreset(preset.slot) }
                        )
                        .padding(horizontal = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(preset.title, color = Color.White, fontSize = 12.sp)
                }
            }
        }

        SmallButton(
            label = "Reset to auto",
            modifier = Modifier.padding(top = 6.dp)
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
// Taking photos (JPEG + RAW / RAW&JPEG)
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
// RAW capture
// CameraX is paused while this runs: it opens the camera on its own, lets auto
// exposure / focus settle, takes the shot, saves the .dng (and .jpg), then closes
// the camera again so the live preview can restart.
// ---------------------------------------------------------------------------

// Same job as readManualCaps(camera), but straight from the camera characteristics
fun manualCapsOf(c: CameraCharacteristics): ManualCaps {
    val caps = c.get(CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES)?.toList()
        ?: emptyList()
    val iso = c.get(CameraCharacteristics.SENSOR_INFO_SENSITIVITY_RANGE)
    val exp = c.get(CameraCharacteristics.SENSOR_INFO_EXPOSURE_TIME_RANGE)
    val minFocus = c.get(CameraCharacteristics.LENS_INFO_MINIMUM_FOCUS_DISTANCE) ?: 0f

    val hasManualSensor =
        CameraMetadata.REQUEST_AVAILABLE_CAPABILITIES_MANUAL_SENSOR in caps &&
            iso != null && exp != null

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

// How much the saved picture must be rotated so it shows upright
// (sensor orientation + how the phone is held)
fun captureOrientationDegrees(chars: CameraCharacteristics, deviceRotation: Int): Int {
    val sensor = chars.get(CameraCharacteristics.SENSOR_ORIENTATION) ?: 0
    val front = chars.get(CameraCharacteristics.LENS_FACING) ==
        CameraCharacteristics.LENS_FACING_FRONT
    // Surface.ROTATION_* is counter-clockwise, the formula wants clockwise degrees
    val deviceDeg = when (deviceRotation) {
        Surface.ROTATION_90 -> 270
        Surface.ROTATION_180 -> 180
        Surface.ROTATION_270 -> 90
        else -> 0
    }
    return if (front) (sensor - deviceDeg + 360) % 360 else (sensor + deviceDeg) % 360
}

// EXIF orientation values: 1 = normal, 6 = rotate 90, 3 = rotate 180, 8 = rotate 270
fun exifOrientationOf(degrees: Int): Int = when (degrees) {
    90 -> 6
    180 -> 3
    270 -> 8
    else -> 1
}

// Puts your Pro settings (ISO, shutter, focus, white balance, EV) into a request
fun fillRawRequest(
    b: CaptureRequest.Builder,
    chars: CameraCharacteristics,
    manual: ManualSettings,
    evIndex: Int
) {
    val caps = manualCapsOf(chars)

    b.set(CaptureRequest.CONTROL_MODE, CameraMetadata.CONTROL_MODE_AUTO)
    b.set(CaptureRequest.CONTROL_AWB_MODE, manual.awbMode)

    if (manual.manualExposure && caps.manualSensor) {
        b.set(CaptureRequest.CONTROL_AE_MODE, CameraMetadata.CONTROL_AE_MODE_OFF)
        b.set(CaptureRequest.SENSOR_SENSITIVITY, caps.isoAt(manual.isoT))
        b.set(CaptureRequest.SENSOR_EXPOSURE_TIME, caps.shutterAt(manual.shutterT))
    } else {
        b.set(CaptureRequest.CONTROL_AE_MODE, CameraMetadata.CONTROL_AE_MODE_ON)
        val range = chars.get(CameraCharacteristics.CONTROL_AE_COMPENSATION_RANGE)
        val ev = if (range != null) evIndex.coerceIn(range.lower, range.upper) else 0
        b.set(CaptureRequest.CONTROL_AE_EXPOSURE_COMPENSATION, ev)
    }

    if (manual.manualFocus && caps.manualFocus) {
        b.set(CaptureRequest.CONTROL_AF_MODE, CameraMetadata.CONTROL_AF_MODE_OFF)
        b.set(CaptureRequest.LENS_FOCUS_DISTANCE, manual.focusDiopters)
    } else {
        val afModes = chars.get(CameraCharacteristics.CONTROL_AF_AVAILABLE_MODES)
        if (afModes != null &&
            afModes.contains(CameraMetadata.CONTROL_AF_MODE_CONTINUOUS_PICTURE)
        ) {
            b.set(
                CaptureRequest.CONTROL_AF_MODE,
                CameraMetadata.CONTROL_AF_MODE_CONTINUOUS_PICTURE
            )
        }
    }
}

// Opens a camera. CameraX may still be shutting it down, so try a few times.
@SuppressLint("MissingPermission")
suspend fun openCameraWithRetry(
    manager: CameraManager,
    cameraId: String,
    handler: Handler
): CameraDevice? {
    repeat(5) { attempt ->
        val device = suspendCancellableCoroutine<CameraDevice?> { cont ->
            try {
                manager.openCamera(cameraId, object : CameraDevice.StateCallback() {
                    override fun onOpened(device: CameraDevice) {
                        if (cont.isActive) cont.resume(device) else device.close()
                    }

                    override fun onDisconnected(device: CameraDevice) {
                        device.close()
                        if (cont.isActive) cont.resume(null)
                    }

                    override fun onError(device: CameraDevice, error: Int) {
                        device.close()
                        if (cont.isActive) cont.resume(null)
                    }
                }, handler)
            } catch (e: Exception) {
                if (cont.isActive) cont.resume(null)
            }
        }
        if (device != null) return device
        delay(300L * (attempt + 1))
    }
    return null
}

@Suppress("DEPRECATION")
suspend fun createSessionSuspend(
    device: CameraDevice,
    surfaces: List<Surface>,
    handler: Handler
): CameraCaptureSession? = suspendCancellableCoroutine { cont ->
    try {
        device.createCaptureSession(surfaces, object : CameraCaptureSession.StateCallback() {
            override fun onConfigured(session: CameraCaptureSession) {
                if (cont.isActive) cont.resume(session) else session.close()
            }

            override fun onConfigureFailed(session: CameraCaptureSession) {
                if (cont.isActive) cont.resume(null)
            }
        }, handler)
    } catch (e: Exception) {
        if (cont.isActive) cont.resume(null)
    }
}

// Writes the RAW image as a .dng into Pictures/ProCamera
fun saveDng(
    context: Context,
    chars: CameraCharacteristics,
    result: TotalCaptureResult,
    image: Image,
    exifOrientation: Int,
    stamp: String
): Uri? {
    val resolver = context.contentResolver
    val values = ContentValues().apply {
        put(MediaStore.MediaColumns.DISPLAY_NAME, "RAW_$stamp.dng")
        put(MediaStore.MediaColumns.MIME_TYPE, "image/x-adobe-dng")
        put(MediaStore.MediaColumns.RELATIVE_PATH, "Pictures/ProCamera")
        put(MediaStore.MediaColumns.IS_PENDING, 1)
    }
    val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
        ?: return null
    return try {
        resolver.openOutputStream(uri)?.use { out ->
            val creator = DngCreator(chars, result)
            try {
                creator.setOrientation(exifOrientation)
                creator.writeImage(out, image)
            } finally {
                creator.close()
            }
        } ?: error("no output stream")
        resolver.update(
            uri,
            ContentValues().apply { put(MediaStore.MediaColumns.IS_PENDING, 0) },
            null,
            null
        )
        uri
    } catch (e: Exception) {
        resolver.delete(uri, null, null)
        null
    }
}

// Writes the JPEG that comes with RAW+JPEG
fun saveJpegBytes(context: Context, bytes: ByteArray, stamp: String): Uri? {
    val resolver = context.contentResolver
    val values = ContentValues().apply {
        put(MediaStore.MediaColumns.DISPLAY_NAME, "IMG_$stamp.jpg")
        put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg")
        put(MediaStore.MediaColumns.RELATIVE_PATH, "Pictures/ProCamera")
        put(MediaStore.MediaColumns.IS_PENDING, 1)
    }
    val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
        ?: return null
    return try {
        resolver.openOutputStream(uri)?.use { it.write(bytes) } ?: error("no output stream")
        resolver.update(
            uri,
            ContentValues().apply { put(MediaStore.MediaColumns.IS_PENDING, 0) },
            null,
            null
        )
        uri
    } catch (e: Exception) {
        resolver.delete(uri, null, null)
        null
    }
}

@SuppressLint("MissingPermission")
suspend fun captureRawAndOrJpeg(
    context: Context,
    cameraId: String,
    mode: RawSaveMode,
    manual: ManualSettings,
    evIndex: Int,
    deviceRotation: Int,
    toast: Boolean = true,
    onShutter: suspend () -> Unit = {}
): Uri? = withContext(Dispatchers.IO) {
    val manager = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
    val chars = manager.getCameraCharacteristics(cameraId)
    val map = chars.get(CameraCharacteristics.SCALER_STREAM_CONFIGURATION_MAP)
        ?: return@withContext null

    val rawSize = map.getOutputSizes(ImageFormat.RAW_SENSOR)
        ?.maxByOrNull { it.width * it.height }
        ?: return@withContext null

    val saveJpeg = mode == RawSaveMode.RAW_JPEG
    val jpegSize = if (saveJpeg) {
        map.getOutputSizes(ImageFormat.JPEG)?.maxByOrNull { it.width * it.height }
    } else null

    // A small throw-away preview stream, only used to let exposure / focus settle
    val dummySizes = map.getOutputSizes(SurfaceTexture::class.java)
        ?: return@withContext null
    val dummySize = dummySizes
        .filter { it.width <= 800 && it.height <= 600 }
        .maxByOrNull { it.width * it.height }
        ?: dummySizes.minByOrNull { it.width * it.height }
        ?: return@withContext null

    val orientation = captureOrientationDegrees(chars, deviceRotation)
    val capsNow = manualCapsOf(chars)
    val manualAe = manual.manualExposure && capsNow.manualSensor
    val manualAf = manual.manualFocus && capsNow.manualFocus

    val thread = HandlerThread("procamera-raw").also { it.start() }
    val handler = Handler(thread.looper)

    val rawReader =
        ImageReader.newInstance(rawSize.width, rawSize.height, ImageFormat.RAW_SENSOR, 2)
    val jpegReader = jpegSize?.let {
        ImageReader.newInstance(it.width, it.height, ImageFormat.JPEG, 2)
    }
    val texture = SurfaceTexture(0).apply {
        setDefaultBufferSize(dummySize.width, dummySize.height)
    }
    val dummySurface = Surface(texture)

    val resultDef = CompletableDeferred<TotalCaptureResult?>()
    val rawImageDef = CompletableDeferred<Image?>()
    val jpegBytesDef = CompletableDeferred<ByteArray?>()

    rawReader.setOnImageAvailableListener({ reader ->
        val img = reader.acquireNextImage()
        if (img != null && !rawImageDef.complete(img)) img.close()
    }, handler)

    jpegReader?.setOnImageAvailableListener({ reader ->
        val img = reader.acquireNextImage()
        if (img != null) {
            try {
                val buf = img.planes[0].buffer
                val bytes = ByteArray(buf.remaining())
                buf.get(bytes)
                jpegBytesDef.complete(bytes)
            } finally {
                img.close()
            }
        }
    }, handler)

    var device: CameraDevice? = null
    var session: CameraCaptureSession? = null
    var dngUri: Uri? = null
    var jpegUri: Uri? = null

    try {
        withTimeoutOrNull(15_000L) {
            val dev = openCameraWithRetry(manager, cameraId, handler) ?: return@withTimeoutOrNull
            device = dev

            val outputs = buildList {
                add(rawReader.surface)
                jpegReader?.let { add(it.surface) }
            }
            var warmUp = true
            var created = createSessionSuspend(dev, listOf(dummySurface) + outputs, handler)
            if (created == null) {
                // Some phones refuse an extra preview stream next to RAW: skip the warm-up then
                warmUp = false
                created = createSessionSuspend(dev, outputs, handler)
            }
            val sess = created ?: return@withTimeoutOrNull
            session = sess

            if (warmUp) {
                // 1) Let auto exposure / focus settle (about half a second to two seconds)
                val ready = CompletableDeferred<Unit>()
                var frames = 0
                val previewRequest = dev.createCaptureRequest(CameraDevice.TEMPLATE_PREVIEW).apply {
                    addTarget(dummySurface)
                    fillRawRequest(this, chars, manual, evIndex)
                }.build()

                sess.setRepeatingRequest(
                    previewRequest,
                    object : CameraCaptureSession.CaptureCallback() {
                        override fun onCaptureCompleted(
                            session: CameraCaptureSession,
                            request: CaptureRequest,
                            result: TotalCaptureResult
                        ) {
                            frames++
                            val ae = result.get(CaptureResult.CONTROL_AE_STATE)
                            val af = result.get(CaptureResult.CONTROL_AF_STATE)
                            val aeOk = manualAe || ae == null ||
                                ae == CaptureResult.CONTROL_AE_STATE_CONVERGED ||
                                ae == CaptureResult.CONTROL_AE_STATE_LOCKED ||
                                ae == CaptureResult.CONTROL_AE_STATE_FLASH_REQUIRED
                            val afOk = manualAf || af == null ||
                                (af != CaptureResult.CONTROL_AF_STATE_PASSIVE_SCAN &&
                                    af != CaptureResult.CONTROL_AF_STATE_ACTIVE_SCAN)
                            if (frames >= 8 && aeOk && afOk) ready.complete(Unit)
                        }
                    },
                    handler
                )
                withTimeoutOrNull(2_500L) { ready.await() }
                sess.stopRepeating()
            }

            // 2) The real shot
            val stillRequest = dev.createCaptureRequest(CameraDevice.TEMPLATE_STILL_CAPTURE)
                .apply {
                    addTarget(rawReader.surface)
                    jpegReader?.let { addTarget(it.surface) }
                    fillRawRequest(this, chars, manual, evIndex)
                    set(CaptureRequest.JPEG_ORIENTATION, orientation)
                    set(CaptureRequest.JPEG_QUALITY, 95.toByte())
                }.build()

            onShutter()

            sess.capture(
                stillRequest,
                object : CameraCaptureSession.CaptureCallback() {
                    override fun onCaptureCompleted(
                        session: CameraCaptureSession,
                        request: CaptureRequest,
                        result: TotalCaptureResult
                    ) {
                        resultDef.complete(result)
                    }

                    override fun onCaptureFailed(
                        session: CameraCaptureSession,
                        request: CaptureRequest,
                        failure: CaptureFailure
                    ) {
                        resultDef.complete(null)
                        rawImageDef.complete(null)
                        jpegBytesDef.complete(null)
                    }
                },
                handler
            )

            // 3) Save the files
            val result = resultDef.await()
            val rawImage = rawImageDef.await()
            val jpegBytes = if (jpegReader != null) jpegBytesDef.await() else null
            val stamp = SimpleDateFormat("yyyyMMdd_HHmmss_SSS", Locale.US)
                .format(System.currentTimeMillis())

            try {
                if (result != null && rawImage != null) {
                    dngUri = saveDng(
                        context, chars, result, rawImage, exifOrientationOf(orientation), stamp
                    )
                }
            } finally {
                rawImage?.close()
            }
            if (jpegBytes != null) {
                jpegUri = saveJpegBytes(context, jpegBytes, stamp)
            }
        }
    } finally {
        try { session?.close() } catch (_: Exception) {}
        try { device?.close() } catch (_: Exception) {}
        try { rawReader.close() } catch (_: Exception) {}
        try { jpegReader?.close() } catch (_: Exception) {}
        try { dummySurface.release() } catch (_: Exception) {}
        try { texture.release() } catch (_: Exception) {}
        thread.quitSafely()
        // give the camera a moment to be fully released before CameraX takes it back
        withContext(NonCancellable) { delay(150) }
    }

    val primary = dngUri ?: jpegUri
    withContext(Dispatchers.Main) {
        if (primary == null) {
            Toast.makeText(context, "RAW capture failed", Toast.LENGTH_SHORT).show()
        } else if (toast) {
            val msg = if (saveJpeg) {
                "Saved RAW + JPEG to Pictures/ProCamera"
            } else {
                "Saved RAW (.dng) to Pictures/ProCamera"
            }
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
        }
    }
    primary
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

fun openMedia(context: Context, media: LastMedia) {
    val intent = Intent(Intent.ACTION_VIEW).apply {
        setDataAndType(media.uri, if (media.isVideo) "video/*" else "image/*")
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    try {
        context.startActivity(intent)
    } catch (_: ActivityNotFoundException) {
        Toast.makeText(context, "No app found to open this", Toast.LENGTH_SHORT).show()
    }
}
