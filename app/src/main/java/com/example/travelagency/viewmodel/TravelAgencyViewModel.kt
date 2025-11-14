package com.example.travelagency.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.travelagency.data.entity.TravelAgency
import com.example.travelagency.data.repository.TravelAgencyRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class TravelAgencyViewModel(private val repository: TravelAgencyRepository) : ViewModel() {

    val allAgencies: Flow<List<TravelAgency>> = repository.allAgencies

    // todo Архитектурные компоненты: ViewModel
    fun insertAgency(agency: TravelAgency) = viewModelScope.launch {
        repository.insert(agency)
    }

    fun updateAgency(agency: TravelAgency) = viewModelScope.launch {
        repository.update(agency)
    }

    // todo Удаление данных из БД
    fun deleteAgency(agency: TravelAgency) = viewModelScope.launch {
        repository.delete(agency)
    }

    suspend fun getAgencyById(id: Long): TravelAgency? {
        return repository.getAgencyById(id)
    }
}