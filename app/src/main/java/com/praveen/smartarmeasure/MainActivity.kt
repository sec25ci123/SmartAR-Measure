
package com.praveen.smartarmeasure

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat

class MainActivity : ComponentActivity() {

    private val cameraPermission =
        registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { granted ->
            setContent {
                SmartARScreen(cameraPermissionGranted = granted)
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val granted = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED

        setContent {
            SmartARScreen(cameraPermissionGranted = granted)
        }

        if (!granted) {
            cameraPermission.launch(Manifest.permission.CAMERA)
        }
    }
}

@Composable
fun SmartARScreen(cameraPermissionGranted: Boolean) {

    var firstPoint by remember { mutableStateOf<Pair<Float, Float>?>(null) }
    var secondPoint by remember { mutableStateOf<Pair<Float, Float>?>(null) }
    var distance by remember { mutableStateOf(0f) }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color(0xFF101827)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Spacer(modifier = Modifier.height(25.dp))

            Text(
                "SmartAR Measure",
                color = Color.White,
                fontSize = 28.sp
            )

            Text(
                "Smart camera distance measurement",
                color = Color.LightGray,
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.height(35.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(
                        Color(0xFF253247),
                        RoundedCornerShape(20.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (cameraPermissionGranted) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            "Camera measurement interface",
                            color = Color.White
                        )
                        Text(
                            "AR camera integration is the next development step",
                            color = Color.LightGray,
                            fontSize = 12.sp
                        )
                    }
                } else {
                    Text(
                        "Camera permission required",
                        color = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                "Distance: %.2f cm".format(distance),
                color = Color(0xFF4ADE80),
                fontSize = 25.sp
            )

            Spacer(modifier = Modifier.height(15.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(onClick = {
                    firstPoint = 0f to 0f
                    secondPoint = null
                    distance = 0f
                }) {
                    Text("Point A")
                }

                Button(onClick = {
                    if (firstPoint != null) {
                        secondPoint = 1f to 1f
                    }
                }) {
                    Text("Point B")
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedButton(onClick = {
                firstPoint = null
                secondPoint = null
                distance = 0f
            }) {
                Text("Reset", color = Color.White)
            }
        }
    }
}
