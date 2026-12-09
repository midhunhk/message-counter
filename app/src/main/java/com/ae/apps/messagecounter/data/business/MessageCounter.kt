/*
 * Copyright 2018 Midhun Harikumar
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
package com.ae.apps.messagecounter.data.business

import android.content.Context
import android.database.Cursor
import android.provider.Telephony
import android.util.Log
import androidx.preference.PreferenceManager
import com.ae.apps.messagecounter.data.AppDatabase
import com.ae.apps.messagecounter.data.models.SentCountDetails
import com.ae.apps.messagecounter.data.preferences.PreferenceRepository
import com.ae.apps.messagecounter.data.repositories.CounterRepository
import com.ae.apps.messagecounter.data.repositories.IgnoredNumbersRepository
import com.ae.apps.messagecounter.data.repositories.getDurationDateString
import com.ae.apps.messagecounter.data.repositories.getIndexFromDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.util.Calendar

/**
 * Counts sent messages from the SMS database into the app's own daily counters.
 */
class MessageCounter(private val counterRepository: CounterRepository,
                     private val ignoreNumbersRepository: IgnoredNumbersRepository,
                     private val preferenceRepository: PreferenceRepository) {

    companion object {
        private const val TAG = "MessageCounter"

        // Only one indexing pass at a time, whether it comes from the UI or the background job
        private val indexLock = Mutex()

        fun newInstance(counterRepository: CounterRepository,
                        ignoreNumbersRepository: IgnoredNumbersRepository,
                        preferenceRepository: PreferenceRepository) = MessageCounter(counterRepository,
                ignoreNumbersRepository, preferenceRepository)

        fun newInstance(context: Context): MessageCounter {
            val preferenceRepository = PreferenceRepository.newInstance(PreferenceManager.getDefaultSharedPreferences(context))
            val counterRepository = CounterRepository.getInstance(AppDatabase.getInstance(context).counterDao())
            val ignoreNumbersRepository = IgnoredNumbersRepository.getInstance(AppDatabase.getInstance(context).ignoredNumbersDao())
            return MessageCounter(counterRepository, ignoreNumbersRepository, preferenceRepository)
        }
    }

    /**
     * Count the sent messages that have not been counted before.
     *
     * @param context The context used for accessing the SMS database
     * @return the number of messages added to the counters
     */
    suspend fun indexMessages(context: Context): Int = withContext(Dispatchers.IO) {
        indexLock.withLock { doMessageIndex(context) }
    }

    private fun doMessageIndex(context: Context): Int {
        var newMessagesAdded = 0
        var lastIndexedTimeStamp: String? = null
        var lastIndexedMessageId: String? = null

        try {
            getNewMessagesCursor(context)?.use { cursor ->
                val messageSentDate = Calendar.getInstance()
                while (cursor.moveToNext()) {
                    // Convert this row into a Message object and handle multipart messages
                    val message = getMessageFromCursor(cursor)
                    messageSentDate.timeInMillis = message.date.toLong()

                    if (ignoreNumbersRepository.checkIfNumberIsNotIgnored(message.address)) {
                        counterRepository.addCount(getIndexFromDate(messageSentDate.time),
                                message.messageCount)
                        newMessagesAdded += message.messageCount
                    }
                    lastIndexedTimeStamp = message.date
                    lastIndexedMessageId = message.id
                }
            }
        } catch (e: SecurityException) {
            Log.w(TAG, "No access to the SMS database", e)
        } catch (e: Exception) {
            Log.e(TAG, "Indexing failed", e)
        } finally {
            // Remember the last message processed, so the next pass continues from there
            // even when this one stopped part way
            val timeStamp = lastIndexedTimeStamp
            val messageId = lastIndexedMessageId
            if (null != timeStamp && null != messageId) {
                preferenceRepository.setLastSentTimeStamp(timeStamp)
                preferenceRepository.setLastSentMessageId(messageId)
            }
            preferenceRepository.setHistoricMessageIndexed()
        }
        return newMessagesAdded
    }

    private fun getNewMessagesCursor(context: Context): Cursor? {
        val lastMessageTimeStamp = preferenceRepository.getLastSentTimeStamp()
        val lastSentMessageId = preferenceRepository.getLastSentMessageId()
        return context.contentResolver.query(
                Telephony.Sms.Sent.CONTENT_URI,
                SMS_TABLE_PROJECTION,
                SELECT_SENT_MESSAGES_AFTER_LAST,
                arrayOf(lastMessageTimeStamp, lastSentMessageId),
                SORT_BY_DATE)
    }

    /**
     * Whether the sent count for the current cycle has reached the limit and the
     * limit notification is turned on. Call this off the main thread.
     */
    fun checkIfMessageLimitCrossed(): Boolean {
        if (preferenceRepository.messageLimitNotificationEnabled()) {
            val startIndex = getIndexFromDate(preferenceRepository.getCycleStartDate())
            val currentLimit = preferenceRepository.getMessageLimitValue()

            val currentCount = counterRepository.getTotalCountSince(startIndex)
            if (currentCount >= currentLimit) {
                return true
            }
        }
        return false
    }

    /**
     * Reads the data from Repositories to be consumed by any widgets.
     * Call this off the main thread.
     */
    fun getSentCountDetailsForWidget(): SentCountDetails {
        val limit: Int = preferenceRepository.getMessageLimitValue()
        val cycleStartDate = preferenceRepository.getCycleStartDate()
        val today = Calendar.getInstance().time
        val sentTodayCount = counterRepository.getCount(getIndexFromDate(today)).coerceAtLeast(0)
        val sentCycleCount = counterRepository.getTotalCountSince(getIndexFromDate(cycleStartDate))

        return SentCountDetails(limit, sentTodayCount, sentCycleCount,
                0, 0, 0,
                getDurationDateString(cycleStartDate, preferenceRepository.getCycleStartDay()), "")
    }

}
