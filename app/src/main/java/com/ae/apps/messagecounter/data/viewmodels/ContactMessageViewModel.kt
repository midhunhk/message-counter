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
import android.net.Uri
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ae.apps.lib.api.contacts.ContactsApiGateway
import com.ae.apps.lib.api.contacts.impl.ContactsApiGatewayImpl
import com.ae.apps.lib.api.contacts.types.ContactInfoFilterOptions
import com.ae.apps.messagecounter.data.business.COLUMN_NAME_ADDRESS
import com.ae.apps.messagecounter.data.business.SMS_TABLE_MINIMAL_PROJECTION
import com.ae.apps.messagecounter.models.ContactMessageInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import android.provider.Telephony
import kotlin.system.measureTimeMillis

/**
 * Counts sent and received messages per saved contact, for the Top Senders screen.
 */
class ContactMessageViewModel : ViewModel() {

    companion object {
        private const val TAG = "ContactMessageViewModel"
    }

    private val sentMessageContacts: MutableLiveData<List<ContactMessageInfo>> = MutableLiveData()
    private val receivedMessageContacts: MutableLiveData<List<ContactMessageInfo>> = MutableLiveData()

    fun getSentMessageContacts(): LiveData<List<ContactMessageInfo>> = sentMessageContacts

    fun getReceivedMessageContacts(): LiveData<List<ContactMessageInfo>> = receivedMessageContacts

    fun getContactMessageData(context: Context) {
        if (null == sentMessageContacts.value || null == receivedMessageContacts.value) {
            computeMessageCounts(context.applicationContext)
        }
    }

    private fun computeMessageCounts(context: Context) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val contactsApi: ContactsApiGateway = ContactsApiGatewayImpl.Builder(context).build()
                val timeToProcessData = measureTimeMillis {
                    contactsApi.initialize(ContactInfoFilterOptions.of(false))
                    val sentMessages = getContactMessageCountMap(context, contactsApi, Telephony.Sms.Sent.CONTENT_URI)
                    val receivedMessages = getContactMessageCountMap(context, contactsApi, Telephony.Sms.Inbox.CONTENT_URI)
                    sentMessageContacts.postValue(getContactMessagesList(contactsApi, sentMessages))
                    receivedMessageContacts.postValue(getContactMessagesList(contactsApi, receivedMessages))
                }
                Log.d(TAG, "timeToProcessData = $timeToProcessData")
            } catch (e: SecurityException) {
                Log.w(TAG, "No access to contacts or messages", e)
                sentMessageContacts.postValue(emptyList())
                receivedMessageContacts.postValue(emptyList())
            }
        }
    }

    private fun getContactMessagesList(contactsApi: ContactsApiGateway,
                                       messageCountMap: Map<String, Int>): List<ContactMessageInfo> =
        messageCountMap.entries
            .sortedByDescending { it.value }
            .mapNotNull { entry ->
                contactsApi.getContactInfo(entry.key)?.let { ContactMessageInfo(it, entry.value) }
            }

    private fun getContactMessageCountMap(context: Context,
                                          contactsApi: ContactsApiGateway,
                                          uri: Uri): Map<String, Int> {
        val addressMessageCount = mutableMapOf<String, Int>()
        context.contentResolver.query(uri, SMS_TABLE_MINIMAL_PROJECTION, null, null, null)?.use { cursor ->
            val addressIndex: Int = cursor.getColumnIndexOrThrow(COLUMN_NAME_ADDRESS)
            while (cursor.moveToNext()) {
                val address = cursor.getString(addressIndex) ?: continue
                // Converting an address from SMS table to corresponding ContactID from Contacts table
                // contactId is null when the address is not a saved contact
                val contactId: String = contactsApi.getContactIdFromAddress(address) ?: continue
                addressMessageCount[contactId] = (addressMessageCount[contactId] ?: 0) + 1
            }
        }
        return addressMessageCount
    }
}
