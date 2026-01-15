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

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.drawable.AdaptiveIconDrawable
import android.graphics.drawable.Drawable
import com.stoyanvuchev.tylerlauncher.BuildConfig
import com.stoyanvuchev.tylerlauncher.domain.model.AppInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class AppQuery @Inject constructor(
    private val context: Context
) {

    suspend fun getAllPackages(): List<AppInfo> {
        return try {

            val intent = Intent(Intent.ACTION_MAIN, null)
                .apply { addCategory(Intent.CATEGORY_LAUNCHER) }

            val list = withContext(Dispatchers.IO) {
                context.packageManager.queryIntentActivities(
                    intent,
                    PackageManager.ResolveInfoFlags.of(0)
                ).map { resolveInfo ->
                    val icon = loadIcon(resolveInfo.activityInfo.applicationInfo.packageName)
                    AppInfo(
                        packageName = resolveInfo.activityInfo.applicationInfo.packageName,
                        name = context.packageManager.getApplicationLabel(
                            resolveInfo.activityInfo.applicationInfo
                        ).toString(),
                        icon = icon.first,
                        useIconTint = icon.second
                    )
                }.sortedBy { it.name.uppercase() }
                    .distinctBy { it.packageName }
                    .filter { it.packageName != BuildConfig.APPLICATION_ID }
            }

            list

        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    private suspend fun loadIcon(
        packageName: String?
    ): Pair<Drawable?, Boolean> {
        return try {
            if (packageName != null) {
                withContext(Dispatchers.IO) {

                    val applicationInfo = context.packageManager.getApplicationInfo(
                        packageName,
                        PackageManager.ApplicationInfoFlags.of(
                            PackageManager.GET_META_DATA.toLong()
                        )
                    )

                    val icon = applicationInfo.loadIcon(context.packageManager)
                    if (icon is AdaptiveIconDrawable) {
                        icon.monochrome?.let { Pair(it, true) }
                            ?: Pair(icon.foreground, false)
                    } else Pair(icon, false)

                }
            } else Pair(null, false)
        } catch (e: Exception) {
            e.printStackTrace()
            Pair(null, false)
        }
    }


}