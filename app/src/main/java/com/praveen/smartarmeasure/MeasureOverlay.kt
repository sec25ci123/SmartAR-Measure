
package com.praveen.smartarmeasure

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke

@Composable
fun MeasureOverlay(
    pointA: Offset?,
    pointB: Offset?,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier.fillMaxSize()
    ) {
        // Draw measurement line
        if (pointA != null && pointB != null) {
            drawLine(
                color = Color(0xFF4ADE80),
                start = pointA,
                end = pointB,
                strokeWidth = 6f
            )
        }

        // Draw starting point
        pointA?.let {
            drawCircle(
                color = Color(0xFF22C55E),
                radius = 12f,
                center = it
            )
            drawCircle(
                color = Color.White,
                radius = 5f,
                center = it
            )
        }

        // Draw ending point
        pointB?.let {
            drawCircle(
                color = Color(0xFFEF4444),
                radius = 12f,
                center = it
            )
            drawCircle(
                color = Color.White,
                radius = 5f,
                center = it
            )
        }
    }
}
