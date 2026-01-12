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

package com.stoyanvuchev.tylerlauncher.presentation.launcher.util

import androidx.compose.foundation.pager.PagerState
import kotlin.math.absoluteValue

object PagerUtils {

    fun calculateConsumedValue(
        pagerState: PagerState,
        pagerHeightPx: Int
    ) = when {

        pagerState.currentPage == 0 ->
            pagerState.currentPageOffsetFraction
                .coerceIn(0f, 1f) * pagerHeightPx

        pagerState.currentPage >= 1 ->
            pagerHeightPx +
                    pagerState.currentPageOffsetFraction
                        .coerceIn(-1f, 0f) * pagerHeightPx

        else -> 0f

    }.absoluteValue

}