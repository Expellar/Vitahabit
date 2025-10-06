package com.example.sleeptrackermealplan

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.sleeptrackermealplan.data.CalendarDate
import com.example.sleeptrackermealplan.databinding.ItemDateBinding
import java.text.SimpleDateFormat
import java.util.Locale

class DateAdapter(
    private val dateList: MutableList<CalendarDate>,
    private val onDateClicked: (CalendarDate) -> Unit
) : RecyclerView.Adapter<DateAdapter.DateViewHolder>() {

    class DateViewHolder(val binding: ItemDateBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DateViewHolder {
        val binding = ItemDateBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return DateViewHolder(binding)
    }

    override fun onBindViewHolder(holder: DateViewHolder, position: Int) {
        val calendarDate = dateList[position]

        val dayOfWeekFormat = SimpleDateFormat("E", Locale.getDefault())
        val dayOfMonthFormat = SimpleDateFormat("dd", Locale.getDefault())

        holder.binding.textDayOfWeek.text = dayOfWeekFormat.format(calendarDate.calendar.time)
        holder.binding.textDayOfMonth.text = dayOfMonthFormat.format(calendarDate.calendar.time)

        if (calendarDate.isSelected) {
            holder.binding.dateContainer.setBackgroundResource(R.drawable.bg_date_selected)
            holder.binding.textDayOfWeek.setTextColor(ContextCompat.getColor(holder.itemView.context, android.R.color.black))
            holder.binding.textDayOfMonth.setTextColor(ContextCompat.getColor(holder.itemView.context, android.R.color.black))
        } else {
            holder.binding.dateContainer.setBackgroundResource(android.R.color.transparent)
            holder.binding.textDayOfWeek.setTextColor(ContextCompat.getColor(holder.itemView.context, android.R.color.white))
            holder.binding.textDayOfMonth.setTextColor(ContextCompat.getColor(holder.itemView.context, android.R.color.white))
        }

        holder.itemView.setOnClickListener {
            val previouslySelectedItemIndex = dateList.indexOfFirst { it.isSelected }
            if (previouslySelectedItemIndex != -1) {
                dateList[previouslySelectedItemIndex].isSelected = false
                notifyItemChanged(previouslySelectedItemIndex)
            }
            calendarDate.isSelected = true
            notifyItemChanged(position)
            onDateClicked(calendarDate)
        }
    }

    override fun getItemCount() = dateList.size
}

