/*
 * Copyright 2021, Lawnchair
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package app.lawnchair.util

import android.content.Context
import android.content.pm.LauncherActivityInfo
import android.content.pm.LauncherApps
import android.graphics.Bitmap
import android.graphics.drawable.BitmapDrawable
import android.os.Handler
import android.os.Process
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.core.graphics.drawable.toBitmap
import com.android.launcher3.AppFilter
import com.android.launcher3.LauncherAppState
import com.android.launcher3.Utilities
import com.android.launcher3.model.data.AppInfo
import com.android.launcher3.pm.UserCache
import com.android.launcher3.util.ComponentKey
import com.android.launcher3.util.Executors.MODEL_EXECUTOR
import java.util.Comparator.comparing
import java.util.Locale

@Composable
fun appsState(
    filter: AppFilter = AppFilter(LocalContext.current),
    comparator: Comparator<App> = appComparator,
): State<List<App>> {
    val context = LocalContext.current
    val appsState = remember { mutableStateOf(emptyList<App>()) }
    DisposableEffect(Unit) {
        Utilities.postAsyncCallback(Handler(MODEL_EXECUTOR.looper)) {
            val launcherApps = context.getSystemService(LauncherApps::class.java)

            if (launcherApps != null) {
                appsState.value = UserCache.INSTANCE.get(context).userProfiles.asSequence()
                    .flatMap { launcherApps.getActivityList(null, it) }
                    .filter { filter.shouldShowApp(it.componentName) }
                    .map { App(context, it) }
                    .sortedWith(comparator)
                    .toList()
            }
        }
        onDispose { }
    }
    return appsState
}

class App(context: Context, private val info: LauncherActivityInfo) {

    val label get() = info.label.toString()

    // Adds the profile badge text (e.g. "Private Chrome") so profile copies can be told apart.
    val displayLabel = context.packageManager.getUserBadgedLabel(info.label, info.user).toString()
    val icon: Bitmap
    val key = ComponentKey(info.componentName, info.user)

    init {
        val appInfo = AppInfo(context, info, info.user)
        LauncherAppState.getInstance(context).iconCache.getTitleAndIcon(appInfo, false)
        icon = badged(context, appInfo.bitmap.icon)
    }

    // Adds the system profile badge (e.g. the Private Space lock) to the icon, matching the label.
    private fun badged(context: Context, icon: Bitmap): Bitmap {
        if (info.user == Process.myUserHandle()) return icon
        return try {
            context.packageManager.getUserBadgedIcon(BitmapDrawable(context.resources, icon), info.user)
                .toBitmap(icon.width, icon.height)
        } catch (e: RuntimeException) {
            icon
        }
    }

    fun toAppInfo(context: Context): AppInfo {
        return AppInfo(context, info, info.user)
    }
}

val appComparator: Comparator<App> = comparing { it.label.lowercase(Locale.getDefault()) }
