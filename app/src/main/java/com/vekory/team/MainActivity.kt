package com.vekory.team

import android.os.Bundle
import android.view.View
import android.view.animation.OvershootInterpolator
import androidx.appcompat.app.AppCompatActivity
import com.vekory.team.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private var activeTab: View? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupFloatingNavigation()
        initServices()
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
                animateTabSelection(clickedView)
                navigateTo(route)
            }
        }

        activeTab = binding.navThemes
        activeTab?.scaleX = 1.08f
        activeTab?.scaleY = 1.08f
    }

    private fun animateTabSelection(targetView: View) {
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

        binding.contentFrame.alpha = 0.3f
        binding.contentFrame.translationY = 24f
        binding.contentFrame.animate()
            ?.alpha(1.0f)
            ?.translationY(0f)
            ?.setDuration(240)
            ?.start()

        activeTab = targetView
    }

    private fun navigateTo(tab: String) {
        when (tab) {
            "THEMES" -> { /* قسم الثيمات */ }
            "AI_CHAT" -> { /* قسم الذكاء الاصطناعي */ }
            "CLOUD" -> { /* قسم السحابة */ }
            "SETTINGS" -> { /* قسم الإعدادات */ }
        }
    }

    private fun initServices() {
        // تهيئة الخدمات الأساسية
    }
}
