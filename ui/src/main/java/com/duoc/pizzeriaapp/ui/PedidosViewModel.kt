package com.duoc.pizzeriaapp.ui

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.duoc.pizzeriaapp.modelo.EstadoPedido
import com.duoc.pizzeriaapp.modelo.Pedido
import com.duoc.pizzeriaapp.servicio.DatosDemo
import com.duoc.pizzeriaapp.servicio.Pizzeria

// Pedidos para la pantalla: activos primero y enviados al final (historial).
class PedidosViewModel : ViewModel() {

    private val pizzeria: Pizzeria = DatosDemo.instancia

    private val _pedidos = MutableLiveData<List<Pedido>>(emptyList())
    val pedidos: LiveData<List<Pedido>> = _pedidos

    init {
        actualizar()
    }

    // Marca el pedido como enviado y recarga la lista ordenada.
    fun marcarEnviado(pedido: Pedido) {
        pizzeria.marcarEnviado(pedido)
        actualizar()
    }

    private fun actualizar() {
        // Los enviados quedan al final porque ya no son prioridad.
        _pedidos.value = pizzeria.listarPedidos()
            .sortedBy { if (it.estado == EstadoPedido.ENVIADO) 1 else 0 }
    }
}
