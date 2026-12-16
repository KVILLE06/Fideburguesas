/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package fideburguesas;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;

/**
 *
 * @author kevin
 */
public class SistemaPOS implements Serializable {
    private static final long serialVersionUID = 1L;
    private ArrayList<Sucursal> sucursales = new ArrayList<>();
    private ArrayList<Usuario> usuarios = new ArrayList<>();
    private ArrayList<ArticuloVenta> catalogo = new ArrayList<>();
    private ArrayList<Pedido> pedidos = new ArrayList<>();
    private ArrayList<Factura> facturas = new ArrayList<>();
    // Al volver a abrir la aplicación siempre se solicitan las credenciales.
    private transient Usuario usuarioActual;
    private int consecutivoSucursal = 1;
    private int consecutivoUsuario = 1;
    private int consecutivoArticulo = 1;
    private int consecutivoPedido = 1;
    private int consecutivoFactura = 1;

    SistemaPOS(boolean nuevo) throws OperacionNoPermitidaException {
        if (nuevo) {
            Sucursal sucursal = new Sucursal(consecutivoSucursal++, "Centro", "Sucursal principal");
            sucursales.add(sucursal);
            usuarios.add(new Usuario(consecutivoUsuario++, "Administrador", "admin", "Admin123",
                    RolUsuario.ADMINISTRADOR, sucursal));
        }
    }

    void cargarSucursal(Sucursal sucursal) {
        sucursales.add(sucursal);
        consecutivoSucursal = Math.max(consecutivoSucursal, sucursal.getIdSucursal() + 1);
    }

    void cargarUsuario(Usuario usuario) {
        usuarios.add(usuario);
        consecutivoUsuario = Math.max(consecutivoUsuario, usuario.getIdUsuario() + 1);
    }

    void cargarArticulo(ArticuloVenta articulo) {
        catalogo.add(articulo);
        consecutivoArticulo = Math.max(consecutivoArticulo, articulo.getIdArticulo() + 1);
    }

    void cargarPedido(Pedido pedido) {
        pedidos.add(pedido);
        consecutivoPedido = Math.max(consecutivoPedido, pedido.getIdPedido() + 1);
    }

    void cargarFactura(Factura factura) {
        facturas.add(factura);
        consecutivoFactura = Math.max(consecutivoFactura, factura.getNumeroFactura() + 1);
    }

    ArrayList<Sucursal> sucursalesGuardadas() { return new ArrayList<>(sucursales); }
    ArrayList<Usuario> usuariosGuardados() { return new ArrayList<>(usuarios); }
    ArrayList<ArticuloVenta> catalogoGuardado() { return new ArrayList<>(catalogo); }
    ArrayList<Pedido> pedidosGuardados() { return new ArrayList<>(pedidos); }
    ArrayList<Factura> facturasGuardadas() { return new ArrayList<>(facturas); }

    public SistemaPOS() throws OperacionNoPermitidaException {
        this(true);
    }

    public Usuario iniciarSesion(String usuario, String clave) throws AutenticacionException {
        usuarioActual = null;
        if (usuario != null && clave != null) {
            for (Usuario cuenta : usuarios) {
                if (cuenta.validarCredenciales(usuario.trim(), clave)) {
                    usuarioActual = cuenta;
                    return cuenta;
                }
            }
        }
        throw new AutenticacionException("Credenciales incorrectas, cuenta inactiva o sucursal inactiva.");
    }

    public void cerrarSesion() { usuarioActual = null; }
    public Usuario getUsuarioActual() { return usuarioActual; }

    void activarSesion(int identificador) throws OperacionNoPermitidaException {
        usuarioActual = buscarUsuario(identificador);
        exigirSesion();
    }

    Pedido consultarPedido(int identificador) throws OperacionNoPermitidaException {
        exigirSesion();
        Pedido pedido = buscarPedido(identificador);
        exigirSucursal(pedido.getSucursal());
        return pedido;
    }

    private void exigirSesion() throws OperacionNoPermitidaException {
        if (usuarioActual == null || !usuarioActual.isActivo() || !usuarioActual.getSucursal().isActiva()) {
            throw new OperacionNoPermitidaException("Debe iniciar sesión con una cuenta y sucursal activas.");
        }
    }

