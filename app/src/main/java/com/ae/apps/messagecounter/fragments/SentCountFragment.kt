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

import android.animation.ObjectAnimator
import android.annotation.SuppressLint
import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.DecelerateInterpolator
import android.widget.ProgressBar
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.preference.PreferenceManager
import com.ae.apps.lib.common.utils.CommonUtils
import com.ae.apps.messagecounter.AppController
import com.ae.apps.messagecounter.R
import com.ae.apps.messagecounter.data.AppDatabase
import com.ae.apps.messagecounter.data.preferences.PreferenceRepository
import com.ae.apps.messagecounter.data.repositories.CounterRepository
import com.ae.apps.messagecounter.data.repositories.IgnoredNumbersRepository
import com.ae.apps.messagecounter.data.viewmodels.CounterViewModel
import com.ae.apps.messagecounter.data.viewmodels.CounterViewModelFactory
import com.ae.apps.messagecounter.databinding.FragmentSentCountBinding
import com.ae.apps.messagecounter.getWidgetUpdateIntent

class SentCountFragment : Fragment() {

    companion object {
        fun newInstance() = SentCountFragment()

        private const val PROGRESS_ANIMATION_DURATION = 800L
        private const val PROGRESS_PROPERTY_NAME = "progress"
    }

    private lateinit var viewModel: CounterViewModel
    private lateinit var appController: AppController
    private lateinit var preferenceRepository: PreferenceRepository
    private var _binding: FragmentSentCountBinding? = null
    private val binding get() = _binding!!

    override fun onAttach(context: Context) {
        super.onAttach(context)
        appController = context as AppController
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        initViewModel()
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View {
        _binding = FragmentSentCountBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initUI()
    }

    override fun onResume() {
        super.onResume()
        // Settings may have changed, and messages may have been sent while away
        viewModel.indexMessages(requireContext())
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun initViewModel() {
        val context = requireContext()
        preferenceRepository = PreferenceRepository.newInstance(PreferenceManager.getDefaultSharedPreferences(context))
        val counterRepository = CounterRepository.getInstance(AppDatabase.getInstance(context).counterDao())
        val ignoreNumbersRepository = IgnoredNumbersRepository.getInstance(AppDatabase.getInstance(context).ignoredNumbersDao())
        val factory = CounterViewModelFactory(counterRepository, ignoreNumbersRepository, preferenceRepository)
        viewModel = ViewModelProvider(requireActivity(), factory)[CounterViewModel::class.java]
    }

    private fun initUI() {
        viewModel.getSentCountDetails().observe(viewLifecycleOwner) { details ->
            with(binding) {
                heroSentTodayText.text = details.sentToday.toString()
                heroSentInCycleText.text = details.sentCycle.toString()
                countProgressText.text = details.sentCycle.toString()
                cycleDurationText.text = details.cycleDuration
                countSentTodayText.text = details.sentToday.toString()
                countSentThisWeekText.text = details.sentInWeek.toString()
                countSentThisYearText.text = details.startYearCount.toString()
                prevCycleSentCountText.text = details.sentLastCycle.toString()
                prevCycleDurationText.text = details.prevCycleDuration
                setProgressInfo(countProgressBar, countProgressText, details.sentCycle, details.cycleLimit)
                setProgressInfo(prevCountProgressBar, prevCycleSentCountText, details.sentLastCycle, details.cycleLimit)
            }
            // Update all the widgets
            requireContext().sendBroadcast(getWidgetUpdateIntent(requireContext()))
        }

        // Show the counts already in the database; onResume counts any new messages
        viewModel.readSentCountDataFromRepository()

        manageInfoCard()
    }

    private fun manageInfoCard() {
        if (showInfoCard()) {
            binding.infoCard.visibility = View.VISIBLE
            binding.infoCard.setOnClickListener {
                if (binding.reviewSettingsText.visibility == View.VISIBLE) {
                    appController.navigateTo(R.id.action_settings)
                    preferenceRepository.setSettingsHintReviewed()
                }
                binding.infoCard.visibility = View.GONE
            }
        } else {
            binding.infoCard.visibility = View.GONE
        }
    }

    private fun showInfoCard(): Boolean =
        CommonUtils.isFirstInstall(requireContext()) && !preferenceRepository.getSettingsHintReviewed()

    @SuppressLint("SetTextI18n")
    private fun setProgressInfo(progressBar: ProgressBar, progressText: TextView, count: Int, limit: Int,
                                animateProgress: Boolean = false, animationDelay: Long = 0) {
        if (limit > 0) {
            progressBar.max = limit
            progressBar.progress = 0
            val progress = count.coerceAtMost(limit)
            progressText.text = "$count / $limit"
            if (animateProgress) {
                val animator = ObjectAnimator.ofInt(progressBar, PROGRESS_PROPERTY_NAME, 0, progress)
                animator.interpolator = DecelerateInterpolator()
                animator.duration = PROGRESS_ANIMATION_DURATION
                animator.startDelay = animationDelay
                animator.start()
            } else {
                progressBar.progress = progress
            }
        }
    }
}
