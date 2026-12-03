package com.example.mypetapp.ui.pets

import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.example.mypetapp.MyPetApplication
import com.example.mypetapp.R
import com.example.mypetapp.data.entity.Pet
import com.example.mypetapp.databinding.FragmentPetFormBinding
import com.example.mypetapp.ui.qr.QrPassportFragment
import com.example.mypetapp.util.DateFormatter
import com.example.mypetapp.util.PetFormError
import com.google.android.material.datepicker.MaterialDatePicker
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.io.File

@Suppress("TooManyFunctions")
class PetFormFragment : Fragment() {
    private var _binding: FragmentPetFormBinding? = null
    private val binding get() = requireNotNull(_binding)
    private lateinit var viewModel: PetFormViewModel

    private val pickPhoto =
        registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
            if (uri != null) {
                viewModel.onPhotoPicked(requireContext().contentResolver, photoDir(), uri)
            }
        }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = FragmentPetFormBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?,
    ) {
        super.onViewCreated(view, savedInstanceState)
        val app = requireActivity().application as MyPetApplication
        val petId =
            arguments?.getLong(ARG_PET_ID, PetFormViewModel.NEW_PET_ID)
                ?: PetFormViewModel.NEW_PET_ID
        val factory = PetFormViewModelFactory(app.petRepository, petId)
        viewModel = ViewModelProvider(this, factory)[PetFormViewModel::class.java]
        setupClicks(petId)
        observeViewModel()
    }

    private fun setupClicks(petId: Long) {
        binding.photoView.setOnClickListener { launchPhotoPicker() }
        binding.choosePhotoButton.setOnClickListener { launchPhotoPicker() }
        binding.birthDateInput.setOnClickListener { showDatePicker() }
        binding.saveButton.setOnClickListener { save() }
        binding.deleteButton.isVisible = petId != PetFormViewModel.NEW_PET_ID
        binding.deleteButton.setOnClickListener { confirmDelete() }
        binding.qrButton.isVisible = petId != PetFormViewModel.NEW_PET_ID
        binding.qrButton.setOnClickListener { openQrPassport(petId) }
    }

    private fun observeViewModel() {
        viewModel.pet.observe(viewLifecycleOwner) { pet ->
            if (pet != null && !viewModel.formFilled) {
                fill(pet)
                viewModel.formFilled = true
            }
        }
        viewModel.birthDate.observe(viewLifecycleOwner) { millis ->
            binding.birthDateInput.setText(millis?.let { DateFormatter.format(it) }.orEmpty())
        }
        viewModel.photoPath.observe(viewLifecycleOwner) { path -> showPhoto(path) }
        viewModel.errors.observe(viewLifecycleOwner) { errors -> showErrors(errors) }
        viewModel.finished.observe(viewLifecycleOwner) { finished ->
            if (finished) findNavController().navigateUp()
        }
    }

    private fun fill(pet: Pet) {
        binding.nameInput.setText(pet.name)
        binding.speciesInput.setText(pet.species)
        binding.breedInput.setText(pet.breed)
        binding.genderInput.setText(pet.gender)
        binding.chipInput.setText(pet.chipNumber)
        binding.notesInput.setText(pet.notes)
        viewModel.setBirthDate(pet.birthDate)
        viewModel.setPhotoPath(pet.photoUri)
    }

    private fun showPhoto(path: String?) {
        if (path == null) {
            binding.photoView.setImageResource(R.drawable.ic_pets)
        } else {
            binding.photoView.setImageURI(Uri.parse(path))
        }
    }

    private fun showErrors(errors: Set<PetFormError>) {
        binding.nameLayout.error =
            if (PetFormError.NAME_EMPTY in errors) getString(R.string.error_name_required) else null
        binding.birthDateLayout.error =
            if (PetFormError.BIRTH_DATE_IN_FUTURE in errors) {
                getString(R.string.error_birth_date_future)
            } else {
                null
            }
    }

    private fun save() {
        val pet =
            Pet(
                id = viewModel.petId,
                name =
                    binding.nameInput.text
                        .toString()
                        .trim(),
                species =
                    binding.speciesInput.text
                        .toString()
                        .trim(),
                breed =
                    binding.breedInput.text
                        .toString()
                        .trim(),
                birthDate = viewModel.birthDate.value,
                gender =
                    binding.genderInput.text
                        .toString()
                        .trim(),
                chipNumber =
                    binding.chipInput.text
                        .toString()
                        .trim(),
                photoUri = viewModel.photoPath.value,
                notes =
                    binding.notesInput.text
                        .toString()
                        .trim(),
            )
        viewModel.save(pet)
    }

    private fun launchPhotoPicker() {
        pickPhoto.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
        )
    }

    private fun showDatePicker() {
        val picker =
            MaterialDatePicker.Builder
                .datePicker()
                .setTitleText(R.string.pet_birth_date_label)
                .setSelection(viewModel.birthDate.value ?: MaterialDatePicker.todayInUtcMilliseconds())
                .build()
        picker.addOnPositiveButtonClickListener { millis -> viewModel.setBirthDate(millis) }
        picker.show(childFragmentManager, "birthDate")
    }

    private fun confirmDelete() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.delete_pet_title)
            .setMessage(R.string.delete_pet_message)
            .setNegativeButton(R.string.action_cancel, null)
            .setPositiveButton(R.string.action_delete) { _, _ -> viewModel.delete() }
            .show()
    }

    private fun openQrPassport(petId: Long) {
        val args = Bundle().apply { putLong(QrPassportFragment.ARG_PET_ID, petId) }
        findNavController().navigate(R.id.qrPassportFragment, args)
    }

    private fun photoDir() = File(requireContext().filesDir, "pet_photos")

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        const val ARG_PET_ID = "petId"
    }
}
