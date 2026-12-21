package com.example.mushafs.core

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.ActivityInfo
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat

/**
 * Unwraps Compose LocalContext safely to locate the hosting Activity.
 */
fun Context.findHostActivity(): Activity? {
    var current: Context? = this
    while (current is ContextWrapper) {
        if (current is Activity) return current
        current = current.baseContext
    }
    return null
}

/**
 * Maps a user-selected [MushafOrientationMode] to the corresponding Android [ActivityInfo] constant.
 */
fun resolveAndroidScreenOrientation(mode: MushafOrientationMode): Int = when (mode) {
    MushafOrientationMode.AUTO -> ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
    MushafOrientationMode.PORTRAIT -> ActivityInfo.SCREEN_ORIENTATION_SENSOR_PORTRAIT
    MushafOrientationMode.LANDSCAPE -> ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
}

/**
 * Applies the selected [MushafOrientationMode] while inside the Mushaf viewer and
 * strictly restores the host Activity's original `requestedOrientation` on exit.
 */
@Composable
fun MushafOrientationEffect(mode: MushafOrientationMode) {
    val context = LocalContext.current
    val activity = remember(context) { context.findHostActivity() }
    val originalOrientation = remember(activity) {
        activity?.requestedOrientation ?: ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
    }

    LaunchedEffect(activity, mode) {
        val target = resolveAndroidScreenOrientation(mode)
        if (activity != null && activity.requestedOrientation != target) {
            runCatching { activity.requestedOrientation = target }
        }
    }

    DisposableEffect(activity) {
        onDispose {
            if (activity != null && activity.requestedOrientation != originalOrientation) {
                runCatching { activity.requestedOrientation = originalOrientation }
            }
        }
    }
}

/**
 * Controls Android system bars (status bar & navigation bar) safely for Full Screen
 * and Cinematic Reading modes using transient swipe-reveal behavior.
 * Always restores system bars on exit or disposal.
 */
@Composable
fun MushafSystemBarsEffect(isFullScreen: Boolean) {
    val context = LocalContext.current
    val view = LocalView.current
    val activity = remember(context) { context.findHostActivity() }

    LaunchedEffect(activity, view, isFullScreen) {
        val window = activity?.window ?: return@LaunchedEffect
        runCatching {
            val controller = WindowCompat.getInsetsController(window, view)
            if (isFullScreen) {
                controller.systemBarsBehavior =
                    WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                controller.hide(WindowInsetsCompat.Type.systemBars())
            } else {
                controller.show(WindowInsetsCompat.Type.systemBars())
            }
        }
    }

    DisposableEffect(activity, view) {
        onDispose {
            val window = activity?.window ?: return@onDispose
            runCatching {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.show(WindowInsetsCompat.Type.systemBars())
            }
        }
    }
}
