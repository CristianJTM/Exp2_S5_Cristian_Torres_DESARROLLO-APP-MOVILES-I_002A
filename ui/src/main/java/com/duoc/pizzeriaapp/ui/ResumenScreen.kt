package com.duoc.pizzeriaapp.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.duoc.pizzeriaapp.modelo.Cliente
import com.duoc.pizzeriaapp.modelo.ItemPedido
import com.duoc.pizzeriaapp.modelo.Producto
import com.duoc.pizzeriaapp.servicio.DatosDemo
import com.duoc.pizzeriaapp.ui.theme.PizzeriaAppTheme
import com.duoc.pizzeriaapp.utils.RANGO_CANTIDAD_PERMITIDA
import com.duoc.pizzeriaapp.utils.formatearMonto

// Zonas fijas de reparto que usa el modelo Cliente (sin tocar :datos).
private val ZONAS: List<String> = listOf("Centro", "Norte", "Sur")

// Host de la app: barra superior con menú y navegación con fade entre pantallas.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResumenScreen(
    navegacionViewModel: NavegacionViewModel = viewModel(),
    resumenViewModel: ResumenViewModel = viewModel(),
    pedidosViewModel: PedidosViewModel = viewModel()
) {
    val pantallaActual by navegacionViewModel.pantallaActual.observeAsState(Pantalla.Resumen)
    val isLoading by navegacionViewModel.isLoading.observeAsState(true)
    val pantallaEnCarga by navegacionViewModel.pantallaEnCarga.observeAsState(Pantalla.Resumen)

    var menuAbierto by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text(if (isLoading) pantallaEnCarga.titulo else pantallaActual.titulo)
                },
                actions = {
                    Box {
                        IconButton(onClick = { menuAbierto = true }) {
                            Icon(
                                imageVector = Icons.Default.Menu,
                                contentDescription = "Abrir menú"
                            )
                        }
                        DropdownMenu(
                            expanded = menuAbierto,
                            onDismissRequest = { menuAbierto = false }
                        ) {
                            Pantalla.entries.forEach { pantalla ->
                                DropdownMenuItem(
                                    text = { Text(pantalla.titulo) },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = iconoDe(pantalla),
                                            contentDescription = null
                                        )
                                    },
                                    onClick = {
                                        menuAbierto = false
                                        navegacionViewModel.navegar(pantalla)
                                    }
                                )
                            }
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Contenido de la pantalla activa; se desvanece al iniciar la carga.
            AnimatedVisibility(
                visible = !isLoading,
                enter = fadeIn(tween(300)),
                exit = fadeOut(tween(300)),
                modifier = Modifier.fillMaxSize()
            ) {
                when (pantallaActual) {
                    Pantalla.Resumen -> PantallaResumen(resumenViewModel)
                    Pantalla.Clientes -> PantallaClientes()
                    Pantalla.Productos -> PantallaProductos()
                    Pantalla.Pedidos -> PantallaPedidos(pedidosViewModel = pedidosViewModel)
                }
            }

            // Progreso durante la transición: nunca convive con el contenido final.
            AnimatedVisibility(
                visible = isLoading,
                enter = fadeIn(tween(300)),
                exit = fadeOut(tween(300)),
                modifier = Modifier.fillMaxSize()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    CircularProgressIndicator()
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = pantallaEnCarga.mensajeCarga,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
        }
    }
}

// Ícono representativo de cada pantalla del menú.
private fun iconoDe(pantalla: Pantalla): ImageVector = when (pantalla) {
    Pantalla.Resumen -> Icons.Default.Home
    Pantalla.Clientes -> Icons.Default.Person
    Pantalla.Productos -> Icons.AutoMirrored.Filled.List
    Pantalla.Pedidos -> Icons.Default.ShoppingCart
}

