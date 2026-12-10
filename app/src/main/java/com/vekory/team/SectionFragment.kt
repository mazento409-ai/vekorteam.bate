package com.vekory.team

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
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
    private var lastActionPrefKey = "last_action_THEMES"
    private var lastActionText = "لا يوجد بعد"
    private var pendingResetConfirmation = false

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
        lastActionPrefKey = "last_action_$routeKey"

        val prefs = requireContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        actionCount = savedInstanceState?.getInt(KEY_ACTION_COUNT)
            ?: prefs.getInt(prefKey, 0)
        lastActionText = savedInstanceState?.getString(KEY_LAST_ACTION)
            ?: prefs.getString(lastActionPrefKey, "لا يوجد بعد").orEmpty()

        binding.tvSectionTitle.text = title
        binding.tvSectionSubtitle.text = subtitle
        updateCounterText()
        updateTotalText()
        updateLastActionText()

        if (routeKey == "SETTINGS") {
            val confirmEnabled = prefs.getBoolean(KEY_CONFIRM_RESET, true)
            binding.btnSectionAction.text = if (confirmEnabled) {
                "تأكيد التصفير: مفعّل (اضغط للتبديل)"
            } else {
                "تأكيد التصفير: معطّل (اضغط للتبديل)"
            }
            binding.btnResetAllSections.visibility = View.VISIBLE
        } else {
            binding.btnResetAllSections.visibility = View.GONE
        }

        binding.btnSectionAction.setOnClickListener {
            if (routeKey == "SETTINGS") {
                val currentState = prefs.getBoolean(KEY_CONFIRM_RESET, true)
                val nextState = !currentState
                prefs.edit().putBoolean(KEY_CONFIRM_RESET, nextState).apply()
                binding.btnSectionAction.text = if (nextState) {
                    "تأكيد التصفير: مفعّل (اضغط للتبديل)"
                } else {
                    "تأكيد التصفير: معطّل (اضغط للتبديل)"
                }
                val message = if (nextState) {
                    "تم تفعيل التأكيد قبل التصفير"
                } else {
                    "تم تعطيل التأكيد قبل التصفير"
                }
                saveLastAction(message)
                updateLastActionText()
                Snackbar.make(view, message, Snackbar.LENGTH_SHORT).show()
            } else {
                actionCount++
                saveCount(actionCount)
                val message = getActionMessage(routeKey)
                saveLastAction(message)
                updateCounterText()
                updateTotalText()
                updateLastActionText()
                Snackbar.make(view, message, Snackbar.LENGTH_SHORT).show()
            }
        }

        binding.btnResetCounter.setOnClickListener {
            val confirmEnabled = prefs.getBoolean(KEY_CONFIRM_RESET, true)
            if (confirmEnabled && !pendingResetConfirmation && actionCount > 0) {
                pendingResetConfirmation = true
                Snackbar.make(
                    view,
                    "اضغط تصفير مرة أخرى لتأكيد تصفير عداد: $title",
                    Snackbar.LENGTH_LONG
                ).show()
                return@setOnClickListener
            }

            pendingResetConfirmation = false
            actionCount = 0
            saveCount(0)
            val message = "تم تصفير عداد: $title"
            saveLastAction(message)
            updateCounterText()
            updateTotalText()
            updateLastActionText()
            Snackbar.make(view, message, Snackbar.LENGTH_SHORT).show()
        }

        binding.btnResetAllSections.setOnClickListener {
            val editor = prefs.edit()
            allRoutes.forEach { route ->
                editor.putInt("count_$route", 0)
            }
            val message = "تم تصفير عدادات جميع الأقسام"
            editor.putString(lastActionPrefKey, message)
            editor.apply()
            actionCount = 0
            lastActionText = message
            pendingResetConfirmation = false
            updateCounterText()
            updateTotalText()
            updateLastActionText()
            Snackbar.make(view, message, Snackbar.LENGTH_SHORT).show()
        }

        binding.btnShareStatus.setOnClickListener {
            shareSectionSummary(view, title)
        }

        binding.btnCopySummary.setOnClickListener {
            copySectionSummary(view, title)
        }
    }

    private fun buildSummaryText(title: String): String {
        val totalAll = calculateTotalAllSections()
        return "القسم: $title\nعدد التفاعلات: $actionCount\nإجمالي كل الأقسام: $totalAll\nآخر إجراء: $lastActionText"
    }

    private fun copySectionSummary(view: View, title: String) {
        val clipboard = requireContext().getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText(title, buildSummaryText(title))
        clipboard.setPrimaryClip(clip)
        Snackbar.make(view, "تم نسخ ملخص القسم", Snackbar.LENGTH_SHORT).show()
    }

    private fun shareSectionSummary(view: View, title: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, title)
            putExtra(Intent.EXTRA_TEXT, buildSummaryText(title))
        }
        try {
            startActivity(Intent.createChooser(intent, "مشاركة عبر"))
        } catch (_: ActivityNotFoundException) {
            Snackbar.make(view, "لا يوجد تطبيق متاح للمشاركة", Snackbar.LENGTH_SHORT).show()
        }
    }

    private fun calculateTotalAllSections(): Int {
        val prefs = requireContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return allRoutes.sumOf { route ->
            if (route == routeKey) actionCount else prefs.getInt("count_$route", 0)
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
        outState.putString(KEY_LAST_ACTION, lastActionText)
    }

    private fun saveCount(value: Int) {
        val prefs = requireContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putInt(prefKey, value).apply()
    }

    private fun saveLastAction(value: String) {
        lastActionText = value
        val prefs = requireContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(lastActionPrefKey, value).apply()
    }

    private fun updateCounterText() {
        binding.tvSectionCounter.text = "عدد التفاعلات: $actionCount"
    }

    private fun updateTotalText() {
        binding.tvTotalAllSections.text = "إجمالي كل الأقسام: ${calculateTotalAllSections()}"
    }

    private fun updateLastActionText() {
        binding.tvLastAction.text = "آخر إجراء: $lastActionText"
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
        private const val KEY_LAST_ACTION = "key_last_action"
        private const val KEY_CONFIRM_RESET = "key_confirm_reset"
        private const val PREFS_NAME = "vekory_sections_prefs"
        private val allRoutes = listOf("THEMES", "AI_CHAT", "CLOUD", "SETTINGS")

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
