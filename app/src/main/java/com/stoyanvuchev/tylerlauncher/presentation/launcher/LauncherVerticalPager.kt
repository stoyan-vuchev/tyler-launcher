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

import android.appwidget.AppWidgetHostView
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.VisibilityThreshold
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.stoyanvuchev.tylerlauncher.presentation.launcher.desktop.Desktop
import com.stoyanvuchev.tylerlauncher.presentation.launcher.desktop.Tile
import com.stoyanvuchev.tylerlauncher.presentation.launcher.desktop.TileGroup
import com.stoyanvuchev.tylerlauncher.presentation.launcher.drawer.AppDrawer
import com.stoyanvuchev.tylerlauncher.presentation.launcher.drawer.DrawerAppGroup

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LauncherVerticalPager(
    onSizeChanged: (Int) -> Unit,
    pagerFraction: () -> Float,
    rootAlpha: () -> Float,
    rootScale: () -> Float,
    appWidgetHostView: () -> AppWidgetHostView?,
    appWidgetId: Int,
    desktopTiles: () -> SnapshotStateList<TileGroup>,
    drawerAppGroups: () -> List<DrawerAppGroup>,
    pagerState: PagerState,
    desktopLazyGridState: LazyGridState,
    drawerLazyListState: LazyListState,
    queryText: () -> String,
    onQueryText: (String) -> Unit,
    onLaunchApp: (String) -> Unit,
    onDoubleTapToLock: () -> Unit,
    onShowNotificationPanel: () -> Unit,
    onRearrangeTiles: (String, List<Tile>) -> Unit,
    onRearrangeGroup: (Int, Int) -> Unit
) {

    val density = LocalDensity.current
    var rootWidth by remember { mutableStateOf(0.dp) }
    val isImeVisible by rememberUpdatedState(WindowInsets.isImeVisible)
    val isDrawerScrollable by remember {
        derivedStateOf {
            drawerLazyListState.firstVisibleItemIndex == 0
                    && drawerLazyListState.firstVisibleItemScrollOffset == 0
                    && !isImeVisible
        }
    }

    VerticalPager(
        modifier = Modifier
            .onSizeChanged {
                onSizeChanged(it.height)
                rootWidth = with(density) { it.width.toDp() }
            }
            .graphicsLayer {
                alpha = rootAlpha()
                scaleX = rootScale()
                scaleY = rootScale()
            }
            .fillMaxSize(),
        state = pagerState,
        key = { it },
        flingBehavior = PagerDefaults.flingBehavior(
            state = pagerState,
            snapPositionalThreshold = 0f,
            snapAnimationSpec = spring(
                stiffness = Spring.StiffnessHigh,
                visibilityThreshold = Int.VisibilityThreshold.toFloat(),
                dampingRatio = Spring.DampingRatioNoBouncy
            )
        ),
        userScrollEnabled = isDrawerScrollable

    ) { page ->

        when (page) {

            0 -> Desktop(
                rootWidth = { rootWidth },
                pagerFraction = pagerFraction,
                appWidgetHostView = appWidgetHostView,
                appWidgetId = appWidgetId,
                desktopTiles = desktopTiles,
                desktopLazyGridState = desktopLazyGridState,
                onLaunchApp = onLaunchApp,
                onDoubleTapToLock = onDoubleTapToLock,
                onRearrangeTiles = onRearrangeTiles,
                onRearrangeGroup = onRearrangeGroup,
                onShowNotificationPanel = onShowNotificationPanel
            )

            1 -> AppDrawer(
                pagerFraction = pagerFraction,
                drawerAppGroups = drawerAppGroups,
                drawerLazyListState = drawerLazyListState,
                onLaunchApp = onLaunchApp,
                queryText = queryText,
                onQueryText = onQueryText
            )

            else -> Unit

        }

    }

}