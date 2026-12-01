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

    // Mensaje de resultado de la accion marcar enviado (exito o rechazo).
    private val _mensaje = MutableLiveData<String?>(null)
    val mensaje: LiveData<String?> = _mensaje

    init {
        actualizar()
    }

    // Marca el pedido como enviado y recarga la lista solo si la transicion fue valida.
    fun marcarEnviado(pedido: Pedido) {
        if (pizzeria.marcarEnviado(pedido)) {
            _mensaje.value = "Pedido #${pedido.id} marcado como enviado."
            actualizar()
        } else {
            _mensaje.value = "No se puede marcar como enviado el pedido #${pedido.id}."
        }
    }

    // Limpia el mensaje de la visita anterior y refresca la lista.
    fun alEntrar() {
        _mensaje.value = null
        actualizar()
    }

    // Relee la fuente unica; se llama tambien al entrar a la pantalla para
    // reflejar los pedidos registrados desde Resumen.
    fun actualizar() {
        // Los enviados quedan al final porque ya no son prioridad.
        _pedidos.value = pizzeria.listarPedidos()
            .sortedBy { if (it.estado == EstadoPedido.ENVIADO) 1 else 0 }
    }
}
