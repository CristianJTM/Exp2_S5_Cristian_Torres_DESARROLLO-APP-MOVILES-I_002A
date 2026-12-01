# PizzeriaApp

Aplicación Android (Kotlin + Jetpack Compose) de la **Semana 6**, con mejoras
posteriores de usabilidad. Parte de la migración del sistema de pizzería de
consola (semanas 1-3) a Android (semana 4), quedó modularizada en la semana 5 y
en la semana 6 incorpora **navegación entre pantallas, animaciones y gestión de
pedidos**.

La app permite consultar el resumen de la pizzería, ver clientes y productos,
armar un pedido con carrito y administrar el estado de los pedidos.

## Estado

Semana 6 completada, más mejoras de UX:

- Navegación entre 4 pantallas **sin Navigation Compose** (estado simple) con
  transiciones **Fade In/Out** (`AnimatedVisibility`).
- Menú desplegable en la `TopAppBar` e indicador de progreso con mensaje
  contextual al cambiar de pantalla.
- Formularios de cliente y pedido mejorados (validación por campo, combos,
  carrito con selector de cantidad y selección de cliente).
- Estados de pedido con opción de **marcar como enviado** y separación entre
  activos e historial.

El proyecto compila (`./gradlew assembleDebug`) y los tests pasan
(`./gradlew test`). Esta versión vive en `main`.

## Requisitos

- Android Studio con AGP 9.5.1, Gradle 9.6 y Kotlin 2.2.10.
- JDK 11 o superior.
- Emulador o dispositivo con Android 7.0 (API 24) o superior.
  Se recomienda **API 26+** porque el dominio usa `java.time.LocalDate`
  (el módulo `:app` tiene habilitado *core library desugaring*).

## Cómo ejecutar

1. Abrir el proyecto en Android Studio.
2. Esperar la sincronización de Gradle.
3. Seleccionar el módulo `app` y presionar **Run** en un emulador o dispositivo.

Por línea de comandos:

```
./gradlew assembleDebug     # genera app/build/outputs/apk/debug/app-debug.apk
./gradlew installDebug      # instala en el emulador o dispositivo conectado
./gradlew test              # ejecuta las pruebas unitarias de todos los módulos
```

## Funcionalidades

### Navegación y presentación
- `TopAppBar` con ícono de menú que abre un **dropdown** con 4 opciones:
  **Resumen, Clientes, Productos y Pedidos** (cada una con su ícono).
- La navegación se resuelve con un `enum` (`Pantalla`) y un
  `NavegacionViewModel`, sin librerías de routing.
- Cada pantalla se envuelve en `AnimatedVisibility` con `fadeIn`/`fadeOut`.
- Al cambiar de pantalla se muestra un `CircularProgressIndicator` con un
  mensaje contextual ("Cargando clientes...", "Generando resumen de pedidos...",
  etc.) mientras una corrutina (`delay` en `viewModelScope`) simula la carga.

### Resumen
- Saludo exacto **"Bienvenidos a la mejor pizzería de la ciudad"** (`Greeting`).
- Tarjeta con total de clientes, total de pedidos y último cliente
  (`ResumenViewModel` + `LiveData`).
- **Registrar cliente**:
  - Validación **por campo** (el error se marca solo en la casilla inválida;
    el formulario no se borra si algo falla).
  - La **zona** es un desplegable con las opciones fijas **Centro / Norte / Sur**.
- **Registrar pedido**:
  - **Selector de cliente** mediante una hoja inferior (`ModalBottomSheet`) con
    búsqueda por nombre, correo o zona.
  - **Producto** como desplegable (nombre y precio).
  - **Carrito** con stepper: botón `-`, cantidad editable y botón `+`.
    Si la cantidad es 1, el botón `-` quita el producto de la lista.
  - El botón **Registrar pedido** envía todos los ítems del carrito como un
    único pedido del cliente seleccionado.

### Clientes
- Lista de solo lectura con nombre, zona, correo y teléfono de cada cliente.

### Productos
- Lista de solo lectura con nombre, categoría y precio de cada producto.

### Pedidos
- Sección **Activos** con botón **Marcar enviado** en cada pedido.
- Al marcarlo, el pedido pasa a estado **Enviado** y se mueve a la sección
  **Enviados** (historial) en la parte inferior.
- Estados disponibles: `EN_PREPARACION`, `LISTO`, `EN_CAMINO` y `ENVIADO`.

## Estructura modular

