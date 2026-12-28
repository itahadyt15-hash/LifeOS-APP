package com.example.integrations

import android.app.Notification
import android.content.Context
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import androidx.core.app.NotificationManagerCompat
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class CapturedNotificationPreview(
    val key: String,
    val appPackage: String,
    val title: String,
    val text: String,
    val postedAtMillis: Long,
)

object NotificationPreviewBridge {
    private const val MAX_ITEMS = 25
    private val _previews = MutableStateFlow<List<CapturedNotificationPreview>>(emptyList())
    val previews: StateFlow<List<CapturedNotificationPreview>> = _previews.asStateFlow()

    fun push(item: CapturedNotificationPreview) {
        val current = _previews.value.filterNot { it.key == item.key }
        _previews.value = (listOf(item) + current).take(MAX_ITEMS)
    }

    fun remove(key: String) {
        _previews.value = _previews.value.filterNot { it.key == key }
    }

    fun clear() {
        _previews.value = emptyList()
    }

    fun isListenerEnabled(context: Context): Boolean =
        NotificationManagerCompat.getEnabledListenerPackages(context).contains(context.packageName)
}

class LifeOsNotificationListenerService : NotificationListenerService() {
    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        val n = sbn ?: return
        // Ignore our own notifications to avoid feedback loops.
        if (n.packageName == packageName) return
        val extras = n.notification?.extras ?: return
        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty().trim()
        val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString().orEmpty().trim()
        if (title.isEmpty() && text.isEmpty()) return

        NotificationPreviewBridge.push(
            CapturedNotificationPreview(
                key = n.key,
                appPackage = n.packageName,
                title = title.take(120),
                text = text.take(500),
                postedAtMillis = n.postTime,
            )
        )
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        val key = sbn?.key ?: return
        NotificationPreviewBridge.remove(key)
    }
}
