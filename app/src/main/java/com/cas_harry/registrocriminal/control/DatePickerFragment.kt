package com.cas_harry.registrocriminal.control

import android.app.DatePickerDialog
import android.app.Dialog
import android.os.Bundle
import androidx.core.os.bundleOf
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.setFragmentResult
import java.util.Calendar
import java.util.GregorianCalendar

class DatePickerFragment: DialogFragment() {
    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        // Get the initial date from arguments, or use current date as default
        val fechaEnMilis = arguments?.getLong(ARG_FECHA, System.currentTimeMillis()) ?: System.currentTimeMillis()

        val calendario = Calendar.getInstance()
        calendario.timeInMillis = fechaEnMilis
        val anioInicial = calendario.get(Calendar.YEAR)
        val mesInicial = calendario.get(Calendar.MONTH)
        val diaInicial = calendario.get(Calendar.DAY_OF_MONTH)

        // Create listener to handle date selection
        val listener = DatePickerDialog.OnDateSetListener { _, anio, mes, dia ->
            // Create a new date with the selected values
            val fechaResultado = GregorianCalendar(anio, mes, dia).time

            // Pass the result back to the parent fragment
            setFragmentResult(
                REQUEST_KEY_FECHA,
                bundleOf(BUNDLE_KEY_FECHA to fechaResultado)
            )
        }

        val dialog = DatePickerDialog(
            requireContext(),
            listener,
            anioInicial,
            mesInicial,
            diaInicial
        )

        // Restrict date selection to prevent selecting dates after today
        dialog.datePicker.maxDate = System.currentTimeMillis()

        return dialog
    }

    companion object {
        const val REQUEST_KEY_FECHA = "REQUEST_KEY_FECHA"
        const val BUNDLE_KEY_FECHA = "BUNDLE_KEY_FECHA"
        private const val ARG_FECHA = "fecha"

        fun nuevaInstancia(fecha: java.util.Date): DatePickerFragment {
            return DatePickerFragment().apply {
                arguments = bundleOf(ARG_FECHA to fecha.time)
            }
        }
    }
}