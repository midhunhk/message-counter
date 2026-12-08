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
package com.ae.apps.messagecounter.adapters

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.ae.apps.messagecounter.R
import com.ae.apps.messagecounter.databinding.ListItemContactMessageBinding
import com.ae.apps.messagecounter.models.ContactMessageInfo

class ContactMessagesAdapter : RecyclerView.Adapter<ContactMessagesAdapter.ViewHolder>() {

    private var items: List<ContactMessageInfo> = emptyList()

    @SuppressLint("NotifyDataSetChanged")
    fun setItems(newItems: List<ContactMessageInfo>) {
        items = newItems
        notifyDataSetChanged()
    }

    override fun getItemCount(): Int = items.size

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder =
        ViewHolder(ListItemContactMessageBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: ViewHolder, position: Int) = holder.bind(items[position])

    class ViewHolder(private val binding: ListItemContactMessageBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: ContactMessageInfo) {
            val picture = item.contactInfo.picture
            if (null == picture) {
                binding.userProfileImage.setImageResource(R.drawable.profile_icon_4)
            } else {
                binding.userProfileImage.setImageBitmap(picture)
            }
            binding.contactNameText.text = item.contactInfo.name
            binding.contactMessageCountText.text = item.messageCount.toString()
        }
    }
}
