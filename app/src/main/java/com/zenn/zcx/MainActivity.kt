package com.zenn.zcx

import android.Manifest
import android.app.Activity
import android.app.AlertDialog
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Typeface
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {

    private val ui = Handler(Looper.getMainLooper())

    private lateinit var ramText: TextView
    private lateinit var ramBar: ProgressBar
    private lateinit var storageText: TextView
    private lateinit var storageBar: ProgressBar
    private lateinit var batteryText: TextView
    private lateinit var deviceText: TextView
    private lateinit var animText: TextView
    private lateinit var resultText: TextView

    private val ticker = object : Runnable {
        override fun run() {
            refresh()
            ui.postDelayed(this, 3000)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = UiKit.BG
        window.navigationBarColor = UiKit.BG

        val pad = UiKit.dp(this, 16)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(pad, pad, pad, pad)
        }

        root.addView(TextView(this).apply {
            text = "zcx"
            textSize = 34f
            setTextColor(UiKit.ACCENT)
            typeface = Typeface.DEFAULT_BOLD
        })
        root.addView(UiKit.body(this, "Pelancar & monitor performa HP • tanpa root"))
        root.addView(View(this), LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, UiKit.dp(this, 16)))

        // RAM
        val ramCard = UiKit.card(this)
        ramCard.addView(UiKit.title(this, "Memori (RAM)"))
        ramBar = UiKit.bar(this)
        ramCard.addView(ramBar)
        ramText = UiKit.body(this)
        ramCard.addView(ramText)
        root.addView(ramCard)

        // Penyimpanan + baterai
        val stCard = UiKit.card(this)
        stCard.addView(UiKit.title(this, "Penyimpanan & Baterai"))
        storageBar = UiKit.bar(this)
        stCard.addView(storageBar)
        storageText = UiKit.body(this)
        stCard.addView(storageText)
        batteryText = UiKit.body(this)
        stCard.addView(batteryText)
        root.addView(stCard)

        // Perangkat
        val devCard = UiKit.card(this)
        devCard.addView(UiKit.title(this, "Perangkat"))
        deviceText = UiKit.body(this)
        devCard.addView(deviceText)
        root.addView(devCard)

        // Aksi utama
        val actCard = UiKit.card(this)
        actCard.addView(UiKit.title(this, "Bersihkan & Percepat"))
        actCard.addView(UiKit.button(this, "⚡ Boost RAM") { boost() })
        actCard.addView(UiKit.button(this, "🧹 Scan & hapus file sampah") { scanJunk() })
        resultText = UiKit.body(this, "Siap.")
        actCard.addView(resultText)
        root.addView(actCard)

        // Animasi
        val animCard = UiKit.card(this)
        animCard.addView(UiKit.title(this, "Animasi lebih cepat"))
        animText = UiKit.body(this)
        animCard.addView(animText)
        animCard.addView(UiKit.button(this, "Animasi 0.5x (terasa lebih ngebut)") { setAnim(0.5f) })
        animCard.addView(UiKit.button(this, "Kembalikan normal 1x", UiKit.SOFT) { setAnim(1f) })
        root.addView(animCard)

        // Pintasan
        val shortCard = UiKit.card(this)
        shortCard.addView(UiKit.title(this, "Pintasan setelan"))
        shortCard.addView(UiKit.button(this, "📱 Kelola aplikasi (hapus cache / paksa berhenti)", UiKit.SOFT) {
            startActivity(Intent(this, AppListActivity::class.java))
        })
        shortCard.addView(UiKit.button(this, "🔋 Optimasi baterai", UiKit.SOFT) {
            openSettings(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
        })
        shortCard.addView(UiKit.button(this, "💾 Penyimpanan", UiKit.SOFT) {
            openSettings(Settings.ACTION_INTERNAL_STORAGE_SETTINGS)
        })
        shortCard.addView(UiKit.button(this, "🛠 Opsi Developer", UiKit.SOFT) { openDevOptions() })
        root.addView(shortCard)

        // Tips
        val tipCard = UiKit.card(this)
        tipCard.addView(UiKit.title(this, "Tips anti lag"))
        tipCard.addView(UiKit.body(this,
            "• Sisakan minimal 15% penyimpanan kosong\n" +
            "• Restart HP seminggu sekali\n" +
            "• Hapus atau nonaktifkan aplikasi yang jarang dipakai\n" +
            "• Update sistem & aplikasi, matikan widget/wallpaper animasi berat\n" +
            "• HP panas membuat CPU menurunkan kecepatan, istirahatkan dulu"))
        root.addView(tipCard)

        setContentView(ScrollView(this).apply {
            setBackgroundColor(UiKit.BG)
            addView(root)
        })
    }

    override fun onResume() {
        super.onResume()
        ui.post(ticker)
    }

    override fun onPause() {
        super.onPause()
        ui.removeCallbacks(ticker)
    }

    private fun refresh() {
        val r = SystemInfo.ram(this)
        ramBar.progress = r.percent
        ramBar.progressTintList = ColorStateList.valueOf(UiKit.levelColor(r.percent))
        ramText.text = "Terpakai ${SystemInfo.fmt(r.used)} dari ${SystemInfo.fmt(r.total)} (${r.percent}%)\n" +
            "Tersedia ${SystemInfo.fmt(r.avail)}"

        val s = SystemInfo.storage()
        storageBar.progress = s.percent
        storageBar.progressTintList = ColorStateList.valueOf(UiKit.levelColor(s.percent))
        storageText.text = "Terpakai ${SystemInfo.fmt(s.used)} dari ${SystemInfo.fmt(s.total)} (${s.percent}%)\n" +
            "Kosong ${SystemInfo.fmt(s.free)}"

        val b = SystemInfo.battery(this)
        val hot = if (b.tempC >= 42f) "  ⚠ panas" else ""
        batteryText.text = "Baterai ${b.level}% • ${"%.1f".format(b.tempC)}°C • " +
            "${"%.2f".format(b.voltageV)}V • ${if (b.charging) "mengisi" else "tidak mengisi"}$hot"

        deviceText.text = SystemInfo.deviceSummary(this)
        animText.text = "Skala animasi sekarang (window / transisi / animator): ${Tweaks.current(this)}"
    }

    // ---------- Boost RAM ----------
    private fun boost() {
        resultText.text = "Membersihkan memori..."
        Thread {
            val res = Booster.boost(applicationContext)
            ui.post {
                resultText.text = "Perintah bersihkan dikirim ke ${res.targeted} aplikasi.\n" +
                    if (res.freedBytes > 0)
                        "RAM tersedia bertambah ±${SystemInfo.fmt(res.freedBytes)}."
                    else
                        "RAM tersedia tidak berubah berarti (memori sudah cukup bersih)."
                refresh()
            }
        }.start()
    }

    // ---------- Sampah ----------
    private fun scanJunk() {
        if (JunkCleaner.hasAccess(this)) {
            runScan(true)
        } else {
            AlertDialog.Builder(this)
                .setTitle("Izin penyimpanan")
                .setMessage("Untuk mencari file sampah (.tmp, .log, thumbnail) di penyimpanan, zcx butuh izin akses file. Atau scan cache zcx saja.")
                .setPositiveButton("Beri izin") { _, _ -> askStorageAccess() }
                .setNegativeButton("Cache zcx saja") { _, _ -> runScan(false) }
                .show()
        }
    }

    private fun askStorageAccess() {
        if (Build.VERSION.SDK_INT >= 30) {
            try {
                startActivity(Intent(
                    Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION,
                    Uri.parse("package:$packageName")
                ))
            } catch (e: Exception) {
                startActivity(Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION))
            }
        } else {
            requestPermissions(arrayOf(Manifest.permission.WRITE_EXTERNAL_STORAGE), 1)
        }
        Toast.makeText(this, "Setelah izin diberikan, tekan Scan lagi", Toast.LENGTH_LONG).show()
    }

    private fun runScan(shared: Boolean) {
        resultText.text = "Memindai..."
        Thread {
            val junk = JunkCleaner.scan(applicationContext, shared)
            ui.post { showJunk(junk) }
        }.start()
    }

    private fun showJunk(junk: JunkCleaner.Junk) {
        if (junk.files.isEmpty()) {
            resultText.text = "Tidak ada file sampah ditemukan."
            return
        }
        val sample = junk.files.take(5).joinToString("\n") { "• " + it.name }
        AlertDialog.Builder(this)
            .setTitle("Sampah ditemukan")
            .setMessage("${junk.files.size} file • ${SystemInfo.fmt(junk.bytes)}\n\nContoh:\n$sample\n\nHapus sekarang?")
            .setPositiveButton("Hapus") { _, _ ->
                Thread {
                    val freed = JunkCleaner.delete(junk)
                    ui.post {
                        resultText.text = "Selesai. Ruang yang dibebaskan ±${SystemInfo.fmt(freed)}."
                        refresh()
                    }
                }.start()
            }
            .setNegativeButton("Batal") { _, _ -> resultText.text = "Dibatalkan." }
            .show()
    }

    // ---------- Animasi ----------
    private fun setAnim(v: Float) {
        if (Tweaks.set(this, v)) {
            refresh()
            Toast.makeText(this, "Skala animasi diubah ke ${v}x", Toast.LENGTH_SHORT).show()
        } else {
            showAdbDialog()
        }
    }

    private fun showAdbDialog() {
        AlertDialog.Builder(this)
            .setTitle("Butuh izin sekali saja")
            .setMessage(
                "Android melarang aplikasi mengubah setelan ini tanpa izin khusus. Tanpa root, " +
                "izin bisa diberikan sekali lewat komputer (USB debugging aktif):\n\n" +
                Tweaks.ADB_COMMAND + "\n\nLalu tekan tombol animasi lagi.\n\n" +
                "Cara manual: Opsi Developer → Window / Transition / Animator animation scale → 0.5x."
            )
            .setPositiveButton("Salin perintah") { _, _ ->
                val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                cm.setPrimaryClip(ClipData.newPlainText("adb", Tweaks.ADB_COMMAND))
                Toast.makeText(this, "Perintah disalin", Toast.LENGTH_SHORT).show()
            }
            .setNeutralButton("Buka Opsi Developer") { _, _ -> openDevOptions() }
            .setNegativeButton("Tutup", null)
            .show()
    }

    // ---------- Pintasan ----------
    private fun openSettings(action: String) {
        try {
            startActivity(Intent(action))
        } catch (e: Exception) {
            Toast.makeText(this, "Setelan ini tidak tersedia di HP kamu", Toast.LENGTH_SHORT).show()
        }
    }

    private fun openDevOptions() {
        try {
            startActivity(Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS))
        } catch (e: Exception) {
            Toast.makeText(
                this,
                "Aktifkan dulu: Setelan → Tentang HP → ketuk Nomor build 7x",
                Toast.LENGTH_LONG
            ).show()
        }
    }
}
