package com.cas_harry.registrocriminal.control

import android.os.Bundle
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import androidx.core.view.MenuProvider
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import kotlinx.coroutines.launch
import com.cas_harry.registrocriminal.R
import com.cas_harry.registrocriminal.ui.ListaCrimenesViewModel
import com.cas_harry.registrocriminal.ui.adapter.ListaCrimenAdapter
import com.cas_harry.registrocriminal.databinding.FragmentListaCrimenesBinding
import androidx.recyclerview.widget.LinearLayoutManager
import com.cas_harry.registrocriminal.data.modelo.Crimen
import java.util.Date
import java.util.UUID

class ListaCrimenesFragment : Fragment() {

    private val listaCrimenesViewModel: ListaCrimenesViewModel by viewModels()
    private var _binding: FragmentListaCrimenesBinding? = null
    private val binding
        get() = checkNotNull(_binding) { "Binding is null" }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentListaCrimenesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Add menu to toolbar
        requireActivity().addMenuProvider(object : MenuProvider {
            override fun onCreateMenu(menu: Menu, menuInflater: MenuInflater) {
                menuInflater.inflate(R.menu.fragment_lista_crimenes, menu)
            }

            override fun onMenuItemSelected(menuItem: MenuItem): Boolean {
                return when (menuItem.itemId) {
                    R.id.nuevo_crimen -> {
                        crearNuevoCrimen()
                        true
                    }
                    else -> false
                }
            }
        }, viewLifecycleOwner, Lifecycle.State.RESUMED)

        // Configurar RecyclerView con LayoutManager y Adapter
        val adapter = ListaCrimenAdapter(emptyList()) { crimenId ->
            // Navigate to detail fragment with crime ID
            val action = ListaCrimenesFragmentDirections
                .actionListaCrimenesFragmentToCrimenFragment(crimenId.toString())
            findNavController().navigate(action)
        }
        binding.crimenRecyclerView.layoutManager = LinearLayoutManager(context)
        binding.crimenRecyclerView.adapter = adapter

        // TEMPORARY: Clear all crimes from database - REMOVE THIS AFTER TESTING
        /*viewLifecycleOwner.lifecycleScope.launch {
            listaCrimenesViewModel.deleteAllCrimenes()
        }*/

        // Crimen de prueba para pruebas iniciales
        /*viewLifecycleOwner.lifecycleScope.launch {
            listaCrimenesViewModel.ingresarCrimen(
                Crimen(
                    UUID.randomUUID(),
                    titulo = "Impresora 2 dañada",
                    Date(),
                    resuelto = true
                )
            )
        }*/

        // Set up empty state button click listener
        binding.btnAgregarPrimerCrimen.setOnClickListener {
            crearNuevoCrimen()
        }

        // Observar los cambios en la lista de crímenes
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                listaCrimenesViewModel.crimenes.collect { crimenes ->
                    adapter.updateCrimenes(crimenes)
                    actualizarEstadoVacio(crimenes.isEmpty())
                }
            }
        }
    }

    private fun actualizarEstadoVacio(listaVacia: Boolean) {
        binding.apply {
            if (listaVacia) {
                // Show empty state, hide RecyclerView
                emptyStateLayout.visibility = View.VISIBLE
                crimenRecyclerView.visibility = View.GONE
            } else {
                // Show RecyclerView, hide empty state
                emptyStateLayout.visibility = View.GONE
                crimenRecyclerView.visibility = View.VISIBLE
            }
        }
    }

    private fun crearNuevoCrimen() {
        viewLifecycleOwner.lifecycleScope.launch {
            // Create a new crime with default values
            val nuevoCrimen = Crimen(
                id = UUID.randomUUID(),
                titulo = "",
                fecha = Date(),
                resuelto = false,
                sospechoso = ""
            )

            // Insert the new crime into the database
            listaCrimenesViewModel.ingresarCrimen(nuevoCrimen)

            // Navigate to the detail fragment to edit the new crime
            val action = ListaCrimenesFragmentDirections
                .actionListaCrimenesFragmentToCrimenFragment(nuevoCrimen.id.toString())
            findNavController().navigate(action)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}