package com.example.mypetapp.ui.reminders

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.mypetapp.R
import com.example.mypetapp.data.entity.ReminderWithPet
import com.example.mypetapp.databinding.ItemReminderBinding
import com.example.mypetapp.util.ReminderDateTime

class ReminderAdapter(
    private val onClick: (ReminderWithPet) -> Unit,
    private val onDoneChanged: (ReminderWithPet, Boolean) -> Unit,
) : ListAdapter<ReminderWithPet, ReminderAdapter.ReminderViewHolder>(ReminderDiffCallback) {
    class ReminderViewHolder(
        private val binding: ItemReminderBinding,
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(
            item: ReminderWithPet,
            onClick: (ReminderWithPet) -> Unit,
            onDoneChanged: (ReminderWithPet, Boolean) -> Unit,
        ) {
            val reminder = item.reminder
            val context = binding.root.context
            binding.reminderTitle.paint.isStrikeThruText = reminder.isDone
            binding.reminderTitle.text = reminder.title
            binding.reminderTitle.invalidate()
            binding.reminderSubtitle.text =
                context.getString(
                    R.string.reminder_subtitle,
                    item.petName,
                    context.getString(reminder.type.labelRes()),
                    ReminderDateTime.format(reminder.remindAt),
                )
            binding.doneCheck.setOnCheckedChangeListener(null)
            binding.doneCheck.isChecked = reminder.isDone
            binding.doneCheck.setOnCheckedChangeListener { _, checked ->
                onDoneChanged(item, checked)
            }
            binding.root.setOnClickListener { onClick(item) }
        }
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int,
    ): ReminderViewHolder {
        val binding = ItemReminderBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ReminderViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: ReminderViewHolder,
        position: Int,
    ) {
        holder.bind(getItem(position), onClick, onDoneChanged)
    }
}

private object ReminderDiffCallback : DiffUtil.ItemCallback<ReminderWithPet>() {
    override fun areItemsTheSame(
        oldItem: ReminderWithPet,
        newItem: ReminderWithPet,
    ): Boolean = oldItem.reminder.id == newItem.reminder.id

    override fun areContentsTheSame(
        oldItem: ReminderWithPet,
        newItem: ReminderWithPet,
    ): Boolean = oldItem == newItem
}
