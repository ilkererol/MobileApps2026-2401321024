package com.example.mypetapp.ui.pets

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.example.mypetapp.MyPetApplication
import com.example.mypetapp.databinding.FragmentPetsBinding

class PetsFragment : Fragment() {
    private var _binding: FragmentPetsBinding? = null
    private val binding get() = requireNotNull(_binding)

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = FragmentPetsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?,
    ) {
        super.onViewCreated(view, savedInstanceState)
        val app = requireActivity().application as MyPetApplication
        val viewModel =
            ViewModelProvider(this, PetsViewModelFactory(app.petRepository))[PetsViewModel::class.java]

        val adapter = PetAdapter()
        binding.petsRecycler.adapter = adapter

        viewModel.pets.observe(viewLifecycleOwner) { pets ->
            adapter.submitList(pets)
            binding.emptyView.isVisible = pets.isEmpty()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