```
PizzeriaApp/
├── app/          # :app — host mínimo: MainActivity (tema + pantalla)
├── utilidades/   # :utilidades — Kotlin/JVM puro
├── datos/        # :datos — Kotlin/JVM puro
└── ui/           # :ui — Android library con Compose
```

Cadena de dependencias entre módulos:

```
:app  →  :ui  →  :datos  →  :utilidades
```

### `:utilidades` (Kotlin puro, sin Android)

`utilidades/src/main/java/com/duoc/pizzeriaapp/utils/`

- `Constantes.kt`, `SecuenciaPedidos.kt`, `Vigencia.kt`, `Calculos.kt`,
  `Formato.kt`, `Validaciones.kt`, `Reflexion.kt`.
- Solo lógica que **no depende del modelo**: constantes, cálculos, formateo,
  validaciones y vigencia.

### `:datos` (Kotlin puro, sin Android)

`datos/src/main/java/com/duoc/pizzeriaapp/`

- `modelo/` — Cliente, Producto, Pizza, Combo, Bebida, Pedido, ItemPedido,
  EstadoPedido, CategoriaProducto, Usuario, Repartidor, Promocionable.
- `servicio/` — Catalogo, Inventario, Pizzeria, Promocion, Promociones,
  DatosDemo (fuente única de los datos de demostración).
- `datos/DatosUtil.kt` — `calcularSubtotal` y `Producto.detallarProducto`,
  utilidades que sí dependen del modelo.
- `Pizzeria` expone `listarClientes()`, `listarPedidos()`, `marcarEnviado()`,
  entre otros. `EstadoPedido` incluye el estado terminal `ENVIADO`.

### `:ui` (Android library con Compose)

`ui/src/main/java/com/duoc/pizzeriaapp/ui/`

- `Pantalla.kt` — enum con las 4 pantallas, su título y mensaje de carga.
- `NavegacionViewModel.kt` — pantalla actual, `isLoading` y destino en carga
  (`LiveData`), con la corrutina del `delay`.
- `ResumenViewModel.kt` — resumen, errores por campo del cliente, carrito de
  pedido y selección de cliente (`LiveData`).
- `ResumenScreen.kt` — host: `TopAppBar` + menú + `AnimatedVisibility`, y el
  contenido de Resumen con sus formularios.
- `PantallaClientes.kt`, `PantallaProductos.kt`, `PantallaPedidos.kt` — listas
  de solo lectura; Pedidos incluye las secciones Activos/Enviados y la acción
  de marcar enviado.
- `PedidosViewModel.kt` — pedidos ordenados (activos primero) y `marcarEnviado`.
- `theme/` — Color, Theme y Type de Compose.

Namespace propio del módulo: `com.duoc.pizzeriaapp.ui`.

### `:app` (aplicación Android)

`app/src/main/java/com/duoc/pizzeriaapp/`

- `MainActivity.kt` — solo host: aplica el tema y monta `ResumenScreen` de
  `:ui`. No contiene lógica de negocio ni crea datos.

## Dependencias

Las versiones se centralizan en `gradle/libs.versions.toml`. Además de lo de la
semana 4 se agregaron: `lifecycle-viewmodel-ktx`, `lifecycle-livedata-ktx`,
`lifecycle-viewmodel-compose`, `androidx.compose.runtime:runtime-livedata`,
`kotlinx-coroutines` (core/android) y `androidx.compose.material:material-icons-core`
(íconos del menú; no se usa `material-icons-extended`).

## Pruebas

```
./gradlew test
```

- `:utilidades` — cálculos, formato, validaciones y vigencia.
- `:datos` — `DatosUtil`, `ItemPedido` y `Pizzeria` (incluye `marcarEnviado`,
  la cadena `EN_PREPARACION -> LISTO -> EN_CAMINO -> ENVIADO` y la terminalidad
  de `ENVIADO`).
- `:app` — prueba de ejemplo.

## Notas

- Las clases de dominio no leen ni escriben en consola: reciben parámetros y
  devuelven `String`, `Boolean` o valores normalizados.
- `:utilidades` y `:datos` son módulos Kotlin puros (JVM); solo `:ui` y `:app`
  son módulos Android.
- `DatosDemo` sigue siendo la fuente única de los datos de demostración; los
  `ViewModel` de `:ui` la consumen y no recrean datos.
- La navegación **no** usa Navigation Compose: se resuelve con estado simple +
  `AnimatedVisibility`, como pide la pauta.
- Se requiere API 26+ en ejecución por el uso de `java.time.LocalDate`
  (`:app` aplica desugaring para API 24/25).
