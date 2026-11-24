package com.thewizrd.simplewear.ui.ambient

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.toRect
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.withSaveLayer
import androidx.wear.compose.foundation.AmbientMode
import androidx.wear.compose.foundation.LocalAmbientModeManager
import kotlin.random.Random

val AmbientMode?.isAmbient: Boolean
    get() = this is AmbientMode.Ambient

val AmbientMode?.isInteractive: Boolean
    get() = !isAmbient

/**
 * Number of pixels to offset the content rendered in the display to prevent screen burn-in.
 */
private const val BURN_IN_OFFSET_PX = 10

/**
 * If the screen requires burn-in protection, items must be shifted around periodically
 * in ambient mode. To ensure that content isn't shifted off the screen, avoid placing
 * content within 10 pixels of the edge of the screen.
 *
 * Activities should also avoid solid white areas to prevent pixel burn-in. Both of
 * these requirements only apply in ambient mode, and only when
 * [AmbientMode.Ambient.isBurnInProtectionRequired] is set to true.
 */
fun Modifier.ambientMode(): Modifier = composed {
    val ambientMode = LocalAmbientModeManager.current?.currentAmbientMode
    val isAmbient = ambientMode is AmbientMode.Ambient

    val translationX = rememberBurnInTranslation(ambientMode)
    val translationY = rememberBurnInTranslation(ambientMode)

    this
        .graphicsLayer {
            this.translationX = translationX
            this.translationY = translationY
        }
        .ambientGray(isAmbient)
}

@Composable
private fun rememberBurnInTranslation(
    ambientMode: AmbientMode?
): Float =
    remember(ambientMode) {
        when (ambientMode) {
            AmbientMode.Interactive -> 0f
            is AmbientMode.Ambient -> if (ambientMode.isBurnInProtectionRequired) {
                Random.nextInt(-BURN_IN_OFFSET_PX, BURN_IN_OFFSET_PX + 1).toFloat()
            } else {
                0f
            }

            else -> 0f
        }
    }

private val grayscale = Paint().apply {
    colorFilter = ColorFilter.colorMatrix(
        ColorMatrix().apply {
            setToSaturation(0f)
        }
    )
    isAntiAlias = false
}

internal fun Modifier.ambientGray(isAmbient: Boolean): Modifier =
    if (isAmbient) {
        graphicsLayer {
            scaleX = 0.9f
            scaleY = 0.9f
        }.drawWithContent {
            drawIntoCanvas {
                it.withSaveLayer(size.toRect(), grayscale) {
                    drawContent()
                }
            }
        }
    } else {
        this
    }
