package com.vekory.team

import android.content.Context
import android.os.Bundle
import android.view.View
import android.view.animation.OvershootInterpolator
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import com.vekory.team.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private var activeTab: View? = null
    private var currentRoute: String = "THEMES"
    private var isDarkMode: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        val prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        isDarkMode = prefs.getBoolean(KEY_DARK_MODE, false)
        AppCompatDelegate.setDefaultNightMode(
            if (isDarkMode) AppCompatDelegate.MODE_NIGHT_YES
            else AppCompatDelegate.MODE_NIGHT_NO
        )

        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        currentRoute = savedInstanceState?.getString(KEY_CURRENT_ROUTE) ?: "THEMES"

        setupThemeToggle()
        setupFloatingNavigation()
        initServices()

        val initialView = getViewForRoute(currentRoute)
        highlightTab(initialView, animate = false)

        if (savedInstanceState == null) {
            openFragmentForRoute(currentRoute)
        }
    }

    private fun setupThemeToggle() {
        updateThemeButtonText()
        binding.btnToggleTheme.setOnClickListener {
            isDarkMode = !isDarkMode
            val prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            prefs.edit().putBoolean(KEY_DARK_MODE, isDarkMode).apply()
            updateThemeButtonText()
            AppCompatDelegate.setDefaultNightMode(
                if (isDarkMode) AppCompatDelegate.MODE_NIGHT_YES
                else AppCompatDelegate.MODE_NIGHT_NO
            )
        }
    }

    private fun updateThemeButtonText() {
        binding.btnToggleTheme.text = if (isDarkMode) {
            getString(R.string.toggle_light_mode)
        } else {
            getString(R.string.toggle_dark_mode)
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(KEY_CURRENT_ROUTE, currentRoute)
    }

    private fun setupFloatingNavigation() {
        val tabs = listOf(
            binding.navThemes to "THEMES",
            binding.navAiChat to "AI_CHAT",
            binding.navCloudStorage to "CLOUD",
            binding.navSettings to "SETTINGS"
        )

        tabs.forEach { (view, route) ->
            view.setOnClickListener { clickedView ->
                if (currentRoute == route) return@setOnClickListener
                currentRoute = route
                highlightTab(clickedView, animate = true)
                openFragmentForRoute(route)
            }
        }
    }

    private fun getViewForRoute(route: String): View {
        return when (route) {
            "AI_CHAT" -> binding.navAiChat
            "CLOUD" -> binding.navCloudStorage
            "SETTINGS" -> binding.navSettings
            else -> binding.navThemes
        }
    }

    private fun highlightTab(targetView: View, animate: Boolean) {
        if (!animate) {
            activeTab?.scaleX = 1.0f
            activeTab?.scaleY = 1.0f
            activeTab?.alpha = 0.75f

            targetView.scaleX = 1.08f
            targetView.scaleY = 1.08f
            targetView.alpha = 1.0f
            activeTab = targetView
            return
        }

        activeTab?.animate()
            ?.scaleX(1.0f)
            ?.scaleY(1.0f)
            ?.alpha(0.75f)
            ?.setDuration(180)
            ?.start()

        targetView.animate()
            ?.scaleX(1.08f)
            ?.scaleY(1.08f)
            ?.alpha(1.0f)
            ?.setInterpolator(OvershootInterpolator(1.4f))
            ?.setDuration(220)
            ?.start()

        binding.contentFrame.alpha = 0.25f
        binding.contentFrame.translationY = 24f
        binding.contentFrame.animate()
            ?.alpha(1.0f)
            ?.translationY(0f)
            ?.setDuration(240)
            ?.start()

        activeTab = targetView
    }

    private fun openFragmentForRoute(route: String) {
        val fragment = when (route) {
            "THEMES" -> SectionFragment.newInstance(
                getString(R.string.title_themes),
                getString(R.string.subtitle_themes),
                "THEMES"
            )
            "AI_CHAT" -> SectionFragment.newInstance(
                getString(R.string.title_ai),
                getString(R.string.subtitle_ai),
                "AI_CHAT"
            )
            "CLOUD" -> SectionFragment.newInstance(
                getString(R.string.title_cloud),
                getString(R.string.subtitle_cloud),
                "CLOUD"
            )
            "SETTINGS" -> SectionFragment.newInstance(
                getString(R.string.title_settings),
                getString(R.string.subtitle_settings),
                "SETTINGS"
            )
            else -> SectionFragment.newInstance(
                getString(R.string.app_name),
                getString(R.string.subtitle_themes),
                "THEMES"
            )
        }

        supportFragmentManager.beginTransaction()
            .replace(R.id.contentFrame, fragment)
            .commit()
    }

    private fun initServices() {
        // تهيئة الخدمات الأساسية عند بدء التشغيل
    }

    companion object {
        private const val KEY_CURRENT_ROUTE = "key_current_route"
        private const val PREFS_NAME = "vekory_sections_prefs"
        private const val KEY_DARK_MODE = "key_dark_mode"
    }
}
