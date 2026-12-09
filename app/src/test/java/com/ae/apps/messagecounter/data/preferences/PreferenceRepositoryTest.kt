package com.ae.apps.messagecounter.data.preferences

import android.content.SharedPreferences
import androidx.preference.PreferenceManager
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class PreferenceRepositoryTest {

    private lateinit var preferences: SharedPreferences
    private lateinit var repository: PreferenceRepository

    @Before
    fun setUp() {
        preferences = PreferenceManager.getDefaultSharedPreferences(RuntimeEnvironment.getApplication())
        preferences.edit().clear().commit()
        repository = PreferenceRepository.newInstance(preferences)
    }

    private fun set(key: String, value: String) = preferences.edit().putString(key, value).commit()

    @Test
    fun defaults() {
        assertEquals(DEFAULT_MESSAGE_LIMIT, repository.getMessageLimitValue())
        assertEquals(1, repository.getCycleStartDay())
    }

    @Test
    fun messageLimit_fallsBackToTheDefaultWhenNotANumber() {
        set(PREF_KEY_MESSAGE_LIMIT_VALUE, "250")
        assertEquals(250, repository.getMessageLimitValue())
        set(PREF_KEY_MESSAGE_LIMIT_VALUE, "lots")
        assertEquals(DEFAULT_MESSAGE_LIMIT, repository.getMessageLimitValue())
    }

    @Test
    fun cycleStartDay_staysWithin1To31() {
        set(PREF_KEY_CYCLE_START_DATE, "31")
        assertEquals(31, repository.getCycleStartDay())
        set(PREF_KEY_CYCLE_START_DATE, "45")
        assertEquals(31, repository.getCycleStartDay())
        set(PREF_KEY_CYCLE_START_DATE, "0")
        assertEquals(1, repository.getCycleStartDay())
        set(PREF_KEY_CYCLE_START_DATE, "")
        assertEquals(1, repository.getCycleStartDay())
    }

    @Test
    fun lastIndexedMessage_isRemembered() {
        assertEquals("0", repository.getLastSentTimeStamp())
        assertEquals("0", repository.getLastSentMessageId())
        repository.setLastSentTimeStamp("1700000000000")
        repository.setLastSentMessageId("42")
        assertEquals("1700000000000", repository.getLastSentTimeStamp())
        assertEquals("42", repository.getLastSentMessageId())
    }
}
