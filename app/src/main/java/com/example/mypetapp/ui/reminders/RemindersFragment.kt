package com.example.mypetapp.ui.reminders

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.example.mypetapp.MyPetApplication
import com.example.mypetapp.R
import com.example.mypetapp.data.entity.ReminderType
import com.example.mypetapp.databinding.FragmentRemindersBinding

class RemindersFragment : Fragment() {
    private var _binding: FragmentRemindersBinding? = null
    private val binding get() = requireNotNull(_binding)

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = FragmentRemindersBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?,
    ) {
        super.onViewCreated(view, savedInstanceState)
        val app = requireActivity().application as MyPetApplication
        val factory = RemindersViewModelFactory(app.reminderRepository)
        val viewModel = ViewModelProvider(this, factory)[RemindersViewModel::class.java]

        val adapter =
            ReminderAdapter(
                onClick = { item -> openForm(item.reminder.id) },
                onDoneChanged = viewModel::setDone,
            )
        binding.remindersRecycler.adapter = adapter
        binding.addReminderFab.setOnClickListener {
            openForm(ReminderFormViewModel.NEW_REMINDER_ID)
        }

        binding.filterGroup.check(chipForType(viewModel.currentFilter))
        binding.filterGroup.setOnCheckedStateChangeListener { _, checkedIds ->
            viewModel.setFilter(typeForChip(checkedIds.firstOrNull()))
        }

        viewModel.reminders.observe(viewLifecycleOwner) { items ->
            adapter.submitList(items)
            binding.emptyView.isVisible = items.isEmpty()
        }
    }

    private fun openForm(reminderId: Long) {
        val args = Bundle().apply { putLong(ReminderFormFragment.ARG_REMINDER_ID, reminderId) }
        findNavController().navigate(R.id.reminderFormFragment, args)
    }

    private fun typeForChip(chipId: Int?): ReminderType? =
        when (chipId) {
            R.id.chip_feeding -> ReminderType.FEEDING
            R.id.chip_vaccination -> ReminderType.VACCINATION
            R.id.chip_medication -> ReminderType.MEDICATION
            R.id.chip_visit -> ReminderType.VISIT
            else -> null
        }

    private fun chipForType(type: ReminderType?): Int =
        when (type) {
            ReminderType.FEEDING -> R.id.chip_feeding
            ReminderType.VACCINATION -> R.id.chip_vaccination
            ReminderType.MEDICATION -> R.id.chip_medication
            ReminderType.VISIT -> R.id.chip_visit
            null -> R.id.chip_all
        }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
