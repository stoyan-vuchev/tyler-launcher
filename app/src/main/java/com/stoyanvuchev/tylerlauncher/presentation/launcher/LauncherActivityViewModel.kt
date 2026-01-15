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

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.stoyanvuchev.tylerlauncher.data.repository.AppsRepository
import com.stoyanvuchev.tylerlauncher.domain.model.AppInfo
import com.stoyanvuchev.tylerlauncher.presentation.launcher.desktop.Tile
import com.stoyanvuchev.tylerlauncher.presentation.launcher.desktop.TileGroup
import com.stoyanvuchev.tylerlauncher.presentation.launcher.desktop.defaultDesktopApps
import com.stoyanvuchev.tylerlauncher.presentation.launcher.drawer.DrawerAppGroup
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import javax.inject.Inject

@HiltViewModel
class LauncherActivityViewModel @Inject constructor(
    private val repository: AppsRepository
) : ViewModel() {

    private val _state = MutableStateFlow(LauncherActivityState())
    val state: StateFlow<LauncherActivityState> = _state
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = LauncherActivityState()
        )

    private val _homePressed = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val homePressed = _homePressed.asSharedFlow()

    init {
        observeApps()
    }

    fun onHomePressed() {
        _homePressed.tryEmit(Unit)
        onQueryText("")
    }

    fun onLaunchApp(hasLaunchedApp: Boolean) {
        _state.update { it.copy(hasLaunchedApp = hasLaunchedApp) }
        onHomePressed()
    }

    fun onQueryText(query: String) {
        _state.update { current ->

            val queriedDrawerAppGroups = queryGroups(
                groups = current.allDrawerAppGroups,
                query = query
            )

            val queriedDrawerAppsCount = queriedDrawerAppGroups.sumOf { it.apps.size }

            current.copy(
                query = query,
                queriedDrawerAppGroups = queriedDrawerAppGroups,
                queriedDrawerAppsCount = queriedDrawerAppsCount
            )

        }
    }

    fun onRearrangeTiles(
        groupId: String,
        tiles: List<Tile>
    ) {
        _state.value.desktopTileGroups.replaceAll { group ->
            if (group.id == groupId) group.copy(tiles = tiles)
            else group
        }
    }

    fun onRearrangeGroup(
        fromIndex: Int,
        toIndex: Int
    ) {

        val groups = _state.value.desktopTileGroups
        val from = fromIndex - 1
        val to = toIndex - 1

        if (from == to) return
        if (from !in groups.indices || to !in groups.indices) return

        groups.apply {
            add(to, removeAt(from))
        }

    }

    private fun queryGroups(
        groups: List<DrawerAppGroup>,
        query: String
    ): List<DrawerAppGroup> {
        if (query.isBlank()) return groups
        return groups
            .mapNotNull { group ->

                val filteredApps = group.apps.filter {
                    it.name.contains(query, ignoreCase = true)
                }

                if (filteredApps.isEmpty()) null
                else group.copy(apps = filteredApps)

            }
    }

    private fun observeApps() {
        repository.apps
            .onEach { apps ->

                val drawerGroups = buildDrawerGroups(apps)
                val desktopGroups = buildDesktopTiles(apps)

                _state.update { current ->

                    val queriedDrawerAppGroups = queryGroups(
                        groups = drawerGroups,
                        query = current.query
                    )

                    val queriedDrawerAppsCount = queriedDrawerAppGroups.sumOf { it.apps.size }

                    current.copy(
                        allDrawerAppGroups = drawerGroups,
                        allDrawerAppsCount = drawerGroups.sumOf { it.apps.size },
                        queriedDrawerAppGroups = queriedDrawerAppGroups,
                        queriedDrawerAppsCount = queriedDrawerAppsCount
                    ).also {
                        current.desktopTileGroups.apply {
                            clear()
                            addAll(desktopGroups)
                        }
                    }

                }

            }
            .launchIn(viewModelScope)
    }

    private fun buildDrawerGroups(
        apps: List<AppInfo>
    ): List<DrawerAppGroup> = apps
        .groupBy {
            val c = it.name.first().uppercaseChar()
            if (c.isDigit()) "0-9" else c.toString()
        }
        .map { (key, apps) ->
            DrawerAppGroup(
                group = key,
                apps = apps
            )
        }

    private fun buildDesktopTiles(
        apps: List<AppInfo>
    ): List<TileGroup> {

        val dockApps = defaultDesktopApps
            .sortedBy { it.index }
            .mapNotNull { dock ->
                apps.find { it.packageName == dock.packageName }
            }

        return buildList {

            // Group 1: 2x2, multiple mini tiles
            add(
                TileGroup(
                    id = "group:dialer",
                    spanX = 2,
                    spanY = 2,
                    tiles = listOfNotNull(
                        dockApps.getOrNull(0)
                    ).map {
                        appToTile(app = it, spanX = 2, spanY = 2)
                    }
                )
            )

            // Group 1: 2x2, multiple mini tiles
            add(
                TileGroup(
                    id = "group:messages",
                    spanX = 4,
                    spanY = 2,
                    tiles = listOfNotNull(
                        dockApps.getOrNull(1)
                    ).map { appToTile(app = it, spanX = 4, spanY = 2) }
                )
            )

            // Group 1: 2x2, multiple mini tiles
            add(
                TileGroup(
                    id = "group:communication",
                    spanX = 2,
                    spanY = 2,
                    tiles = listOfNotNull(
                        dockApps.getOrNull(0),
                        dockApps.getOrNull(1),
                        dockApps.getOrNull(2),
                        dockApps.getOrNull(3)
                    ).map { appToTile(it) }
                )
            )

            // Group 2: 2x2, single tile
            dockApps.getOrNull(4)?.let { app ->
                add(
                    TileGroup(
                        id = "group:camera",
                        spanX = 2,
                        spanY = 2,
                        tiles = listOf(
                            appToTile(
                                app,
                                spanX = 2,
                                spanY = 2
                            )
                        )
                    )
                )
            }

            // Group 3: 2x2, single tile
            dockApps.getOrNull(5)?.let { app ->
                add(
                    TileGroup(
                        id = "group:music",
                        spanX = 2,
                        spanY = 2,
                        tiles = listOf(
                            appToTile(
                                app,
                                spanX = 2,
                                spanY = 2
                            )
                        )
                    )
                )
            }

            // Group 4: 4x2, mixed mini tiles (optional extra)
            add(
                TileGroup(
                    id = "group:mixed",
                    spanX = 4,
                    spanY = 2,
                    tiles = dockApps
                        .drop(0)
                        .take(3)
                        .map { appToTile(it) }
                )
            )
        }

    }

    private fun appToTile(
        app: AppInfo,
        spanX: Int = 1,
        spanY: Int = 1
    ): Tile {
        return Tile(
            id = app.packageName,
            appInfo = app,
            spanX = spanX,
            spanY = spanY
        )
    }

}