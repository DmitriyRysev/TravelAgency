package com.example.travelagency.ui.add

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Toast
import androidx.lifecycle.ViewModelProvider
import com.example.travelagency.data.database.AppDatabase
import com.example.travelagency.data.entity.TravelAgency
import com.example.travelagency.data.repository.TravelAgencyRepository
import com.example.travelagency.databinding.ActivityAddAgencyBinding
import com.example.travelagency.viewmodel.TravelAgencyViewModel
import com.example.travelagency.viewmodel.TravelAgencyViewModelFactory

class AddAgencyActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddAgencyBinding
    private lateinit var viewModel: TravelAgencyViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddAgencyBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupViewModel()
        setupClickListeners()
    }

    private fun setupViewModel() {
        val database = AppDatabase.getInstance(this)
        val repository = TravelAgencyRepository(database.travelAgencyDao())
        val factory = TravelAgencyViewModelFactory(repository)
        viewModel = ViewModelProvider(this, factory)[TravelAgencyViewModel::class.java]
    }

    private fun setupClickListeners() {
        binding.btnSaveAgency.setOnClickListener {
            saveAgency()
        }

        binding.btnCancel.setOnClickListener {
            finish()
        }
    }

    private fun saveAgency() {
        // todo Добавление данных в БД через отдельное Activity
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

        // Создание объекта из данных формы
        val agency = TravelAgency(
            name = name,
            address = address,
            phone = phone,
            email = email,
            specialization = specialization,
            rating = rating
        )

        // Вызов ViewModel для сохранения
        viewModel.insertAgency(agency)
        Toast.makeText(this, "Турагентство добавлено", Toast.LENGTH_SHORT).show()
        finish()
        // todo Архитектура: Activity → ViewModel → Repository → DAO → Database
    }
}