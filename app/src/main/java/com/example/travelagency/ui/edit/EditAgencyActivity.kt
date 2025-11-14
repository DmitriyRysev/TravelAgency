package com.example.travelagency.ui.edit

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import com.example.travelagency.data.database.AppDatabase
import com.example.travelagency.data.entity.TravelAgency
import com.example.travelagency.data.repository.TravelAgencyRepository
import com.example.travelagency.databinding.ActivityEditAgencyBinding
import kotlinx.coroutines.launch

class EditAgencyActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEditAgencyBinding
    private lateinit var repository: TravelAgencyRepository
    private var agencyId: Long = 0
    private lateinit var currentAgency: TravelAgency

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditAgencyBinding.inflate(layoutInflater)
        setContentView(binding.root)

        agencyId = intent.getLongExtra("AGENCY_ID", 0)

        val database = AppDatabase.getInstance(this)
        repository = TravelAgencyRepository(database.travelAgencyDao())

        loadAgencyData()
        setupClickListeners()
    }

    private fun loadAgencyData() {
        lifecycleScope.launch {
            val agency = repository.getAgencyById(agencyId)
            agency?.let {
                currentAgency = it
                populateFields(it)
            } ?: run {
                Toast.makeText(this@EditAgencyActivity, "Агентство не найдено", Toast.LENGTH_SHORT).show()
                finish()
            }
        }
    }

    private fun populateFields(agency: TravelAgency) {
        binding.etAgencyName.setText(agency.name)
        binding.etAgencyAddress.setText(agency.address)
        binding.etAgencyPhone.setText(agency.phone)
        binding.etAgencyEmail.setText(agency.email)
        binding.etSpecialization.setText(agency.specialization)
        binding.etRating.setText(agency.rating.toString())
    }

    private fun setupClickListeners() {
        binding.btnUpdateAgency.setOnClickListener {
            updateAgency()
        }

        binding.btnCancel.setOnClickListener {
            finish()
        }
    }

    private fun updateAgency() {
        // todo Обновление данных через отдельное Activity
        val name = binding.etAgencyName.text.toString().trim()
        val address = binding.etAgencyAddress.text.toString().trim()
        val phone = binding.etAgencyPhone.text.toString().trim()
        val email = binding.etAgencyEmail.text.toString().trim()
        val specialization = binding.etSpecialization.text.toString().trim()
        val ratingText = binding.etRating.text.toString().trim()

        if (name.isEmpty() || address.isEmpty() || phone.isEmpty() || email.isEmpty() ||
            specialization.isEmpty() || ratingText.isEmpty()) {
            Toast.makeText(this, "Заполните все поля", Toast.LENGTH_SHORT).show()
            return
        }

        val rating = ratingText.toFloatOrNull() ?: 0f

        // Создание копии с новыми данными
        val updatedAgency = currentAgency.copy(
            name = name,
            address = address,
            phone = phone,
            email = email,
            specialization = specialization,
            rating = rating
        )

        lifecycleScope.launch {
            repository.update(updatedAgency)  // Обновление в БД
            Toast.makeText(this@EditAgencyActivity, "Турагентство обновлено", Toast.LENGTH_SHORT).show()
            finish()
        }
    }
}