package com.cod3uchiha.legacydroid
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class LegacyOverlayService : Service() {
 private lateinit var wm: WindowManager
 private val views = mutableListOf<View>()
 companion object { val latestNotifications = linkedMapOf<String,String>() }
 override fun onCreate() {
  super.onCreate()
  startAsForegroundService()
  wm = getSystemService(WINDOW_SERVICE) as WindowManager
  if (!Settings.canDrawOverlays(this)) { stopSelf(); return }
  showNavigationBar()
  showShadeHandle()
 }
 private fun startAsForegroundService() {
  val channel = "legacydroid_overlay"
  val manager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
  if (Build.VERSION.SDK_INT >= 26) manager.createNotificationChannel(NotificationChannel(channel,"LegacyDroid interface",NotificationManager.IMPORTANCE_LOW))
  val builder = if (Build.VERSION.SDK_INT >= 26) Notification.Builder(this,channel) else Notification.Builder(this)
  startForeground(41,builder.setContentTitle("LegacyDroid is active").setContentText("Classic interface overlays are running").setSmallIcon(android.R.drawable.ic_menu_view).build())
 }
 private fun addOverlay(view: View, gravity: Int, height: Int) {
  val type = if (Build.VERSION.SDK_INT >= 26) WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY else WindowManager.LayoutParams.TYPE_PHONE
  val params = WindowManager.LayoutParams(WindowManager.LayoutParams.MATCH_PARENT,height,type,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,PixelFormat.TRANSLUCENT).apply { this.gravity = gravity }
  wm.addView(view,params); views += view
 }
 private fun showNavigationBar() {
  val bar = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; setBackgroundColor(Color.rgb(35,38,42)) }
  listOf("◀","●","■").forEachIndexed { index,glyph ->
   bar.addView(Button(this).apply {
    text = glyph; textSize = 19f; setTextColor(Color.WHITE); setBackgroundColor(Color.TRANSPARENT)
    layoutParams = LinearLayout.LayoutParams(0,dp(48),1f)
    setOnClickListener {
     val service = LegacyAccessibilityServiceHolder.instance
     when(index) { 0 -> service?.goBack(); 1 -> service?.goHome(); 2 -> service?.showRecents() }
    }
   })
  }
  addOverlay(bar,Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL,dp(48))
 }
 private fun showShadeHandle() {
  val handle = TextView(this).apply {
   text = "▼  Legacy notifications"; textSize = 12f; setTextColor(Color.WHITE)
   setBackgroundColor(Color.rgb(45,48,52)); gravity = Gravity.CENTER
   setOnClickListener { showNotificationPanel() }
  }
  addOverlay(handle,Gravity.TOP or Gravity.CENTER_HORIZONTAL,dp(30))
 }
 private fun showNotificationPanel() {
  val panel = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(16),dp(18),dp(16),dp(16)); setBackgroundColor(Color.rgb(30,33,37)) }
  panel.addView(TextView(this).apply {
   text = "Notifications · " + SimpleDateFormat("HH:mm",Locale.getDefault()).format(Date())
   setTextColor(Color.WHITE); textSize = 20f
  })
  val items = synchronized(latestNotifications) { latestNotifications.values.toList() }
  if (items.isEmpty()) panel.addView(TextView(this).apply { text = "No notifications"; setTextColor(Color.LTGRAY) })
  else items.take(8).forEach { item -> panel.addView(TextView(this).apply { text = item; setTextColor(Color.WHITE); textSize = 14f; setPadding(0,dp(12),0,dp(12)) }) }
  panel.addView(Button(this).apply { text = "Close"; setOnClickListener { removeOverlay(panel) } })
  addOverlay(panel,Gravity.TOP or Gravity.CENTER_HORIZONTAL,dp(420))
 }
 private fun removeOverlay(view: View) { runCatching { wm.removeView(view) }; views.remove(view) }
 private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
 override fun onDestroy() { views.toList().forEach { runCatching { wm.removeView(it) } }; views.clear(); super.onDestroy() }
 override fun onBind(intent: Intent?): IBinder? = null
}
