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
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProviderInfo
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.stoyanvuchev.tylerlauncher.data.service.AppAccessibilityServiceBridge
import com.stoyanvuchev.tylerlauncher.data.SingleWidgetController
import com.stoyanvuchev.tylerlauncher.presentation.launcher.util.isAccessibilityEnabled
import com.stoyanvuchev.tylerlauncher.presentation.launcher.util.openAccessibilitySettings
import com.stoyanvuchev.tylerlauncher.presentation.launcher.util.PagerUtils
import com.stoyanvuchev.tylerlauncher.presentation.launcher.util.launchApp
import com.stoyanvuchev.tylerlauncher.presentation.ui.theme.TylerLauncherTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@AndroidEntryPoint
class LauncherActivity : ComponentActivity() {

    private lateinit var widgetController: SingleWidgetController
    private var provider: AppWidgetProviderInfo? = null
    private var appWidgetHostView: AppWidgetHostView? = null
    private val viewModel by viewModels<LauncherActivityViewModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        widgetController = SingleWidgetController(this)
        provider = widgetController.findProvider(
            packageName = "sv.app.weather",
            className = "sv.app.weather.widgets.presentation.weekly.WeeklyForecastWidgetReceiver"
        )

        if (provider != null) {
            widgetController.allocateWidgetId()
            val bound = widgetController.bindIfAllowed(provider!!)
            if (!bound) {
                requestBind(provider!!)
                return
            }
            handleConfigureIfNeeded(provider!!)
        }

