package com.example.travelagency.ui.map

import android.app.AlertDialog
import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.travelagency.R
import com.example.travelagency.data.entity.Place
import com.example.travelagency.databinding.FragmentMapBinding
import com.yandex.mapkit.Animation
import com.yandex.mapkit.MapKitFactory
import com.yandex.mapkit.geometry.Point
import com.yandex.mapkit.map.CameraPosition
import com.yandex.mapkit.map.InputListener
import com.yandex.mapkit.map.Map
import com.yandex.mapkit.map.MapObjectCollection
import com.yandex.mapkit.map.PlacemarkMapObject
import com.yandex.mapkit.mapview.MapView
import kotlinx.coroutines.launch
import com.yandex.runtime.image.ImageProvider
import android.graphics.BitmapFactory
import android.graphics.Bitmap
import android.graphics.PointF
import com.yandex.mapkit.map.IconStyle


class MapFragment : Fragment() {

    private var _binding: FragmentMapBinding? = null
    private val binding get() = _binding!!

    // ViewModel
    private val viewModel: MapViewModel by viewModels(ownerProducer = { requireActivity() })

    private lateinit var mapView: MapView
    private var mapObjectsCollection: MapObjectCollection? = null

    // Важно: хранить listner как поле, чтобы GC не удалил ссылку
    private var inputListener: InputListener? = null

    // todo Координаты Омска
    private val OMSK = Point(54.9893, 73.3682)

    override fun onAttach(context: Context) {
        super.onAttach(context)
        // MapKitFactory.setApiKey(...) должен быть вызван в Application.onCreate()
        // Здесь инициализируем MapKit (без сеттинга ключа)
        MapKitFactory.initialize(context.applicationContext)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMapBinding.inflate(inflater, container, false)
        mapView = binding.mapView
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        // создаём коллекцию объектов один раз
        mapObjectsCollection = mapView.map.mapObjects.addCollection()

        // Центрирование на Омск при старте
        mapView.map.move(
            CameraPosition(OMSK, 12.0f, 0.0f, 0.0f),
            Animation(Animation.Type.SMOOTH, 0F),
            null
        )

        // Безопасная подписка на поток: повторять при STARTED
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.placesFlow.collect { places ->
                    renderPlaces(places)
                }
            }
        }

        // Создаём InputListener и сохраняем его в поле
        inputListener = object : InputListener {
            override fun onMapTap(map: Map, point: Point) {
                // короткий тап - можно использовать в будущем
            }

            override fun onMapLongTap(map: Map, point: Point) {
                // Долгое нажатие: показываем диалог добавления
                showAddPlaceDialog(point.latitude, point.longitude)
            }
        }

        // Регистрируем слушатель на карте
        inputListener?.let { mapView.map.addInputListener(it) }

        // Кнопка центрирования
        binding.fabCenterOmsk.setOnClickListener {
            mapView.map.move(
                CameraPosition(OMSK, 12.0f, 0.0f, 0.0f),
                Animation(Animation.Type.SMOOTH, 0F),
                null
            )
        }
    }

    private fun renderPlaces(places: List<Place>) {
        val coll = mapObjectsCollection ?: return
        coll.clear()

        // Иконка из ресурсов (используем fromResource — самый простой путь)
        // Если иконка не найдена, MapKit вернёт дефолтную точку.
        val iconProvider = ImageProvider.fromResource(requireContext(), R.drawable.marker_custom)

        places.forEach { place ->
            val mark = coll.addPlacemark(Point(place.latitude, place.longitude))
            mark.userData = place

            mark.setIcon(iconProvider)

            mark.setIconStyle(
                IconStyle().apply {
                    anchor = PointF(0.5f, 1.0f)  // привязка: низ иконки указывает на точку
                    scale = 0.25f                // увеличь до 1.5–2.0 если нужно крупнее
                }
            )

            mark.addTapListener { mapObject, _ ->
                val data = mapObject.userData
                if (data is Place) {
                    PlaceBottomSheet.newInstance(data.id)
                        .show(parentFragmentManager, "place_info")
                    true
                } else false
            }
        }
    }

    private fun addTemporaryMarker(lat: Double, lon: Double) {
        val coll = mapObjectsCollection ?: return

        // Вариант 1: простая установка из ресурса
        val mark = coll.addPlacemark(Point(lat, lon))
        mark.setIcon(ImageProvider.fromResource(requireContext(), R.drawable.marker_custom))
        mark.setIconStyle(
            IconStyle().apply {
                anchor = PointF(0.5f, 1.0f)
                scale = 0.25f
            }
        )
    }


    private fun showAddPlaceDialog(lat: Double, lon: Double) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_add_place, null)
        val etName =
            dialogView.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.etPlaceName)
        val etDesc =
            dialogView.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.etPlaceDesc)

        AlertDialog.Builder(requireContext())
            .setTitle("Добавить метку")
            .setView(dialogView)
            .setNegativeButton("Отмена", null)
            .setPositiveButton("Сохранить") { _, _ ->
                val name = etName.text?.toString()?.ifBlank { "Без имени" } ?: "Без имени"
                val desc = etDesc.text?.toString()?.ifBlank { null }
                val place = Place(name = name, description = desc, latitude = lat, longitude = lon)

                // Сначала добавим временный маркер для мгновенной обратной связи
                addTemporaryMarker(lat, lon)

                // Сохраняем в БД (Room): PlaceFlow обновит рендер (и удалит временный маркер при перерисовке)
                viewModel.insertPlace(place)

                // Можно центрировать камеру на новую метку
                mapView.map.move(
                    CameraPosition(Point(lat, lon), 14.0f, 0.0f, 0.0f),
                    Animation(Animation.Type.SMOOTH, 300F),
                    null
                )
            }
            .show()
    }

    override fun onStart() {
        super.onStart()
        mapView.onStart()
        MapKitFactory.getInstance().onStart()
    }

    override fun onStop() {
        mapView.onStop()
        MapKitFactory.getInstance().onStop()
        super.onStop()
    }

    override fun onDestroyView() {
        // Снимаем слушатель (чтобы не оставлять ссылку)
        inputListener?.let { mapView.map.removeInputListener(it) }
        inputListener = null

        _binding = null
        super.onDestroyView()
    }
}
