package com.example.mypetapp.ui.qr

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.FileProvider
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.example.mypetapp.MyPetApplication
import com.example.mypetapp.R
import com.example.mypetapp.databinding.FragmentQrPassportBinding
import java.io.File

class QrPassportFragment : Fragment() {
    private var _binding: FragmentQrPassportBinding? = null
    private val binding get() = requireNotNull(_binding)
    private lateinit var viewModel: QrPassportViewModel

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = FragmentQrPassportBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?,
    ) {
        super.onViewCreated(view, savedInstanceState)
        val app = requireActivity().application as MyPetApplication
        val petId = arguments?.getLong(ARG_PET_ID) ?: 0L
        val factory =
            QrPassportViewModelFactory(app.petRepository, app.vaccinationRepository, petId)
        viewModel = ViewModelProvider(this, factory)[QrPassportViewModel::class.java]

        binding.shareButton.setOnClickListener {
            viewModel.prepareShare(File(requireContext().cacheDir, "qr"))
        }

        viewModel.pet.observe(viewLifecycleOwner) { pet -> binding.petTitle.text = pet?.name }
        viewModel.payload.observe(viewLifecycleOwner) { text -> binding.payloadText.text = text }
        viewModel.qrBitmap.observe(viewLifecycleOwner) { bitmap ->
            binding.qrImage.setImageBitmap(bitmap)
            binding.shareButton.isEnabled = bitmap != null
        }
        viewModel.shareFile.observe(viewLifecycleOwner) { file ->
            if (file != null) {
                share(file)
                viewModel.onShareHandled()
            }
        }
    }

    private fun share(file: File) {
        val context = requireContext()
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent =
            Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
        startActivity(Intent.createChooser(intent, getString(R.string.qr_share_chooser)))
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        const val ARG_PET_ID = "petId"
    }
}
