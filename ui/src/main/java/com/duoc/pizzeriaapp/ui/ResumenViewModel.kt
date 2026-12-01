package com.duoc.pizzeriaapp.ui

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.duoc.pizzeriaapp.modelo.Cliente
import com.duoc.pizzeriaapp.modelo.ItemPedido
import com.duoc.pizzeriaapp.modelo.Producto
import com.duoc.pizzeriaapp.servicio.DatosDemo
import com.duoc.pizzeriaapp.servicio.Pizzeria
import com.duoc.pizzeriaapp.servicio.leerResumen
import com.duoc.pizzeriaapp.utils.RANGO_CANTIDAD_PERMITIDA
import com.duoc.pizzeriaapp.utils.normalizarTelefono
import com.duoc.pizzeriaapp.utils.validarCorreo
import com.duoc.pizzeriaapp.utils.validarTextoObligatorio
import kotlinx.coroutines.launch

// ViewModel del resumen: lee desde la fuente única (DatosDemo), no recrea datos.
class ResumenViewModel : ViewModel() {

    private val pizzeria: Pizzeria = DatosDemo.instancia

    private val _totalClientes = MutableLiveData(0)
    private val _totalPedidos = MutableLiveData(0)
    private val _nombreUltimoCliente = MutableLiveData("Sin clientes")
    private val _mensaje = MutableLiveData<String?>(null)

    // Errores por campo del formulario de cliente (null = campo válido).
    private val _errorNombre = MutableLiveData<String?>(null)
    private val _errorContacto = MutableLiveData<String?>(null)
    private val _errorCorreo = MutableLiveData<String?>(null)
    private val _errorZona = MutableLiveData<String?>(null)

    // Carrito del pedido en construcción (sobrevive a la rotación).
    private val _carrito = MutableLiveData<List<ItemPedido>>(emptyList())

    // Lista de clientes y cliente elegido para el pedido en curso.
    private val _clientes = MutableLiveData<List<Cliente>>(emptyList())
    private val _clienteSeleccionado = MutableLiveData<Cliente?>(null)

    val totalClientes: LiveData<Int> = _totalClientes
    val totalPedidos: LiveData<Int> = _totalPedidos
    val nombreUltimoCliente: LiveData<String> = _nombreUltimoCliente
    val mensaje: LiveData<String?> = _mensaje
    val errorNombre: LiveData<String?> = _errorNombre
    val errorContacto: LiveData<String?> = _errorContacto
    val errorCorreo: LiveData<String?> = _errorCorreo
    val errorZona: LiveData<String?> = _errorZona
    val carrito: LiveData<List<ItemPedido>> = _carrito
    val clientes: LiveData<List<Cliente>> = _clientes
    val clienteSeleccionado: LiveData<Cliente?> = _clienteSeleccionado

    init {
        // Carga inicial de clientes; por defecto queda elegido el último registrado.
        val clientesIniciales = pizzeria.listarClientes()
        _clientes.value = clientesIniciales
        _clienteSeleccionado.value = clientesIniciales.lastOrNull()
        actualizar()
    }

    // Relee la Pizzeria en segundo plano y publica el resumen.
    fun actualizar() {
        viewModelScope.launch {
            val resumen = leerResumen()
            _totalClientes.postValue(resumen.totalClientes)
            _totalPedidos.postValue(resumen.totalPedidos)
            _nombreUltimoCliente.postValue(resumen.ultimoCliente)

            // Refresca la lista de clientes y mantiene una selección válida.
            val clientesActuales = pizzeria.listarClientes()
            _clientes.postValue(clientesActuales)
            val seleccionado = _clienteSeleccionado.value
            if (seleccionado == null || clientesActuales.none { it == seleccionado }) {
                _clienteSeleccionado.postValue(clientesActuales.lastOrNull())
            }
        }
    }

    // Elige el cliente que hará el pedido.
    fun seleccionarCliente(cliente: Cliente) {
        _clienteSeleccionado.value = cliente
    }