// Contenido de Resumen: saludo + resumen + formularios de cliente y pedido.
@Composable
fun PantallaResumen(viewModel: ResumenViewModel) {
    val totalClientes by viewModel.totalClientes.observeAsState(0)
    val totalPedidos by viewModel.totalPedidos.observeAsState(0)
    val nombreUltimoCliente by viewModel.nombreUltimoCliente.observeAsState("Sin clientes")
    val mensaje by viewModel.mensaje.observeAsState()

    val errorNombre by viewModel.errorNombre.observeAsState()
    val errorContacto by viewModel.errorContacto.observeAsState()
    val errorCorreo by viewModel.errorCorreo.observeAsState()
    val errorZona by viewModel.errorZona.observeAsState()

    val carrito by viewModel.carrito.observeAsState(emptyList())
    val clientes by viewModel.clientes.observeAsState(emptyList())
    val clienteSeleccionado by viewModel.clienteSeleccionado.observeAsState()

    // Catálogo de solo lectura para el dropdown de productos.
    val productos = remember { DatosDemo.instancia.productos }

    var nombre by rememberSaveable { mutableStateOf("") }
    var contacto by rememberSaveable { mutableStateOf("") }
    var correo by rememberSaveable { mutableStateOf("") }
    var zona by rememberSaveable { mutableStateOf("") }
    var productoSeleccionado by rememberSaveable { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Greeting(name = "Android")

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Resumen", style = MaterialTheme.typography.titleLarge)
                Text("Clientes registrados: $totalClientes", style = MaterialTheme.typography.bodyLarge)
                Text("Pedidos realizados: $totalPedidos", style = MaterialTheme.typography.bodyLarge)
                Text("Último cliente: $nombreUltimoCliente", style = MaterialTheme.typography.bodyLarge)
            }
        }

        mensaje?.let { texto ->
            Text(
                text = texto,
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.bodyMedium
            )
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Registrar cliente", style = MaterialTheme.typography.titleMedium)

                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    label = { Text("Nombre") },
                    isError = errorNombre != null,
                    supportingText = if (errorNombre != null) ({ Text(errorNombre.orEmpty()) }) else null,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = contacto,
                    onValueChange = { contacto = it },
                    label = { Text("Teléfono (+56 9 5555 1111)") },
                    isError = errorContacto != null,
                    supportingText = if (errorContacto != null) ({ Text(errorContacto.orEmpty()) }) else null,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = correo,
                    onValueChange = { correo = it },
                    label = { Text("Correo") },
                    isError = errorCorreo != null,
                    supportingText = if (errorCorreo != null) ({ Text(errorCorreo.orEmpty()) }) else null,
                    modifier = Modifier.fillMaxWidth()
                )

                ZonaDropdown(
                    zona = zona,
                    error = errorZona,
                    onZonaSeleccionada = { zona = it }
                )

                Button(
                    onClick = {
                        val exito = viewModel.registrarCliente(nombre, contacto, correo, zona)
                        if (exito) {
                            nombre = ""
                            contacto = ""
                            correo = ""
                            zona = ""
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Registrar cliente")
                }
            }
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Registrar pedido", style = MaterialTheme.typography.titleMedium)

                if (clientes.isEmpty()) {
                    Text(
                        text = "Primero registra un cliente.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                SelectorCliente(
                    clientes = clientes,
                    seleccionado = clienteSeleccionado,
                    onClienteSeleccionado = { viewModel.seleccionarCliente(it) }
                )

                clienteSeleccionado?.let { cliente ->
                    Text(
                        text = "Pedido para: ${cliente.nombre} — ${cliente.zona}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                ProductoDropdown(
                    productos = productos,
                    seleccionado = productoSeleccionado,
                    onProductoSeleccionado = { productoSeleccionado = it }
                )

                val productoElegido = productos.firstOrNull { it.nombre == productoSeleccionado }
                Button(
                    onClick = { productoElegido?.let { viewModel.agregarAlCarrito(it) } },
                    enabled = productoElegido != null,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Agregar")
                }

                if (carrito.isEmpty()) {
                    Text(
                        text = "El pedido está vacío. Agrega productos.",
                        style = MaterialTheme.typography.bodySmall
                    )
                } else {
                    carrito.forEach { item ->
                        FilaCarrito(
                            item = item,
                            onIncrementar = { viewModel.incrementar(item.producto) },
                            onDecrementar = { viewModel.decrementar(item.producto) },
                            onCambiarCantidad = { texto ->
                                viewModel.actualizarCantidad(item.producto, texto)
                            }
                        )
                    }
                }

                Button(
                    onClick = { viewModel.registrarPedidoActual() },
                    enabled = carrito.isNotEmpty() && clienteSeleccionado != null,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Registrar pedido")
                }
            }
        }
    }
}

// Dropdown de zona con las 3 opciones fijas (Centro, Norte, Sur).
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ZonaDropdown(
    zona: String,
    error: String?,
    onZonaSeleccionada: (String) -> Unit
) {
    var expandido by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expandido,
        onExpandedChange = { expandido = it }
    ) {
        OutlinedTextField(
            value = zona,
            onValueChange = {},
            readOnly = true,
            label = { Text("Zona") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandido) },
            isError = error != null,
            supportingText = if (error != null) ({ Text(error) }) else null,
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
        )
        ExposedDropdownMenu(
            expanded = expandido,
            onDismissRequest = { expandido = false }
        ) {
            ZONAS.forEach { opcion ->
                DropdownMenuItem(
                    text = { Text(opcion) },
                    onClick = {
                        onZonaSeleccionada(opcion)
                        expandido = false
                    }
                )
            }
        }
    }
}

