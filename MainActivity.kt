package com.sentrapulse.smartarmeasure

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.FrameLayout
import android.graphics.Color

class MainActivity : AppCompatActivity() {
    private lateinit var previewView: PreviewView
    private lateinit var overlay: MeasureOverlay
    private lateinit var status: TextView
    private lateinit var result: TextView
    private lateinit var calibrationInput: EditText
    private var pixelsPerCm: Float? = null

    private val permissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) startCamera() else status.text = "Camera permission is required to measure."
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildInterface()
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) startCamera()
        else permissionLauncher.launch(Manifest.permission.CAMERA)
    }

    private fun buildInterface() {
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setBackgroundColor(Color.rgb(16,24,32)) }
        val header = TextView(this).apply {
            text = "SMARTAR MEASURE\nCamera-based measuring tool"
            setTextColor(Color.WHITE); textSize = 20f; setPadding(20,18,20,12)
        }
        root.addView(header)
        val cameraFrame = FrameLayout(this)
        previewView = PreviewView(this).apply { scaleType = PreviewView.ScaleType.FILL_CENTER }
        overlay = MeasureOverlay(this) { a, b -> onTwoPoints(a, b) }
        cameraFrame.addView(previewView, FrameLayout.LayoutParams(-1, -1))
        cameraFrame.addView(overlay, FrameLayout.LayoutParams(-1, -1))
        root.addView(cameraFrame, LinearLayout.LayoutParams(-1, 0, 1f))
        status = TextView(this).apply { text = "Step 1: Place a known-size object on the same flat surface."; setTextColor(Color.WHITE); textSize = 14f; setPadding(16,12,16,6) }
        root.addView(status)
        calibrationInput = EditText(this).apply {
            hint = "Known reference length in cm (e.g. 10)"
            setSingleLine(true); inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL
            setTextColor(Color.WHITE); setHintTextColor(Color.LTGRAY); setPadding(16,8,16,8)
        }
        root.addView(calibrationInput)
        result = TextView(this).apply { text = "Distance: —"; setTextColor(Color.rgb(0,220,190)); textSize = 24f; setPadding(16,10,16,10) }
        root.addView(result)
        val buttons = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; setPadding(8,4,8,14) }
        val calibrate = Button(this).apply { text = "Calibrate"; setOnClickListener { overlay.beginCalibration(); status.text = "Tap the two ends of your known reference object." } }
        val measure = Button(this).apply { text = "Measure"; setOnClickListener {
            if (pixelsPerCm == null) { toast("Calibrate first using a known length."); return@setOnClickListener }
            overlay.beginMeasurement(); status.text = "Tap the start and end points to measure."; result.text = "Distance: measuring…"
        } }
        val reset = Button(this).apply { text = "Reset"; setOnClickListener { overlay.clear(); pixelsPerCm = null; result.text = "Distance: —"; status.text = "Calibration cleared. Calibrate again." } }
        buttons.addView(calibrate, LinearLayout.LayoutParams(0,-2,1f)); buttons.addView(measure, LinearLayout.LayoutParams(0,-2,1f)); buttons.addView(reset, LinearLayout.LayoutParams(0,-2,1f))
        root.addView(buttons)
        setContentView(root)
    }

    private fun onTwoPoints(a: android.graphics.PointF, b: android.graphics.PointF) {
        val px = kotlin.math.hypot((b.x-a.x).toDouble(), (b.y-a.y).toDouble()).toFloat()
        if (overlay.isCalibrating) {
            val cm = calibrationInput.text.toString().toFloatOrNull()
            if (cm == null || cm <= 0f) { toast("Enter a valid reference length in centimetres."); overlay.clear(); return }
            pixelsPerCm = px / cm
            status.text = "Calibrated using ${cm} cm. Keep the measured object on the same plane."
            result.text = "Calibration: %.1f px/cm".format(pixelsPerCm)
        } else {
            val scale = pixelsPerCm ?: return
            val distance = px / scale
            result.text = "Distance: %.2f cm  |  %.3f m".format(distance, distance/100f)
            status.text = "Estimate only. Perspective and camera angle can affect accuracy."
        }
    }

    private fun startCamera() {
        val future = ProcessCameraProvider.getInstance(this)
        future.addListener({
            val provider = future.get()
            val preview = Preview.Builder().build().also { it.setSurfaceProvider(previewView.surfaceProvider) }
            try {
                provider.unbindAll()
                provider.bindToLifecycle(this, CameraSelector.DEFAULT_BACK_CAMERA, preview)
            } catch (e: Exception) { status.text = "Could not start camera: ${e.localizedMessage}" }
        }, ContextCompat.getMainExecutor(this))
    }

    private fun toast(message: String) = Toast.makeText(this, message, Toast.LENGTH_LONG).show()
}
