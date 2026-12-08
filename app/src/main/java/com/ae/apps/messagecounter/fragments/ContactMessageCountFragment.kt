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
package com.ae.apps.messagecounter.fragments

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.ae.apps.messagecounter.R
import com.ae.apps.messagecounter.adapters.ContactMessagesAdapter
import com.ae.apps.messagecounter.data.viewmodels.ContactMessageViewModel
import com.ae.apps.messagecounter.databinding.FragmentContactMessageCountBinding
import com.ae.apps.messagecounter.models.ContactMessageInfo

/**
 * Top Senders: saved contacts you message with most. Needs access to contacts,
 * which is asked for only when this screen is opened.
 */
class ContactMessageCountFragment : Fragment() {

    companion object {
        fun newInstance() = ContactMessageCountFragment()
    }

    private lateinit var viewModel: ContactMessageViewModel
    private val adapter = ContactMessagesAdapter()
    private var sentMessagesCount: List<ContactMessageInfo> = emptyList()
    private var receivedMessagesCount: List<ContactMessageInfo> = emptyList()
    private var _binding: FragmentContactMessageCountBinding? = null
    private val binding get() = _binding!!

    private val contactsPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) loadData() else showContactsPermissionNeeded()
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        viewModel = ViewModelProvider(requireActivity())[ContactMessageViewModel::class.java]
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View {
        _binding = FragmentContactMessageCountBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val recyclerView = binding.list
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter
        recyclerView.setEmptyView(binding.emptyListText)

        viewModel.getReceivedMessageContacts().observe(viewLifecycleOwner) {
            receivedMessagesCount = it
            binding.btnReceivedList.isEnabled = true
            if (binding.btnReceivedList.isChecked) updateAdapter(receivedMessagesCount)
        }
        viewModel.getSentMessageContacts().observe(viewLifecycleOwner) {
            sentMessagesCount = it
            binding.btnSentList.isEnabled = true
            binding.loadingProgressBar.visibility = View.GONE
            if (!binding.btnReceivedList.isChecked) updateAdapter(sentMessagesCount)
        }

        binding.btnSentList.isEnabled = false
        binding.btnReceivedList.isEnabled = false
        binding.btnSentList.setOnClickListener { updateAdapter(sentMessagesCount) }
        binding.btnReceivedList.setOnClickListener { updateAdapter(receivedMessagesCount) }

        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.READ_CONTACTS)
            == PackageManager.PERMISSION_GRANTED) {
            loadData()
        } else {
            contactsPermissionLauncher.launch(Manifest.permission.READ_CONTACTS)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun loadData() {
        binding.loadingProgressBar.visibility = View.VISIBLE
        viewModel.getContactMessageData(requireContext())
    }

    private fun showContactsPermissionNeeded() {
        binding.loadingProgressBar.visibility = View.GONE
        binding.emptyListText.setText(R.string.str_contacts_permission_needed)
    }

    private fun updateAdapter(list: List<ContactMessageInfo>) {
        if (list.isEmpty()) {
            binding.emptyListText.setText(R.string.empty_list)
        }
        adapter.setItems(list)
    }
}
