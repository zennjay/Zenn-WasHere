package com.zenn.zcx

import android.app.ActivityManager
import android.content.Context
import android.content.pm.ApplicationInfo

object Booster {

    data class Result(val targeted: Int, val freedBytes: Long)

    /**
     * Mengirim perintah killBackgroundProcesses ke semua aplikasi user (bukan sistem).
     * Ini hanya mematikan proses yang sedang di background; aplikasi yang sedang dipakai
     * tidak terganggu. Android boleh menjalankan ulang sebagian aplikasi sendiri.
     * Jalankan di background thread.
     */
    fun boost(ctx: Context): Result {
        val am = ctx.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val before = SystemInfo.ram(ctx).avail
        var count = 0
        for (app in ctx.packageManager.getInstalledApplications(0)) {
            if (app.packageName == ctx.packageName) continue
            if (app.flags and ApplicationInfo.FLAG_SYSTEM != 0) continue
            if (app.flags and ApplicationInfo.FLAG_STOPPED != 0) continue
            am.killBackgroundProcesses(app.packageName)
            count++
        }
        Thread.sleep(900)
        val after = SystemInfo.ram(ctx).avail
        return Result(count, (after - before).coerceAtLeast(0L))
    }
}
