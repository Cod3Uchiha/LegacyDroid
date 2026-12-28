package com.cod3uchiha.legacydroid
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
class LegacyNotificationListener : NotificationListenerService() {
 override fun onNotificationPosted(sbn: StatusBarNotification?) {
  sbn ?: return
  val extras = sbn.notification.extras
  LegacyOverlayService.latestNotifications[sbn.key] = (extras.getCharSequence("android.title") ?: sbn.packageName).toString() + "\n" + (extras.getCharSequence("android.text") ?: "").toString()
 }
 override fun onNotificationRemoved(sbn: StatusBarNotification?) { sbn ?: return; LegacyOverlayService.latestNotifications.remove(sbn.key) }
}