    // Valida cada campo por separado y solo registra cuando todo es válido.
    // Devuelve true cuando el cliente se registra (la UI limpia el formulario).
    fun registrarCliente(nombre: String, contacto: String, correo: String, zona: String): Boolean {
        val nombreValido = validarTextoObligatorio(nombre)
        val telefonoValido = normalizarTelefono(contacto)
        val correoValido = validarCorreo(correo)
        val zonaValida = validarTextoObligatorio(zona)

        _errorNombre.value = if (nombreValido == null) "El nombre es obligatorio." else null
        _errorContacto.value = if (telefonoValido == null) "Teléfono no válido (ej: +56 9 5555 1111)." else null
        _errorCorreo.value = if (correoValido == null) "Correo no válido." else null
        _errorZona.value = if (zonaValida == null) "Selecciona una zona." else null

        if (nombreValido == null || telefonoValido == null || correoValido == null || zonaValida == null) {
            return false
        }

        val cliente = Cliente(nombreValido, telefonoValido, correoValido, zonaValida)
        pizzeria.registrarCliente(cliente)
        _mensaje.value = "Cliente registrado: ${cliente.nombre}"
        actualizar()
        return true
    }

    // Agrega un producto al carrito; si ya existe, suma una unidad.
    fun agregarAlCarrito(producto: Producto) {
        val actuales = _carrito.value.orEmpty()
        val yaExiste = actuales.any { it.producto == producto }
        _carrito.value = if (yaExiste) {
            actuales.map {
                if (it.producto == producto) it.copy(cantidad = incrementada(it.cantidad)) else it
            }
        } else {
            actuales + ItemPedido(producto, RANGO_CANTIDAD_PERMITIDA.first)
        }
    }

    fun incrementar(producto: Producto) {
        _carrito.value = _carrito.value.orEmpty().map {
            if (it.producto == producto) it.copy(cantidad = incrementada(it.cantidad)) else it
        }
    }

    // Si la cantidad es 1, el producto se quita de la lista.
    fun decrementar(producto: Producto) {
        _carrito.value = _carrito.value.orEmpty().mapNotNull {
            when {
                it.producto != producto -> it
                it.cantidad > RANGO_CANTIDAD_PERMITIDA.first -> it.copy(cantidad = it.cantidad - 1)
                else -> null
            }
        }
    }

    // Edición directa de la cantidad: parsea y ajusta al rango permitido.
    fun actualizarCantidad(producto: Producto, texto: String) {
        val numero = texto.trim().toIntOrNull() ?: return
        val cantidad = numero.coerceIn(RANGO_CANTIDAD_PERMITIDA.first, RANGO_CANTIDAD_PERMITIDA.last)
        _carrito.value = _carrito.value.orEmpty().map {
            if (it.producto == producto) it.copy(cantidad = cantidad) else it
        }
    }

    // Registra todos los ítems del carrito como un único pedido del cliente elegido.
    fun registrarPedidoActual() {
        val cliente = _clienteSeleccionado.value ?: pizzeria.listarClientes().lastOrNull()
        if (cliente == null) {
            _mensaje.value = "Primero registra un cliente."
            return
        }
        val items = _carrito.value.orEmpty()
        if (items.isEmpty()) {
            _mensaje.value = "Agrega al menos un producto al pedido."
            return
        }

        viewModelScope.launch {
            val pedido = pizzeria.registrarPedido(cliente, items, "Pedido desde la app")
            if (pedido == null) {
                _mensaje.postValue("No se pudo registrar el pedido: inventario insuficiente.")
            } else {
                _carrito.postValue(emptyList())
                _mensaje.postValue("Pedido #${pedido.id} registrado para ${cliente.nombre}.")
                actualizar()
            }
        }
    }

    private fun incrementada(cantidad: Int): Int =
        (cantidad + 1).coerceAtMost(RANGO_CANTIDAD_PERMITIDA.last)
}
