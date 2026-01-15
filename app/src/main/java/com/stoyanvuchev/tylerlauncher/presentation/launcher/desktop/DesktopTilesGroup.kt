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

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.stoyanvuchev.tylerlauncher.presentation.ui.LocalMutableInteractionSource
import sh.calvin.reorderable.ReorderableCollectionItemScope
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyGridState

@Composable
fun ReorderableCollectionItemScope.DesktopTilesGroup(
    group: TileGroup,
    cellSize: Dp,
    isGroupDragging: Boolean,
    onReorderTiles: (String, List<Tile>) -> Unit,
    onLaunchApp: (String) -> Unit
) {

    val haptic = LocalHapticFeedback.current
    val interactionSource = LocalMutableInteractionSource.current

    if (group.tiles.size == 1) {

        val tile by rememberUpdatedState(group.tiles.first())

        val tileWidth by remember {
            derivedStateOf {
                (cellSize * tile.spanX) +
                        if (tile.spanY > 1) 8.dp * tile.spanX else 0.dp
            }
        }

        val tileHeight by remember {
            derivedStateOf {
                (cellSize * tile.spanY) +
                        if (tile.spanY > 1) 8.dp else 0.dp
            }
        }

        DesktopAppItem(
            modifier = Modifier
                .width(tileWidth)
                .height(tileHeight)
                .longPressDraggableHandle(
                    onDragStarted = {
                        haptic.performHapticFeedback(HapticFeedbackType.GestureThresholdActivate)
                    },
                    onDragStopped = {
                        haptic.performHapticFeedback(HapticFeedbackType.GestureEnd)
                    },
                    interactionSource = interactionSource,
                )
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = remember {
                        { onLaunchApp(tile.appInfo.packageName) }
                    }
                ),
            tile = tile,
            cellSize = cellSize
        )

    } else {

        val tileGridState = rememberLazyGridState()
        val reorderableTileState = rememberReorderableLazyGridState(
            lazyGridState = tileGridState,
            onMove = { from, to ->
                val newTiles = group.tiles.toMutableList().apply {
                    add(to.index, removeAt(from.index))
                }
                onReorderTiles(group.id, newTiles)

                haptic.performHapticFeedback(
                    HapticFeedbackType.SegmentFrequentTick
                )
            }
        )

        val width by remember {
            derivedStateOf {
                (cellSize * group.spanX) + (8.dp * group.spanX)
            }
        }

        val height by remember {
            derivedStateOf {
                (cellSize * group.spanY) + 8.dp
            }
        }

        LazyVerticalGrid(
            modifier = Modifier
                .width(width)
                .height(height)
                .then(
                    if (!isGroupDragging) {
                        Modifier
                            .longPressDraggableHandle(
                                onDragStarted = {
                                    haptic.performHapticFeedback(HapticFeedbackType.GestureThresholdActivate)
                                },
                                onDragStopped = {
                                    haptic.performHapticFeedback(HapticFeedbackType.GestureEnd)
                                },
                                interactionSource = interactionSource,
                            )
                    } else Modifier
                ),
            columns = GridCells.Fixed(group.spanX),
            state = tileGridState,
            userScrollEnabled = false,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {

            items(
                items = group.tiles,
                key = { it.id },
                contentType = { "group_tile" },
                span = { GridItemSpan(it.spanX) }
            ) { tile ->

                this.ReorderableItem(
                    state = reorderableTileState,
                    key = tile.id
                ) {

                    DesktopAppItem(
                        modifier = Modifier
                            .size(cellSize)
                            .longPressDraggableHandle(
                                onDragStarted = {
                                    haptic.performHapticFeedback(
                                        HapticFeedbackType.GestureThresholdActivate
                                    )
                                },
                                onDragStopped = {
                                    haptic.performHapticFeedback(
                                        HapticFeedbackType.GestureEnd
                                    )
                                },
                                interactionSource = interactionSource,
                            )
                            .clickable(
                                interactionSource = interactionSource,
                                indication = null,
                                onClick = remember {
                                    { onLaunchApp(tile.appInfo.packageName) }
                                }
                            ),
                        tile = tile,
                        cellSize = cellSize,
                    )

                }

            }

        }

    }

}


