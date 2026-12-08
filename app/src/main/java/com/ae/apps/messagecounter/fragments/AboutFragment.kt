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
import com.ae.apps.lib.common.utils.DialogUtils
import com.ae.apps.messagecounter.R
import com.ae.apps.messagecounter.databinding.FragmentAboutBinding
import com.ae.apps.messagecounter.getFeedbackIntent
import com.ae.apps.messagecounter.getViewFaqIntent
import com.ae.apps.messagecounter.getViewSourceIntent

class AboutFragment : Fragment() {

    companion object {
        fun newInstance() = AboutFragment()
    }

    private var _binding: FragmentAboutBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View {
        _binding = FragmentAboutBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.viewLicense.setOnClickListener {
            DialogUtils.showMaterialInfoDialog(requireContext(), R.string.menu_title_license,
                R.string.str_license_desc, android.R.string.ok)
        }
        binding.viewSourceCode.setOnClickListener {
            startActivity(getViewSourceIntent(requireContext()))
        }
        binding.viewFAQ.setOnClickListener {
            startActivity(getViewFaqIntent(requireContext()))
        }
        binding.sendFeedback.setOnClickListener {
            startActivity(getFeedbackIntent(requireContext()))
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
