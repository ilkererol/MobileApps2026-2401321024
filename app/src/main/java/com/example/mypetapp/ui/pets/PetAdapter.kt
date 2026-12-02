package com.example.mypetapp.ui.pets

import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.mypetapp.R
import com.example.mypetapp.data.entity.Pet
import com.example.mypetapp.databinding.ItemPetBinding

class PetAdapter(
    private val onPetClick: (Pet) -> Unit,
) : ListAdapter<Pet, PetAdapter.PetViewHolder>(PetDiffCallback) {
    class PetViewHolder(
        private val binding: ItemPetBinding,
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(
            pet: Pet,
            onPetClick: (Pet) -> Unit,
        ) {
            binding.petName.text = pet.name
            binding.petSubtitle.text =
                listOf(pet.species, pet.breed)
                    .filter { it.isNotBlank() }
                    .joinToString(" • ")
            if (pet.photoUri == null) {
                binding.petPhoto.setImageResource(R.drawable.ic_pets)
            } else {
                binding.petPhoto.setImageURI(Uri.parse(pet.photoUri))
            }
            binding.root.setOnClickListener { onPetClick(pet) }
        }
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int,
    ): PetViewHolder {
        val binding = ItemPetBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return PetViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: PetViewHolder,
        position: Int,
    ) {
        holder.bind(getItem(position), onPetClick)
    }
}

private object PetDiffCallback : DiffUtil.ItemCallback<Pet>() {
    override fun areItemsTheSame(
        oldItem: Pet,
        newItem: Pet,
    ): Boolean = oldItem.id == newItem.id

    override fun areContentsTheSame(
        oldItem: Pet,
        newItem: Pet,
    ): Boolean = oldItem == newItem
}