//@Composable
//fun ReorderableCollectionItemScope.DesktopTilesGroup(
//    group: TileGroup,
//    cellSize: Dp,
//    onReorderTiles: (String, List<Tile>) -> Unit,
//    onLaunchApp: (String) -> Unit
//) {
//
//    val haptic = LocalHapticFeedback.current
//    val interactionSource = remember { MutableInteractionSource() }
//    val isSingleTile by remember { derivedStateOf { group.tiles.size <= 1 } }
//
//    if (isSingleTile) {
//
//        val tile = remember(group.tiles) { group.tiles.first() }
//
//        val tileWidth = remember(tile.spanX) {
//            (cellSize * tile.spanX) +
//                    if (tile.spanY > 1) 8.dp * tile.spanX else 0.dp
//        }
//
//        val tileHeight = remember(tile.spanY) {
//            (cellSize * tile.spanY) +
//                    if (tile.spanY > 1) 8.dp else 0.dp
//        }
//
//        DesktopAppItem(
//            modifier = Modifier
//                .width(tileWidth)
//                .height(tileHeight)
//                .longPressDraggableHandle(
//                    onDragStarted = {
//                        haptic.performHapticFeedback(HapticFeedbackType.GestureThresholdActivate)
//                    },
//                    onDragStopped = {
//                        haptic.performHapticFeedback(HapticFeedbackType.GestureEnd)
//                    },
//                    interactionSource = interactionSource,
//                )
//                .clickable(
//                    interactionSource = interactionSource,
//                    indication = null,
//                    onClick = remember {
//                        { onLaunchApp(tile.appInfo.packageName) }
//                    }
//                ),
//            tile = tile,
//            cellSize = cellSize
//        )
//
//    } else {
//
//        val density = LocalDensity.current
//
//        val tilePx = remember(cellSize) {
//            with(density) { cellSize.toPx() }
//        }
//        val spacingPx = remember {
//            with(density) { 8.dp.toPx() }
//        }
//
//        val width = remember(group.spanX, cellSize) {
//            cellSize * group.spanX
//        }
//        val height = remember(group.spanY, cellSize) {
//            (cellSize * group.spanY) + 8.dp
//        }
//
//        /** 🔑 group-level drag state */
//
//        var draggedIndex by remember { mutableIntStateOf(-1) }
//        var dragOffset by remember { mutableStateOf(Offset.Zero) }
//        var lastReorderOffset by remember { mutableStateOf(Offset.Zero) }
//
//        val reorderThreshold = remember(tilePx) { tilePx * 0.6f }
//
//        FlowRow(
//            modifier = Modifier
//                .width(width)
//                .height(height)
//                .longPressDraggableHandle(
//                    onDragStarted = {
//                        haptic.performHapticFeedback(HapticFeedbackType.GestureThresholdActivate)
//                    },
//                    onDragStopped = {
//                        haptic.performHapticFeedback(HapticFeedbackType.GestureEnd)
//                    },
//                    interactionSource = interactionSource,
//                ),
//            maxItemsInEachRow = group.spanX,
//            maxLines = group.spanY,
//            horizontalArrangement = Arrangement.spacedBy(8.dp),
//            verticalArrangement = Arrangement.spacedBy(8.dp)
//        ) {
//
//            group.tiles.forEachIndexed { index, tile ->
//
//                key(tile.id) {
//
//                    val isDragging = draggedIndex == index
//
//                    val scale by animateFloatAsState(
//                        targetValue = if (isDragging) 1.1f else 1f,
//                        animationSpec = spring(),
//                        label = "tile-scale"
//                    )
//
//                    val tileWidth = remember(tile.spanX) {
//                        (cellSize * tile.spanX) +
//                                if (tile.spanY > 1) 8.dp * tile.spanX else 0.dp
//                    }
//
//                    val tileHeight = remember(tile.spanY) {
//                        (cellSize * tile.spanY) +
//                                if (tile.spanY > 1) 8.dp else 0.dp
//                    }
//
//                    DesktopAppItem(
//                        modifier = Modifier
//                            .zIndex(if (isDragging) 1f else 0f)
//                            .graphicsLayer {
//                                scaleX = scale
//                                scaleY = scale
//
//                                if (isDragging) {
//                                    translationX = dragOffset.x
//                                    translationY = dragOffset.y
//                                    shadowElevation = 20f
//                                }
//                            }
//                            .width(tileWidth)
//                            .height(tileHeight)
//                            .then(
//                                if (group.tiles.size > 1) Modifier
//                                    .pointerInput(tile.id) {
//                                        detectDragGesturesAfterLongPress(
//
//                                            onDragStart = {
//                                                draggedIndex = index
//                                                dragOffset = Offset.Zero
//                                                lastReorderOffset = Offset.Zero
//                                            },
//
//                                            onDrag = { change, dragAmount ->
//                                                change.consume()
//
//                                                dragOffset += dragAmount
//
//                                                val startRow = draggedIndex / group.spanX
//                                                val startCol = draggedIndex % group.spanX
//
//                                                val absoluteOffset = Offset(
//                                                    x = startCol * (tilePx + spacingPx) + dragOffset.x,
//                                                    y = startRow * (tilePx + spacingPx) + dragOffset.y
//                                                )
//
//                                                val targetIndex = xyToIndex(
//                                                    offset = absoluteOffset,
//                                                    tileSizePx = tilePx,
//                                                    spacingPx = spacingPx,
//                                                    columns = group.spanX,
//                                                    itemCount = group.tiles.size
//                                                )
//
//                                                val movedEnough =
//                                                    (dragOffset - lastReorderOffset)
//                                                        .getDistance() > reorderThreshold
//
//                                                if (
//                                                    targetIndex != null &&
//                                                    targetIndex != draggedIndex &&
//                                                    movedEnough
//                                                ) {
//                                                    val newTiles =
//                                                        group.tiles.toMutableList().apply {
//                                                            add(
//                                                                targetIndex,
//                                                                removeAt(draggedIndex)
//                                                            )
//                                                        }
//
//                                                    draggedIndex = targetIndex
//                                                    lastReorderOffset = dragOffset
//                                                    onReorderTiles(group.id, newTiles)
//                                                }
//                                            },
//
//                                            onDragEnd = {
//                                                draggedIndex = -1
//                                                dragOffset = Offset.Zero
//                                                lastReorderOffset = Offset.Zero
//                                            },
//
//                                            onDragCancel = {
//                                                draggedIndex = -1
//                                                dragOffset = Offset.Zero
//                                                lastReorderOffset = Offset.Zero
//                                            }
//                                        )
//                                    } else Modifier
//                            )
//                            .clickable(
//                                interactionSource = interactionSource,
//                                indication = null,
//                                onClick = remember {
//                                    { onLaunchApp(tile.appInfo.packageName) }
//                                }
//                            ),
//                        tile = tile,
//                        cellSize = cellSize
//                    )
//                }
//            }
//        }
//    }
//}
//
//private fun xyToIndex(
//    offset: Offset,
//    tileSizePx: Float,
//    spacingPx: Float,
//    columns: Int,
//    itemCount: Int
//): Int? {
//
//    val cellSize = tileSizePx + spacingPx
//
//    val col = ((offset.x + tileSizePx / 2) / cellSize).toInt()
//    val row = ((offset.y + tileSizePx / 2) / cellSize).toInt()
//
//    if (col < 0 || row < 0) return null
//
//    val index = row * columns + col
//    return index.coerceIn(0, itemCount - 1)
//
//}