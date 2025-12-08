package com.example.travelagency.ui.map

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.example.travelagency.R
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.ViewModelProvider
import kotlinx.coroutines.launch
import android.widget.Toast
import com.google.android.material.textfield.TextInputEditText
import android.widget.TextView
import android.widget.Button

class PlaceBottomSheet : BottomSheetDialogFragment() {

    private lateinit var mapViewModel: MapViewModel
    private var placeId: Long = 0L

    companion object {
        private const val ARG_ID = "place_id"
        fun newInstance(id: Long): PlaceBottomSheet {
            val b = PlaceBottomSheet()
            val args = Bundle()
            args.putLong(ARG_ID, id)
            b.arguments = args
            return b
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        placeId = arguments?.getLong(ARG_ID) ?: 0L
        mapViewModel = ViewModelProvider(requireActivity()).get(MapViewModel::class.java)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        val v = inflater.inflate(R.layout.sheet_place, container, false)

        val tvName = v.findViewById<TextView>(R.id.tvPlaceName)
        val tvDesc = v.findViewById<TextView>(R.id.tvPlaceDesc)
        val tvCoords = v.findViewById<TextView>(R.id.tvPlaceCoords)
        val btnDelete = v.findViewById<Button>(R.id.btnDelete)
        val btnEdit = v.findViewById<Button>(R.id.btnEdit)

        // Загружаем данные по id
        mapViewModel.loadPlace(placeId)

        // Подписка на stateFlow выбранного place
        lifecycleScope.launch {
            mapViewModel.selectedPlaceState.collect { place ->
                if (place != null && place.id == placeId) {
                    tvName.text = place.name
                    tvDesc.text = place.description ?: ""
                    tvCoords.text = "${place.latitude}, ${place.longitude}"
                }
            }
        }

        btnDelete.setOnClickListener {
            lifecycleScope.launch {
                val place = mapViewModel.selectedPlaceState.value
                if (place != null) {
                    mapViewModel.deletePlace(place)
                    dismiss()
                    Toast.makeText(requireContext(), "Метка удалена", Toast.LENGTH_SHORT).show()
                }
            }
        }

        btnEdit.setOnClickListener {
            // Показываем диалог редактирования аналогично add
            val place = mapViewModel.selectedPlaceState.value
            if (place != null) {
                val dialogView = layoutInflater.inflate(R.layout.dialog_add_place, null)
                val etName = dialogView.findViewById<TextInputEditText>(R.id.etPlaceName)
                val etDesc = dialogView.findViewById<TextInputEditText>(R.id.etPlaceDesc)
                etName.setText(place.name)
                etDesc.setText(place.description)

                androidx.appcompat.app.AlertDialog.Builder(requireContext())
                    .setTitle("Редактировать метку")
                    .setView(dialogView)
                    .setNegativeButton("Отмена", null)
                    .setPositiveButton("Сохранить") { _, _ ->
                        val newName = etName.text?.toString()?.ifBlank { "Без имени" } ?: "Без имени"
                        val newDesc = etDesc.text?.toString()?.ifBlank { null }
                        val updated = place.copy(name = newName, description = newDesc)
                        mapViewModel.updatePlace(updated)
                        dismiss()
                    }
                    .show()
            }
        }

        return v
    }
}
