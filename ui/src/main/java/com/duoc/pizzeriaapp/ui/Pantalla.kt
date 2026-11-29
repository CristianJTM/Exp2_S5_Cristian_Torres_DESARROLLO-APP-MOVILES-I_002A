package com.duoc.pizzeriaapp.ui

// Destinos del menú de navegación, cada uno con su etiqueta y mensaje de carga contextual.
enum class Pantalla(val titulo: String, val mensajeCarga: String) {
    Resumen("Resumen", "Generando resumen..."),
    Clientes("Clientes", "Cargando clientes..."),
    Productos("Productos", "Cargando productos..."),
    Pedidos("Pedidos", "Generando resumen de pedidos...")
}