// Dropdown de producto con nombre y precio.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProductoDropdown(
    productos: List<Producto>,
    seleccionado: String,
    onProductoSeleccionado: (String) -> Unit
) {
    var expandido by remember { mutableStateOf(false) }
    val texto = productos.firstOrNull { it.nombre == seleccionado }
        ?.let { "${it.nombre} - \$${formatearMonto(it.precio)}" }
        .orEmpty()

    ExposedDropdownMenuBox(
        expanded = expandido,
        onExpandedChange = { expandido = it }
    ) {
        OutlinedTextField(
            value = texto,
            onValueChange = {},
            readOnly = true,
            label = { Text("Producto") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandido) },
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
        )
        ExposedDropdownMenu(
            expanded = expandido,
            onDismissRequest = { expandido = false }
        ) {
            productos.forEach { producto ->
                DropdownMenuItem(
                    text = { Text("${producto.nombre} - \$${formatearMonto(producto.precio)}") },
                    onClick = {
                        onProductoSeleccionado(producto.nombre)
                        expandido = false
                    }
                )
            }
        }
    }
}

// Selector de cliente: campo de solo lectura que abre una hoja con búsqueda.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SelectorCliente(
    clientes: List<Cliente>,
    seleccionado: Cliente?,
    onClienteSeleccionado: (Cliente) -> Unit
) {
    var mostrarHoja by remember { mutableStateOf(false) }
    var busqueda by rememberSaveable { mutableStateOf("") }
    val texto = seleccionado
        ?.let { "${it.nombre} — ${it.zona} (${it.correo})" }
        .orEmpty()

    Box {
        OutlinedTextField(
            value = texto,
            onValueChange = {},
            readOnly = true,
            label = { Text("Cliente") },
            trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(expanded = mostrarHoja)
            },
            modifier = Modifier.fillMaxWidth()
        )
        // Overlay transparente para abrir la hoja al tocar el campo.
        Box(
            modifier = Modifier
                .matchParentSize()
                .clickable {
                    busqueda = ""
                    mostrarHoja = true
                }
        )
    }

    if (mostrarHoja) {
        ModalBottomSheet(onDismissRequest = { mostrarHoja = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Seleccionar cliente", style = MaterialTheme.typography.titleMedium)
                OutlinedTextField(
                    value = busqueda,
                    onValueChange = { busqueda = it },
                    label = { Text("Buscar por nombre, correo o zona") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                val filtrados = clientes.filter { cliente ->
                    busqueda.isBlank() ||
                        cliente.nombre.contains(busqueda, ignoreCase = true) ||
                        cliente.correo.contains(busqueda, ignoreCase = true) ||
                        cliente.zona.contains(busqueda, ignoreCase = true)
                }

                if (filtrados.isEmpty()) {
                    Text(
                        text = "Sin resultados.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 360.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        items(filtrados) { cliente ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onClienteSeleccionado(cliente)
                                        mostrarHoja = false
                                    }
                                    .padding(vertical = 8.dp)
                            ) {
                                Text(
                                    text = cliente.nombre,
                                    style = MaterialTheme.typography.bodyLarge
                                )
                                Text(
                                    text = "${cliente.zona} — ${cliente.correo}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// Fila del carrito: nombre + stepper [-][cantidad][+].
@Composable
private fun FilaCarrito(
    item: ItemPedido,
    onIncrementar: () -> Unit,
    onDecrementar: () -> Unit,
    onCambiarCantidad: (String) -> Unit
) {
    var texto by rememberSaveable(item.producto.nombre) {
        mutableStateOf(item.cantidad.toString())
    }

    // Refleja los cambios hechos con los botones - / +.
    LaunchedEffect(item.cantidad) {
        texto = item.cantidad.toString()
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = item.producto.nombre,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyMedium
        )
        IconButton(onClick = onDecrementar) {
            Text("-", style = MaterialTheme.typography.titleLarge)
        }
        OutlinedTextField(
            value = texto,
            onValueChange = { nuevo ->
                if (nuevo.all { it.isDigit() }) {
                    texto = nuevo
                    val numero = nuevo.toIntOrNull()
                    if (numero != null) {
                        val cantidad = numero.coerceIn(
                            RANGO_CANTIDAD_PERMITIDA.first,
                            RANGO_CANTIDAD_PERMITIDA.last
                        )
                        if (cantidad != numero) {
                            texto = cantidad.toString()
                        }
                        onCambiarCantidad(cantidad.toString())
                    }
                }
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.width(76.dp)
        )
        IconButton(onClick = onIncrementar) {
            Text("+", style = MaterialTheme.typography.titleLarge)
        }
    }
}

// Saludo de bienvenida de la semana 4 (texto exacto).
@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Bienvenidos a la mejor pizzería de la ciudad",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun ResumenScreenPreview() {
    PizzeriaAppTheme {
        ResumenScreen()
    }
}
