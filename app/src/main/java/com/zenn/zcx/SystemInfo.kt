package com.zenn.zcx

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.os.SystemClock
import java.util.Locale

data class RamInfo(val total: Long, val avail: Long) {
    val used: Long get() = total - avail
    val percent: Int get() = if (total > 0) (used * 100 / total).toInt() else 0
}

data class StorageInfo(val total: Long, val free: Long) {
    val used: Long get() = total - free
    val percent: Int get() = if (total > 0) (used * 100 / total).toInt() else 0
}

data class BatteryInfo(val level: Int, val tempC: Float, val voltageV: Float, val charging: Boolean)

object SystemInfo {

    fun ram(ctx: Context): RamInfo {
        val am = ctx.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val mi = ActivityManager.MemoryInfo()
        am.getMemoryInfo(mi)
        return RamInfo(mi.totalMem, mi.availMem)
    }

    fun storage(): StorageInfo {
        val st = StatFs(Environment.getDataDirectory().path)
        return StorageInfo(st.totalBytes, st.availableBytes)
    }

    fun battery(ctx: Context): BatteryInfo {
        val i = ctx.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = i?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = i?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val temp = (i?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) ?: 0) / 10f
        val volt = (i?.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 0) ?: 0) / 1000f
        val status = i?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val charging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL
        val pct = if (level >= 0 && scale > 0) level * 100 / scale else -1
        return BatteryInfo(pct, temp, volt, charging)
    }

    fun deviceSummary(ctx: Context): String {
        val am = ctx.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val abi = if (Build.SUPPORTED_ABIS.isNotEmpty()) Build.SUPPORTED_ABIS[0] else "?"
        val low = if (am.isLowRamDevice) " • RAM rendah" else ""
        return "${Build.MANUFACTURER} ${Build.MODEL}\n" +
            "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})\n" +
            "CPU: ${Runtime.getRuntime().availableProcessors()} core • $abi$low\n" +
            "Nyala sejak: ${uptime()}"
    }

    private fun uptime(): String {
        val s = SystemClock.elapsedRealtime() / 1000
        val d = s / 86400
        val h = (s % 86400) / 3600
        val m = (s % 3600) / 60
        return if (d > 0) "${d}h ${h}j ${m}m" else "${h}j ${m}m"
    }

    fun fmt(b: Long): String = when {
        b >= (1L shl 30) -> String.format(Locale.US, "%.2f GB", b / (1024.0 * 1024.0 * 1024.0))
        b >= (1L shl 20) -> String.format(Locale.US, "%.1f MB", b / (1024.0 * 1024.0))
        b >= 1024L -> String.format(Locale.US, "%.0f KB", b / 1024.0)
        else -> "$b B"
    }
}
