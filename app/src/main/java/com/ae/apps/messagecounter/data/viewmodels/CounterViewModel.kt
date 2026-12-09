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
package com.ae.apps.messagecounter.data.viewmodels

import android.content.Context
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ae.apps.messagecounter.data.business.MessageCounter
import com.ae.apps.messagecounter.data.models.SentCountDetails
import com.ae.apps.messagecounter.data.preferences.PreferenceRepository
import com.ae.apps.messagecounter.data.repositories.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Calendar

class CounterViewModel(
    private val counterRepository: CounterRepository,
    private val ignoreNumbersRepository: IgnoredNumbersRepository,
    private val preferenceRepository: PreferenceRepository
) : ViewModel() {

    private val sentCountDetails: MutableLiveData<SentCountDetails> = MutableLiveData()

    fun getSentCountDetails(): LiveData<SentCountDetails> = sentCountDetails

    fun readSentCountDataFromRepository() {
        viewModelScope.launch(Dispatchers.IO) {
            val limit: Int = preferenceRepository.getMessageLimitValue()
            val cycleStartDay = preferenceRepository.getCycleStartDay()
            val cycleStartDate = preferenceRepository.getCycleStartDate()
            val today = Calendar.getInstance().time

            val prevCycleStartDate = getPrevCycleStartDate(cycleStartDate, cycleStartDay)
            val prevCycle = getCycleSentCount(prevCycleStartDate, cycleStartDay)
            val sentTodayCount = counterRepository.getCount(getIndexFromDate(today)).coerceAtLeast(0)
            val sentCycleCount =
                counterRepository.getTotalCountSince(getIndexFromDate(cycleStartDate))
            val lastCycleCount = counterRepository.getTotalCountBetween(
                prevCycle.startDateIndex,
                prevCycle.endDateIndex
            )
            val startWeekCount =
                counterRepository.getTotalCountSince(getIndexFromDate(getWeekStartDate()))
            val startYearCount =
                counterRepository.getTotalCountSince(getIndexFromDate(getYearStartDate()))

            sentCountDetails.postValue(
                SentCountDetails(
                    limit, sentTodayCount, sentCycleCount,
                    startWeekCount, startYearCount, lastCycleCount,
                    getDurationDateString(cycleStartDate, cycleStartDay),
                    getDurationDateString(prevCycleStartDate, cycleStartDay)
                )
            )
        }
    }

    /**
     * Count any sent messages not counted yet (for example sent before the app was installed),
     * then refresh the totals.
     */
    fun indexMessages(context: Context) {
        val appContext = context.applicationContext
        viewModelScope.launch {
            val messageCounter = MessageCounter.newInstance(
                counterRepository,
                ignoreNumbersRepository,
                preferenceRepository
            )
            messageCounter.indexMessages(appContext)
            readSentCountDataFromRepository()
        }
    }
}
