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
package com.ae.apps.messagecounter.work

import android.content.Context
import android.provider.Telephony
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.ae.apps.messagecounter.data.business.MessageCounter
import com.ae.apps.messagecounter.getWidgetUpdateIntent
import com.ae.apps.messagecounter.hasSmsPermission
import com.ae.apps.messagecounter.notifications.showMessageLimitNotification
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit

/**
 * Runs when the SMS database changes and counts any new sent messages.
 *
 * A content URI trigger fires only once, so each run queues the next one. WorkManager
 * keeps the queued work across reboots, so no boot receiver or long-running service is needed.
 */
class SentMessagesWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {

    companion object {
        private const val WORK_NAME = "sent_messages_watcher"
        private const val UPDATE_DELAY_MILLIS = 500L
        private const val MAX_DELAY_SECONDS = 4L

        /**
         * Start watching the SMS database, unless it is already being watched.
         */
        fun schedule(context: Context) = enqueue(context, ExistingWorkPolicy.KEEP)

        private fun enqueue(context: Context, policy: ExistingWorkPolicy) {
            if (!hasSmsPermission(context)) return

            val constraints = Constraints.Builder()
                .addContentUriTrigger(Telephony.Sms.CONTENT_URI, true)
                .setTriggerContentUpdateDelay(UPDATE_DELAY_MILLIS, TimeUnit.MILLISECONDS)
                .setTriggerContentMaxDelay(MAX_DELAY_SECONDS, TimeUnit.SECONDS)
                .build()
            val request = OneTimeWorkRequestBuilder<SentMessagesWorker>()
                .setConstraints(constraints)
                .build()
            WorkManager.getInstance(context).enqueueUniqueWork(WORK_NAME, policy, request)
        }
    }

    override suspend fun doWork(): Result {
        val context = applicationContext
        if (!hasSmsPermission(context)) {
            // Access was taken away: stop watching until the app is opened again
            return Result.success()
        }

        val messageCounter = MessageCounter.newInstance(context)
        val wasOverLimit = withContext(Dispatchers.IO) { messageCounter.checkIfMessageLimitCrossed() }
        val newMessages = messageCounter.indexMessages(context)

        if (newMessages > 0) {
            val isOverLimit = withContext(Dispatchers.IO) { messageCounter.checkIfMessageLimitCrossed() }
            // Notify once, when the limit is reached, rather than for every message after it
            if (isOverLimit && !wasOverLimit) {
                showMessageLimitNotification(context)
            }
            context.sendBroadcast(getWidgetUpdateIntent(context))
        }

        // Runs after this work finishes and waits for the next change to the SMS database
        enqueue(context, ExistingWorkPolicy.APPEND_OR_REPLACE)
        return Result.success()
    }
}
