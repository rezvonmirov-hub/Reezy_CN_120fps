package com.reezy.cn.app

import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import rikka.shizuku.Shizuku
import java.util.Locale
import kotlin.math.roundToInt

class MainActivity : Activity() {
    private val bg = Color.rgb(13, 11, 18)
    private val cardColor = Color.rgb(27, 23, 36)
    private val accent = Color.rgb(166, 124, 255)
    private val pale = Color.rgb(218, 202, 255)
    private val muted = Color.rgb(174, 166, 190)
    private var selectedHz = 120
    private lateinit var status: TextView
    private lateinit var modes: LinearLayout
    private lateinit var applyButton: Button
    private lateinit var connectButton: Button
    private val requestCode = 4102

    private data class Words(
        val tagline: String, val refresh: String, val available: String, val device: String,
        val apply: String, val connect: String, val openSettings: String, val state: String,
        val shizukuMissing: String, val permissionNeeded: String, val connected: String,
        val applied: String, val failed: String, val noteTitle: String, val note: String,
        val restore: String, val restored: String, val noSaved: String, val language: String,
        val footer: String
    )

    private fun words() = when (Locale.getDefault().language) {
        "ru" -> Words("Управление доступными режимами экрана", "Частота обновления", "Режимы дисплея",
            "Устройство", "Применить режим", "Подключить Shizuku / запросить доступ", "Открыть настройки экрана",
            "Состояние", "Shizuku не запущен. Сначала запусти его отдельно.", "Нужно разрешение Shizuku.",
            "Shizuku подключён и разрешение выдано.", "Команда отправлена. Проверь фактическую частоту в настройках экрана.",
            "Не удалось применить режим. Эта прошивка могла отклонить команду.", "Важное ограничение",
            "Приложение пытается изменить системные min_refresh_rate и peak_refresh_rate через Shizuku. Поддержка зависит от Android, производителя и разрешений ADB. Это не снимает отдельный лимит FPS в игре и не гарантирует 90/120 FPS.",
            "Восстановить прежние значения", "Предыдущие значения восстановлены.", "Сохранённых значений нет.",
            "Язык интерфейса следует языку устройства (English / Русский / 简体中文).", "Без root · Shizuku/ADB по желанию")
        "zh" -> Words("管理设备实际提供的屏幕模式", "刷新率", "屏幕支持的模式", "设备信息", "应用模式",
            "连接 Shizuku / 请求权限", "打开显示设置", "状态", "Shizuku 尚未运行，请先启动 Shizuku。", "需要 Shizuku 授权。",
            "Shizuku 已连接且授权成功。", "已发送设置命令，请在显示设置中确认实际刷新率。", "应用失败，系统可能拒绝了此命令。",
            "重要说明", "应用通过 Shizuku 尝试修改系统 min_refresh_rate 和 peak_refresh_rate。是否有效取决于 Android、厂商和 ADB 权限。这不会解除游戏自身的 FPS 限制，也不保证达到 90/120 FPS。",
            "恢复之前的设置", "已恢复之前的设置。", "没有已保存的旧设置。", "界面语言跟随设备语言。", "无需 Root · 可选 Shizuku/ADB")
        else -> Words("Manage display modes exposed by your device", "Refresh rate", "Display-supported modes", "Device info",
            "Apply mode", "Connect Shizuku / request access", "Open display settings", "Status",
            "Shizuku is not running. Start it first.", "Shizuku permission is required.", "Shizuku is connected and permission is granted.",
            "Command sent. Verify the actual refresh rate in Display settings.", "Could not apply the mode. The firmware may have rejected the command.",
            "Important limitation", "The app attempts to change system min_refresh_rate and peak_refresh_rate through Shizuku. Success depends on Android, the manufacturer and ADB privileges. This does not remove a game's own FPS cap or guarantee 90/120 FPS.",
            "Restore previous values", "Previous values restored.", "No saved values are available.", "The interface follows your device language (English / Русский / 简体中文).", "No root · Optional Shizuku/ADB")
    }

