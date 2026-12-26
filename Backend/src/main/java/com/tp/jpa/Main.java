package com.tp.jpa;

import com.tp.jpa.model.Pedido;
import com.tp.jpa.model.DetallePedido;
import com.tp.jpa.model.Usuario;
import com.tp.jpa.model.Producto;
import com.tp.jpa.model.Categoria;

import com.tp.jpa.repository.UsuarioRepository;
import com.tp.jpa.repository.CategoriaRepository;
import com.tp.jpa.repository.ProductoRepository;
import com.tp.jpa.repository.PedidoRepository;

import com.tp.jpa.model.enums.Rol;
import com.tp.jpa.model.enums.FormaPago;
import com.tp.jpa.model.enums.Estado;

import com.tp.jpa.utils.JPAUtil;
import java.sql.SQLOutput;
import java.util.*;


public class Main {

    private static final Scanner scanner = new Scanner(System.in);
    private static final CategoriaRepository categoriaRepo = new CategoriaRepository();
    private static final ProductoRepository productoRepo = new ProductoRepository();
    private static final UsuarioRepository usuarioRepo = new UsuarioRepository();
    private static final PedidoRepository pedidoRepo = new PedidoRepository();

    public static void main(String[] args)  {
        boolean salir = false;
        while (!salir) {
            System.out.println("\n :::: MENÚ PRINCIPAL ::::");
            System.out.println("1. Gestionar Categorias");
            System.out.println("2. Gestionar Productos");
            System.out.println("3. Gestionar Usuarios");
            System.out.println("4. Gestionar Pedidos");
            System.out.println("5. Reportes");
            System.out.println("0. Salir");
            try {
                switch (leerTexto("Opción: ")) {
                    case "1" -> menuCategorias();
                    case "2" -> menuProductos();
                    case "3" -> menuUsuarios();
                    case "4" -> menuPedidos();
                    case "5" -> menuReportes();
                    case "0" -> salir = true;
                    default -> System.out.println("Opción inválida.");
                }
            }catch (java.util.NoSuchElementException e){
                System.out.println("Error inesperado. Saliendo...");
                salir = true;
            }catch (RuntimeException e){
                System.out.println("Error inesperado: " + e.getMessage());
            }
        }
        JPAUtil.close();
        System.out.println("Saliendo...");
    }

    // ----- CATEGORIAS -----

    private static void menuCategorias() {
        boolean volver = false;
        while (!volver) {
            System.out.println("\n --- CATEGORIAS ---");
            System.out.println("1. Alta");
            System.out.println("2. Modificar");
            System.out.println("3. Baja lógica");
            System.out.println("4. Listado");
            System.out.println("0. Volver");
            switch (leerTexto("Opción: ")){
                case "1" -> altaCategoria();
                case "2" -> modificarCategoria();
                case "3" -> bajaCategoria();
                case "4" -> listarCategorias();
                case "0" -> volver = true;
                default -> System.out.println("Opción inválida.");
            }
        }
    }
    private static void altaCategoria() {
        String nombre = leerTexto("nombre: ");
        if (nombre.isEmpty()) {
            System.out.println("Error. El nombre del categoria no puede ser vacio.");
            return;
        }
        String descripcion = leerTexto("Descripción (opcional): ");
        Categoria categoria = Categoria.builder()
                .nombre(nombre)
                .descripcion(descripcion)
                .build();
        Categoria guardada = categoriaRepo.guardar(categoria);
        System.out.println("Categoria guardada con ID: " + guardada.getId());
    }
    private static void modificarCategoria() {
        listarCategorias();
        Long id = leerLong("Id de la categoria a modificar: ");
        if (id == null) {
            System.out.println("Error. Id de la categoria inválido.");
            return;
        }
        Optional<Categoria> opt = categoriaRepo.buscarPorId(id).filter(c -> !c.isEliminado());
        if (opt.isEmpty()) {
            System.out.println("Error. Categoria no encontrada.");
            return;
        }
        Categoria categoria = opt.get();
        System.out.println("Nombre actual: " + categoria.getNombre());
        String nombre = leerTexto("Nuevo Nombre (Enter para conservar): ");
        System.out.println("Descripcion actual: " + categoria.getDescripcion());
        String descripcion = leerTexto("Nuevo Descripcion (Enter para conservar): ");

        if (!nombre.isEmpty()) {
            categoria.setNombre(nombre);
        }
        if (!descripcion.isEmpty()) {
            categoria.setDescripcion(descripcion);
        }
        categoriaRepo.guardar(categoria);
        System.out.println("Categoria actualizada");

    }

