package com.example.currentweatherdatabinding

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.currentweatherdatabinding.databinding.ItemWeatherBinding

class WeatherAdapter(
    private val items: List<WeatherItemState>
) : RecyclerView.Adapter<WeatherAdapter.VH>() {
    inner class VH(val binding: ItemWeatherBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemWeatherBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        holder.binding.state = items[position]
        holder.binding.executePendingBindings()
    }

    override fun getItemCount() = items.size
}

// Состояние одного элемента списка.
// Используется напрямую в item_weather.xml через data binding.
data class WeatherItemState(
    val cityName: String,
    val tempText: String,
    val humidityText: String,
    val windText: String,
    val windIconRes: Int,
    val cloudIconRes: Int,
    val loading: Boolean = false
)
