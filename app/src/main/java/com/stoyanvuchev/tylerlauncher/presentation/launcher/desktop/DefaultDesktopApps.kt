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

import androidx.compose.runtime.Stable

@Stable
val defaultDesktopApps = listOf(
    DefaultDesktopApp(
        "com.samsung.android.dialer",
        0
    ),
    DefaultDesktopApp(
        "com.google.android.apps.messaging",
        1
    ),
    DefaultDesktopApp(
        "com.sec.android.app.sbrowser",
        2
    ),
    DefaultDesktopApp(
        "com.sec.android.gallery3d",
        3
    ),
    DefaultDesktopApp(
        "com.sec.android.app.camera",
        4
    ),
    DefaultDesktopApp(
        "com.google.android.apps.youtube.music",
        5
    )
)

@Stable
data class DefaultDesktopApp(
    val packageName: String,
    val index: Int
)