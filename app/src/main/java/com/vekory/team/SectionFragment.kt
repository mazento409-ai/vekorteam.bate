package com.vekory.team

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.google.android.material.snackbar.Snackbar
import com.vekory.team.databinding.FragmentSectionBinding

class SectionFragment : Fragment() {

    private var _binding: FragmentSectionBinding? = null
    private val binding get() = _binding!!
    private var actionCount = 0
    private var routeKey = "THEMES"
    private var prefKey = "count_THEMES"

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSectionBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val title = arguments?.getString(ARG_TITLE).orEmpty()
        val subtitle = arguments?.getString(ARG_SUBTITLE).orEmpty()
        routeKey = arguments?.getString(ARG_ROUTE).orEmpty().ifBlank { "THEMES" }
        prefKey = "count_$routeKey"

        val prefs = requireContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        actionCount = savedInstanceState?.getInt(KEY_ACTION_COUNT)
            ?: prefs.getInt(prefKey, 0)

        binding.tvSectionTitle.text = title
        binding.tvSectionSubtitle.text = subtitle
        updateCounterText()

        binding.btnSectionAction.setOnClickListener {
            actionCount++
            saveCount(actionCount)
            updateCounterText()
            Snackbar.make(view, getActionMessage(routeKey), Snackbar.LENGTH_SHORT).show()
        }

        binding.btnResetCounter.setOnClickListener {
            actionCount = 0
            saveCount(0)
            updateCounterText()
            Snackbar.make(view, "تم تصفير عداد: $title", Snackbar.LENGTH_SHORT).show()
        }

        binding.btnShareStatus.setOnClickListener {
            shareSectionSummary(view, title)
        }
    }

    private fun shareSectionSummary(view: View, title: String) {
        val summaryText = "القسم: $title\nعدد التفاعلات: $actionCount"
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, title)
            putExtra(Intent.EXTRA_TEXT, summaryText)
        }
        try {
            startActivity(Intent.createChooser(intent, "مشاركة عبر"))
        } catch (_: ActivityNotFoundException) {
            Snackbar.make(view, "لا يوجد تطبيق متاح للمشاركة", Snackbar.LENGTH_SHORT).show()
        }
    }

    private fun getActionMessage(route: String): String {
        return when (route) {
            "THEMES" -> "تم تحديث معاينة الثيمات والأيقونات"
            "AI_CHAT" -> "تم تجهيز جلسة فيكوري AI"
            "CLOUD" -> "تم فحص حالة السحابة والمساحة"
            "SETTINGS" -> "تم تطبيق تحديث الإعدادات"
            else -> "تم تنفيذ الإجراء"
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(KEY_ACTION_COUNT, actionCount)
    }

    private fun saveCount(value: Int) {
        val prefs = requireContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putInt(prefKey, value).apply()
    }

    private fun updateCounterText() {
        binding.tvSectionCounter.text = "عدد التفاعلات: $actionCount"
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val ARG_TITLE = "arg_title"
        private const val ARG_SUBTITLE = "arg_subtitle"
        private const val ARG_ROUTE = "arg_route"
        private const val KEY_ACTION_COUNT = "key_action_count"
        private const val PREFS_NAME = "vekory_sections_prefs"

        fun newInstance(title: String, subtitle: String, route: String = "THEMES"): SectionFragment {
            return SectionFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_TITLE, title)
                    putString(ARG_SUBTITLE, subtitle)
                    putString(ARG_ROUTE, route)
                }
            }
        }
    }
}
