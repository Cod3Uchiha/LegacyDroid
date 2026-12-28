package com.cod3uchiha.legacydroid
import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat

class MainActivity : AppCompatActivity() {
 private val profiles = listOf("Android 4.4 KitKat", "Android 5.0 Lollipop", "Android 6.0 Marshmallow", "Android 8.0 Oreo")
 override fun onCreate(savedInstanceState: Bundle?) {
  super.onCreate(savedInstanceState)
  val pad = (20 * resources.displayMetrics.density).toInt()
  val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(pad,pad,pad,pad) }
  root.addView(TextView(this).apply { text = "LegacyDroid"; textSize = 28f })
  root.addView(TextView(this).apply { text = "Classic Android interface profiles for modern devices."; textSize = 15f })
  val spinner = Spinner(this).apply {
   adapter = ArrayAdapter(this@MainActivity, android.R.layout.simple_spinner_dropdown_item, profiles)
   val saved = getSharedPreferences("legacy", MODE_PRIVATE).getString("profile", profiles.first())
   setSelection(profiles.indexOf(saved).coerceAtLeast(0))
  }
  root.addView(spinner)
  fun addButton(label: String, action: () -> Unit) { root.addView(Button(this).apply { text = label; setOnClickListener { action() } }) }
  addButton("Grant overlay permission") { startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName"))) }
  addButton("Enable notification access") { startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)) }
  addButton("Enable navigation accessibility") { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
  addButton("Start legacy interface") {
   getSharedPreferences("legacy", MODE_PRIVATE).edit().putString("profile", spinner.selectedItem.toString()).apply()
   if (Settings.canDrawOverlays(this)) startForegroundService(Intent(this, LegacyOverlayService::class.java))
   else startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
  }
  addButton("Stop legacy interface") { stopService(Intent(this, LegacyOverlayService::class.java)) }
  if (Build.VERSION.SDK_INT >= 33) ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.POST_NOTIFICATIONS), 100)
  setContentView(root)
 }
}
