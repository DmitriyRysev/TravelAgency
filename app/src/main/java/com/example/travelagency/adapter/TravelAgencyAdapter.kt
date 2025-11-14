package com.example.travelagency.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.travelagency.R
import com.example.travelagency.data.entity.TravelAgency

// todo Вывод данных в RecyclerView с использованием фрагментов
class TravelAgencyAdapter(
    private val onItemLongClick: (TravelAgency) -> Unit
) : ListAdapter<TravelAgency, TravelAgencyAdapter.TravelAgencyViewHolder>(DiffCallback) {
    // ListAdapter автоматически вычисляет разницу между списками

    inner class TravelAgencyViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val nameTextView: TextView = itemView.findViewById(R.id.tvAgencyName)
        private val addressTextView: TextView = itemView.findViewById(R.id.tvAgencyAddress)
        private val phoneTextView: TextView = itemView.findViewById(R.id.tvAgencyPhone)
        private val ratingTextView: TextView = itemView.findViewById(R.id.tvAgencyRating)

        // todo Обработка долгого нажатия на элемент списка
        fun bind(agency: TravelAgency) {
            nameTextView.text = agency.name
            addressTextView.text = agency.address
            phoneTextView.text = agency.phone
            ratingTextView.text = "Рейтинг: ${agency.rating}"


            itemView.setOnLongClickListener {    // Обработчик долгого нажатия
                onItemLongClick(agency)         // Вызов callback-функции
                true                           // consumed = true
            }
        }
    }

    companion object DiffCallback : DiffUtil.ItemCallback<TravelAgency>() {
        // Сравнение по ID
        override fun areItemsTheSame(oldItem: TravelAgency, newItem: TravelAgency): Boolean {
            return oldItem.id == newItem.id
        }

        // Сравнение по содержимому
        override fun areContentsTheSame(oldItem: TravelAgency, newItem: TravelAgency): Boolean {
            return oldItem == newItem
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TravelAgencyViewHolder {
        println("🔄 ADAPTER: onCreateViewHolder called")
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_travel_agency, parent, false)
        println("✅ ADAPTER: View inflated successfully")
        return TravelAgencyViewHolder(view)
    }

    override fun onBindViewHolder(holder: TravelAgencyViewHolder, position: Int) {
        val currentAgency = getItem(position)
        println("🔄 ADAPTER: onBindViewHolder position $position - ${currentAgency.name}")
        holder.bind(currentAgency)
    }

    override fun getItemCount(): Int {
        val count = super.getItemCount()
        println("📊 AGENCY ADAPTER: getItemCount = $count")
        return count
    }

    override fun submitList(list: List<TravelAgency>?) {
        println("🔄 AGENCY ADAPTER: Submitting ${list?.size ?: 0} items")
        super.submitList(list)
    }
}