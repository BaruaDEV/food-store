# TPI Programación III - Food Store (Backend)

Aplicación de consola en Java que gestiona categorías, productos, usuarios y pedidos
con JPA/Hibernate sobre una base H2 en archivo.

## Qué incluye

- Modelo con relaciones unidireccionales:
    - `Categoria` → `Producto` (`@OneToMany` con `@JoinColumn(name = "categoria_id")`)
    - `Usuario` → `Pedido` (`@JoinColumn(name = "usuario_id")`)
    - `Pedido` → `DetallePedido` (`@JoinColumn(name = "pedido_id")`)
    - `DetallePedido` → `Producto` (`@ManyToOne`)
- `BaseRepository<T extends Base>`: `guardar`, `buscarPorId` (Optional), `listarActivos`
  y `eliminarLogico`.
- `CategoriaRepository`: `buscarProductosPorCategoria` (JPQL con JOIN) y `agregarProducto`.
- `ProductoRepository`.
- `UsuarioRepository`: `buscarPorMail` (Optional) y `buscarPedidosPorUsuario` (JPQL con JOIN).
- `PedidoRepository`: `crearPedido`, `buscarPorEstado`, `cambiarEstado`,
  `listarConDetalles` y `totalFacturado`.
- Menú de consola: Categorías, Productos, Usuarios, Pedidos y Reportes.
- Las bajas son siempre lógicas (`eliminado = true`): no se borran filas.

## Alta de pedido

Se resuelve en una única transacción con un único `EntityManager`: se validan usuario,
productos, disponibilidad y stock; se agregan los detalles, se descuenta el stock, se calcula
el total y se persiste el pedido. Si cualquier validación falla, se hace rollback y no
se modifica nada. La baja lógica de un pedido no restaura el stock.

## Requisitos

- Windows: se usa `gradlew.bat`.

## Cómo compilar y ejecutar

Desde la carpeta `backend`, en PowerShell:

    .\gradlew.bat clean build
    .\gradlew.bat run --console=plain

`--console=plain` evita que Gradle pise el menú con su barra de progreso.
El proyecto compila con JDK 21 (configurado como toolchain en `build.gradle.kts`).

Para ejecutarlo desde IntelliJ: abrir la carpeta `backend`, esperar a que Gradle
sincronice y correr `com.tp.jpa.Main`. En la configuración de ejecución, el Working
directory debe ser `$PROJECT_DIR$` para que la base se cree dentro de `backend/data`.
En Settings → Build Tools → Gradle, "Build and run using" debe estar en IntelliJ IDEA
para que la consola reciba bien el teclado.

## Base de datos

H2 en archivo: `data/jpa_db.mv.db`, que se crea sola en la primera ejecución.
Para empezar de cero, detener el programa y borrar la carpeta `data`.

## Menú

1. Categorías: alta, modificar, baja lógica, listado.
2. Productos: alta, modificar, baja lógica, listado.
3. Usuarios: alta (mail único), modificar, baja lógica, listado, buscar por mail
   (nunca muestra la contraseña).
4. Pedidos: alta, listado, cambiar estado, baja lógica, pedidos por usuario, pedidos por estado.
5. Reportes: productos por categoría, pedidos por usuario, pedidos por estado,
   total facturado (pedidos en estado TERMINADO).