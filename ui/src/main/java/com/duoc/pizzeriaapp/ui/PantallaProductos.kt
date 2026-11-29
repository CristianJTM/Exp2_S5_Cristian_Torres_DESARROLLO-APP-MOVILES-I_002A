package com.duoc.pizzeriaapp.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.duoc.pizzeriaapp.modelo.Producto
import com.duoc.pizzeriaapp.servicio.DatosDemo
import com.duoc.pizzeriaapp.utils.formatearMonto

// Lista de solo lectura de los productos ya existentes en Pizzeria.productos.
@Composable
fun PantallaProductos(modifier: Modifier = Modifier) {
    val productos = remember { DatosDemo.instancia.productos }

    if (productos.isEmpty()) {
        Text(
            text = "No hay productos en el catálogo.",
            modifier = modifier.padding(16.dp),
            style = MaterialTheme.typography.bodyLarge
        )
        return
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(productos) { producto ->
            TarjetaProducto(producto)
        }
    }
}

@Composable
private fun TarjetaProducto(producto: Producto) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(producto.nombre, style = MaterialTheme.typography.titleMedium)
            Text(
                text = "Categoría: ${producto.categoria.name.lowercase()}",
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = "Precio: \$${formatearMonto(producto.precio)}",
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}
