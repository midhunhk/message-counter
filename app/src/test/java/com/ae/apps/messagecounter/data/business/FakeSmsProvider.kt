package com.ae.apps.messagecounter.data.business

import android.content.ContentProvider
import android.content.ContentValues
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri

/**
 * Stands in for the system SMS provider (`content://sms`) in Robolectric tests. Serves the sent
 * messages in [sent] and applies the selection `MessageCounter` uses: date and id after the
 * last indexed message, sorted by date.
 */
class FakeSmsProvider : ContentProvider() {

    data class Sms(val id: Long, val date: Long, val body: String?, val address: String?)

    val sent = mutableListOf<Sms>()

    override fun onCreate() = true

    override fun query(
        uri: Uri,
        projection: Array<out String>?,
        selection: String?,
        selectionArgs: Array<out String>?,
        sortOrder: String?
    ): Cursor {
        val afterDate = selectionArgs?.getOrNull(0)?.toLong() ?: Long.MIN_VALUE
        val afterId = selectionArgs?.getOrNull(1)?.toLong() ?: Long.MIN_VALUE
        val columns = projection ?: SMS_TABLE_PROJECTION
        val cursor = MatrixCursor(columns)
        sent.filter { it.date > afterDate && it.id > afterId }
            .sortedBy { it.date }
            .forEach { sms ->
                cursor.addRow(columns.map { column ->
                    when (column) {
                        COLUMN_NAME_ID -> sms.id.toString()
                        COLUMN_NAME_DATE -> sms.date.toString()
                        COLUMN_NAME_BODY -> sms.body
                        COLUMN_NAME_ADDRESS -> sms.address
                        else -> null
                    }
                })
            }
        return cursor
    }

    override fun getType(uri: Uri): String? = null
    override fun insert(uri: Uri, values: ContentValues?): Uri? = null
    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?) = 0
    override fun update(
        uri: Uri,
        values: ContentValues?,
        selection: String?,
        selectionArgs: Array<out String>?
    ) = 0
}
