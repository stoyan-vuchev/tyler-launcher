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
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.stoyanvuchev.tylerlauncher.R
import com.stoyanvuchev.tylerlauncher.domain.util.mapRange
import com.stoyanvuchev.tylerlauncher.presentation.ui.LocalHazeState
import dev.chrisbanes.haze.hazeSource

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AppDrawer(
    pagerFraction: () -> Float,
    drawerAppGroups: () -> List<DrawerAppGroup>,
    drawerLazyListState: LazyListState,
    queryText: () -> String,
    onLaunchApp: (String) -> Unit,
    onQueryText: (String) -> Unit
) {

    val alpha by remember {
        derivedStateOf {
            {
                mapRange(
                    value = pagerFraction(),
                    inMin = .5f,
                    inMax = 1f,
                    outMin = 0f,
                    outMax = 1f
                )
            }
        }
    }

    Scaffold(
        modifier = Modifier
            .graphicsLayer { this.alpha = alpha() }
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
        val safePadding by rememberUpdatedState(
            PaddingValues(
                top = innerPadding.calculateTopPadding(),
                start = innerPadding.calculateStartPadding(layoutDirection) + 16.dp,
                end = innerPadding.calculateEndPadding(layoutDirection) + 16.dp,
                bottom = innerPadding.calculateBottomPadding() + 64.dp
            )
        )

        val userScrollEnabled by remember {
            derivedStateOf { pagerFraction() == 1f }
        }

        val hasApps by remember {
            derivedStateOf { drawerAppGroups().isNotEmpty() }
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

                if (!hasApps) {
                    item(
                        key = "no_apps_label_key",
                        contentType = "no_apps_label"
                    ) {

                        Text(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp)
                                .animateItem(),
                            text = "No apps found.",
                            style = MaterialTheme.typography.titleSmall,
                            color = Color.White.copy(.67f),
                            textAlign = TextAlign.Center
                        )

                    }
                }

                drawerAppGroups().forEach { group ->

                    item(
                        key = group.group,
                        contentType = "group"
                    ) {

                        Text(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp)
                                .animateItem(),
                            text = group.group,
                            style = MaterialTheme.typography.titleSmall,
                            color = Color.White.copy(.67f)
                        )

                    }

                    items(
                        items = group.apps,
                        key = { it.packageName },
                        contentType = { "application" }
                    ) { appInfo ->

                        AppDrawerAppListItem(
                            appInfo = appInfo,
                            onLaunchApp = onLaunchApp
                        )

                    }

                    item(
                        key = group.group + "_bottom_spacer",
                        contentType = "spacer"
                    ) {

                        Spacer(modifier = Modifier.height(16.dp))

                    }

                }

            }

        }

    }

}