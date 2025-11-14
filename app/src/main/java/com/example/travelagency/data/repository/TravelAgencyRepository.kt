package com.example.travelagency.data.repository

import com.example.travelagency.data.dao.TravelAgencyDao
import com.example.travelagency.data.entity.TravelAgency
import kotlinx.coroutines.flow.Flow

class TravelAgencyRepository(private val travelAgencyDao: TravelAgencyDao) {

    val allAgencies: Flow<List<TravelAgency>> = travelAgencyDao.getAllAgencies()

    // todo Архитектурные компоненты: Repository Pattern
    suspend fun insert(agency: TravelAgency) {
        println("💾 REPOSITORY: Inserting agency: ${agency.name}")
        try {
            travelAgencyDao.insertAgency(agency)  // Абстракция над DAO
            println("✅ REPOSITORY: Successfully inserted: ${agency.name}")
        } catch (e: Exception) {
            println("❌ REPOSITORY: Failed to insert ${agency.name}: ${e.message}")
        }
    }

    suspend fun update(agency: TravelAgency) {
        travelAgencyDao.updateAgency(agency)
    }

    suspend fun delete(agency: TravelAgency) {
        travelAgencyDao.deleteAgency(agency)
    }

    suspend fun getAgencyById(id: Long): TravelAgency? {
        return travelAgencyDao.getAgencyById(id)
    }
}