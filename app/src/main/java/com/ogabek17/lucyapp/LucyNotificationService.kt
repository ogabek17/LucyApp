package com.ogabek17.lucyapp

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification

class LucyNotificationService : NotificationListenerService() {
    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        // Yangi bildirishnomalar shu yerda o'qiladi
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        // O'chirilgan bildirishnomalar
    }
}