        enableEdgeToEdge()
        setContent {

            BackHandler(enabled = true, onBack = {})

            TylerLauncherTheme {

                val context = LocalContext.current
                val keyboardController = LocalSoftwareKeyboardController.current

                val state by viewModel.state.collectAsStateWithLifecycle()
                val drawerAppGroups by viewModel.drawerAppGroups.collectAsStateWithLifecycle()

                val pagerState = rememberPagerState(
                    initialPage = 0,
                    pageCount = { 2 }
                )

                val desktopLazyGridState = rememberLazyGridState()
                val drawerLazyListState = rememberLazyListState()

                var pagerHeightPx by remember { mutableIntStateOf(0) }
                val maxParallaxPx by remember {
                    derivedStateOf { pagerHeightPx / 10 }
                }

                val density = LocalDensity.current
                val averageItemHeight by remember {
                    derivedStateOf {
                        with(density) {

                            val groupsCount = state.drawerAppGroups.size
                            val appsCount = state.drawerAppsCount
                            val spacingGaps = groupsCount + appsCount

                            val groupsHeight = groupsCount * 48.dp.toPx()
                            val appItemsHeight = appsCount * 50.dp.toPx()
                            val spacingHeight = spacingGaps * 8.dp.toPx()

                            (groupsHeight + appItemsHeight + spacingHeight)
                                .div(groupsCount + appsCount + spacingGaps)

                        }
                    }
                }

                val drawerTotalScrollOffset by remember {
                    derivedStateOf {
                        val groupsCount = state.drawerAppGroups.size
                        val appsCount = state.drawerAppsCount
                        averageItemHeight * (groupsCount + appsCount)
                    }
                }

                val drawerCurrentScrollOffset by remember {
                    derivedStateOf {
                        drawerLazyListState.firstVisibleItemIndex * averageItemHeight
                    }
                }

                val pagerFraction by remember {
                    derivedStateOf {
                        {

                            val consumed = PagerUtils.calculateConsumedValue(
                                pagerState = pagerState,
                                pagerHeightPx = pagerHeightPx
                            )

                            (consumed / pagerHeightPx).coerceIn(0f, 1f)

                        }
                    }
                }

                val continuousFraction by remember {
                    derivedStateOf {
                        {

                            val consumed = PagerUtils.calculateConsumedValue(
                                pagerState = pagerState,
                                pagerHeightPx = pagerHeightPx
                            )

                            val total = consumed + drawerCurrentScrollOffset
                            (total / (pagerHeightPx + drawerTotalScrollOffset)).coerceIn(0f, 1f)

                        }
                    }
                }

                val focusManager = LocalFocusManager.current

                BackHandler(
                    enabled = pagerState.currentPage != 0,
                    onBack = { viewModel.onHomePressed() }
                )

                LaunchedEffect(state.query) {
                    launch {
                        drawerLazyListState.animateScrollToItem(0)
                    }
                }

                LaunchedEffect(viewModel.homePressed) {
                    viewModel.homePressed.collectLatest {
                        launch {
                            keyboardController?.hide()
                        }
                        launch {
                            drawerLazyListState.scrollToItem(0)
                        }
                        launch {
                            pagerState.animateScrollToPage(0)
                        }
                        launch {
                            focusManager.clearFocus(true)
                        }
                        launch {
                            desktopLazyGridState.animateScrollToItem(0, 0)
                        }
                    }
                }

                val rootAlpha by animateFloatAsState(
                    targetValue = if (!state.hasLaunchedApp) 1f else 0f,
                    animationSpec = tween(
                        durationMillis = 360,
                        easing = FastOutSlowInEasing
                    )
                )

                val rootScale by animateFloatAsState(
                    targetValue = if (!state.hasLaunchedApp) 1f else 1.2f,
                    animationSpec = tween(
                        durationMillis = 360,
                        easing = FastOutSlowInEasing
                    )
                )

                val rootBlur by animateDpAsState(
                    targetValue = if (!state.hasLaunchedApp) 0.dp else 24.dp,
                    animationSpec = tween(
                        durationMillis = 360,
                        easing = FastOutSlowInEasing
                    )
                )

                Box(
                    modifier = Modifier.fillMaxSize()
                ) {

                    LauncherWallpaperBackground(
                        pagerFraction = pagerFraction,
                        continuousFraction = continuousFraction,
                        maxParallaxPx = { maxParallaxPx },
                        rootScale = { rootScale },
                        rootBlur = { rootBlur }
                    )

                    LauncherVerticalPager(
                        onSizeChanged = { pagerHeightPx = it },
                        pagerFraction = pagerFraction,
                        rootAlpha = { rootAlpha },
                        rootScale = { rootScale },
                        appWidgetHostView = { appWidgetHostView },
                        appWidgetId = widgetController.appWidgetId,
                        desktopTiles = { viewModel.desktopTiles },
                        drawerAppGroups = { drawerAppGroups },
                        pagerState = pagerState,
                        desktopLazyGridState = desktopLazyGridState,
                        drawerLazyListState = drawerLazyListState,
                        queryText = { state.query },
                        onLaunchApp = remember {
                            { packageName ->
                                viewModel.onLaunchApp(true)
                                context.launchApp(packageName)
                                keyboardController?.hide()
                            }
                        },
                        onQueryText = viewModel::onQueryText,
                        onDoubleTapToLock = remember {
                            {
                                if (isAccessibilityEnabled(context)) {
                                    viewModel.onLaunchApp(true)
                                    AppAccessibilityServiceBridge.lockScreen()
                                } else {
                                    openAccessibilitySettings(context)
                                }
                            }
                        },
                        onShowNotificationPanel = {
                            if (isAccessibilityEnabled(context)) {
                                AppAccessibilityServiceBridge.openNotifications()
                            } else {
                                openAccessibilitySettings(context)
                            }
                        },
                        onRearrangeTiles = viewModel::onRearrangeTiles,
                        onRearrangeGroup = viewModel::onRearrangeGroup
                    )

                    // Input blocker for preventing accidental drawer trigger
                    // when using the navigation bar on the desktop.

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.BottomStart)
                            .pointerInput(Unit) {},
                        content = {

                            Spacer(
                                modifier = Modifier
                                    .navigationBarsPadding()
                                    .height(24.dp)
                            )

                        }
                    )

                }

            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (intent.action == Intent.ACTION_MAIN &&
            intent.hasCategory(Intent.CATEGORY_HOME)
        ) {
            viewModel.onHomePressed()
        }
    }

    override fun onStart() {
        super.onStart()
        widgetController.startListening()
    }

    override fun onResume() {
        super.onResume()
        viewModel.onLaunchApp(false)
    }

    override fun onStop() {
        super.onStop()
        viewModel.onLaunchApp(true)
        widgetController.stopListening()
    }

    @Suppress("Deprecation")
    private fun requestBind(provider: AppWidgetProviderInfo) {
        val intent = Intent(AppWidgetManager.ACTION_APPWIDGET_BIND).apply {
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetController.appWidgetId)
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_PROVIDER, provider.provider)
        }
        startActivityForResult(intent, SingleWidgetController.REQUEST_BIND_WIDGET)
    }

    @Suppress("Deprecation")
    private fun handleConfigureIfNeeded(provider: AppWidgetProviderInfo) {
        if (provider.configure != null) {
            val intent = Intent(AppWidgetManager.ACTION_APPWIDGET_CONFIGURE).apply {
                component = provider.configure
                putExtra(
                    AppWidgetManager.EXTRA_APPWIDGET_ID,
                    widgetController.appWidgetId
                )
            }
            startActivityForResult(
                intent,
                SingleWidgetController.REQUEST_CONFIGURE_WIDGET
            )
        } else {
            appWidgetHostView = widgetController.createHostView(provider)
        }
    }

}