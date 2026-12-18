package com.zenn.zcx

import android.app.Activity
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.LinearLayout
import android.widget.ListView
import android.widget.TextView

class AppListActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = UiKit.BG
        window.navigationBarColor = UiKit.BG

        val pad = UiKit.dp(this, 16)
        val header = TextView(this).apply {
            text = "Ketuk aplikasi → Penyimpanan → Hapus cache, atau Paksa berhenti / Nonaktifkan / Copot."
            setTextColor(UiKit.MUTED)
            textSize = 13f
            setPadding(pad, pad, pad, pad)
        }
        val list = ListView(this).apply {
            setBackgroundColor(UiKit.BG)
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
        }
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(UiKit.BG)
            addView(header)
            addView(list)
        }
        setContentView(root)

        val ui = Handler(Looper.getMainLooper())
        Thread {
            val pm = packageManager
            val apps = pm.getInstalledApplications(0)
                .filter { it.flags and ApplicationInfo.FLAG_SYSTEM == 0 && it.packageName != packageName }
                .map { Pair(pm.getApplicationLabel(it).toString(), it.packageName) }
                .sortedBy { it.first.lowercase() }
            ui.post {
                val rows = apps.map { it.first + "\n" + it.second }
                list.adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, rows)
                list.setOnItemClickListener { _, _, pos, _ ->
                    startActivity(Intent(
                        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                        Uri.parse("package:" + apps[pos].second)
                    ))
                }
            }
        }.start()
    }
}
