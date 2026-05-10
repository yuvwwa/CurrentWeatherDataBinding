package com.example.currentweatherdatabinding

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.currentweatherdatabinding.databinding.ActivityMainBinding
import kotlinx.coroutines.*

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val weatherStates = mutableListOf<WeatherItemState>()
    private lateinit var adapter: WeatherAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // RecyclerView
        adapter = WeatherAdapter(weatherStates)
        binding.recyclerView.layoutManager =
            LinearLayoutManager(applicationContext, LinearLayoutManager.VERTICAL, false)
        binding.recyclerView.adapter = adapter

        // Кнопка "Добавить"
        binding.btnAdd.setOnClickListener {
            val city = binding.etCity.text.toString().trim()
            if (city.isEmpty()) {
                Toast.makeText(this, "Введите название города", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            binding.etCity.setText("")
            addCity(city)
        }
    }

    private fun addCity(city: String) {
        // Добавляем заглушку "Загрузка..."
        val loadingState = WeatherItemState(
            cityName = city,
            tempText = "Загрузка...",
            humidityText = "",
            windText = "",
            windIconRes = R.drawable.ic_wind_n,   // любая иконка-заглушка
            cloudIconRes = R.drawable.ic_cloud_0,
            loading = true
        )
        weatherStates.add(loadingState)
        val index = weatherStates.lastIndex
        adapter.notifyItemInserted(index)

        // Загрузка в фоне
        CoroutineScope(Dispatchers.IO).launch {
            val data = WeatherRepository.fetchWeather(city)
            withContext(Dispatchers.Main) {
                val newState = if (data != null) {
                    buildState(data)
                } else {
                    WeatherItemState(
                        cityName = city,
                        tempText = "Ошибка",
                        humidityText = "Нет данных",
                        windText = "",
                        windIconRes = R.drawable.ic_wind_n,
                        cloudIconRes = R.drawable.ic_cloud_0,
                        loading = false
                    )
                }
                weatherStates[index] = newState
                adapter.notifyItemChanged(index)
            }
        }
    }

    private fun buildState(d: WeatherData) = WeatherItemState(
        cityName = d.cityName,
        tempText = "%.1f °C".format(d.temperature),
        humidityText = "Влажность: ${d.humidity} %",
        windText = "Ветер: %.1f м/с".format(d.windSpeed),
        windIconRes = windIcon(d.windDeg),
        cloudIconRes = cloudIcon(d.cloudiness),
        loading = false
    )

    private fun windIcon(deg: Int): Int {
        val d = ((deg + 22) / 45) % 8   // 0=N,1=NE,2=E,3=SE,4=S,5=SW,6=W,7=NW
        return when (d) {
            0 -> R.drawable.ic_wind_n
            1 -> R.drawable.ic_wind_ne
            2 -> R.drawable.ic_wind_e
            3 -> R.drawable.ic_wind_se
            4 -> R.drawable.ic_wind_s
            5 -> R.drawable.ic_wind_sw
            6 -> R.drawable.ic_wind_w
            7 -> R.drawable.ic_wind_nw
            else -> R.drawable.ic_wind_n
        }
    }

    // Облачность
    private fun cloudIcon(pct: Int) = when {
        pct < 10 -> R.drawable.ic_cloud_0    // ясно
        pct < 40 -> R.drawable.ic_cloud_25   // малооблачно
        pct < 75 -> R.drawable.ic_cloud_50   // переменная облачность
        else -> R.drawable.ic_cloud_100      // пасмурно
    }
}