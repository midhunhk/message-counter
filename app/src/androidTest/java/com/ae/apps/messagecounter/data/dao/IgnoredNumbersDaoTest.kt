package com.ae.apps.messagecounter.data.dao

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.ae.apps.messagecounter.data.AppDatabase
import com.ae.apps.messagecounter.data.models.IgnoredNumber
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class IgnoredNumbersDaoTest {

    private lateinit var database: AppDatabase
    private lateinit var dao: IgnoredNumbersDao

    @Before
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder(
            InstrumentationRegistry.getInstrumentation().targetContext,
            AppDatabase::class.java
        ).allowMainThreadQueries().build()
        dao = database.ignoredNumbersDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun anIgnoredNumberIsReportedAsIgnored() {
        dao.insertIgnoreNumber(IgnoredNumber("Test contact", "+15550100"))
        assertEquals(1, dao.checkIfNumberIsIgnored("+15550100"))
    }

    @Test
    fun otherNumbersAreNotIgnored() {
        dao.insertIgnoreNumber(IgnoredNumber("Test contact", "+15550100"))
        assertEquals(0, dao.checkIfNumberIsIgnored("+15550199"))
    }

    @Test
    fun getAllIgnoredNumbers_returnsEveryNumber() {
        (1..5).forEach { dao.insertIgnoreNumber(IgnoredNumber("Contact $it", "+1555010$it")) }
        assertEquals(5, dao.getAllIgnoredNumbers().size)
    }

    @Test
    fun deletedNumbersAreNoLongerIgnored() {
        dao.insertIgnoreNumber(IgnoredNumber("Test contact", "+15550100"))
        dao.deleteIgnoredNumber(dao.getAllIgnoredNumbers().single())
        assertEquals(0, dao.checkIfNumberIsIgnored("+15550100"))
    }
}
