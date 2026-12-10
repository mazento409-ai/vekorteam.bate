package com.vekory.team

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

        actionCount = savedInstanceState?.getInt(KEY_ACTION_COUNT) ?: 0

        val title = arguments?.getString(ARG_TITLE).orEmpty()
        val subtitle = arguments?.getString(ARG_SUBTITLE).orEmpty()

        binding.tvSectionTitle.text = title
        binding.tvSectionSubtitle.text = subtitle
        updateCounterText()

        binding.btnSectionAction.setOnClickListener {
            actionCount++
            updateCounterText()
            Snackbar.make(view, "تم تنفيذ الإجراء في: $title", Snackbar.LENGTH_SHORT).show()
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(KEY_ACTION_COUNT, actionCount)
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
        private const val KEY_ACTION_COUNT = "key_action_count"

        fun newInstance(title: String, subtitle: String): SectionFragment {
            return SectionFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_TITLE, title)
                    putString(ARG_SUBTITLE, subtitle)
                }
            }
        }
    }
}
