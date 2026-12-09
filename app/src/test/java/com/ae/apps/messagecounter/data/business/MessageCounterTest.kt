package com.ae.apps.messagecounter.data.business

import android.app.Application
import android.content.SharedPreferences
import android.database.MatrixCursor
import androidx.preference.PreferenceManager
import androidx.room.Room
import com.ae.apps.messagecounter.data.AppDatabase
import com.ae.apps.messagecounter.data.models.IgnoredNumber
import com.ae.apps.messagecounter.data.preferences.PREF_KEY_ENABLE_NOTIFICATION
import com.ae.apps.messagecounter.data.preferences.PREF_KEY_MESSAGE_LIMIT_VALUE
import com.ae.apps.messagecounter.data.preferences.PreferenceRepository
import com.ae.apps.messagecounter.data.repositories.CounterRepository
import com.ae.apps.messagecounter.data.repositories.IgnoredNumbersRepository
import com.ae.apps.messagecounter.data.repositories.getIndexFromDate
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.util.Calendar
import java.util.Date

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class MessageCounterTest {

    private lateinit var context: Application
    private lateinit var database: AppDatabase
    private lateinit var preferences: SharedPreferences
    private lateinit var sms: FakeSmsProvider
    private lateinit var counterRepository: CounterRepository
    private lateinit var ignoredNumbers: IgnoredNumbersRepository
    private lateinit var messageCounter: MessageCounter

    private var nextId = 1L

    @Before
    fun setUp() {
        context = RuntimeEnvironment.getApplication()
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        preferences = PreferenceManager.getDefaultSharedPreferences(context)
        preferences.edit().clear().commit()
        sms = Robolectric.setupContentProvider(FakeSmsProvider::class.java, "sms")
        counterRepository = CounterRepository(database.counterDao())
        ignoredNumbers = IgnoredNumbersRepository(database.ignoredNumbersDao())
        messageCounter = MessageCounter(
            counterRepository, ignoredNumbers, PreferenceRepository.newInstance(preferences)
        )
    }

    @After
    fun tearDown() {
        database.close()
    }

    private fun send(body: String, to: String = "5550100", at: Date = Date()) {
        sms.sent += FakeSmsProvider.Sms(nextId++, at.time, body, to)
    }

    private fun daysAgo(days: Int): Date =
        Calendar.getInstance().apply { add(Calendar.DATE, -days) }.time

    private fun countOn(date: Date) = counterRepository.getCount(getIndexFromDate(date))

    @Test
    fun countsSentMessagesByDay() = runBlocking {
        send("Hello", at = daysAgo(1))
        send("Hi again", at = daysAgo(1))
        send("Today", at = daysAgo(0))

        assertEquals(3, messageCounter.indexMessages(context))
        assertEquals(2, countOn(daysAgo(1)))
        assertEquals(1, countOn(daysAgo(0)))
    }

    @Test
    fun multipartMessagesCountEachPart() = runBlocking {
        send("x".repeat(161))

        assertEquals(2, messageCounter.indexMessages(context))
    }

    @Test
    fun messagesToIgnoredNumbersAreNotCounted() = runBlocking {
        ignoredNumbers.ignoreNumber(IgnoredNumber("Family", "5550199"))
        send("Counted", to = "5550100")
        send("Ignored", to = "5550199")

        assertEquals(1, messageCounter.indexMessages(context))
    }

    @Test
    fun aSecondPassCountsOnlyNewMessages() = runBlocking {
        send("First", at = daysAgo(0))
        assertEquals(1, messageCounter.indexMessages(context))

        send("Second", at = Date(System.currentTimeMillis() + 1000))
        assertEquals(1, messageCounter.indexMessages(context))
        assertEquals(0, messageCounter.indexMessages(context))
        assertEquals(2, countOn(daysAgo(0)))
    }

    @Test
    fun limitIsReportedOnlyWhenTheNotificationIsOn() = runBlocking {
        preferences.edit().putString(PREF_KEY_MESSAGE_LIMIT_VALUE, "2").commit()
        send("One")
        send("Two")
        messageCounter.indexMessages(context)

        assertFalse(messageCounter.checkIfMessageLimitCrossed())
        preferences.edit().putBoolean(PREF_KEY_ENABLE_NOTIFICATION, true).commit()
        assertTrue(messageCounter.checkIfMessageLimitCrossed())
    }

    @Test
    fun limitIsNotReportedBelowTheLimit() = runBlocking {
        preferences.edit()
            .putString(PREF_KEY_MESSAGE_LIMIT_VALUE, "3")
            .putBoolean(PREF_KEY_ENABLE_NOTIFICATION, true)
            .commit()
        send("One")
        send("Two")
        messageCounter.indexMessages(context)

        assertFalse(messageCounter.checkIfMessageLimitCrossed())
    }

    @Test
    fun messageParts_followTheSmsLimits() {
        assertEquals(1, partsOf("x".repeat(160)))
        assertEquals(2, partsOf("x".repeat(161)))
        // Characters outside the GSM alphabet switch to UCS-2: 70 per single message
        assertEquals(1, partsOf("अ".repeat(70)))
        assertEquals(2, partsOf("अ".repeat(71)))
        // An empty or missing body still counts as one message
        assertEquals(1, partsOf(""))
        assertEquals(1, partsOf(null))
    }

    private fun partsOf(body: String?): Int {
        val cursor = MatrixCursor(SMS_TABLE_PROJECTION)
        cursor.addRow(arrayOf<Any?>("1", "1000", body, "5550100"))
        cursor.moveToFirst()
        return getMessageFromCursor(cursor).messageCount
    }
}
