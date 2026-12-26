package com.photobooth.vintage

import android.Manifest
import android.content.ContentValues
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.media.MediaScannerConnection
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.lifecycleScope
import androidx.print.PrintHelper
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class MainActivity : AppCompatActivity() {

    private class RawShot(val jpeg: ByteArray, val rotationDegrees: Int)

    private lateinit var previewView: PreviewView
    private lateinit var countdownText: TextView
    private lateinit var shotLabel: TextView
    private lateinit var hintText: TextView
    private lateinit var startScreen: View
    private lateinit var startButton: Button
    private lateinit var startMessage: TextView
    private lateinit var versionText: TextView
    private lateinit var reviewScreen: View
    private lateinit var stripImage: ImageView
    private lateinit var savedText: TextView
    private lateinit var redoButton: Button
    private lateinit var printButton: Button
    private lateinit var flashOverlay: View

    private var imageCapture: ImageCapture? = null
    private var sessionJob: Job? = null
    private var currentStrip: Bitmap? = null

    // Android 9 (your OnePlus 5T) needs the storage permission to save into the gallery.
    private val requiredPermissions: Array<String> =
        if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.P) {
            arrayOf(Manifest.permission.CAMERA, Manifest.permission.WRITE_EXTERNAL_STORAGE)
        } else {
            arrayOf(Manifest.permission.CAMERA)
        }

    private val permissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
            if (hasAllPermissions()) {
                startMessage.text = ""
                startCamera()
            } else {
                startMessage.text =
                    "Camera and storage permission are needed.\n" +
                        "Allow them in Settings > Apps > Photobooth > Permissions, then tap START."
            }
        }

    // ------------------------------------------------------------------ lifecycle

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Keep the screen on for as long as the app is in front.
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        setContentView(R.layout.activity_main)

        previewView = findViewById(R.id.previewView)
        countdownText = findViewById(R.id.countdownText)
        shotLabel = findViewById(R.id.shotLabel)
        hintText = findViewById(R.id.hintText)
        startScreen = findViewById(R.id.startScreen)
        startButton = findViewById(R.id.startButton)
        startMessage = findViewById(R.id.startMessage)
        versionText = findViewById(R.id.versionText)
        findViewById<TextView>(R.id.taglineText).text = "${Config.SHOT_COUNT} shots · one strip"
        versionText.text = try {
            "v" + packageManager.getPackageInfo(packageName, 0).versionName
        } catch (e: Exception) {
            ""
        }
        reviewScreen = findViewById(R.id.reviewScreen)
        stripImage = findViewById(R.id.stripImage)
        savedText = findViewById(R.id.savedText)
        redoButton = findViewById(R.id.redoButton)
        printButton = findViewById(R.id.printButton)
        flashOverlay = findViewById(R.id.flashOverlay)

        previewView.implementationMode = PreviewView.ImplementationMode.COMPATIBLE

        startButton.setOnClickListener { onStartPressed() }
        redoButton.setOnClickListener { beginSession() }
        printButton.setOnClickListener { printStrip() }

        showStartScreen()

        if (hasAllPermissions()) startCamera() else permissionLauncher.launch(requiredPermissions)
    }

    override fun onResume() {
        super.onResume()
        // If we come back from the print dialog and the review screen is still up, make it usable again.
        if (reviewScreen.visibility == View.VISIBLE) setReviewButtonsEnabled(true)
    }

    override fun onStop() {
        super.onStop()
        // Leaving the app mid-session: abandon it cleanly (the camera is closed while we're in the background).
        if (sessionJob?.isActive == true) {
            sessionJob?.cancel()
            flashOverlay.visibility = View.GONE
            setScreenBrightness(WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE)
            showStartScreen()
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) hideSystemBars()
    }

    private fun hideSystemBars() {
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.systemBars())
    }

    // ------------------------------------------------------------------ permissions + camera

    private fun hasAllPermissions(): Boolean =
        requiredPermissions.all {
            ContextCompat.checkSelfPermission(this, it) == PackageManager.PERMISSION_GRANTED
        }

    private fun startCamera() {
        val providerFuture = ProcessCameraProvider.getInstance(this)
        providerFuture.addListener({
            try {
                val provider = providerFuture.get()

                val preview = Preview.Builder().build()
                preview.setSurfaceProvider(previewView.surfaceProvider)

                // We do our own flash (white screen), so the hardware flash stays off.
                val capture = ImageCapture.Builder()
                    .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                    .setFlashMode(ImageCapture.FLASH_MODE_OFF)
                    .build()

                provider.unbindAll()
                provider.bindToLifecycle(this, CameraSelector.DEFAULT_FRONT_CAMERA, preview, capture)
                imageCapture = capture
            } catch (e: Exception) {
                startMessage.text = "Couldn't open the front camera: ${e.message}"
            }
        }, ContextCompat.getMainExecutor(this))
    }

    private fun onStartPressed() {
        if (!hasAllPermissions()) {
            permissionLauncher.launch(requiredPermissions)
            return
        }
        if (imageCapture == null) {
            startCamera()
            startMessage.text = "Camera is warming up... tap START again."
            return
        }
        beginSession()
    }

    // ------------------------------------------------------------------ the photobooth session

    private fun beginSession() {
        sessionJob?.cancel()
        sessionJob = lifecycleScope.launch {
            startScreen.visibility = View.GONE
            reviewScreen.visibility = View.GONE
            currentStrip = null
            stripImage.setImageDrawable(null)

            val photos = ArrayList<Bitmap>()
            try {
                for (i in 1..Config.SHOT_COUNT) {
                    shotLabel.text = "PHOTO $i OF ${Config.SHOT_COUNT}"
                    hintText.text = "Look at the camera and smile!"

                    runCountdown()
                    val raw = flashAndCapture()

                    hintText.text =
                        if (i < Config.SHOT_COUNT) "Nice! Get ready for the next one..." else "Developing your strip..."
                    photos += withContext(Dispatchers.Default) {
                        VintageFilter.develop(raw.jpeg, raw.rotationDegrees, Config.PHOTO_W, Config.PHOTO_H)
                    }
                    if (i < Config.SHOT_COUNT) delay(Config.PAUSE_BETWEEN_SHOTS_MS)
                }

                val strip = withContext(Dispatchers.Default) { StripMaker.compose(photos) }
                val saved = withContext(Dispatchers.IO) { saveToGallery(strip) }
                currentStrip = strip
                showReview(strip, saved)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                showStartScreen("Something went wrong: ${e.message}")
            }
        }
    }

    private suspend fun runCountdown() {
        for (n in Config.COUNTDOWN_SECONDS downTo 1) {
            countdownText.text = n.toString()
            countdownText.alpha = 1f
            countdownText.scaleX = 1.5f
            countdownText.scaleY = 1.5f
            countdownText.animate().scaleX(1f).scaleY(1f).alpha(0.7f).setDuration(900).start()
            delay(1000)
        }
        countdownText.text = ""
    }

    /**
     * The OnePlus 5T has no front flash LED, so the "flash" is the screen itself:
     * full-white at maximum brightness, a beat before the shutter fires.
     */
    private suspend fun flashAndCapture(): RawShot {
        setScreenBrightness(1f)
        flashOverlay.animate().cancel()
        flashOverlay.alpha = 1f
        flashOverlay.visibility = View.VISIBLE
        try {
            delay(Config.FLASH_LEAD_MS)
            return takePhoto()
        } finally {
            flashOverlay.animate().alpha(0f).setDuration(250).withEndAction {
                flashOverlay.visibility = View.GONE
            }.start()
            setScreenBrightness(WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE)
        }
    }

    private suspend fun takePhoto(): RawShot = suspendCancellableCoroutine { cont ->
        val capture = imageCapture
        if (capture == null) {
            cont.resumeWithException(IllegalStateException("Camera isn't ready"))
            return@suspendCancellableCoroutine
        }
        capture.takePicture(
            ContextCompat.getMainExecutor(this),
            object : ImageCapture.OnImageCapturedCallback() {
                override fun onCaptureSuccess(image: ImageProxy) {
                    try {
                        val buffer = image.planes[0].buffer
                        val bytes = ByteArray(buffer.remaining())
                        buffer.get(bytes)
                        val rotation = image.imageInfo.rotationDegrees
                        if (cont.isActive) cont.resume(RawShot(bytes, rotation))
                    } catch (t: Throwable) {
                        if (cont.isActive) cont.resumeWithException(t)
                    } finally {
                        image.close()
                    }
                }

                override fun onError(exception: ImageCaptureException) {
                    if (cont.isActive) cont.resumeWithException(exception)
                }
            }
        )
    }

    private fun setScreenBrightness(value: Float) {
        val lp = window.attributes
        lp.screenBrightness = value
        window.attributes = lp
    }

    // ------------------------------------------------------------------ screens

    private fun showStartScreen(message: String = "") {
        reviewScreen.visibility = View.GONE
        startMessage.text = message
        countdownText.text = ""
        currentStrip = null
        stripImage.setImageDrawable(null)
        startScreen.visibility = View.VISIBLE
    }

    private fun showReview(strip: Bitmap, saved: Boolean) {
        stripImage.setImageBitmap(strip)
        savedText.text =
            if (saved) "Saved to your gallery (Pictures/${Config.GALLERY_FOLDER})"
            else "Couldn't save to the gallery - check the storage permission"
        setReviewButtonsEnabled(true)
        reviewScreen.visibility = View.VISIBLE
    }

    private fun setReviewButtonsEnabled(enabled: Boolean) {
        redoButton.isEnabled = enabled
        printButton.isEnabled = enabled
        val a = if (enabled) 1f else 0.4f
        redoButton.alpha = a
        printButton.alpha = a
    }

    // ------------------------------------------------------------------ printing

    /**
     * Uses Android's built-in print system, so it works with any printer that has a print service
     * installed (for a Canon SELPHY on Wi-Fi: Canon Print Service or Mopria Print Service).
     */
    private fun printStrip() {
        val strip = currentStrip ?: return
        setReviewButtonsEnabled(false)
        savedText.text = "Opening the printer..."

        lifecycleScope.launch {
            try {
                val sheet = withContext(Dispatchers.Default) {
                    if (Config.COPIES > 1) StripMaker.printSheet(strip) else strip
                }
                val helper = PrintHelper(this@MainActivity)
                helper.scaleMode = PrintHelper.SCALE_MODE_FIT
                helper.colorMode = PrintHelper.COLOR_MODE_COLOR
                helper.orientation = PrintHelper.ORIENTATION_PORTRAIT
                helper.printBitmap(
                    "Photobooth strip",
                    sheet,
                    PrintHelper.OnPrintFinishCallback { showStartScreen() }
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                savedText.text = "Couldn't print: ${e.message}"
                setReviewButtonsEnabled(true)
            }
        }
    }

    // ------------------------------------------------------------------ saving

    @Suppress("DEPRECATION")
    private fun saveToGallery(bitmap: Bitmap): Boolean {
        return try {
            val name = "Photobooth_" +
                SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date()) + ".jpg"

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, name)
                    put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
                    put(
                        MediaStore.Images.Media.RELATIVE_PATH,
                        Environment.DIRECTORY_PICTURES + "/" + Config.GALLERY_FOLDER
                    )
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
                val uri = contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                    ?: return false
                val stream = contentResolver.openOutputStream(uri) ?: return false
                stream.use { bitmap.compress(Bitmap.CompressFormat.JPEG, 95, it) }
                values.clear()
                values.put(MediaStore.Images.Media.IS_PENDING, 0)
                contentResolver.update(uri, values, null, null)
                true
            } else {
                // Android 9 and older (OnePlus 5T): write the file, then tell the gallery about it.
                val dir = File(
                    Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES),
                    Config.GALLERY_FOLDER
                )
                if (!dir.exists() && !dir.mkdirs()) return false
                val file = File(dir, name)
                FileOutputStream(file).use { bitmap.compress(Bitmap.CompressFormat.JPEG, 95, it) }
                MediaScannerConnection.scanFile(
                    this, arrayOf(file.absolutePath), arrayOf("image/jpeg"), null
                )
                true
            }
        } catch (e: Exception) {
            false
        }
    }
}
