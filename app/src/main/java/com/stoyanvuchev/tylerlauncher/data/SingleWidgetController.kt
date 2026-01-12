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

package com.stoyanvuchev.tylerlauncher.data

import android.appwidget.AppWidgetHost
import android.appwidget.AppWidgetHostView
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProviderInfo
import android.content.Context
import com.stoyanvuchev.tylerlauncher.applyDefaultPadding

class SingleWidgetController(
    private val context: Context
) {

    private val appWidgetManager = AppWidgetManager.getInstance(context)
    val appWidgetHost = AppWidgetHost(context, HOST_ID)

    var appWidgetId: Int = AppWidgetManager.INVALID_APPWIDGET_ID
        private set

    fun findProvider(
        packageName: String,
        className: String? = null
    ): AppWidgetProviderInfo? {
        return appWidgetManager.installedProviders.firstOrNull {
            it.provider.packageName == packageName &&
                    (className == null || it.provider.className == className)
        }
    }

    fun allocateWidgetId(): Int {
        appWidgetId = appWidgetHost.allocateAppWidgetId()
        return appWidgetId
    }

    fun bindIfAllowed(provider: AppWidgetProviderInfo): Boolean {
        return appWidgetManager.bindAppWidgetIdIfAllowed(
            appWidgetId,
            provider.provider
        )
    }

    fun createHostView(
        provider: AppWidgetProviderInfo
    ): AppWidgetHostView {
        return appWidgetHost.createView(
            context,
            appWidgetId,
            provider
        ).apply {
            setAppWidget(appWidgetId, provider)
            applyDefaultPadding(context)
        }
    }

    fun startListening() = appWidgetHost.startListening()
    fun stopListening() = appWidgetHost.stopListening()

    companion object {
        const val HOST_ID = 1001
        const val REQUEST_BIND_WIDGET = 2001
        const val REQUEST_CONFIGURE_WIDGET = 2002
    }

}