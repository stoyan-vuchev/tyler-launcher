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

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.stoyanvuchev.tylerlauncher.R
import com.stoyanvuchev.tylerlauncher.domain.util.mapRange
import com.stoyanvuchev.tylerlauncher.presentation.launcher.LauncherActivityState
import com.stoyanvuchev.tylerlauncher.presentation.launcher.groupHasMatches
import com.stoyanvuchev.tylerlauncher.presentation.ui.LocalHazeState
import dev.chrisbanes.haze.hazeSource

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AppDrawer(
    pagerFraction: () -> Float,
    state: LauncherActivityState,
    drawerLazyListState: LazyListState,
    queryText: () -> String,
    onLaunchApp: (String) -> Unit,
    onQueryText: (String) -> Unit
) {

    val alpha by remember {
        derivedStateOf {
            mapRange(
                value = pagerFraction(),
                inMin = .5f,
                inMax = 1f,
                outMin = 0f,
                outMax = 1f
            )
        }
    }

    Scaffold(
        modifier = Modifier
            .graphicsLayer { this.alpha = alpha }
            .fillMaxSize()
            .imePadding(),
        containerColor = Color.Transparent,
        contentColor = Color.White,
        topBar = {

            Column(modifier = Modifier.fillMaxWidth()) {

                Spacer(modifier = Modifier.statusBarsPadding())

                Text(
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .padding(top = 24.dp, bottom = 48.dp),
                    text = stringResource(R.string.drawer_label_all_apps),
                    style = MaterialTheme.typography.titleLarge
                )

            }

        },
        bottomBar = {

            AppDrawerSearchBox(
                queryText = queryText,
                onQueryText = onQueryText
            )

        }
    ) { innerPadding ->

        val layoutDirection = LocalLayoutDirection.current
        val safePadding = remember(
            innerPadding,
            layoutDirection
        ) {
            PaddingValues(
                top = innerPadding.calculateTopPadding(),
                start = innerPadding.calculateStartPadding(layoutDirection) + 16.dp,
                end = innerPadding.calculateEndPadding(layoutDirection) + 16.dp,
                bottom = innerPadding.calculateBottomPadding() + 64.dp
            )
        }

        val userScrollEnabled by remember {
            derivedStateOf { pagerFraction() == 1f }
        }

        Box(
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
                                Color.Black.copy(alpha = .25f),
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
                                Color.Black.copy(alpha = .25f),
                                Color.Black.copy(alpha = 0f)
                            ),
                            startY = size.height - safePadding.calculateBottomPadding().toPx(),
                            endY = size.height
                        ),
                        blendMode = BlendMode.DstIn
                    )

                }
                .fillMaxSize()
        ) {

            val drawerItems = remember(
                state.queriedDrawerAppGroups,
                state.queriedDrawerAppsCount
            ) {
                buildList {
                    if (state.queriedDrawerAppsCount > 0) {
                        state.queriedDrawerAppGroups.forEach { group ->
                            add(DrawerItem.Header(group.group))
                            group.apps.forEach {
                                add(DrawerItem.App(it))
                            }
                            add(DrawerItem.Spacer(group.group))
                        }
                    } else add(DrawerItem.EmptyList)
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .hazeSource(
                        state = LocalHazeState.current,
                        key = "drawer_apps"
                    ),
                contentPadding = safePadding,
                verticalArrangement = Arrangement.spacedBy(
                    8.dp,
                    Alignment.CenterVertically
                ),
                state = drawerLazyListState,
                userScrollEnabled = userScrollEnabled
            ) {

                items(
                    items = drawerItems,
                    key = {
                        when (it) {
                            is DrawerItem.EmptyList -> "empty_list"
                            is DrawerItem.Header -> "header_${it.title}"
                            is DrawerItem.App -> it.info.packageName
                            is DrawerItem.Spacer -> "spacer_${it.key}"
                        }
                    },
                    contentType = {
                        when (it) {
                            is DrawerItem.EmptyList -> "empty_list"
                            is DrawerItem.Header -> "header"
                            is DrawerItem.App -> "app"
                            is DrawerItem.Spacer -> "spacer"
                        }
                    }
                ) { item ->

                    when (item) {

                        is DrawerItem.EmptyList -> {

                            val anyMatch by remember(
                                queryText(),
                                state.queriedDrawerAppsCount
                            ) {
                                derivedStateOf { state.queriedDrawerAppsCount > 0 }
                            }

                            val emptyAlpha by animateFloatAsState(
                                if (anyMatch) 0f else 1f,
                                label = "empty_alpha"
                            )

                            Text(
                                modifier = Modifier
                                    .graphicsLayer { this.alpha = emptyAlpha }
                                    .then(
                                        if (!anyMatch) {
                                            Modifier.semantics { hideFromAccessibility() }
                                        } else Modifier
                                    )
                                    .fillMaxWidth(),
                                text = "No apps found.",
                                style = MaterialTheme.typography.titleSmall,
                                color = Color.White.copy(.67f),
                                textAlign = TextAlign.Center
                            )

                        }

                        is DrawerItem.Header -> {

                            val hasMatches by remember(
                                item.title,
                                queryText()
                            ) {
                                derivedStateOf {
                                    state.groupHasMatches(
                                        groupTitle = item.title,
                                        query = queryText()
                                    )
                                }
                            }

                            val alpha by animateFloatAsState(
                                targetValue = if (hasMatches) 1f else 0f,
                                animationSpec = tween(120),
                                label = "header_alpha"
                            )

                            Text(
                                modifier = Modifier
                                    .graphicsLayer { this.alpha = alpha }
                                    .then(
                                        if (!hasMatches) {
                                            Modifier.semantics { hideFromAccessibility() }
                                        } else Modifier
                                    )
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                text = item.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = Color.White.copy(.67f)
                            )

                        }

                        is DrawerItem.App -> {

                            val matches by remember(
                                queryText(),
                                item.info
                            ) {
                                derivedStateOf {
                                    item.info.name.contains(
                                        other = state.query,
                                        ignoreCase = true
                                    )
                                }
                            }

                            AppDrawerAppListItem(
                                appInfo = item.info,
                                matches = matches,
                                onLaunchApp = onLaunchApp
                            )

                        }

                        is DrawerItem.Spacer -> Spacer(Modifier.height(16.dp))

                    }

                }

            }

        }

    }

}