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
import com.duoc.pizzeriaapp.modelo.Cliente
import com.duoc.pizzeriaapp.servicio.DatosDemo

// Lista de solo lectura de los clientes registrados en la fuente única.
@Composable
fun PantallaClientes(modifier: Modifier = Modifier) {
    val clientes = remember { DatosDemo.instancia.listarClientes() }

    if (clientes.isEmpty()) {
        Text(
            text = "No hay clientes registrados.",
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
        items(clientes) { cliente ->
            TarjetaCliente(cliente)
        }
    }
}

@Composable
private fun TarjetaCliente(cliente: Cliente) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(cliente.nombre, style = MaterialTheme.typography.titleMedium)
            Text("Zona: ${cliente.zona}", style = MaterialTheme.typography.bodyMedium)
            Text("Correo: ${cliente.correo}", style = MaterialTheme.typography.bodySmall)
            Text("Teléfono: ${cliente.contacto}", style = MaterialTheme.typography.bodySmall)
        }
    }
}