    private void exigirRol(RolUsuario rol) throws OperacionNoPermitidaException {
        exigirSesion();
        if (usuarioActual.getRol() != rol) {
            throw new OperacionNoPermitidaException("Esta operación requiere el rol " + rol + ".");
        }
    }

    private void exigirSucursal(Sucursal sucursal) throws OperacionNoPermitidaException {
        exigirSesion();
        if (usuarioActual.getRol() != RolUsuario.ADMINISTRADOR
                && usuarioActual.getSucursal().getIdSucursal() != sucursal.getIdSucursal()) {
            throw new OperacionNoPermitidaException("Solo puede consultar o atender pedidos de su sucursal.");
        }
    }

    public void registrarSucursal(Sucursal sucursal) throws OperacionNoPermitidaException {
        exigirRol(RolUsuario.ADMINISTRADOR);
        if (sucursal == null || sucursal.getIdSucursal() <= 0) {
            throw new OperacionNoPermitidaException("La sucursal debe tener un identificador positivo.");
        }
        for (Sucursal registrada : sucursales) {
            if (registrada.getIdSucursal() == sucursal.getIdSucursal()
                    || registrada.getNombre().equalsIgnoreCase(sucursal.getNombre())) {
                throw new OperacionNoPermitidaException("Ya existe una sucursal con ese código o nombre.");
            }
        }
        sucursales.add(sucursal);
        consecutivoSucursal = Math.max(consecutivoSucursal, sucursal.getIdSucursal() + 1);
    }

    public void registrarSucursal(String nombre, String direccion) throws OperacionNoPermitidaException {
        registrarSucursal(new Sucursal(consecutivoSucursal, nombre, direccion));
    }

    public void actualizarSucursal(int identificador, String nombre, String direccion)
            throws OperacionNoPermitidaException {
        exigirRol(RolUsuario.ADMINISTRADOR);
        for (Sucursal sucursal : sucursales) {
            if (sucursal.getIdSucursal() != identificador && sucursal.getNombre().equalsIgnoreCase(nombre.trim())) {
                throw new OperacionNoPermitidaException("Ese nombre ya pertenece a otra sucursal.");
            }
        }
        buscarSucursal(identificador).actualizarDatos(nombre, direccion);
    }

    public void desactivarSucursal(int identificador) throws OperacionNoPermitidaException {
        exigirRol(RolUsuario.ADMINISTRADOR);
        Sucursal sucursal = buscarSucursal(identificador);
        if (usuarioActual.getSucursal() == sucursal) {
            throw new OperacionNoPermitidaException("No puede desactivar su propia sucursal durante la sesión.");
        }
        for (Pedido pedido : pedidos) {
            if (pedido.getSucursal() == sucursal && pedido.getEstado() != EstadoPedido.ENTREGADO
                    && pedido.getEstado() != EstadoPedido.CANCELADO) {
                throw new OperacionNoPermitidaException("La sucursal tiene pedidos por atender o cancelar.");
            }
        }
        sucursal.desactivar();
    }

    public void registrarUsuario(Usuario usuario) throws OperacionNoPermitidaException {
        exigirRol(RolUsuario.ADMINISTRADOR);
        if (usuario == null || usuario.getIdUsuario() <= 0) {
            throw new OperacionNoPermitidaException("El usuario debe tener un identificador positivo.");
        }
        validarSucursalRegistrada(usuario.getSucursal());
        validarNombreUsuario(usuario.getNombreUsuario(), -1);
        for (Usuario registrado : usuarios) {
            if (registrado.getIdUsuario() == usuario.getIdUsuario()) {
                throw new OperacionNoPermitidaException("El código de usuario ya está registrado.");
            }
        }
        usuarios.add(usuario);
        consecutivoUsuario = Math.max(consecutivoUsuario, usuario.getIdUsuario() + 1);
    }

    public void registrarUsuario(String nombre, String usuario, String clave, RolUsuario rol,
            Sucursal sucursal) throws OperacionNoPermitidaException {
        registrarUsuario(new Usuario(consecutivoUsuario, nombre, usuario, clave, rol, sucursal));
    }

