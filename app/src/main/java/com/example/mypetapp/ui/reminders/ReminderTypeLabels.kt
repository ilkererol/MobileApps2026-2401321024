package com.example.mypetapp.ui.reminders

import androidx.annotation.StringRes
import com.example.mypetapp.R
import com.example.mypetapp.data.entity.ReminderType

@StringRes
fun ReminderType.labelRes(): Int =
    when (this) {
        ReminderType.FEEDING -> R.string.reminder_type_feeding
        ReminderType.VACCINATION -> R.string.reminder_type_vaccination
        ReminderType.MEDICATION -> R.string.reminder_type_medication
        ReminderType.VISIT -> R.string.reminder_type_visit
    }