    private val permissionListener = Shizuku.OnRequestPermissionResultListener { code, result ->
        if (code == requestCode) {
            status.text = if (result == PackageManager.PERMISSION_GRANTED) words().connected else words().permissionNeeded
            updateButtons()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        Shizuku.addRequestPermissionResultListener(permissionListener)
        buildUi()
    }

    override fun onDestroy() {
        Shizuku.removeRequestPermissionResultListener(permissionListener)
        super.onDestroy()
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).roundToInt()
    private fun shape(color: Int, radius: Int = 18) = GradientDrawable().apply { setColor(color); cornerRadius = dp(radius).toFloat() }
    private fun text(s: String, size: Float, color: Int = Color.WHITE, bold: Boolean = false) = TextView(this).apply {
        text = s; textSize = size; setTextColor(color); if (bold) setTypeface(typeface, Typeface.BOLD); setPadding(0, dp(3), 0, dp(3))
    }
    private fun card() = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL; setPadding(dp(17), dp(15), dp(17), dp(15)); background = shape(cardColor)
        val lp = LinearLayout.LayoutParams(-1, -2); lp.setMargins(0, dp(7), 0, dp(7)); layoutParams = lp
    }

    private fun buildUi() {
        val w = words()
        val scroll = ScrollView(this).apply { setBackgroundColor(bg) }
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(20), dp(24), dp(20), dp(25)); setBackgroundColor(bg) }
        scroll.addView(root); setContentView(scroll)
        val header = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        val logo = TextView(this).apply { text = "R"; textSize = 27f; setTypeface(typeface, Typeface.BOLD); setTextColor(Color.WHITE); gravity = Gravity.CENTER; background = shape(accent, 17) }
        header.addView(logo, LinearLayout.LayoutParams(dp(54), dp(54)))
        val brand = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(13), 0, 0, 0) }
        brand.addView(text("Reezy_CN", 25f, Color.WHITE, true)); brand.addView(text("DISPLAY CONTROL", 10f, pale, true))
        header.addView(brand); root.addView(header)
        root.addView(text(w.tagline, 13f, muted).apply { setPadding(0, dp(12), 0, dp(12)) })

        val display = card(); display.addView(text(w.refresh, 18f, Color.WHITE, true)); display.addView(text(w.available, 12f, muted))
        modes = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER; setPadding(0, dp(9), 0, 0) }
        listOf(60, 90, 120, 144).forEach { hz ->
            val item = TextView(this).apply {
                text = hz.toString(); textSize = 14f; gravity = Gravity.CENTER; setTypeface(typeface, Typeface.BOLD); setPadding(0, dp(12), 0, dp(12))
                setOnClickListener { if (supportedModes().contains(hz)) { selectedHz = hz; updateModes() } }
            }
            val lp = LinearLayout.LayoutParams(0, -2, 1f); lp.setMargins(dp(3), 0, dp(3), 0); modes.addView(item, lp)
        }
        display.addView(modes); root.addView(display)

        val device = card(); device.addView(text(w.device, 16f, Color.WHITE, true))
        device.addView(text("${Build.MANUFACTURER} ${Build.MODEL}", 13f, muted))
        device.addView(text("Android ${Build.VERSION.RELEASE} · API ${Build.VERSION.SDK_INT}", 12f, muted))
        device.addView(text("${w.available}: ${supportedModes().joinToString(" · ") { "$it Hz" }}", 12f, pale))
        root.addView(device)

        connectButton = button(w.connect) { connectShizuku() }; root.addView(connectButton, buttonLp())
        applyButton = button(w.apply) { applySelectedMode() }; root.addView(applyButton, buttonLp())
        val restoreButton = button(w.restore) { restorePrevious() }; root.addView(restoreButton, buttonLp())
        val settingsButton = button(w.openSettings, false) {
            try { startActivity(Intent(Settings.ACTION_DISPLAY_SETTINGS)) } catch (_: Exception) { startActivity(Intent(Settings.ACTION_SETTINGS)) }
        }; root.addView(settingsButton, buttonLp())

        val stateCard = card(); stateCard.addView(text(w.state.uppercase(Locale.getDefault()), 10f, pale, true))
        status = text(if (Shizuku.pingBinder() && Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED) w.connected else w.shizukuMissing, 12f)
        stateCard.addView(status); root.addView(stateCard)
        val note = card(); note.addView(text(w.noteTitle, 15f, Color.WHITE, true)); note.addView(text(w.note, 12f, muted)); root.addView(note)
        root.addView(text(w.language, 11f, muted)); root.addView(text(w.footer, 11f, muted).apply { gravity = Gravity.CENTER; setPadding(0, dp(9), 0, 0) })
        updateModes(); updateButtons()
    }

    private fun button(title: String, primary: Boolean = true, action: () -> Unit) = Button(this).apply {
        text = title; isAllCaps = false; textSize = 14f; setTextColor(Color.WHITE); background = shape(if (primary) accent else Color.rgb(48, 41, 61), 15); setOnClickListener { action() }
    }
    private fun buttonLp() = LinearLayout.LayoutParams(-1, dp(51)).apply { setMargins(0, dp(4), 0, dp(4)) }

    private fun connectShizuku() {
        val w = words()
        if (!Shizuku.pingBinder()) { status.text = w.shizukuMissing; return }
        if (Shizuku.isPreV11()) { status.text = w.permissionNeeded; return }
        if (Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED) { status.text = w.connected; updateButtons(); return }
        status.text = w.permissionNeeded
        Shizuku.requestPermission(requestCode)
    }

    private fun updateButtons() {
        val allowed = try { Shizuku.pingBinder() && Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED } catch (_: Exception) { false }
        if (::applyButton.isInitialized) applyButton.isEnabled = allowed
    }

    private fun supportedModes(): List<Int> {
        @Suppress("DEPRECATION")
        val d = if (Build.VERSION.SDK_INT >= 30) display else windowManager.defaultDisplay
        return try { d?.supportedModes?.map { it.refreshRate.roundToInt() }?.distinct()?.sorted() ?: listOf(60) } catch (_: Exception) { listOf(60) }
    }

    private fun updateModes() {
        if (!::modes.isInitialized) return
        val supported = supportedModes()
        for (i in 0 until modes.childCount) {
            val v = modes.getChildAt(i) as TextView; val hz = v.text.toString().toIntOrNull() ?: 0; val enabled = supported.contains(hz)
            v.isEnabled = enabled; v.alpha = if (enabled) 1f else .3f
            v.setTextColor(if (hz == selectedHz && enabled) Color.WHITE else muted)
            v.background = shape(if (hz == selectedHz && enabled) accent else Color.rgb(42, 35, 54), 12)
        }
    }

    private fun shell(command: String): Pair<Int, String> {
        val process = Shizuku.newProcess(arrayOf("sh", "-c", command), null, null)
        val output = process.inputStream.bufferedReader().use { it.readText() }
        val error = process.errorStream.bufferedReader().use { it.readText() }
        val code = process.waitFor(); process.destroy()
        return code to (output + error).trim()
    }

    private fun applySelectedMode() {
        val w = words()
        if (!Shizuku.pingBinder() || Shizuku.checkSelfPermission() != PackageManager.PERMISSION_GRANTED) { status.text = w.permissionNeeded; updateButtons(); return }
        if (!supportedModes().contains(selectedHz)) { status.text = w.failed; return }
        Thread {
            try {
                val oldPeak = shell("settings get system peak_refresh_rate").second.ifBlank { "null" }
                val oldMin = shell("settings get system min_refresh_rate").second.ifBlank { "null" }
                getSharedPreferences("reezy_backup", MODE_PRIVATE).edit().putString("peak", oldPeak).putString("min", oldMin).apply()
                val rate = selectedHz.toString() + ".0"
                val result = shell("settings put system peak_refresh_rate $rate && settings put system min_refresh_rate $rate")
                runOnUiThread { status.text = if (result.first == 0) w.applied else w.failed }
            } catch (_: Exception) { runOnUiThread { status.text = w.failed } }
        }.start()
    }

    private fun restorePrevious() {
        val w = words(); val prefs = getSharedPreferences("reezy_backup", MODE_PRIVATE)
        val peak = prefs.getString("peak", null); val min = prefs.getString("min", null)
        if (peak == null || min == null) { status.text = w.noSaved; return }
        if (!Shizuku.pingBinder() || Shizuku.checkSelfPermission() != PackageManager.PERMISSION_GRANTED) { status.text = w.permissionNeeded; return }
        Thread {
            try {
                fun restore(key: String, value: String): String = if (!value.matches(Regex("[0-9]+(\\.[0-9]+)?"))) "settings delete system $key" else "settings put system $key $value"
                val result = shell("${restore("peak_refresh_rate", peak)} && ${restore("min_refresh_rate", min)}")
                runOnUiThread { status.text = if (result.first == 0) w.restored else w.failed }
            } catch (_: Exception) { runOnUiThread { status.text = w.failed } }
        }.start()
    }
}
