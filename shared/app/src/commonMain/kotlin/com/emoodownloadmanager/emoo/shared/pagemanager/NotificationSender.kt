package com.emoodownloadmanager.emoo.shared.pagemanager

import com.emoodownloadmanager.emoo.shared.ui.widget.MessageDialogType
import com.emoodownloadmanager.emoo.shared.ui.widget.NotificationType
import com.emoodownloadmanager.emoo.util.compose.StringSource

interface NotificationSender {
    fun sendDialogNotification(title: StringSource, description: StringSource, type: MessageDialogType)
    fun sendNotification(tag: Any, title: StringSource, description: StringSource, type: NotificationType)
}