    private static void bajaCategoria() {
        Long id = leerLong("Id de la categoria a bajar: ");
        if (id == null) {
            System.out.println("Error: Id inválido.");
            return;
        }
        int activos = categoriaRepo.buscarProductosPorCategoria(id).size();
        if (activos > 0) {
            System.out.println("Error. La categoria tiene " + activos + " producto(s) activo(s). Primero deben darse de baja sus productos");
            return;
        }
        String nombre = categoriaRepo.buscarPorId(id).map(Categoria::getNombre).orElse("");
        if (categoriaRepo.eliminarLogico(id)){
            System.out.println("Categoria eliminada: " + nombre);
        }else {
            System.out.println("Error. Categoria no encontrada o ya dada de baja.");
        }
    }

    private static void listarCategorias() {
        List<Categoria> categorias = categoriaRepo.listarActivos();
        if (categorias.isEmpty()) {
            System.out.println("Error. Categoria no encontrada.");
            return;
        }
        for (Categoria categoria : categorias) {
            System.out.println("Id: " + categoria.getId() + " | " + categoria.getNombre() + " | " + categoria.getDescripcion());
        }
    }
    // --- PRODUCTOS  ---
    private static void menuProductos() {
        boolean volver = false;
        while (!volver) {
            System.out.println("\n --- PRODUCTOS ---");
            System.out.println("1. Alta");
            System.out.println("2. Modificar");
            System.out.println("3. Baja lógica");
            System.out.println("4. Listar");
            System.out.println("0. Volver");
            switch (leerTexto("Opcion: ")) {
                case "1" -> altaProductos();
                case "2" -> modificarProductos();
                case "3" -> bajaProductos();
                case "4" -> listarProductos();
                case "0" -> volver = true;
                default -> System.out.println("Opcion invalida.");
            }
        }
    }
    private static void altaProductos() {
        if (categoriaRepo.listarActivos().isEmpty()){
            System.out.println("Error. Categoria no encontrada. Cree categoria para alta");
            return;
        }
        listarCategorias();
        Long idCategoria = leerLong("Id de la categoria: ");
        if (idCategoria == null) {
            System.out.println("Error. Categoria no encontrada.");
            return;
        }
        String nombre = leerTexto("Nombre: ");
        if (nombre.isEmpty()) {
            System.out.println("Error. Nombre invalido.");
            return;
        }
        String descripcion = leerTexto("Descripcion (opcional): ");

        Double precio = leerDouble("Precio (mayor a 0): ");
        if (precio == null || precio <= 0) {
            System.out.println("Error. Precio invalido. No se guardo producto");
            return;
        }
        Integer stock = leerEntero("Stock (0 o mayor): ");
        if (stock == null || stock < 0) {
            System.out.println("Error. Stock invalido. No se guardo producto");
            return;
        }
        String imagen = leerTexto("Imagen (opcional): ");
        String respuesta = leerTexto("Disponible (S/N, Enter = S): ");
        boolean disponible;
        if (respuesta.isEmpty() || respuesta.equalsIgnoreCase("S")) {
            disponible = true;
        }else if (respuesta.equalsIgnoreCase("N")) {
            disponible = false;
        }else {
            System.out.println("Error. Responda S o N.");
            return;
        }

        Producto producto = Producto.builder()
                .nombre(nombre)
                .descripcion(descripcion)
                .precio(precio)
                .stock(stock)
                .imagen(imagen)
                .disponible(disponible)
                .build();
        try {
            Producto guardado = categoriaRepo.agregarProducto(idCategoria, producto);
            String nombreCategoria = categoriaRepo.buscarPorId(idCategoria)
                    .map(Categoria::getNombre).orElse("-");
            System.out.println("Producto creado con ID: " + guardado.getId()
            + " | Categoria: " + nombreCategoria);
        }catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
    private static void modificarProductos() {
        List<Producto> activos = productoRepo.listarActivos();
        if (activos.isEmpty()) {
            System.out.println("Error. No hay productos activos.");
            return;
        }
        for (Producto producto : activos) {
            System.out.println("Id: " + producto.getId() + " | " + producto.getNombre() + " | $"
            + producto.getPrecio() + " | Stock: " + producto.getStock());
        }
        Long id = leerLong("Id del producto a modificar: ");
        if (id == null) {
            System.out.println("Error. Id inválido.");
            return;
        }

        Optional<Producto> opt = productoRepo.buscarPorId(id).filter(p -> !p.isEliminado());
        if (opt.isEmpty()) {
            System.out.println("Error. No existe el producto con ese ID.");
            return;
        }
        Producto producto = opt.get();

        System.out.println("Nombre actual: " + producto.getNombre());
        String nombre = leerTexto("Nuevo nombre (Enter para conservar): ");
        System.out.println("Precio actual: " + producto.getPrecio());
        String textoPrecio = leerTexto("Nuevo precio (Enter para conservar): ");
        System.out.println("Stock actual: " + producto.getStock());
        String textoStock = leerTexto("Nuevo stock (Enter para conservar): ");

        Double precio = null;
        if (!textoPrecio.isEmpty()) {
            precio = parsearDouble(textoPrecio);
            if (precio == null || precio <= 0) {
                System.out.println("Error. Precio invalido.");
                return;
            }
        }
        Integer stock = null;
        if (!textoStock.isEmpty()) {
            stock = parsearEntero(textoStock);
            if (stock == null || stock < 0) {
                System.out.println("Error. Stock invalido.");
                return;
            }
        }

        if (!nombre.isEmpty()) {
            producto.setNombre(nombre);
        }
        if (precio != null) {
            producto.setPrecio(precio);
        }
        if (stock != null) {
            producto.setStock(stock);
        }
        productoRepo.guardar(producto);
        System.out.println("Producto actualizado.");
    }

    private static void bajaProductos() {
        Long id = leerLong("Id del producto a bajar: ");
        if (id == null) {
            System.out.println("Error. Id invalido.");
            return;
        }
        String nombre = productoRepo.buscarPorId(id).map(Producto::getNombre).orElse("-");
        if (productoRepo.eliminarLogico(id)) {
            System.out.println("Producto dado de baja: " + nombre);
        }else {
            System.out.println("Error. Producto no encontrado o ya dado de baja.");
        }
    }

    private static void listarProductos() {
        List<Categoria> categorias = categoriaRepo.listarActivos();
        if (categorias.isEmpty()) {
            System.out.println("No hay categorias activas.");
            return;
        }
        for (Categoria categoria : categorias) {
            System.out.println("\n[" + categoria.getNombre() + "]");
            List<Producto> productos = categoriaRepo.buscarProductosPorCategoria(categoria.getId());
            if (productos.isEmpty()) {
                System.out.println("No hay productos activas.");
                continue;
            }
            for (Producto producto : productos) {
                System.out.println("Id: " + producto.getId() + " | Nombre: " + producto.getNombre()
                + " | Precio: " + producto.getPrecio()  + " | Stock: " + producto.getStock()
                + " | Disponible: " + (producto.isDisponible() ? "Disponible" : "No disponible")
                + " | Categoria: " + categoria.getNombre());
            }
        }
    }

    // --- USUARIOS ---
    private static void menuUsuarios() {
        boolean volver = false;
        while (!volver) {
            System.out.println("\n --- USUARIOS ---:");
            System.out.println("1. Alta");
            System.out.println("2. Modificar");
            System.out.println("3. Baja lógica");
            System.out.println("4. Listado");
            System.out.println("5. buscar por mail");
            System.out.println("0. volver");
            switch (leerTexto("Opción: ")){
                case "1" -> altaUsuario();
                case "2" -> modificarUsuario();
                case "3" -> bajaUsuario();
                case "4" -> listarUsuario();
                case "5" -> buscarUsuarioPorMail();
                case "0" -> volver = true;
                default -> System.out.println("Opción invalida.");
            }
        }
    }
    private static void altaUsuario() {
        String nombre = leerTexto("Nombre del usuario: ");
        String apellido = leerTexto("Apellido del usuario: ");

        if (nombre.isEmpty() || apellido.isEmpty()) {
            System.out.println("Error. Nombre y Apellido del usuario son obligatorios.");
            return;
        }
        String mail = leerTexto("Email del usuario: ");
        if (mail.isEmpty() || !mail.contains("@")) {
            System.out.println("Error. mail del usuario inválido.");
            return;
        }
        if (usuarioRepo.buscarPorMail(mail).isPresent()) {
            System.out.println("Error. Usuario existente.");
            return;
        }

        String celular = leerTexto("Celular del usuario (Opcional): ");
        String contrasena = leerTexto("Contraseña del usuario: ");
        if (contrasena.isEmpty()) {
            System.out.println("Error. La contraseña es obligatoria");
            return;
        }
        Rol rol = leerRol("Rol (USUARIO/ADMIN, Enter = USUARIO): ");
        if (rol == null) {
            System.out.println("Error. Rol invalido.");
            return;
        }
        Usuario usuario = Usuario.builder()
                .nombre(nombre)
                .apellido(apellido)
                .mail(mail)
                .celular(celular)
                .contrasena(contrasena)
                .rol(rol)
                .build();
        Usuario guardado = usuarioRepo.guardar(usuario);
        System.out.println("Usuario guardado con ID: " + guardado.getId());
    }

    private static void modificarUsuario() {
        listarUsuario();
        Long id = leerLong("Id del usuario a  modificar: ");
        if (id == null) {
            System.out.println("Error. Id invalido.");
            return;
        }
        Optional<Usuario> opt = usuarioRepo.buscarPorId(id).filter(u -> !u.isEliminado());
        if (opt.isEmpty()) {
            System.out.println("Error. Usuario no encontrado");
            return;
        }
        Usuario usuario = opt.get();

        System.out.println("Nombre actual: " + usuario.getNombre());
        String nombre = leerTexto("Nuevo nombre (Enter para conservar): ");
        System.out.println("Apellido actual: " + usuario.getApellido());
        String apellido = leerTexto("Nuevo apellido (Enter para conservar): ");
        System.out.println("Celular mail: " + usuario.getMail());
        String mail = leerTexto("Nuevo mail (Enter para conservar): ");
        System.out.println("Celular actual: " + usuario.getCelular());
        String celular = leerTexto("Nuevo celular (Enter para conservar): ");
        String contrasena = leerTexto("Nuevo contrasena para conservar: ");

        if (!mail.isEmpty()){
            if (!mail.contains("@")) {
                System.out.println("Error. mail invalido.");
                return;
            }
            Optional<Usuario> otro = usuarioRepo.buscarPorMail(mail);
            if (otro.isPresent() && !otro.get().getId().equals(usuario.getId())) {
                System.out.println("Error. Usuario existente.");
                return;
            }
            usuario.setMail(mail);
        }
        if (!nombre.isEmpty()) usuario.setNombre(nombre);
        if (!apellido.isEmpty()) usuario.setApellido(apellido);
        if (!celular.isEmpty()) usuario.setCelular(celular);
        if (!contrasena.isEmpty()) usuario.setContrasena(contrasena);

        usuarioRepo.guardar(usuario);
        System.out.println("Usuario actualizado");
    }

    private static void bajaUsuario() {
        Long id = leerLong("Id del usuario a bajar: ");
        if (id == null) {
            System.out.println("Error. Id invalido.");
            return;
        }
        String mail = usuarioRepo.buscarPorId(id).map(Usuario::getMail).orElse("-");
        if (usuarioRepo.eliminarLogico(id)){
            System.out.println("Usuario dado de baja: " + mail);
        }else {
            System.out.println("Error. Usuario no encontrado o ya dado de baja.");
        }
    }
    private static void listarUsuario() {
        List<Usuario> usuarios = usuarioRepo.listarActivos();
        if (usuarios.isEmpty()) {
            System.out.println("No hay usuarios activos");
            return;
        }
        for (Usuario usuario : usuarios) {
            imprimirUsuario(usuario);
        }
    }
    private static void buscarUsuarioPorMail() {
        String mail = leerTexto("Mail del usuario: ");
        Optional<Usuario> opt = usuarioRepo.buscarPorMail(mail);
        if (opt.isEmpty()) {
            System.out.println("No existe usuario activo con este mail.");
            return;
        }
        imprimirUsuario(opt.get());
    }
    // NO MOSTRAR CONTRASEÑA
    private static void imprimirUsuario(Usuario usuario) {
        System.out.println("Id: " + usuario.getId() + " | " + usuario.getNombre() + " " + usuario.getApellido()
        + " | " + usuario.getMail() + " | Cel: " + usuario.getCelular() + " | Rol: " +  usuario.getRol());
    }

    // -- PEDIDOS ---
    private static void menuPedidos(){
        boolean volver = false;
        while (!volver) {
            System.out.println("\n --- PEDIDOS ---");
            System.out.println("1. Alta");
            System.out.println("2. listado");
            System.out.println("3. cambiar estado");
            System.out.println("4. baja lógica");
            System.out.println("5. Pedidos por usuario");
            System.out.println("6. Pedidos por estado");
            System.out.println("0. volver");
            switch (leerTexto("Opción: ")){
                case "1" -> altaPedidos();
                case "2" -> listarPedidos();
                case "3" -> cambiarEstadoPedido();
                case "4" -> bajaPedido();
                case "5" -> pedidosPorUsuario();
                case "6" -> pedidosPorEstado();
                case "0" -> volver = true;
                default -> System.out.println("Opción invalida.");
            }
        }
    }
    private static void altaPedidos(){
        if (usuarioRepo.listarActivos().isEmpty() || productoRepo.listarActivos().isEmpty()){
            System.out.println("Error. Hace falta usuario y productos activos.");
            return;
        }
        listarUsuario();
        Long usuarioId = leerLong("Id del usuario: ");
        if (usuarioId == null) {
            System.out.println("Error. Id invalido.");
            return;
        }
        FormaPago formaPago = leerFormaPago("Forma de pago (" + java.util.Arrays.toString(FormaPago.values()) + "): ");
        if (formaPago == null) {
            System.out.println("Error. Forma de pago invalido.");
            return;
        }

        for (Producto p : productoRepo.listarActivos()){
            System.out.println("Id: " + p.getId() + " | " + p.getNombre() + " | $" + p.getPrecio()
            + " | Stock" + p.getStock());
        }
        Map<Long, Integer> items = new LinkedHashMap<>();
        while (true){
            String texto = leerTexto("Id de producto (Enter para terminar): ");
            if (texto.isEmpty()) break;
            Integer productoId = parsearEntero(texto);
            Integer cantidad = leerEntero("cantidad: ");
            if (productoId == null || cantidad == null || cantidad <= 0){
                System.out.println("Datos inválidos, se ignora esta línea");
                continue;
            }
            items.merge(productoId.longValue(), cantidad, Integer::sum);
        }
        try {
            Pedido pedido = pedidoRepo.crearPedido(usuarioId, formaPago, items);
            System.out.println("Pedido creado con Id: " + pedido.getId()
            + " | Total: $" + String.format("%.2f", pedido.getTotal()));
        }catch (IllegalArgumentException e){
            System.out.println("Error: " + e.getMessage());
        }
    }
    private static void listarPedidos(){
        List<Pedido> pedidos = pedidoRepo.listarConDetalle();
        if (pedidos.isEmpty()){
            System.out.println("No hay pedidos.");
            return;
        }
        for (Pedido p : pedidos) {
            System.out.println("Pedido Id: " +  p.getId() + " | " + p.getFecha() + " | " + p.getEstado()
            + " | " + p.getFormaPago() + " | Total: $" + String.format(java.util.Locale.US,"%.2f", p.getTotal()));

            for (DetallePedido d : p.getDetalles()) {
                System.out.println("  - " + d.getProducto().getNombre() + " x" + d.getCantidad()
                + " =$" + String.format(java.util.Locale.US,"%.2f", d.getSubtotal()));
            }
        }
    }
    private static void cambiarEstadoPedido(){
        listarPedidos();
        Long id = leerLong("Id del pedido: ");
        if (id == null) {
            System.out.println("Error. Id invalido.");
            return;
        }
        Estado estado = leerEstado("Nuevo estado: " + java.util.Arrays.toString(Estado.values()) + ": ");
        if (estado == null) {
            System.out.println("Error. Estado invalido.");
            return;
        }
        if (pedidoRepo.cambiarEstado(id, estado)) {
            System.out.println("Estado cambiado a: " + estado);
        }else  {
            System.out.println("Error. Pedido no encontrado");
        }
    }
    private static void bajaPedido(){
        Long id = leerLong("Id del pedido a bajar: ");
        if (id == null) {
            System.out.println("Error. Id invalido.");
            return;
        }
        if (pedidoRepo.eliminarLogico(id)) {
            System.out.println("Pedido dado de bajo, el stock no se restaura.");
        }else  {
            System.out.println("Error. Pedido no encontrado o ya dado de baja");
        }
    }
    private static void pedidosPorUsuario(){
        listarPedidos();
        Long id = leerLong("Id del pedido: ");
        if (id == null) {
            System.out.println("Error. Id invalido.");
            return;
        }
        imprimirPedidosResumen(usuarioRepo.buscarPedidosPorUsuario(id));
    }
    private static void pedidosPorEstado(){
        Estado estado = leerEstado("Estado: " +  java.util.Arrays.toString(Estado.values()) + ": ");
        if (estado == null) {
            System.out.println("Error. Estado invalido.");
            return;
        }
        imprimirPedidosResumen(pedidoRepo.buscarPorEstado(estado));
    }

    private static void imprimirPedidosResumen(List<Pedido> pedidos){
        if (pedidos.isEmpty()){
            System.out.println("No hay pedidos para esta consulta.");
            return;
        }
        for (Pedido p : pedidos) {
            System.out.println("Pedido: " + p.getId() + " | " + p.getFecha() + " | " + p.getEstado()
            + " | " + p.getFormaPago() + " | Total: $" + String.format(Locale.US, "%.2f", p.getTotal()));
        }
    }
    // --- REPORTES ---
    private static void menuReportes() {
        boolean volver = false;
        while (!volver) {
            System.out.println("\n --- REPORTES ---");
            System.out.println("1. Productos por categorias");
            System.out.println("2. Pedidos por usuario");
            System.out.println("3. Pedidos por estado");
            System.out.println("4. Total facturado (Pedidos TERMINADO)");
            System.out.println("0. volver");
            switch (leerTexto("Opción: ")){
                case "1" -> reporteProductosPorCategoria();
                case "2" -> pedidosPorUsuario();
                case "3" -> pedidosPorEstado();
                case "4" -> reporteTotalFacturado();
                case "0" -> volver = true;
                default -> System.out.println("Opción inválida.");
            }
        }
    }
    private static void reporteProductosPorCategoria() {
        if (categoriaRepo.listarActivos().isEmpty()){
            System.out.println("No hay categorias activas.");
            return;
        }
        listarCategorias();
        Long id = leerLong("Id de la categoria: ");
        if (id == null) {
            System.out.println("Error. Id invalido.");
            return;
        }
        Optional<Categoria> opt = categoriaRepo.buscarPorId(id).filter(c -> !c.isEliminado());
        if (opt.isEmpty()) {
            System.out.println("Error. No existe el categoria activa con ese ID.");
            return;
        }
        List<Producto> productos = categoriaRepo.buscarProductosPorCategoria(id);
        if (productos.isEmpty()) {
            System.out.println("La categoria " + opt.get().getNombre() + " no tiene productos activos.");
            return;
        }
        System.out.println("\nProductos activos de " + opt.get().getNombre() + ":");
        for (Producto producto : productos) {
            System.out.println("Id: " + producto.getId() + " | Nombre: " + producto.getNombre()
            + " | Precio: " + producto.getPrecio() + " | Stock: " + producto.getStock());
        }
    }
    private static void reporteTotalFacturado() {
        double total = pedidoRepo.totalFacturado();
        System.out.println("Total facturado: " + String.format(java.util.Locale.US,"%.2f", total));
    }

    // --- HELPERS DE LECTURA --
    private static String leerTexto(String mensaje) {
        System.out.print(mensaje);
        return scanner.nextLine().trim();
    }

    private static Long leerLong(String mensaje) {
        try {
            return Long.parseLong(leerTexto(mensaje));
        }catch (NumberFormatException e){
            return null;
        }
    }

    private static Double parsearDouble(String texto) {
        try {
            double valor = Double.parseDouble(texto.replace(",","."));
            if (Double.isNaN(valor) || Double.isInfinite(valor)) {
                return null;
            }
            return valor;
        }catch (NumberFormatException e) {
            return null;
        }
    }

    private static Integer parsearEntero(String texto) {
        try {
            return Integer.parseInt(texto);
        }catch (NumberFormatException e) {
            return null;
        }
    }

    private static Double leerDouble(String mensaje) {
        return parsearDouble(leerTexto(mensaje));
    }

    private static Integer leerEntero(String mensaje) {
        return parsearEntero(leerTexto(mensaje));
    }

    private static Rol leerRol(String mensaje) {
        String texto = leerTexto(mensaje);
        if (texto.isEmpty()) return Rol.USUARIO;
        try {
            return Rol.valueOf(texto.toUpperCase());
        }catch (IllegalArgumentException e) {
            return null;
        }
    }

    private static FormaPago leerFormaPago(String mensaje) {
        try {
            return FormaPago.valueOf(leerTexto(mensaje).toUpperCase());
        }catch (IllegalArgumentException e) {
            return null;
        }
    }

    private static Estado leerEstado(String mensaje) {
        try {
            return Estado.valueOf(leerTexto(mensaje).toUpperCase());
        }catch (IllegalArgumentException e) {
            return null;
        }
    }
}




