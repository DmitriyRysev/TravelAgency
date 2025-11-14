package com.example.travelagency.ui.detail

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.travelagency.data.database.AppDatabase
import com.example.travelagency.data.entity.TravelAgency
import com.example.travelagency.data.repository.TravelAgencyRepository
import com.example.travelagency.databinding.FragmentAgencyDetailBinding
import kotlinx.coroutines.launch

class AgencyDetailFragment : Fragment() {

    private var _binding: FragmentAgencyDetailBinding? = null
    private val binding get() = _binding!!
    private lateinit var repository: TravelAgencyRepository
    private var agencyId: Long = 0

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAgencyDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        agencyId = arguments?.getLong("AGENCY_ID") ?: 0

        val database = AppDatabase.getInstance(requireContext())
        repository = TravelAgencyRepository(database.travelAgencyDao())

        loadAgencyDetails()
    }

    private fun loadAgencyDetails() {
        lifecycleScope.launch {
            val agency = repository.getAgencyById(agencyId)
            agency?.let {
                displayAgencyDetails(it)
            }
        }
    }

    private fun displayAgencyDetails(agency: TravelAgency) {
        binding.tvAgencyName.text = agency.name
        binding.tvAgencyAddress.text = "Адрес: ${agency.address}"
        binding.tvAgencyPhone.text = "Телефон: ${agency.phone}"
        binding.tvAgencyEmail.text = "Email: ${agency.email}"
        binding.tvSpecialization.text = "Специализация: ${agency.specialization}"
        binding.tvRating.text = "Рейтинг: ${agency.rating}"
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}