    private void validarNombreUsuario(String nombre, int identificador) throws OperacionNoPermitidaException {
        String nombreValidado = Validaciones.textoObligatorio(nombre, "el usuario");
        for (Usuario cuenta : usuarios) {
            if (cuenta.getIdUsuario() != identificador && cuenta.getNombreUsuario().equalsIgnoreCase(nombreValidado)) {
                throw new OperacionNoPermitidaException("El nombre de usuario ya está registrado.");
            }
        }
    }

    public void actualizarUsuario(int identificador, String nombre, String usuario, String nuevaClave,
            RolUsuario rol, Sucursal sucursal) throws OperacionNoPermitidaException {
        exigirRol(RolUsuario.ADMINISTRADOR);
        Usuario cuenta = buscarUsuario(identificador);
        if (cuenta == usuarioActual && (rol != RolUsuario.ADMINISTRADOR || sucursal != cuenta.getSucursal())) {
            throw new OperacionNoPermitidaException("No cambie su propio rol o sucursal durante la sesión.");
        }
        if (rol != cuenta.getRol() || sucursal != cuenta.getSucursal()) {
            for (Pedido pedido : pedidos) {
                if (pedido.getCajero() == cuenta && pedido.getEstado() == EstadoPedido.BORRADOR) {
                    throw new OperacionNoPermitidaException("Primero cobre o cancele los borradores antes de cambiar rol o sucursal.");
                }
            }
        }
        validarSucursalRegistrada(sucursal);
        validarNombreUsuario(usuario, identificador);
        if (nuevaClave != null && !nuevaClave.isEmpty()) {
            Validaciones.contrasenaValida(nuevaClave);
        }
        cuenta.actualizarDatos(nombre, usuario, rol, sucursal);
        if (nuevaClave != null && !nuevaClave.isEmpty()) {
            cuenta.cambiarContrasena(nuevaClave);
        }
    }

    public void desactivarUsuario(int identificador) throws OperacionNoPermitidaException {
        exigirRol(RolUsuario.ADMINISTRADOR);
        Usuario cuenta = buscarUsuario(identificador);
        if (cuenta == usuarioActual) {
            throw new OperacionNoPermitidaException("No puede desactivar su propia cuenta.");
        }
        for (Pedido pedido : pedidos) {
            if (pedido.getCajero() == cuenta && pedido.getEstado() == EstadoPedido.BORRADOR) {
                throw new OperacionNoPermitidaException("Primero cobre o cancele los borradores de este cajero.");
            }
        }
        cuenta.desactivar();
    }

    public void registrarArticulo(ArticuloVenta articulo) throws OperacionNoPermitidaException {
        exigirRol(RolUsuario.ADMINISTRADOR);
        if (articulo == null || articulo.getIdArticulo() <= 0) {
            throw new OperacionNoPermitidaException("El artículo debe tener un código positivo.");
        }
        for (ArticuloVenta registrado : catalogo) {
            if (registrado.getIdArticulo() == articulo.getIdArticulo()) {
                throw new OperacionNoPermitidaException("El código del artículo ya existe.");
            }
        }
        articulo.validarDisponible();
        if (articulo instanceof Combo) {
            validarProductosCombo((Combo) articulo);
        }
        catalogo.add(articulo);
        consecutivoArticulo = Math.max(consecutivoArticulo, articulo.getIdArticulo() + 1);
    }

    public void registrarProducto(String nombre, int precio, String descripcion, String categoria)
            throws OperacionNoPermitidaException {
        registrarArticulo(new Producto(consecutivoArticulo, nombre, precio, descripcion, categoria));
    }

    public void actualizarProducto(int identificador, String nombre, int precio, String descripcion,
            String categoria) throws OperacionNoPermitidaException {
        exigirRol(RolUsuario.ADMINISTRADOR);
        ArticuloVenta articulo = buscarArticulo(identificador);
        if (!(articulo instanceof Producto)) {
            throw new OperacionNoPermitidaException("Seleccione un producto individual.");
        }
        ((Producto) articulo).actualizarProducto(nombre, precio, descripcion, categoria);
    }

