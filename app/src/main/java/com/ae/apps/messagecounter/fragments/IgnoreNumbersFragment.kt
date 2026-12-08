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

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.ae.apps.messagecounter.adapters.IgnoredNumbersAdapter
import com.ae.apps.messagecounter.data.AppDatabase
import com.ae.apps.messagecounter.data.listeners.IgnoreContactListener
import com.ae.apps.messagecounter.data.models.IgnoredNumber
import com.ae.apps.messagecounter.data.repositories.IgnoredNumbersRepository
import com.ae.apps.messagecounter.data.viewmodels.IgnoredNumbersViewModel
import com.ae.apps.messagecounter.data.viewmodels.IgnoredNumbersViewModelFactory
import com.ae.apps.messagecounter.databinding.FragmentIgnoreNumbersBinding

class IgnoreNumbersFragment : Fragment(), IgnoreContactListener {

    companion object {
        fun newInstance() = IgnoreNumbersFragment()
        private const val DIALOG_TAG = "fragment_ignore_contact"
    }

    private lateinit var viewModel: IgnoredNumbersViewModel
    private lateinit var adapter: IgnoredNumbersAdapter
    private var _binding: FragmentIgnoreNumbersBinding? = null
    private val binding get() = _binding!!

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val repository = IgnoredNumbersRepository.getInstance(
            AppDatabase.getInstance(requireContext()).ignoredNumbersDao()
        )
        viewModel = ViewModelProvider(this, IgnoredNumbersViewModelFactory(repository))[IgnoredNumbersViewModel::class.java]
        adapter = IgnoredNumbersAdapter(emptyList(), this)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View {
        _binding = FragmentIgnoreNumbersBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.btnShowIgnoreDialog.setOnClickListener { showSelectIgnoreContactDialog() }

        val recyclerView = binding.list
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter
        recyclerView.setEmptyView(binding.emptyView)

        viewModel.getIgnoredNumbers().observe(viewLifecycleOwner) { items ->
            adapter.setItems(items)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun showSelectIgnoreContactDialog() {
        // Shown as a child so the dialog can reach this fragment as its listener
        IgnoreDialogFragment.newInstance().show(childFragmentManager, DIALOG_TAG)
    }

    override fun onContactSelected(ignoredContact: IgnoredNumber) {
        viewModel.ignoreNumber(ignoredContact)
    }

    override fun onIgnoredContactRemoved(ignoredContact: IgnoredNumber) {
        viewModel.unIgnoreNumber(ignoredContact)
    }
}
