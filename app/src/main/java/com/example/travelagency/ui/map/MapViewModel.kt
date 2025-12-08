package com.example.travelagency.ui.map

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.travelagency.data.entity.Place
import com.example.travelagency.data.repository.PlaceRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// Используем AndroidViewModel, чтобы получить Context и создать репозиторий без фабрик
class MapViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = PlaceRepository.getInstance(application.applicationContext)

    // поток мест — можно подписываться из фрагмента
    val placesFlow = repository.getAllFlow()

    // Для BottomSheet: текущее выбранное место
    private val _selectedPlaceState = kotlinx.coroutines.flow.MutableStateFlow<Place?>(null)
    val selectedPlaceState: StateFlow<Place?> = _selectedPlaceState

    fun loadPlace(id: Long) {
        viewModelScope.launch {
            val p = repository.getById(id)
            _selectedPlaceState.value = p
        }
    }

    fun insertPlace(place: Place) {
        viewModelScope.launch {
            repository.insert(place)
        }
    }

    fun updatePlace(place: Place) {
        viewModelScope.launch {
            repository.update(place)
        }
    }

    fun deletePlace(place: Place) {
        viewModelScope.launch {
            repository.delete(place)
        }
    }
}
