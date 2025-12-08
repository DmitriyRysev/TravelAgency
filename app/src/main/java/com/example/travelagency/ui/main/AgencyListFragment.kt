package com.example.travelagency.ui.main

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.travelagency.adapter.CommentAdapter
import com.example.travelagency.adapter.TravelAgencyAdapter
import com.example.travelagency.data.database.AppDatabase
import com.example.travelagency.data.repository.CommentRepository
import com.example.travelagency.data.repository.TravelAgencyRepository
import com.example.travelagency.databinding.FragmentAgencyListBinding
import com.example.travelagency.ui.add.AddAgencyActivity
import com.example.travelagency.ui.dialog.ActionDialogFragment
import com.example.travelagency.ui.edit.EditAgencyActivity
import com.example.travelagency.viewmodel.CommentViewModel
import com.example.travelagency.viewmodel.CommentViewModelFactory
import com.example.travelagency.viewmodel.TravelAgencyViewModel
import com.example.travelagency.viewmodel.TravelAgencyViewModelFactory
import kotlinx.coroutines.launch
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.Lifecycle
import androidx.navigation.fragment.findNavController
import com.example.travelagency.R


class AgencyListFragment : Fragment(), ActionDialogFragment.OnAgencyActionListener {

    private var _binding: FragmentAgencyListBinding? = null
    private val binding get() = _binding!!

    private lateinit var agencyAdapter: TravelAgencyAdapter
    private lateinit var commentAdapter: CommentAdapter
    private lateinit var commentViewModel: CommentViewModel

    private val viewModel: TravelAgencyViewModel by viewModels {
        val database = AppDatabase.getInstance(requireContext())
        val repository = TravelAgencyRepository(database.travelAgencyDao())
        TravelAgencyViewModelFactory(repository)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAgencyListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentAgencyListBinding.bind(view)
        setupRecyclerView()
        setupCommentViewModel()
        setupObservers()
        setupClickListeners()
    }

    private fun setupRecyclerView() {
        agencyAdapter = TravelAgencyAdapter { agency ->
            // Показ диалога при долгом нажатии
            showActionDialog(agency.id)
        }

        commentAdapter = CommentAdapter()

        binding.recyclerViewAgencies.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = agencyAdapter
        }

