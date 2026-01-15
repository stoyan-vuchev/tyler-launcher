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

package com.stoyanvuchev.tylerlauncher.presentation.launcher.desktop

import android.appwidget.AppWidgetHostView
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.stoyanvuchev.tylerlauncher.domain.util.mapRange
import com.stoyanvuchev.tylerlauncher.presentation.launcher.LauncherActivityState
import com.stoyanvuchev.tylerlauncher.presentation.launcher.rememberNotificationPanelNestedScroll
import com.stoyanvuchev.tylerlauncher.presentation.ui.LocalMutableInteractionSource
import com.stoyanvuchev.tylerlauncher.updateWidgetSize
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyGridState

@Composable
fun Desktop(
    rootWidth: () -> Dp,
    pagerFraction: () -> Float,
    appWidgetHostView: () -> AppWidgetHostView?,
    appWidgetId: Int,
    state: LauncherActivityState,
    desktopLazyGridState: LazyGridState,
    onLaunchApp: (String) -> Unit,
    onDoubleTapToLock: () -> Unit,
    onRearrangeTiles: (String, List<Tile>) -> Unit,
    onRearrangeGroup: (Int, Int) -> Unit,
    onShowNotificationPanel: () -> Unit
) {

    val alpha by remember {
        derivedStateOf {
            {
                mapRange(
                    value = pagerFraction(),
                    inMin = 0f,
                    inMax = .5f,
                    outMin = 1f,
                    outMax = 0f
                )
            }
        }
    }

    val notificationNestedScroll = rememberNotificationPanelNestedScroll(
        lazyGridState = desktopLazyGridState,
        onShowNotificationPanel = onShowNotificationPanel
    )

    Scaffold(
        modifier = Modifier
            .graphicsLayer { this.alpha = alpha() }
            .fillMaxSize()
            .combinedClickable(
                interactionSource = LocalMutableInteractionSource.current,
                indication = null,
                onClick = {},
                onLongClick = {},
                onDoubleClick = onDoubleTapToLock
            )
            .nestedScroll(notificationNestedScroll),
        containerColor = Color.Transparent,
        contentColor = Color.White
    ) { innerPadding ->

        val layoutDirection = LocalLayoutDirection.current
        val safePadding by rememberUpdatedState(
            PaddingValues(
                top = innerPadding.calculateTopPadding() + 24.dp,
                start = innerPadding.calculateStartPadding(layoutDirection) + 16.dp,
                end = innerPadding.calculateEndPadding(layoutDirection) + 16.dp,
                bottom = innerPadding.calculateBottomPadding() + 24.dp
            )
        )

        val cellSize by remember {
            derivedStateOf {

                val cells = 6
                val spacing = safePadding.calculateStartPadding(layoutDirection) +
                        safePadding.calculateEndPadding(layoutDirection) +
                        (8.dp * (cells - 1))

                ((rootWidth() - spacing) / cells)

            }
        }

        val hapticFeedback = LocalHapticFeedback.current
        val reorderableLazyGridState = rememberReorderableLazyGridState(
            lazyGridState = desktopLazyGridState,
            scrollThresholdPadding = WindowInsets.systemBars.asPaddingValues(),
            onMove = { from, to ->
                onRearrangeGroup(from.index, to.index)
                hapticFeedback.performHapticFeedback(HapticFeedbackType.SegmentFrequentTick)
            }
        )

        LazyVerticalGrid(
            modifier = Modifier
                .graphicsLayer { this.alpha = .99f }
                .drawWithContent {

                    // Draw the body content.
                    drawContent()

                    // Apply fading edge for the status bar.
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0f),
                                Color.Black.copy(alpha = .5f),
                                Color.Black
                            ),
                            startY = 0f,
                            endY = safePadding.calculateTopPadding().toPx()
                        ),
                        blendMode = BlendMode.DstIn
                    )

                    // Apply fading edge for the status bar.
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.Black,
                                Color.Black.copy(alpha = .5f),
                                Color.Black.copy(alpha = 0f)
                            ),
                            startY = size.height - safePadding.calculateBottomPadding().toPx(),
                            endY = size.height
                        ),
                        blendMode = BlendMode.DstIn
                    )

                }
                .fillMaxSize(),
            columns = GridCells.Fixed(6),
            verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.Top),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = safePadding,
            state = desktopLazyGridState
        ) {

            item(
                key = "sv.app.weather.widget.weekly",
                contentType = "desktop_widget",
                span = { GridItemSpan(this.maxLineSpan) }
            ) {

                this.ReorderableItem(
                    modifier = Modifier,
                    state = reorderableLazyGridState,
                    key = "sv.app.weather.widget.weekly",
                    enabled = false
                ) { _ ->

                    // val width by remember { derivedStateOf { cellSize * 6 } }
                    val height by remember {
                        derivedStateOf {
                            (cellSize * 5) + 8.dp
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(height)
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

                        if (appWidgetHostView() != null) {

                            val density = LocalDensity.current
                            val context = LocalContext.current

                            AndroidView(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .onSizeChanged { size ->

                                        val widthDp =
                                            with(density) { size.width.toDp() }.value.toInt()
                                        val heightDp =
                                            with(density) { size.height.toDp() }.value.toInt()

                                        val densityFactor = 1f  // < 1.0 = denser, > 1.0 = looser

                                        val adjustedWidth = (widthDp * densityFactor).toInt()
                                        val adjustedHeight = (heightDp * densityFactor).toInt()

                                        updateWidgetSize(
                                            context,
                                            appWidgetId,
                                            widthDp = adjustedWidth,
                                            heightDp = adjustedHeight
                                        )

                                    },
                                factory = {
                                    appWidgetHostView()!!
                                }
                            )

                        }

                    }

                }

            }

            items(
                items = state.desktopTileGroups,
                key = { it.id },
                contentType = { "desktop_tiles" },
                span = { GridItemSpan(it.spanX) }
            ) { group ->

                this.ReorderableItem(
                    modifier = Modifier,
                    state = reorderableLazyGridState,
                    key = group.id
                ) { isGroupDragging ->

                    DesktopTilesGroup(
                        group = group,
                        cellSize = cellSize,
                        isGroupDragging = isGroupDragging,
                        onReorderTiles = onRearrangeTiles,
                        onLaunchApp = onLaunchApp
                    )

                }

            }

        }

    }

}