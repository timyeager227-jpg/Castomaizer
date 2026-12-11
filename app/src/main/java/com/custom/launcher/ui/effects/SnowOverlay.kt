package com.custom.launcher.ui.effects

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import kotlin.math.sin
import kotlin.random.Random

private data class Snowflake(
    var x: Float,
    var y: Float,
    val radius: Float,
    val speedY: Float,
    val driftPhase: Float,
    val alpha: Float
)

@Composable
fun SnowOverlay(
    enabled: Boolean,
    flakeCount: Int = 70,
    modifier: Modifier = Modifier
) {
    if (!enabled) return

    val flakes = remember(flakeCount) {
        List(flakeCount) {
            Snowflake(
                x = Random.nextFloat(),
                y = Random.nextFloat(),
                radius = Random.nextFloat() * 4.5f + 2f,
                speedY = Random.nextFloat() * 0.0024f + 0.001f,
                driftPhase = Random.nextFloat() * 6.283185f,
                alpha = Random.nextFloat() * 0.55f + 0.3f
            )
        }
    }

    var frameTick by remember { mutableLongStateOf(0L) }

    LaunchedEffect(enabled) {
        while (enabled) {
            withFrameNanos { nanos ->
                frameTick = nanos
                flakes.forEach { flake ->
                    flake.y += flake.speedY
                    flake.x += sin(flake.y * 9f + flake.driftPhase) * 0.0009f
                    if (flake.x < 0f) flake.x += 1f
                    if (flake.x > 1f) flake.x -= 1f
                    if (flake.y > 1.05f) {
                        flake.y = -0.05f
                        flake.x = Random.nextFloat()
                    }
                }
            }
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        @Suppress("UNUSED_VARIABLE")
        val tick = frameTick
        flakes.forEach { flake ->
            drawCircle(
                color = Color.White.copy(alpha = flake.alpha),
                radius = flake.radius,
                center = Offset(flake.x * size.width, flake.y * size.height)
            )
        }
    }
}