    public void guardarCombo(int identificador, String nombre, int precio, ArrayList<DetalleCombo> componentes)
            throws OperacionNoPermitidaException {
        exigirRol(RolUsuario.ADMINISTRADOR);
        Combo nuevoCombo = new Combo(identificador == 0 ? consecutivoArticulo : identificador, nombre, precio);
        for (DetalleCombo detalle : componentes) {
            nuevoCombo.agregarProducto(detalle.getProducto(), detalle.getCantidad());
        }
        nuevoCombo.validarDisponible();
        validarProductosCombo(nuevoCombo);
        if (identificador == 0) {
            registrarArticulo(nuevoCombo);
            return;
        }
        ArticuloVenta articulo = buscarArticulo(identificador);
        if (!(articulo instanceof Combo)) {
            throw new OperacionNoPermitidaException("Seleccione un combo.");
        }
        Combo combo = (Combo) articulo;
        // Se valida una copia completa antes de reemplazar los componentes originales.
        combo.actualizarDatos(nombre, precio);
        for (DetalleCombo detalle : combo.getComponentes()) {
            combo.quitarProducto(detalle.getProducto().getIdArticulo());
        }
        for (DetalleCombo detalle : nuevoCombo.getComponentes()) {
            combo.agregarProducto(detalle.getProducto(), detalle.getCantidad());
        }
    }

    private void validarProductosCombo(Combo combo) throws OperacionNoPermitidaException {
        for (Producto producto : combo.consultarProductos()) {
            if (buscarArticulo(producto.getIdArticulo()) != producto) {
                throw new OperacionNoPermitidaException("El combo debe usar productos del catálogo.");
            }
        }
    }

    public void desactivarArticulo(int identificador) throws OperacionNoPermitidaException {
        exigirRol(RolUsuario.ADMINISTRADOR);
        buscarArticulo(identificador).desactivar();
    }

    public Pedido crearPedido(String cliente, String fechaHora) throws OperacionNoPermitidaException {
        exigirRol(RolUsuario.CAJERO);
        Pedido pedido = new Pedido(consecutivoPedido, fechaHora, cliente, usuarioActual);
        pedidos.add(pedido);
        consecutivoPedido++;
        return pedido;
    }

    private Pedido exigirBorradorPropio(int identificador) throws OperacionNoPermitidaException {
        exigirRol(RolUsuario.CAJERO);
        Pedido pedido = buscarPedido(identificador);
        exigirSucursal(pedido.getSucursal());
        if (pedido.getCajero() != usuarioActual || pedido.getEstado() != EstadoPedido.BORRADOR) {
            throw new OperacionNoPermitidaException("Solo el cajero creador puede modificar o cobrar su borrador.");
        }
        return pedido;
    }

    public void agregarArticulo(int idPedido, int idArticulo, int cantidad, String observaciones)
            throws OperacionNoPermitidaException {
        exigirBorradorPropio(idPedido).agregarArticulo(buscarArticulo(idArticulo), cantidad, observaciones);
    }

    public void cambiarCantidad(int idPedido, int numeroLinea, int cantidad) throws OperacionNoPermitidaException {
        exigirBorradorPropio(idPedido).cambiarCantidad(numeroLinea, cantidad);
    }

    public void quitarDetalle(int idPedido, int numeroLinea) throws OperacionNoPermitidaException {
        exigirBorradorPropio(idPedido).quitarDetalle(numeroLinea);
    }

    public Factura cobrarPedido(int idPedido, int recibidoCentimos, double tasa, String fechaHora)
            throws OperacionNoPermitidaException {
        Pedido pedido = exigirBorradorPropio(idPedido);
        for (Factura factura : facturas) {
            if (factura.getPedido() == pedido) {
                throw new OperacionNoPermitidaException("El pedido ya tiene factura. Consulte su comprobante.");
            }
        }
        pedido.validarParaCobro();
        // Construir la factura valida el pago y los límites antes de confirmar la venta.
        Factura factura = new Factura(consecutivoFactura, pedido, recibidoCentimos, tasa, fechaHora);
        pedido.confirmar();
        facturas.add(factura);
        consecutivoFactura++;
        return factura;
    }

