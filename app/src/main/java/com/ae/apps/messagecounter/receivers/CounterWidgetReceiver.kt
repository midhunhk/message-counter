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
package com.ae.apps.messagecounter.receivers

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.util.Log
import android.widget.RemoteViews
import com.ae.apps.messagecounter.MainActivity
import com.ae.apps.messagecounter.R
import com.ae.apps.messagecounter.data.business.MessageCounter
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Home screen widget showing messages sent today and in the current cycle.
 */
class CounterWidgetReceiver : AppWidgetProvider() {

    companion object {
        private const val TAG = "CounterWidgetReceiver"
    }

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        super.onUpdate(context, appWidgetManager, appWidgetIds)

        val intent = Intent(context, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(context, 0, intent,
            PendingIntent.FLAG_IMMUTABLE)

        // Read the counts off the main thread and keep the receiver alive until done
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val sentDetails = MessageCounter.newInstance(context).getSentCountDetailsForWidget()
                val sentCycle = sentDetails.sentCycle
                val cycleLimit = sentDetails.cycleLimit

                for (widgetId in appWidgetIds) {
                    val remoteView = RemoteViews(context.packageName, R.layout.widget_layout)
                    remoteView.setTextViewText(R.id.widgetSentTodayText, sentDetails.sentToday.toString())
                    remoteView.setTextViewText(R.id.widgetSentInCycleText, "$sentCycle / $cycleLimit")
                    remoteView.setOnClickPendingIntent(R.id.appWidget, pendingIntent)
                    appWidgetManager.updateAppWidget(widgetId, remoteView)
                }
            } catch (e: Exception) {
                Log.e(TAG, "Widget update failed", e)
            } finally {
                pendingResult.finish()
            }
        }
    }

}
