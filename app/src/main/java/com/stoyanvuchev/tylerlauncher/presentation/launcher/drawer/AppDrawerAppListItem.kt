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

package com.stoyanvuchev.tylerlauncher.presentation.launcher.drawer

import androidx.compose.animation.core.animateDp
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.updateTransition
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import com.skydoves.balloon.ArrowPositionRules
import com.skydoves.balloon.BalloonAnimation
import com.skydoves.balloon.BalloonSizeSpec
import com.skydoves.balloon.compose.balloon
import com.skydoves.balloon.compose.rememberBalloonBuilder
import com.skydoves.balloon.compose.rememberBalloonState
import com.stoyanvuchev.tylerlauncher.R
import com.stoyanvuchev.tylerlauncher.domain.model.AppInfo
import com.stoyanvuchev.tylerlauncher.presentation.ui.LocalHazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect

@Composable
fun AppDrawerAppListItem(
    appInfo: AppInfo,
    matches: Boolean,
    onLaunchApp: (String) -> Unit
) {

    val transition = updateTransition(
        targetState = matches,
        label = "search_transition"
    )

    val alpha by transition.animateFloat(
        targetValueByState = { if (it) 1f else 0f },
        transitionSpec = { tween(120) },
        label = "search_alpha"
    )

    val scale by transition.animateFloat(
        targetValueByState = { if (it) 1f else 0.97f },
        transitionSpec = { tween(120) },
        label = "search_scale"
    )

    val height by transition.animateDp(
        targetValueByState = { if (it) 56.dp else 0.dp },
        transitionSpec = { tween(120) },
        label = "search_height"
    )

    // Important: prevent clicks when hidden
    if (height > 0.dp) {

        // Create and remember a builder for the Balloon.
        val builder = rememberBalloonBuilder(appInfo.packageName) {
            setArrowPositionRules(ArrowPositionRules.ALIGN_ANCHOR)
            setWidth(BalloonSizeSpec.WRAP)
            setHeight(BalloonSizeSpec.WRAP)
            setPadding(12)
            setMarginHorizontal(12)
            setBackgroundColorResource(android.R.color.transparent)
            setBalloonAnimation(BalloonAnimation.OVERSHOOT)
        }

        val balloonState = rememberBalloonState(builder, appInfo.packageName)

        Row(
            modifier = Modifier
                .height(height)
                .graphicsLayer {
                    this.alpha = alpha
                    this.scaleX = scale
                    this.scaleY = scale
                }
                .then(
                    if (!matches) {
                        Modifier.semantics { hideFromAccessibility() }
                    } else Modifier
                )
                .fillMaxWidth()
                .balloon(
                    state = balloonState,
                    key = appInfo.packageName
                ) {

                    Row(
                        modifier = Modifier
                            .height(50.dp)
                            .clip(shape = MaterialTheme.shapes.extraSmall)
                            .hazeEffect(
                                state = LocalHazeState.current,
                                style = HazeStyle(
                                    backgroundColor = Color(0xFF030E3C),
                                    tint = HazeTint(
                                        color = LocalContentColor.current.copy(.04f)
                                            .compositeOver(Color(0x80030E3C))
                                    ),
                                    blurRadius = 24.dp
                                )
                            )
                            .border(
                                width = 1.dp,
                                color = LocalContentColor.current.copy(0.06f),
                                shape = MaterialTheme.shapes.extraSmall
                            )
                            .padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {

                        IconButton(
                            onClick = {}
                        ) {

                            Icon(
                                modifier = Modifier.size(24.dp),
                                painter = painterResource(R.drawable.add_outlined),
                                contentDescription = null,
                                tint = Color.White
                            )

                        }

                        IconButton(
                            onClick = {}
                        ) {

                            Icon(
                                modifier = Modifier.size(24.dp),
                                painter = painterResource(R.drawable.info_outlined),
                                contentDescription = null,
                                tint = Color.White
                            )

                        }

                        IconButton(
                            onClick = {}
                        ) {

                            Icon(
                                modifier = Modifier.size(24.dp),
                                painter = painterResource(R.drawable.delete),
                                contentDescription = null,
                                tint = Color.White
                            )

                        }

                    }

                }
                .combinedClickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = { onLaunchApp(appInfo.packageName) },
                    onLongClick = { balloonState.showAlignEnd() }
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(MaterialTheme.shapes.extraSmall)
                    .border(
                        width = 1.dp,
                        color = Color.White.copy(.06f),
                        shape = MaterialTheme.shapes.extraSmall
                    )
                    .background(
                        color = LocalContentColor.current.copy(.06f)
                            .compositeOver(Color(0x40030E3C))
                    ),
                contentAlignment = Alignment.Center
            ) {

                val bitmap = remember { appInfo.icon?.toBitmap()?.asImageBitmap() }
                if (bitmap != null) {

                    if (appInfo.useIconTint) {

                        val colorFilter = remember { ColorFilter.tint(Color.White) }

                        Image(
                            modifier = Modifier.size(50.dp),
                            bitmap = bitmap,
                            contentDescription = null,
                            colorFilter = colorFilter
                        )

                    } else {

                        Image(
                            modifier = Modifier.size(40.dp),
                            bitmap = bitmap,
                            contentDescription = null,
                            colorFilter = null
                        )

                    }

                }

            }

            Text(
                text = appInfo.name,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(.8f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

        }

    }

}