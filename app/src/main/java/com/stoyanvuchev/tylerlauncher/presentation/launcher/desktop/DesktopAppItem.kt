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

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap

@Composable
fun DesktopAppItem(
    modifier: Modifier = Modifier,
    tile: Tile,
    cellSize: Dp
) {

    val iconSize by remember {
        derivedStateOf {
            when (minOf(tile.spanX, tile.spanY)) {
                2 -> cellSize * 1.33f
                4 -> cellSize * 1.67f
                else -> cellSize
            }
        }
    }

    Box(
        modifier = modifier
            .then(
                Modifier
                    .clip(MaterialTheme.shapes.extraSmall)
                    .border(
                        width = 1.dp,
                        color = Color.White.copy(.06f),
                        shape = MaterialTheme.shapes.extraSmall
                    )
                    .background(
                        color = LocalContentColor.current.copy(.06f)
                            .compositeOver(Color(0x40030E3C))
                    )
            ),
        contentAlignment = Alignment.Center
    ) {

        val bitmap = remember { tile.appInfo.icon?.toBitmap()?.asImageBitmap() }
        if (bitmap != null) {

            if (tile.appInfo.useIconTint) {

                val colorFilter = remember { ColorFilter.tint(Color.White) }

                Image(
                    modifier = Modifier.size(iconSize),
                    bitmap = bitmap,
                    contentDescription = null,
                    colorFilter = colorFilter
                )

            } else {

                Image(
                    modifier = Modifier.size(iconSize * .5f),
                    bitmap = bitmap,
                    contentDescription = null,
                    colorFilter = null
                )

            }

        }

        if (tile.spanX > 1 && tile.spanY > 1) {
            Text(
                modifier = Modifier
                    .padding(horizontal = 8.dp, vertical = 5.dp)
                    .align(Alignment.BottomStart),
                text = tile.appInfo.name,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(.5f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }

    }

}