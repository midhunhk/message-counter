/*
 * Copyright 2026 Midhun Harikumar
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.ae.apps.messagecounter.notifications

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.ae.apps.messagecounter.R
import com.ae.apps.messagecounter.getStartActivityIntent

private const val CHANNEL_ID = "message_counter"
private const val NOTIFICATION_REQUEST_CODE = 1042
private const val SEND_COUNT_REACHED_ID = 0

/**
 * Shows a notification that the message limit for this cycle has been reached.
 * Does nothing when the app is not allowed to post notifications.
 */
@SuppressLint("MissingPermission")
fun showMessageLimitNotification(context: Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
        != PackageManager.PERMISSION_GRANTED
    ) {
        return
    }

    val resources = context.resources
    val notificationManager = NotificationManagerCompat.from(context)
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val channel = NotificationChannel(
            CHANNEL_ID, resources.getString(R.string.app_name),
            NotificationManager.IMPORTANCE_LOW
        )
        notificationManager.createNotificationChannel(channel)
    }

    val notification = NotificationCompat.Builder(context, CHANNEL_ID)
        .setContentIntent(getStartActivityIntent(context, NOTIFICATION_REQUEST_CODE))
        .setContentTitle(resources.getString(R.string.str_sms_limit_notification_title))
        .setContentText(resources.getString(R.string.str_sms_limit_notification_text))
        .setWhen(System.currentTimeMillis())
        .setSmallIcon(R.drawable.ic_notification_icon)
        .setAutoCancel(true)
        .build()

    notificationManager.notify(SEND_COUNT_REACHED_ID, notification)
}