    public void cambiarEstadoPedido(int identificador, EstadoPedido nuevoEstado)
            throws OperacionNoPermitidaException {
        exigirSesion();
        Pedido pedido = buscarPedido(identificador);
        exigirSucursal(pedido.getSucursal());
        if (nuevoEstado == EstadoPedido.CANCELADO) {
            exigirBorradorPropio(identificador).cancelar();
        } else if (nuevoEstado == EstadoPedido.EN_PREPARACION) {
            exigirRol(RolUsuario.COCINA);
            pedido.iniciarPreparacion();
        } else if (nuevoEstado == EstadoPedido.LISTO) {
            exigirRol(RolUsuario.COCINA);
            pedido.marcarListo();
        } else if (nuevoEstado == EstadoPedido.ENTREGADO) {
            exigirRol(RolUsuario.CAJERO);
            pedido.entregar();
        } else {
            throw new OperacionNoPermitidaException("Ese cambio de estado no está permitido.");
        }
    }

    public ArrayList<Pedido> consultarPedidos(Sucursal sucursal) throws OperacionNoPermitidaException {
        validarSucursalRegistrada(sucursal);
        exigirSucursal(sucursal);
        ArrayList<Pedido> resultado = new ArrayList<>();
        for (Pedido pedido : pedidos) {
            if (pedido.getSucursal() == sucursal) {
                resultado.add(pedido);
            }
        }
        return resultado;
    }

    public ArrayList<Sucursal> consultarSucursales() throws OperacionNoPermitidaException {
        exigirSesion();
        return new ArrayList<>(sucursales);
    }

    public ArrayList<Usuario> consultarUsuarios() throws OperacionNoPermitidaException {
        exigirRol(RolUsuario.ADMINISTRADOR);
        return new ArrayList<>(usuarios);
    }

    public ArrayList<ArticuloVenta> consultarCatalogo() throws OperacionNoPermitidaException {
        exigirSesion();
        ArrayList<ArticuloVenta> resultado = new ArrayList<>(catalogo);
        Collections.sort(resultado);
        return resultado;
    }

    public Factura consultarFactura(int idPedido) throws OperacionNoPermitidaException {
        exigirSesion();
        Pedido pedido = buscarPedido(idPedido);
        exigirSucursal(pedido.getSucursal());
        if (usuarioActual.getRol() == RolUsuario.COCINA) {
            throw new OperacionNoPermitidaException("La consulta de facturas corresponde a caja o administración.");
        }
        for (Factura factura : facturas) {
            if (factura.getPedido() == pedido) {
                return factura;
            }
        }
        throw new OperacionNoPermitidaException("Este pedido todavía no tiene factura.");
    }

    private void validarSucursalRegistrada(Sucursal sucursal) throws OperacionNoPermitidaException {
        if (sucursal == null || buscarSucursal(sucursal.getIdSucursal()) != sucursal) {
            throw new OperacionNoPermitidaException("Seleccione una sucursal registrada.");
        }
    }

    Sucursal buscarSucursal(int identificador) throws OperacionNoPermitidaException {
        for (Sucursal sucursal : sucursales) {
            if (sucursal.getIdSucursal() == identificador) { return sucursal; }
        }
        throw new OperacionNoPermitidaException("No se encontró la sucursal.");
    }

    Usuario buscarUsuario(int identificador) throws OperacionNoPermitidaException {
        for (Usuario usuario : usuarios) {
            if (usuario.getIdUsuario() == identificador) { return usuario; }
        }
        throw new OperacionNoPermitidaException("No se encontró el usuario.");
    }

    ArticuloVenta buscarArticulo(int identificador) throws OperacionNoPermitidaException {
        for (ArticuloVenta articulo : catalogo) {
            if (articulo.getIdArticulo() == identificador) { return articulo; }
        }
        throw new OperacionNoPermitidaException("No se encontró el artículo.");
    }

    Pedido buscarPedido(int identificador) throws OperacionNoPermitidaException {
        for (Pedido pedido : pedidos) {
            if (pedido.getIdPedido() == identificador) { return pedido; }
        }
        throw new OperacionNoPermitidaException("No se encontró el pedido.");
    }
}
