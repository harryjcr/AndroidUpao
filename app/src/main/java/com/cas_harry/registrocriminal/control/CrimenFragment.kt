package com.cas_harry.registrocriminal.control

import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import android.net.Uri
import android.os.Bundle
import android.provider.ContactsContract
import android.text.format.DateFormat
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.view.MenuProvider
import androidx.core.widget.doOnTextChanged
import androidx.fragment.app.setFragmentResultListener
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.cas_harry.registrocriminal.R
import com.cas_harry.registrocriminal.databinding.FragmentCrimenBinding
import com.cas_harry.registrocriminal.data.modelo.Crimen
import com.cas_harry.registrocriminal.ui.ListaCrimenesViewModel
import kotlinx.coroutines.launch
import java.util.Date
import java.util.UUID
import java.text.DateFormat as JavaDateFormat

private const val FORMATO_FECHA="EEE, MMM, dd"
class CrimenFragment : Fragment() {

    private val args: CrimenFragmentArgs by navArgs()
    private val listaCrimenesViewModel: ListaCrimenesViewModel by viewModels()
    private lateinit var crimen: Crimen
    private var _binding: FragmentCrimenBinding? = null

    private val binding
        get() = checkNotNull(_binding) {
            "Binding is null"
        }

    private val selectorSospechoso = registerForActivityResult(
        ActivityResultContracts.PickContact()
    ) { uri: Uri? ->
        uri?.let { obtenerContactoSeleccionado(it) }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Inicializar con un crimen vacío - será cargado en onViewCreated
        crimen = Crimen(id = UUID.randomUUID(), titulo = "", fecha = Date(), resuelto = false, sospechoso = "", numeroSospechoso = "")
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding= FragmentCrimenBinding.inflate(layoutInflater,container,false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Add menu to toolbar
        requireActivity().addMenuProvider(object : MenuProvider {
            override fun onCreateMenu(menu: Menu, menuInflater: MenuInflater) {
                menuInflater.inflate(R.menu.fragment_crimen, menu)
            }

            override fun onMenuItemSelected(menuItem: MenuItem): Boolean {
                return when (menuItem.itemId) {
                    R.id.eliminar_crimen -> {
                        eliminarCrimen()
                        true
                    }
                    else -> false
                }
            }
        }, viewLifecycleOwner, Lifecycle.State.RESUMED)

        // Set up fragment result listener to receive selected date from DatePickerFragment
        setFragmentResultListener(DatePickerFragment.REQUEST_KEY_FECHA) { _, bundle ->
            val nuevaFecha = bundle.getSerializable(DatePickerFragment.BUNDLE_KEY_FECHA) as Date
            crimen = crimen.copy(fecha = nuevaFecha)
            viewLifecycleOwner.lifecycleScope.launch {
                listaCrimenesViewModel.actualizarCrimen(crimen)
                actualizarUI()
            }
        }

        // Set up fragment result listener to receive selected time from TimePickerFragment
        setFragmentResultListener(TimePickerFragment.REQUEST_KEY_HORA) { _, bundle ->
            val nuevaFecha = bundle.getSerializable(TimePickerFragment.BUNDLE_KEY_HORA) as Date
            crimen = crimen.copy(fecha = nuevaFecha)
            viewLifecycleOwner.lifecycleScope.launch {
                listaCrimenesViewModel.actualizarCrimen(crimen)
                actualizarUI()
            }
        }

        // Set up back press callback to validate crime title
        val callback = object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (crimen.titulo.isBlank()) {
                    // Show toast message and prevent navigation
                    Toast.makeText(
                        requireContext(),
                        "El título del crimen no puede estar vacío",
                        Toast.LENGTH_SHORT
                    ).show()
                } else {
                    // Allow navigation back
                    isEnabled = false
                    // Normal system function
                    requireActivity().onBackPressedDispatcher.onBackPressed()
                }
            }
        }
        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, callback)

        // Load crime from database using the ID from navigation args
        viewLifecycleOwner.lifecycleScope.launch {
            val crimenId = UUID.fromString(args.crimenId)
            crimen = listaCrimenesViewModel.getCrimen(crimenId)

            // Update UI with loaded crime details
            actualizarUI()
        }

        // Set up listeners for field changes to update database
        binding.apply {
            txtTituloCrimen.doOnTextChanged { texto, _, _, _ ->
                crimen = crimen.copy(titulo = texto.toString())
                viewLifecycleOwner.lifecycleScope.launch {
                    listaCrimenesViewModel.actualizarCrimen(crimen)
                }
            }

            chkCrimenResuelto.setOnCheckedChangeListener { _, seleccionado ->
                crimen = crimen.copy(resuelto = seleccionado)
                viewLifecycleOwner.lifecycleScope.launch {
                    listaCrimenesViewModel.actualizarCrimen(crimen)
                }
            }

            // Set up date button click listener to show date picker
            btnFechaCrimen.setOnClickListener {
                mostrarCalendario()
            }

            // Set up time button click listener to show time picker
            btnHoraCrimen.setOnClickListener {
                mostrarReloj()
            }

            // Set up send report button click listener
            btnReporte.setOnClickListener {
                val intentReport = Intent(Intent.ACTION_SEND).apply {
                    type="text/plain"
                    putExtra(Intent.EXTRA_TEXT, getReporteCrimen(crimen))
                    putExtra(Intent.EXTRA_SUBJECT, getString(R.string.reporte_asunto))
                }
                val intentSelector = Intent.createChooser(intentReport, getString(R.string.enviar_reporte))
                startActivity(intentSelector)
            }

            btnSospechoso.setOnClickListener {
                val intentSelector = Intent(Intent.ACTION_PICK, ContactsContract.Contacts.CONTENT_URI)
                if (puedeResolveIntent(intentSelector)) {
                    selectorSospechoso.launch(null)
                } else {
                    btnSospechoso.isEnabled = false
                }
            }

            // Configurar click listener del botón para llamar al sospechoso
            btnLlamarSospechoso.setOnClickListener {
                llamarSospechoso()
            }

            // Ocultar botón de registro en modo de vista de detalle
            btnRegistrarCrimen.visibility = View.GONE
        }
    }

    /**
     * Actualiza la interfaz de usuario con los datos del crimen actual
     */
    private fun actualizarUI() {
        binding.apply {
            // Actualizar campos de texto y fecha
            txtTituloCrimen.setText(crimen.titulo)
            btnFechaCrimen.text = JavaDateFormat.getDateInstance(JavaDateFormat.FULL).format(crimen.fecha)
            btnFechaCrimen.isEnabled = true
            btnHoraCrimen.text = JavaDateFormat.getTimeInstance(JavaDateFormat.SHORT).format(crimen.fecha)
            btnHoraCrimen.isEnabled = true
            chkCrimenResuelto.isChecked = crimen.resuelto

            // Actualizar botón de sospechoso con el nombre o el texto por defecto
            btnSospechoso.text = crimen.sospechoso.ifBlank {
                getString(R.string.btn_sospechoso)
            }

            // Mostrar/ocultar botón de llamada según si hay número de teléfono
            if (crimen.numeroSospechoso.isNotBlank()) {
                btnLlamarSospechoso.isEnabled = true
                btnLlamarSospechoso.text = getString(R.string.btn_llamar_sospechoso)
            } else {
                btnLlamarSospechoso.isEnabled = false
                btnLlamarSospechoso.text = getString(R.string.btn_llamar_sospechoso)
            }
        }
    }

    private fun mostrarCalendario() {
        findNavController().navigate(CrimenFragmentDirections.mostrarCalendario())
    }

    private fun mostrarReloj() {
        findNavController().navigate(CrimenFragmentDirections.mostrarReloj())
    }

    private fun eliminarCrimen() {
        viewLifecycleOwner.lifecycleScope.launch {
            // Delete the crime from the database
            listaCrimenesViewModel.eliminarCrimen(crimen)

            // Return to the previous screen
            findNavController().popBackStack()
        }
    }

    private fun getReporteCrimen(crimen:Crimen):String{
        val stringCrimenResuelto = if(crimen.resuelto) {
            getString(R.string.reporte_resuelto)
        } else{
            getString(R.string.reporte_no_resuelto)
        }
        val stringFecha = DateFormat.format(FORMATO_FECHA, crimen.fecha).toString()
        val textoSospechoso = if (crimen.sospechoso.isBlank()) {
            getString(R.string.reporte_sin_sospechoso)
        } else {
            getString(R.string.reporte_con_sospechoso, crimen.sospechoso)
        }
        return getString(
            R.string.reporte_Crimen,
            crimen.titulo, stringFecha, stringCrimenResuelto, textoSospechoso
        )
    }

    /**
     * Obtiene el contacto seleccionado de la lista de contactos
     * Extrae el nombre y el número de teléfono del sospechoso
     */
    private fun obtenerContactoSeleccionado(UriContacto: Uri) {
        // Primero, obtener el nombre del contacto y su ID
        val campoConsulta = arrayOf(
            ContactsContract.Contacts.DISPLAY_NAME,
            ContactsContract.Contacts._ID
        )
        val cursorConsulta = requireActivity().contentResolver.query(
            UriContacto, campoConsulta, null, null, null
        )
        cursorConsulta?.use { cursor ->
            if (cursor.moveToFirst()) {
                // Obtener el nombre del sospechoso
                val culpable = cursor.getString(0)
                // Obtener el ID del contacto para buscar el número de teléfono
                val contactId = cursor.getString(1)

                // Ahora consultar el número de teléfono usando el ID del contacto
                val numeroTelefono = obtenerNumeroTelefono(contactId)

                // Actualizar el crimen con el nombre y número del sospechoso
                crimen = crimen.copy(
                    sospechoso = culpable,
                    numeroSospechoso = numeroTelefono
                )
                viewLifecycleOwner.lifecycleScope.launch {
                    listaCrimenesViewModel.actualizarCrimen(crimen)
                    actualizarUI()
                }
            }
        }
    }

    /**
     * Consulta el número de teléfono de un contacto usando su ID
     * Utiliza la tabla ContactsContract.CommonDataKinds.Phone
     */
    private fun obtenerNumeroTelefono(contactId: String): String {
        var numeroTelefono = ""

        // Definir las columnas que queremos obtener
        val projection = arrayOf(ContactsContract.CommonDataKinds.Phone.NUMBER)

        // Definir el filtro para buscar por ID de contacto
        val seleccion = "${ContactsContract.CommonDataKinds.Phone.CONTACT_ID} = ?"
        val seleccionArgs = arrayOf(contactId)

        // Realizar la consulta a la tabla de números de teléfono
        val cursor = requireActivity().contentResolver.query(
            ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
            projection,
            seleccion,
            seleccionArgs,
            null
        )

        cursor?.use {
            // Si encontramos al menos un número, usar el primero
            if (it.moveToFirst()) {
                numeroTelefono = it.getString(0)
            }
        }

        return numeroTelefono
    }

    /**
     * Inicia una llamada telefónica al sospechoso
     * Usa ACTION_DIAL para abrir el marcador con el número precargado
     * No requiere permisos adicionales (ACTION_CALL sí lo requeriría)
     */
    private fun llamarSospechoso() {
        // Verificar que hay un número de teléfono disponible
        if (crimen.numeroSospechoso.isNotBlank()) {
            // Crear el URI con el número de teléfono
            val numeroUri = Uri.parse("tel:${crimen.numeroSospechoso}")

            // Crear intent con ACTION_DIAL (abre el marcador, no llama directamente)
            val intentLlamar = Intent(Intent.ACTION_DIAL, numeroUri)

            // Verificar que hay una app que pueda manejar el intent
            if (puedeResolveIntent(intentLlamar)) {
                startActivity(intentLlamar)
            } else {
                Toast.makeText(
                    requireContext(),
                    "No hay aplicación de teléfono disponible",
                    Toast.LENGTH_SHORT
                ).show()
            }
        } else {
            // Mostrar mensaje si no hay número de teléfono
            Toast.makeText(
                requireContext(),
                "No hay número de teléfono para este sospechoso",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    /**
     * Verifica si hay una aplicación que pueda resolver el intent
     */
    private fun puedeResolveIntent(intent: Intent) :Boolean {
        val packageManager: PackageManager = requireActivity().packageManager
        val resolveActivity: ResolveInfo? =
            packageManager.resolveActivity(
                intent,
                PackageManager.MATCH_DEFAULT_ONLY
            )
        return resolveActivity != null
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding=null
    }
}