        binding.recyclerViewComments.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = commentAdapter
        }
    }

    private fun setupCommentViewModel() {
        println("🔄 SETUP: Setting up CommentViewModel...")
        try {
            val database = AppDatabase.getInstance(requireContext())
            println("🔄 SETUP: Database instance obtained")

            val commentRepository = CommentRepository(database.commentDao())
            println("🔄 SETUP: CommentRepository created")

            commentViewModel = ViewModelProvider(this, CommentViewModelFactory(commentRepository))
                .get(CommentViewModel::class.java)
            println("✅ SETUP: CommentViewModel created successfully")
        } catch (e: Exception) {
            println("❌ SETUP: Error creating CommentViewModel: ${e.message}")
            e.printStackTrace()
        }
    }

    // todo Вывод данных в RecyclerView с использованием фрагментов
    private fun setupObservers() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {      // Безопасный сбор Flow
                viewModel.allAgencies.collect { agencies ->         // Подписка на данные из БД
                    println("🟢 AGENCIES: ${agencies.size} items")
                    agencyAdapter.submitList(agencies)       // Обновление RecyclerView
                    updateEmptyState()
                }
            }
        }

        // Observe comments
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                commentViewModel.allComments.collect { comments ->
                    println("🔵 COMMENTS: ${comments.size} items")
                    commentAdapter.submitList(comments)
                    updateCommentsVisibility(comments.isNotEmpty())
                }
            }
        }
    }

    private fun updateEmptyState() {
        val hasAgencies = agencyAdapter.itemCount > 0
        val hasComments = commentAdapter.itemCount > 0

        println("📊 EMPTY STATE: agencies=$hasAgencies, comments=$hasComments")

        if (!hasAgencies && !hasComments) {
            binding.tvEmptyList.visibility = View.VISIBLE
            binding.recyclerViewAgencies.visibility = View.GONE
            binding.recyclerViewComments.visibility = View.GONE
            binding.tvCommentsTitle.visibility = View.GONE
        } else {
            binding.tvEmptyList.visibility = View.GONE
            binding.recyclerViewAgencies.visibility = if (hasAgencies) View.VISIBLE else View.GONE
        }
    }

    private fun updateCommentsVisibility(hasComments: Boolean) {
        println("👀 COMMENTS VISIBILITY: $hasComments")
        binding.tvCommentsTitle.visibility = if (hasComments) View.VISIBLE else View.GONE
        binding.recyclerViewComments.visibility = if (hasComments) View.VISIBLE else View.GONE
        updateEmptyState() // Обновляем общее состояние
    }

    override fun onResume() {
        super.onResume()
        println("🔄 FRAGMENT: onResume - refreshing UI")

        // Принудительно обновляем адаптеры
        lifecycleScope.launch {
            // Перезапускаем сбор данных
            viewModel.allAgencies.collect { agencies ->
                agencyAdapter.submitList(agencies)
            }
        }

        lifecycleScope.launch {
            commentViewModel.allComments.collect { comments ->
                commentAdapter.submitList(comments)
            }
        }
    }

    private fun setupClickListeners() {
        binding.fabAddAgency.setOnClickListener {
            println("🟢 FAB: Add agency clicked")
            val intent = Intent(requireContext(), AddAgencyActivity::class.java)
            startActivity(intent)
        }

        binding.fabLoadComments.setOnClickListener {
            println("🟢 FAB: Load comments clicked")
            showLoadCommentsDialog()
        }

        binding.fabClearComments.setOnClickListener {
            println("🟢 FAB: Clear comments clicked")
            showClearCommentsDialog()
        }

        // НОВЫЙ: открыть карту (показывает все сохраненные метки Place)
        binding.fabOpenMap.setOnClickListener {
            println("🟢 FAB: Open Map clicked")
            // Переходим на MapFragment через NavController
            // Убедись, что в nav_graph.xml есть fragment с id = mapFragment
            findNavController().navigate(R.id.mapFragment)
        }
    }

    private fun showLoadCommentsDialog() {
        println("💬 DIALOG: Showing load comments dialog")
        AlertDialog.Builder(requireContext())
            .setTitle("Загрузить отзывы")
            .setMessage("Загрузить отзывы из интернета?")
            .setPositiveButton("Загрузить") { _, _ ->
                println("🟢 DIALOG: User confirmed loading comments")
                commentViewModel.loadCommentsFromNetwork()
            }
            .setNegativeButton("Отмена") { _, _ ->
                println("🔴 DIALOG: User cancelled")
            }
            .setOnCancelListener {
                println("🔴 DIALOG: Dialog cancelled")
            }
            .show()
    }

    private fun showClearCommentsDialog() {
        AlertDialog.Builder(requireContext())
            .setTitle("Очистить отзывы")
            .setMessage("Удалить все загруженные отзывы?")
            .setPositiveButton("Очистить") { _, _ ->
                println("🟢 DIALOG: User confirmed clearing comments")
                commentViewModel.clearAllComments()
            }
            .setNegativeButton("Отмена") { _, _ ->
                println("🔴 DIALOG: User cancelled clearing")
            }
            .show()
    }

    private fun showActionDialog(agencyId: Long) {
        val dialog = ActionDialogFragment.newInstance(agencyId)
        dialog.setTargetFragment(this, 0)
        dialog.show(parentFragmentManager, "ActionDialogFragment")
    }

    override fun onViewAgency(agencyId: Long) {
        lifecycleScope.launch {
            val agency = viewModel.getAgencyById(agencyId)
            agency?.let { showAgencyDetailsDialog(it) }
        }
    }

    // todo Удаление данных из БД
    override fun onDeleteAgency(agencyId: Long) {
        lifecycleScope.launch {                              // Асинхронная операция
            val agency = viewModel.getAgencyById(agencyId)  // Получение объекта по ID
            agency?.let {
                viewModel.deleteAgency(it)        // Удаление через ViewModel
            }
        }
    }

    private fun showAgencyDetailsDialog(agency: com.example.travelagency.data.entity.TravelAgency) {
        AlertDialog.Builder(requireContext())
            .setTitle("Детали турагентства")
            .setMessage(
                "Название: ${agency.name}\n\n" +
                        "Адрес: ${agency.address}\n\n" +
                        "Телефон: ${agency.phone}\n\n" +
                        "Email: ${agency.email}\n\n" +
                        "Специализация: ${agency.specialization}\n\n" +
                        "Рейтинг: ${agency.rating}/5"
            )
            .setPositiveButton("Закрыть") { dialog, _ -> dialog.dismiss() }
            .setNeutralButton("Редактировать") { dialog, _ ->
                val intent = Intent(requireContext(), EditAgencyActivity::class.java).apply {
                    putExtra("AGENCY_ID", agency.id)
                }
                startActivity(intent)
                dialog.dismiss()
            }
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}