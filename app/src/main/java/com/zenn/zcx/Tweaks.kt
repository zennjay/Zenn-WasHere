package com.zenn.zcx

import android.content.Context
import android.provider.Settings
import java.util.Locale

object Tweaks {
    private val keys = arrayOf(
        Settings.Global.WINDOW_ANIMATION_SCALE,
        Settings.Global.TRANSITION_ANIMATION_SCALE,
        Settings.Global.ANIMATOR_DURATION_SCALE
    )

    const val ADB_COMMAND =
        "adb shell pm grant com.zenn.zcx android.permission.WRITE_SECURE_SETTINGS"

    fun current(ctx: Context): String =
        keys.joinToString(" / ") {
            String.format(Locale.US, "%.1fx", Settings.Global.getFloat(ctx.contentResolver, it, 1f))
        }

    /** true jika berhasil. false jika izin WRITE_SECURE_SETTINGS belum diberikan via ADB. */
    fun set(ctx: Context, value: Float): Boolean = try {
        for (k in keys) Settings.Global.putFloat(ctx.contentResolver, k, value)
        true
    } catch (e: SecurityException) {
        false
    }
}
