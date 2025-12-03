package com.cas_harry.registrocriminal.control

import android.app.Dialog
import android.app.TimePickerDialog
import android.os.Bundle
import androidx.core.os.bundleOf
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.setFragmentResult
import java.util.Calendar
import java.util.Date
import java.util.GregorianCalendar

class TimePickerFragment: DialogFragment() {
    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        // Get the initial time from arguments, or use current time as default
        val fechaEnMilis = arguments?.getLong(ARG_FECHA, System.currentTimeMillis()) ?: System.currentTimeMillis()

        val calendario = Calendar.getInstance()
        calendario.timeInMillis = fechaEnMilis
        val horaInicial = calendario.get(Calendar.HOUR_OF_DAY)
        val minutoInicial = calendario.get(Calendar.MINUTE)

        // Create listener to handle time selection
        val listener = TimePickerDialog.OnTimeSetListener { _, hora, minuto ->
            // Get the current date components from the crime
            calendario.timeInMillis = fechaEnMilis
            val anio = calendario.get(Calendar.YEAR)
            val mes = calendario.get(Calendar.MONTH)
            val dia = calendario.get(Calendar.DAY_OF_MONTH)

            // Create a new date with the selected time
            val fechaResultado = GregorianCalendar(anio, mes, dia, hora, minuto).time

            // Pass the result back to the parent fragment
            setFragmentResult(
                REQUEST_KEY_HORA,
                bundleOf(BUNDLE_KEY_HORA to fechaResultado)
            )
        }

        return TimePickerDialog(
            requireContext(),
            listener,
            horaInicial,
            minutoInicial,
            false // Use 12-hour format (set to true for 24-hour format)
        )
    }

    companion object {
        const val REQUEST_KEY_HORA = "REQUEST_KEY_HORA"
        const val BUNDLE_KEY_HORA = "BUNDLE_KEY_HORA"
        private const val ARG_FECHA = "fecha"

        fun nuevaInstancia(fecha: Date): TimePickerFragment {
            return TimePickerFragment().apply {
                arguments = bundleOf(ARG_FECHA to fecha.time)
            }
        }
    }
}
