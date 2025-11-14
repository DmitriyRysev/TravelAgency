package com.example.travelagency.ui.dialog

import android.app.AlertDialog
import android.app.Dialog
import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.DialogFragment
import com.example.travelagency.R
import com.example.travelagency.ui.edit.EditAgencyActivity

class ActionDialogFragment : DialogFragment() {
    //  todo Диалоговое окно для выбора действий
    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val agencyId = arguments?.getLong("AGENCY_ID") ?: 0

        return AlertDialog.Builder(requireContext())
            .setTitle("Выберите действие")
            .setItems(R.array.agency_actions) { _, which ->  // Массив действий
                when (which) {
                    0 -> viewAgency(agencyId)     // Просмотр
                    1 -> deleteAgency(agencyId)  // Удаление
                    2 -> editAgency(agencyId)   // Обновление
                }
            }
            .setNegativeButton("Отмена") { dialog, _ ->
                dialog.dismiss()
            }
            .create()
    }

    private fun viewAgency(agencyId: Long) {
        println("👀 DIALOG: View agency clicked for ID: $agencyId")
        (targetFragment as? OnAgencyActionListener)?.onViewAgency(agencyId)
        dismiss()
    }

    // todo Обработка нажатий в диалоговом окне
    private fun deleteAgency(agencyId: Long) {
        println("🗑️ DIALOG: Delete agency clicked for ID: $agencyId")

        AlertDialog.Builder(requireContext())  // Диалог подтверждения
            .setTitle("Удаление")
            .setMessage("Вы уверены, что хотите удалить это турагентство?")
            .setPositiveButton("Удалить") { _, _ ->
                (targetFragment as? OnAgencyActionListener)?.onDeleteAgency(agencyId)
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    private fun editAgency(agencyId: Long) {
        println("✏️ DIALOG: Edit agency clicked for ID: $agencyId")
        val intent = Intent(requireContext(), EditAgencyActivity::class.java).apply {
            putExtra("AGENCY_ID", agencyId)
        }
        startActivity(intent)
        dismiss()
    }

    interface OnAgencyActionListener {
        // Интерфейс для коммуникации
        fun onViewAgency(agencyId: Long)
        fun onDeleteAgency(agencyId: Long)
    }

    companion object {
        fun newInstance(agencyId: Long): ActionDialogFragment {
            val args = Bundle().apply {
                putLong("AGENCY_ID", agencyId)
            }
            return ActionDialogFragment().apply {
                arguments = args
            }
        }
    }
}