package com.duoc.pizzeriaapp.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.duoc.pizzeriaapp.modelo.EstadoPedido
import com.duoc.pizzeriaapp.modelo.Pedido
import com.duoc.pizzeriaapp.utils.formatearMonto

// Pedidos activos arriba y enviados (historial) abajo.
@Composable
fun PantallaPedidos(
    modifier: Modifier = Modifier,
    pedidosViewModel: PedidosViewModel = viewModel()
) {
    val pedidos by pedidosViewModel.pedidos.observeAsState(emptyList())

    if (pedidos.isEmpty()) {
        Text(
            text = "No hay pedidos registrados.",
            modifier = modifier.padding(16.dp),
            style = MaterialTheme.typography.bodyLarge
        )
        return
    }

    val activos = pedidos.filter { it.estado != EstadoPedido.ENVIADO }
    val enviados = pedidos.filter { it.estado == EstadoPedido.ENVIADO }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (activos.isNotEmpty()) {
            item { Text("Activos", style = MaterialTheme.typography.titleMedium) }
            items(activos) { pedido ->
                TarjetaPedido(
                    pedido = pedido,
                    onMarcarEnviado = { pedidosViewModel.marcarEnviado(pedido) }
                )
            }
        }

        if (enviados.isNotEmpty()) {
            item { Text("Enviados", style = MaterialTheme.typography.titleMedium) }
            items(enviados) { pedido ->
                TarjetaPedido(pedido = pedido, onMarcarEnviado = null)
            }
        }
    }
}

@Composable
private fun TarjetaPedido(
    pedido: Pedido,
    onMarcarEnviado: (() -> Unit)?
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text("Pedido #${pedido.id}", style = MaterialTheme.typography.titleMedium)
            Text("Cliente: ${pedido.cliente.nombre}", style = MaterialTheme.typography.bodyMedium)
            Text("Estado: ${pedido.estado.descripcion}", style = MaterialTheme.typography.bodyMedium)
            Text("Fecha: ${pedido.fecha}", style = MaterialTheme.typography.bodySmall)
            Text(
                text = "Total: \$${formatearMonto(pedido.calcularTotal())}",
                style = MaterialTheme.typography.bodyMedium
            )

            if (onMarcarEnviado != null) {
                Button(
                    onClick = onMarcarEnviado,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                ) {
                    Text("Marcar enviado")
                }
            }
        }
    }
}
