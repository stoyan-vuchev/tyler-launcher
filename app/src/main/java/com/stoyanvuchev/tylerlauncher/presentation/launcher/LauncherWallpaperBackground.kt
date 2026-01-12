/*
 * MIT License
 *
 * Copyright (c) 2026 Stoyan Vuchev
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES, OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */

package com.stoyanvuchev.tylerlauncher.presentation.launcher

import android.graphics.RenderEffect
import android.graphics.RuntimeShader
import android.graphics.Shader
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.retain.RetainedEffect
import androidx.compose.runtime.retain.retain
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import com.stoyanvuchev.tylerlauncher.R
import com.stoyanvuchev.tylerlauncher.domain.util.mapRange
import com.stoyanvuchev.tylerlauncher.presentation.ui.LocalHazeState
import com.stoyanvuchev.tylerlauncher.presentation.ui.NOISE_SHADER
import dev.chrisbanes.haze.hazeSource

@Composable
fun LauncherWallpaperBackground(
    pagerFraction: () -> Float,
    continuousFraction: () -> Float,
    maxParallaxPx: () -> Int,
    rootScale: () -> Float,
    rootBlur: () -> Dp,
) {

    // fixme: todo: change this to apply wallpaper!
    val background by rememberUpdatedState(
        painterResource(R.drawable.wallhaven_5g2wk9)
    )

    val bgAlpha by remember {
        derivedStateOf {
            {
                1f - lerp(
                    start = .5f,
                    stop = .67f,
                    fraction = pagerFraction()
                )
            }
        }
    }

    val bgScale by remember {
        derivedStateOf {
            {
                (lerp(
                    start = 1f,
                    stop = 1.2f,
                    fraction = pagerFraction()
                ) * rootScale()).coerceAtLeast(1f)
            }
        }
    }

    val bgBlur by remember {
        derivedStateOf {
            {
                (androidx.compose.ui.unit.lerp(
                    start = 24.dp,
                    stop = 24.dp,
                    fraction = pagerFraction()
                ) + rootBlur()).coerceIn(0.dp, 24.dp)
            }
        }
    }

    val noiseStrength by remember {
        derivedStateOf {
            {
                mapRange(
                    value = pagerFraction(),
                    inMin = 0f,
                    inMax = .5f,
                    outMin = .033f,
                    outMax = .033f
                )
            }
        }
    }

    val noiseShader = retain {
        RuntimeShader(NOISE_SHADER).apply {
            setFloatUniform(
                "noiseStrength",
                0f
            )
        }
    }

    RetainedEffect(Unit) {
        noiseShader.setFloatUniform(
            "noiseStrength",
            0f
        )
        onRetire {}
    }

    val noiseRenderEffect by rememberUpdatedState(
        newValue = {
            RenderEffect.createRuntimeShaderEffect(
                noiseShader,
                "content"
            ).also {
                noiseShader.setFloatUniform(
                    "noiseStrength",
                    noiseStrength()
                )
            }.asComposeRenderEffect()
        }
    )

    val density = LocalDensity.current
    val blurRenderEffect by rememberUpdatedState(
        newValue = {
            val blurPx = with(density) { bgBlur().toPx() }
            RenderEffect
                .createBlurEffect(
                    blurPx,
                    blurPx,
                    Shader.TileMode.CLAMP
                ).asComposeRenderEffect()
        }
    )

    val translationY by remember {
        derivedStateOf {
            { -(continuousFraction() * maxParallaxPx()) }
        }
    }

    Box(
        modifier = Modifier
            .graphicsLayer { this.renderEffect = noiseRenderEffect() }
            .fillMaxSize()
            .hazeSource(
                state = LocalHazeState.current,
                key = "wallpaper"
            )
    ) {

        Image(
            modifier = Modifier
                .drawBehind {
                    drawRect(
                        color = Color.Black
                    )
                }
                .graphicsLayer {
                    this.alpha = bgAlpha()
                    this.scaleX = bgScale()
                    this.scaleY = bgScale()
                    this.translationY = translationY()
                    this.renderEffect = blurRenderEffect()
                }
                .fillMaxSize(),
            painter = background,
            contentDescription = null,
            contentScale = ContentScale.Crop
        )

    }

}