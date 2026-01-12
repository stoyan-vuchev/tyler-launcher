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

import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.stoyanvuchev.tylerlauncher.data.AppQuery
import com.stoyanvuchev.tylerlauncher.domain.model.AppInfo
import com.stoyanvuchev.tylerlauncher.presentation.launcher.desktop.Tile
import com.stoyanvuchev.tylerlauncher.presentation.launcher.desktop.TileGroup
import com.stoyanvuchev.tylerlauncher.presentation.launcher.desktop.defaultDesktopApps
import com.stoyanvuchev.tylerlauncher.presentation.launcher.drawer.DrawerAppGroup
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class LauncherActivityViewModel @Inject constructor(
    private val appQuery: AppQuery
) : ViewModel() {

    private val _state = MutableStateFlow(LauncherActivityState())
    val state = _state
        .onStart { initApps() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = LauncherActivityState()
        )

    val desktopTiles = mutableStateListOf<TileGroup>()
    val drawerAppGroups: StateFlow<List<DrawerAppGroup>> = state
        .map { it.drawerAppGroups to it.query }
        .distinctUntilChanged()
        .map { (groups, query) ->
            queryGroups(groups, query)
        }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            emptyList()
        )

    private val _homePressed = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val homePressed = _homePressed.asSharedFlow()

    fun onHomePressed() {
        _homePressed.tryEmit(Unit)
        _state.update { it.copy(query = "") }
    }

    fun onLaunchApp(hasLaunchedApp: Boolean) {
        _state.update {
            it.copy(
                hasLaunchedApp = hasLaunchedApp
            )
        }
    }

    fun onQueryText(query: String) {
        _state.update { it.copy(query = query) }
    }

    fun onRearrangeTiles(
        groupId: String,
        tiles: List<Tile>
    ) {
        desktopTiles.replaceAll { group ->
            if (group.id == groupId) group.copy(tiles = tiles)
            else group
        }
    }

    fun onRearrangeGroup(fromIndex: Int, toIndex: Int) {
        if (fromIndex - 1 == toIndex - 1) return
        desktopTiles.apply {
            add(toIndex - 1, removeAt(fromIndex - 1))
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


    private fun initApps() {
        viewModelScope.launch {

            val apps = withContext(Dispatchers.IO) { appQuery.getAllPackages() }
            val drawerAppGroups = withContext(Dispatchers.Default) {
                apps
                    .groupBy {
                        val char = it.name.first().uppercaseChar()
                        if (char.isDigit()) "0-9"
                        else char
                    }
                    .map {
                        DrawerAppGroup(
                            group = it.key.toString(),
                            apps = it.value
                        )
                    }
            }

            val drawerAppsCount = withContext(Dispatchers.Default) {
                drawerAppGroups.sumOf { it.apps.size }
            }

            val desktopTilesList = withContext(Dispatchers.Default) {

                val dockApps = defaultDesktopApps
                    .sortedBy { it.index }
                    .mapNotNull { dockApp ->
                        apps.find { it.packageName == dockApp.packageName }
                    }

                buildList {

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

            desktopTiles.clear()
            desktopTiles.addAll(desktopTilesList)
            _state.update {
                it.copy(
                    drawerAppGroups = drawerAppGroups,
                    drawerAppsCount = drawerAppsCount
                )
            }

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