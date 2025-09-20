package com.example.ecg_app

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.unit.dp
import kotlin.math.floor
import kotlin.math.pow

@Composable
fun ECGScreen() {
    Column(modifier = Modifier.fillMaxSize().padding(8.dp)) {
        Text(text = "ECG Monitor (Demo)", modifier = Modifier.padding(8.dp))
        Surface(modifier = Modifier
            .fillMaxWidth()
            .weight(1f)
            .padding(8.dp)
            .background(Color.Black)) {
            ECGCanvas()
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text("This screen displays dummy ECG-like waveform.", modifier = Modifier.padding(8.dp))
    }
}

@Composable
fun ECGCanvas() {
    // generate once
    val samples = remember { generateDummyECGData(samples = 600) }

    // phase animation controlling horizontal shift
    val infinite = rememberInfiniteTransition()
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = samples.size.toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        )
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val baseline = h / 2f
        val amplitude = h * 0.28f // vertical scale for waveform

        // draw background grid (light lines)
        val gridStepX = 40f
        val gridStepY = 40f
        for (x in 0..(w.toInt()) step gridStepX.toInt()) {
            drawLine(color = Color(0xFF1B1B1B), start = Offset(x.toFloat(), 0f), end = Offset(x.toFloat(), h))
        }
        for (y in 0..(h.toInt()) step gridStepY.toInt()) {
            drawLine(color = Color(0xFF1B1B1B), start = Offset(0f, y.toFloat()), end = Offset(w, y.toFloat()))
        }

        // waveform path
        val path = Path()
        val n = samples.size
        val stepPx = 2f
        var first = true

        var x = 0f
        while (x <= w) {
            val relative = x / w
            // index with phase offset (wrap)
            val idxFloating = (relative * n + phase) % n
            val sampleValue = sampleAt(samples, idxFloating)
            val y = baseline - sampleValue * amplitude
            if (first) {
                path.moveTo(x, y)
                first = false
            } else {
                path.lineTo(x, y)
            }
            x += stepPx
        }

        // draw the waveform
        drawPath(path = path, color = Color(0xFF00FF41), style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3f))
    }
}

/** Linear interpolation sample */
private fun sampleAt(samples: List<Float>, idx: Float): Float {
    val n = samples.size
    val idxFlo = idx
    val idx0 = floor(idxFlo.toDouble()).toInt().let { if (it >= n) it % n else it }
    val idx1 = (idx0 + 1) % n
    val frac = idxFlo - floor(idxFlo.toDouble()).toFloat()
    val s0 = samples[idx0]
    val s1 = samples[idx1]
    return s0 * (1 - frac) + s1 * frac
}

/** Generate dummy ECG-like waveform */
fun generateDummyECGData(samples: Int = 600): List<Float> {
    val out = MutableList(samples) { 0f }
    for (i in 0 until samples) {
        // base combination of low-frequency sine + small noise
        val base = kotlin.math.sin(2.0 * Math.PI * i / samples * 3.0) * 0.15
        out[i] = base.toFloat()
    }

    // insert periodic QRS-like spikes
    val beatInterval = 100 // every ~100 samples
    for (center in 10 until samples step beatInterval) {
        for (d in -6..6) {
            val idx = (center + d).coerceIn(0, samples - 1)
            // Gaussian-shaped spike
            val spike = kotlin.math.exp(- (d.toDouble().pow(2.0) / (2.0 * 2.0))) * 1.0
            out[idx] = out[idx] + spike.toFloat()
        }
    }

    // normalize roughly
    val max = out.maxOf { kotlin.math.abs(it) }.coerceAtLeast(1f)
    return out.map { (it / max).toFloat() }
}
