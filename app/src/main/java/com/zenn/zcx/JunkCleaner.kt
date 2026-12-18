package com.zenn.zcx

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Environment
import java.io.File

object JunkCleaner {

    class Junk(val files: List<File>, val bytes: Long)

    private val junkExt = setOf("tmp", "temp", "log", "dmp", "chk")

    fun hasAccess(ctx: Context): Boolean =
        if (Build.VERSION.SDK_INT >= 30) {
            Environment.isExternalStorageManager()
        } else {
            ctx.checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE) ==
                PackageManager.PERMISSION_GRANTED
        }

    fun scan(ctx: Context, includeShared: Boolean): Junk {
        val list = ArrayList<File>()
        ctx.cacheDir.walkTopDown().filter { it.isFile }.forEach { list.add(it) }
        ctx.externalCacheDir?.walkTopDown()?.filter { it.isFile }?.forEach { list.add(it) }
        if (includeShared) {
            walk(Environment.getExternalStorageDirectory(), 0, list)
        }
        var total = 0L
        for (f in list) total += f.length()
        return Junk(list, total)
    }

    private fun walk(dir: File, depth: Int, out: MutableList<File>) {
        if (depth > 8) return
        val children = dir.listFiles() ?: return
        for (f in children) {
            if (f.isDirectory) {
                if (depth == 0 && f.name == "Android") continue
                if (f.name == ".thumbnails") {
                    f.walkTopDown().filter { it.isFile }.forEach { out.add(it) }
                } else {
                    walk(f, depth + 1, out)
                }
            } else if (f.extension.lowercase() in junkExt) {
                out.add(f)
            }
        }
    }

    fun delete(junk: Junk): Long {
        var freed = 0L
        for (f in junk.files) {
            val size = f.length()
            if (f.delete()) freed += size
        }
        return freed
    }
}
