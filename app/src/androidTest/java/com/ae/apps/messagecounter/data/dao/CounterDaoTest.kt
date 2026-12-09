package com.ae.apps.messagecounter.data.dao

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.ae.apps.messagecounter.data.AppDatabase
import com.ae.apps.messagecounter.data.models.Counter
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CounterDaoTest {

    private lateinit var database: AppDatabase
    private lateinit var counterDao: CounterDao

    @Before
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder(
            InstrumentationRegistry.getInstrumentation().targetContext,
            AppDatabase::class.java
        ).allowMainThreadQueries().build()
        counterDao = database.counterDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun insertSavesTheCount() {
        counterDao.insert(Counter("250715", 3))
        assertEquals(3, counterDao.getCount("250715"))
    }

    @Test
    fun aDayWithNoMessagesCountsZero() {
        assertEquals(0, counterDao.getCount("250101"))
        assertEquals(0, counterDao.getTotalCountSince("250101"))
    }

    @Test
    fun insertOrUpdate_addsToTheSameDay() {
        counterDao.insertOrUpdate(Counter("250718", 1))
        counterDao.insertOrUpdate(Counter("250718", 3))
        assertEquals(4, counterDao.getCount("250718"))
    }

    @Test
    fun totals_includeOnlyTheDaysInRange() {
        counterDao.insert(Counter("250131", 1))
        counterDao.insert(Counter("250201", 2))
        counterDao.insert(Counter("250215", 4))
        counterDao.insert(Counter("250301", 8))

        assertEquals(14, counterDao.getTotalCountSince("250201"))
        // Both ends are included
        assertEquals(6, counterDao.getTotalCountBetween("250201", "250215"))
        assertEquals(15, counterDao.getTotalCountBetween("241215", "250301"))
    }
}
