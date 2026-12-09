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
package com.ae.apps.messagecounter

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.Menu
import android.view.MenuItem
import android.view.View
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.fragment.app.Fragment
import androidx.preference.PreferenceManager
import com.ae.apps.lib.permissions.AbstractPermissionsAwareActivity
import com.ae.apps.messagecounter.data.preferences.PreferenceRepository
import com.ae.apps.messagecounter.databinding.ActivityMainBinding
import com.ae.apps.messagecounter.fragments.AboutFragment
import com.ae.apps.messagecounter.fragments.ContactMessageCountFragment
import com.ae.apps.messagecounter.fragments.IgnoreNumbersFragment
import com.ae.apps.messagecounter.fragments.NoAccessFragment
import com.ae.apps.messagecounter.fragments.SentCountFragment
import com.ae.apps.messagecounter.fragments.SettingsFragment
import com.ae.apps.messagecounter.work.SentMessagesWorker

/**
 * Main Entry point to the application
 */
class MainActivity : AbstractPermissionsAwareActivity(), AppController, AppRequestPermission {

    companion object {
        private val PERMISSIONS: Array<String> = arrayOf(Manifest.permission.READ_SMS)
    }

    private lateinit var binding: ActivityMainBinding
    private lateinit var preferenceRepository: PreferenceRepository
    private var previousFragment: Fragment? = null
    private var showingCounter = false

    // Back from a secondary screen (About, Settings) returns to the previous main screen
    private val backToPreviousScreen = object : OnBackPressedCallback(false) {
        override fun handleOnBackPressed() {
            previousFragment?.let { showFragmentContent(it) }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Android 15+ always draws apps edge-to-edge; do the same on every version so the layout is
        // tested once. The action bar sits below the status bar, but the content starts at the top
        // of the window, so it is padded by the status bar height. The bottom navigation view pads
        // itself for the navigation bar.
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            view.updatePadding(left = bars.left, top = bars.top, right = bars.right)
            insets
        }

        preferenceRepository =
            PreferenceRepository.newInstance(PreferenceManager.getDefaultSharedPreferences(this))

        onBackPressedDispatcher.addCallback(this, backToPreviousScreen)
        setupBottomNavigation()
        checkPermissions()
    }

    override fun onResume() {
        super.onResume()
        // Access may have been granted from the system settings while away
        if (!showingCounter && hasSmsPermission(this)) {
            onPermissionsGranted()
        }
    }

    override fun requiredPermissions() = PERMISSIONS

    override fun onPermissionsGranted() {
        if (showingCounter) return
        showingCounter = true
        preferenceRepository.saveRuntimePermissions(true)
        binding.bottomNavigation.selectedItemId = R.id.action_counter
        showFragmentContent(SentCountFragment.newInstance())

        // Count new sent messages in the background, as they are sent
        SentMessagesWorker.schedule(this)
    }

    override fun showPermissionsRequiredView() {
        showingCounter = false
        preferenceRepository.saveRuntimePermissions(false)
        showFragmentContent(NoAccessFragment.newInstance())
    }

    override fun invokeRequestPermissions() {
        val permission = Manifest.permission.READ_SMS
        if (preferenceRepository.hasAskedForSmsPermission() && !shouldShowRequestPermissionRationale(permission)) {
            // Android no longer shows the dialog after the user said no twice, so open the app's settings
            startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.fromParts("package", packageName, null)))
        } else {
            preferenceRepository.setAskedForSmsPermission()
            super.invokeRequestPermissions()
        }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            android.R.id.home -> {
                onBackPressedDispatcher.onBackPressed()
                return true
            }
            R.id.action_about -> {
                showFragmentContent(AboutFragment.newInstance(), false)
                return true
            }
            R.id.action_settings -> {
                navigateTo(R.id.action_settings)
                return true
            }
            R.id.action_share -> {
                startActivity(Intent.createChooser(getShareIntent(this), item.title))
                return true
            }
        }
        return super.onOptionsItemSelected(item)
    }

    override fun navigateTo(id: Int) {
        if (id == R.id.action_settings) {
            showFragmentContent(SettingsFragment.newInstance(), false)
        }
    }

    private fun showFragmentContent(fragment: Fragment, primaryFragment: Boolean = true) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.container, fragment)
            .commit()

        val isNoAccess = fragment is NoAccessFragment
        if (primaryFragment) {
            supportActionBar?.setDisplayHomeAsUpEnabled(false)
            // The bottom navigation is only useful once the app has access
            binding.bottomNavigation.visibility = if (isNoAccess) View.GONE else View.VISIBLE
            previousFragment = fragment
            backToPreviousScreen.isEnabled = false
        } else {
            supportActionBar?.setDisplayHomeAsUpEnabled(true)
            binding.bottomNavigation.visibility = View.GONE
            backToPreviousScreen.isEnabled = true
        }
    }

    private fun setupBottomNavigation() {
        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.action_counter -> showFragmentContent(SentCountFragment.newInstance())
                R.id.action_ignore -> showFragmentContent(IgnoreNumbersFragment.newInstance())
                R.id.action_list -> showFragmentContent(ContactMessageCountFragment.newInstance())
            }
            true
        }
        // Selecting the current tab again does nothing
        binding.bottomNavigation.setOnItemReselectedListener { }
    }
}

interface AppController {
    fun navigateTo(id: Int)
}

interface AppRequestPermission {
    fun invokeRequestPermissions()
}
