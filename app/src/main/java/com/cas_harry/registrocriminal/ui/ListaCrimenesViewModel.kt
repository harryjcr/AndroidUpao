package com.cas_harry.registrocriminal.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import com.cas_harry.registrocriminal.data.modelo.Crimen
import com.cas_harry.registrocriminal.data.repositorio.CrimenRepository

class ListaCrimenesViewModel : ViewModel() {

    private val crimenRepository = CrimenRepository.get()

    private val _crimenes: MutableStateFlow<List<Crimen>> = MutableStateFlow(emptyList())
    val crimenes: StateFlow<List<Crimen>>
        get() = _crimenes.asStateFlow()

    init {
        viewModelScope.launch {
            crimenRepository.getCrimenes().collect {
                _crimenes.value = it
            }
        }
    }

    suspend fun getCrimen(id: java.util.UUID): Crimen {
        return crimenRepository.getCrimen(id)
    }

    suspend fun ingresarCrimen(crimen: Crimen) {
        crimenRepository.ingresarCrimen(crimen)
    }

    suspend fun actualizarCrimen(crimen: Crimen) {
        crimenRepository.actualizarCrimen(crimen)
    }

    suspend fun eliminarCrimen(crimen: Crimen) {
        crimenRepository.eliminarCrimen(crimen)
    }

    suspend fun deleteAllCrimenes() {
        crimenRepository.deleteAllCrimenes()
    }
}