package com.example.travelagency.data.dao

import androidx.room.*
import com.example.travelagency.data.entity.TravelAgency
import kotlinx.coroutines.flow.Flow

@Dao
interface TravelAgencyDao {

    @Query("SELECT * FROM travel_agencies ORDER BY name ASC")
    // todo Архитектурные компоненты: Room DAO
    fun getAllAgencies(): Flow<List<TravelAgency>>  // Flow для реактивного обновления

    @Insert
    suspend fun insertAgency(agency: TravelAgency)

    @Update
    suspend fun updateAgency(agency: TravelAgency)

    @Delete
    suspend fun deleteAgency(agency: TravelAgency)

    // @Query("DELETE FROM travel_agencies WHERE id = :agencyId")
    // suspend fun deleteAgencyById(agencyId: Long)

    @Query("SELECT * FROM travel_agencies WHERE id = :agencyId")
    suspend fun getAgencyById(agencyId: Long): TravelAgency?
}