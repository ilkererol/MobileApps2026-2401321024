package com.example.mypetapp.ui.reminders

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.annotation.StringRes
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.example.mypetapp.MyPetApplication
import com.example.mypetapp.R
import com.example.mypetapp.data.entity.Pet
import com.example.mypetapp.data.entity.Reminder
import com.example.mypetapp.data.entity.ReminderType
import com.example.mypetapp.databinding.FragmentReminderFormBinding
import com.example.mypetapp.util.ReminderDateTime
import com.example.mypetapp.util.ReminderFormError
import com.google.android.material.datepicker.MaterialDatePicker
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.timepicker.MaterialTimePicker
import com.google.android.material.timepicker.TimeFormat

@Suppress("TooManyFunctions")
class ReminderFormFragment : Fragment() {
    private var _binding: FragmentReminderFormBinding? = null
    private val binding get() = requireNotNull(_binding)
    private lateinit var viewModel: ReminderFormViewModel
    private var pets: List<Pet> = emptyList()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = FragmentReminderFormBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?,
    ) {
        super.onViewCreated(view, savedInstanceState)
        val app = requireActivity().application as MyPetApplication
        val reminderId =
            arguments?.getLong(ARG_REMINDER_ID, ReminderFormViewModel.NEW_REMINDER_ID)
                ?: ReminderFormViewModel.NEW_REMINDER_ID
        val factory =
            ReminderFormViewModelFactory(app.reminderRepository, app.petRepository, reminderId)
        viewModel = ViewModelProvider(this, factory)[ReminderFormViewModel::class.java]
        setupClicks(reminderId)
        setupTypeDropdown()
        observeViewModel()
    }

    private fun setupClicks(reminderId: Long) {
        binding.timeInput.setOnClickListener { showDatePicker() }
        binding.saveButton.setOnClickListener {
            viewModel.save(
                binding.titleInput.text
                    .toString()
                    .trim(),
            )
        }
        binding.deleteButton.isVisible = reminderId != ReminderFormViewModel.NEW_REMINDER_ID
        binding.deleteButton.setOnClickListener { confirmDelete() }
        binding.petInput.setOnItemClickListener { _, _, position, _ ->
            viewModel.setPetId(pets[position].id)
        }
    }

    private fun setupTypeDropdown() {
        val labels = ReminderType.entries.map { getString(it.labelRes()) }
        binding.typeInput.setAdapter(
            ArrayAdapter(requireContext(), android.R.layout.simple_list_item_1, labels),
        )
        binding.typeInput.setOnItemClickListener { _, _, position, _ ->
            viewModel.setType(ReminderType.entries[position])
        }
    }

    private fun observeViewModel() {
        viewModel.pets.observe(viewLifecycleOwner) { list ->
            pets = list
            binding.petInput.setAdapter(
                ArrayAdapter(
                    requireContext(),
                    android.R.layout.simple_list_item_1,
                    list.map { it.name },
                ),
            )
            showSelectedPet()
        }
        viewModel.reminder.observe(viewLifecycleOwner) { reminder ->
            if (reminder != null && !viewModel.formFilled) {
                fill(reminder)
                viewModel.formFilled = true
            }
        }
        viewModel.petId.observe(viewLifecycleOwner) { showSelectedPet() }
        viewModel.type.observe(viewLifecycleOwner) { type ->
            binding.typeInput.setText(getString(type.labelRes()), false)
        }
        viewModel.remindAt.observe(viewLifecycleOwner) { millis ->
            binding.timeInput.setText(millis?.let { ReminderDateTime.format(it) }.orEmpty())
        }
        viewModel.errors.observe(viewLifecycleOwner) { errors -> showErrors(errors) }
        viewModel.finished.observe(viewLifecycleOwner) { finished ->
            if (finished) findNavController().navigateUp()
        }
    }

    private fun fill(reminder: Reminder) {
        binding.titleInput.setText(reminder.title)
        viewModel.setPetId(reminder.petId)
        viewModel.setType(reminder.type)
        viewModel.setRemindAt(reminder.remindAt)
    }

    private fun showSelectedPet() {
        val name = pets.firstOrNull { it.id == viewModel.petId.value }?.name.orEmpty()
        binding.petInput.setText(name, false)
    }

    private fun showErrors(errors: Set<ReminderFormError>) {
        binding.petLayout.error =
            errorText(ReminderFormError.PET_MISSING in errors, R.string.error_pet_required)
        binding.titleLayout.error =
            errorText(ReminderFormError.TITLE_EMPTY in errors, R.string.error_title_required)
        binding.timeLayout.error =
            errorText(ReminderFormError.TIME_MISSING in errors, R.string.error_time_required)
    }

    private fun errorText(
        hasError: Boolean,
        @StringRes message: Int,
    ): String? = if (hasError) getString(message) else null

    private fun showDatePicker() {
        val current = viewModel.remindAt.value
        val selection =
            current?.let { ReminderDateTime.toPickerDate(it) }
                ?: MaterialDatePicker.todayInUtcMilliseconds()
        val picker =
            MaterialDatePicker.Builder
                .datePicker()
                .setTitleText(R.string.reminder_date_label)
                .setSelection(selection)
                .build()
        picker.addOnPositiveButtonClickListener { dateMillis -> showTimePicker(dateMillis) }
        picker.show(childFragmentManager, "reminderDate")
    }

    private fun showTimePicker(dateMillis: Long) {
        val current = viewModel.remindAt.value
        val picker =
            MaterialTimePicker
                .Builder()
                .setTimeFormat(TimeFormat.CLOCK_24H)
                .setHour(current?.let { ReminderDateTime.hourOf(it) } ?: DEFAULT_HOUR)
                .setMinute(current?.let { ReminderDateTime.minuteOf(it) } ?: 0)
                .setTitleText(R.string.reminder_time_label)
                .build()
        picker.addOnPositiveButtonClickListener {
            viewModel.setRemindAt(ReminderDateTime.combine(dateMillis, picker.hour, picker.minute))
        }
        picker.show(childFragmentManager, "reminderTime")
    }

    private fun confirmDelete() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.delete_reminder_title)
            .setMessage(R.string.delete_reminder_message)
            .setNegativeButton(R.string.action_cancel, null)
            .setPositiveButton(R.string.action_delete) { _, _ -> viewModel.delete() }
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        const val ARG_REMINDER_ID = "reminderId"
        private const val DEFAULT_HOUR = 9
    }
}
