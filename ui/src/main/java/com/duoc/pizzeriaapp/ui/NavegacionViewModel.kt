package com.duoc.pizzeriaapp.ui

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// Estado de navegación entre pantallas y carga simulada con corrutina.
// Usa LiveData para mantener el mismo patrón que ResumenViewModel (semana 5).
class NavegacionViewModel : ViewModel() {

    private val _pantallaActual = MutableLiveData(Pantalla.Resumen)
    val pantallaActual: LiveData<Pantalla> = _pantallaActual

    // Empieza en true para mostrar el progreso y el fade in del Resumen por primera vez.
    private val _isLoading = MutableLiveData(true)
    val isLoading: LiveData<Boolean> = _isLoading

    // Destino que se está cargando; de él sale el mensaje contextual del progreso.
    private val _pantallaEnCarga = MutableLiveData(Pantalla.Resumen)
    val pantallaEnCarga: LiveData<Pantalla> = _pantallaEnCarga

    private var trabajoCarga: Job? = null

    init {
        // Primera carga: progreso breve y luego Resumen con fade in.
        cargar(Pantalla.Resumen)
    }

    // Cambia de pantalla solo si el destino es distinto al actual (evita recargas inútiles).
    fun navegar(destino: Pantalla) {
        if (destino == _pantallaActual.value) {
            return
        }
        cargar(destino)
    }

    private fun cargar(destino: Pantalla) {
        // Cancela una carga anterior si el usuario elige otra pantalla a mitad de camino.
        trabajoCarga?.cancel()
        trabajoCarga = viewModelScope.launch {
            _pantallaEnCarga.value = destino
            _isLoading.value = true
            delay(400)
            _pantallaActual.value = destino
            _isLoading.value = false
        }
    }
}
