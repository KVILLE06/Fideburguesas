/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package fideburguesas;

import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

/**
 *
 * @author kevin
 */
public class BaseDatos implements AutoCloseable, HiloServidorPOS.Guardado {

    private final Connection conexion;

    public BaseDatos(String direccion, String usuario, String contrasena)
            throws ClassNotFoundException, SQLException {
        Class.forName("com.mysql.cj.jdbc.Driver");
        String separador = direccion.contains("?") ? "&" : "?";
        conexion = DriverManager.getConnection(direccion + separador
                + "connectTimeout=4000&socketTimeout=6000", usuario, contrasena);
        try (Statement consulta = conexion.createStatement();
                ResultSet resultado = consulta.executeQuery(
                        "SELECT GET_LOCK(SHA2(CONCAT('FideBurguesas:', DATABASE()), 256), 0)")) {
            if (!resultado.next() || resultado.getInt(1) != 1) {
                throw new SQLException("Otro servidor de FideBurguesas ya usa esta base.");
            }
        } catch (SQLException error) {
            conexion.close();
            throw error;
        }
    }

    public SistemaPOS cargar(ArchivoDatos archivoAnterior)
            throws SQLException, IOException, ClassNotFoundException, OperacionNoPermitidaException {
        SistemaPOS sistema = new SistemaPOS(false);
        cargarSucursales(sistema);
        if (sistema.sucursalesGuardadas().isEmpty()) {
            sistema = archivoAnterior.cargar();
            guardar(sistema);
            return sistema;
        }
        cargarUsuarios(sistema);
        cargarCatalogo(sistema);
        cargarPedidos(sistema);
        cargarFacturas(sistema);
        return sistema;
    }

    private void cargarSucursales(SistemaPOS sistema)
            throws SQLException, OperacionNoPermitidaException {
        try (Statement consulta = conexion.createStatement();
                ResultSet filas = consulta.executeQuery("SELECT * FROM sucursales ORDER BY id")) {
            while (filas.next()) {
                Sucursal sucursal = new Sucursal(filas.getInt("id"), filas.getString("nombre"),
                        filas.getString("direccion"));
                if (!filas.getBoolean("activa")) {
                    sucursal.desactivar();
                }
                sistema.cargarSucursal(sucursal);
            }
        }
    }

    private void cargarUsuarios(SistemaPOS sistema)
            throws SQLException, OperacionNoPermitidaException {
        try (Statement consulta = conexion.createStatement();
                ResultSet filas = consulta.executeQuery("SELECT * FROM usuarios ORDER BY id")) {
            while (filas.next()) {
                Usuario usuario = new Usuario(filas.getInt("id"), filas.getString("nombre_completo"),
                        filas.getString("nombre_usuario"), filas.getString("contrasena_hash"),
                        filas.getString("sal"), RolUsuario.valueOf(filas.getString("rol")),
                        sistema.buscarSucursal(filas.getInt("sucursal_id")), filas.getBoolean("activo"));
                sistema.cargarUsuario(usuario);
            }
        }
    }

    private void cargarCatalogo(SistemaPOS sistema)
            throws SQLException, OperacionNoPermitidaException {
        try (Statement consulta = conexion.createStatement();
                ResultSet filas = consulta.executeQuery("SELECT * FROM articulos ORDER BY id")) {
            while (filas.next()) {
                int identificador = filas.getInt("id");
                String nombre = filas.getString("nombre");
                int precio = filas.getInt("precio_centimos");
                ArticuloVenta articulo;
                if ("COMBO".equals(filas.getString("tipo"))) {
                    articulo = new Combo(identificador, nombre, precio);
                } else {
                    articulo = new Producto(identificador, nombre, precio,
                            filas.getString("descripcion"), filas.getString("categoria"));
                }
                if (!filas.getBoolean("activo")) {
                    articulo.desactivar();
                }
                sistema.cargarArticulo(articulo);
            }
        }
        try (Statement consulta = conexion.createStatement();
                ResultSet filas = consulta.executeQuery(
                        "SELECT * FROM componentes_combo ORDER BY combo_id, posicion")) {
            while (filas.next()) {
                Combo combo = (Combo) sistema.buscarArticulo(filas.getInt("combo_id"));
                Producto producto = (Producto) sistema.buscarArticulo(filas.getInt("producto_id"));
                combo.cargarComponente(new DetalleCombo(filas.getInt("cantidad"), producto));
            }
        }
    }

    private void cargarPedidos(SistemaPOS sistema)
            throws SQLException, OperacionNoPermitidaException {
        try (Statement consulta = conexion.createStatement();
                ResultSet filas = consulta.executeQuery("SELECT * FROM pedidos ORDER BY id")) {
            while (filas.next()) {
                Pedido pedido = new Pedido(filas.getInt("id"), filas.getString("fecha_hora"),
                        filas.getString("cliente"), sistema.buscarUsuario(filas.getInt("cajero_id")),
                        sistema.buscarSucursal(filas.getInt("sucursal_id")),
                        EstadoPedido.valueOf(filas.getString("estado")), filas.getInt("siguiente_linea"));
                sistema.cargarPedido(pedido);
            }
        }
        try (Statement consulta = conexion.createStatement();
                ResultSet filas = consulta.executeQuery("SELECT * FROM detalles_pedido ORDER BY pedido_id, linea")) {
            while (filas.next()) {
                Pedido pedido = sistema.buscarPedido(filas.getInt("pedido_id"));
                pedido.cargarDetalle(new DetallePedido(filas.getInt("linea"),
                        sistema.buscarArticulo(filas.getInt("articulo_id")), filas.getString("nombre_articulo"),
                        filas.getInt("precio_centimos"), filas.getInt("cantidad"), filas.getString("observaciones")));
            }
        }
        try (Statement consulta = conexion.createStatement();
                ResultSet filas = consulta.executeQuery(
                        "SELECT * FROM componentes_pedido ORDER BY pedido_id, linea, posicion")) {
            while (filas.next()) {
                Pedido pedido = sistema.buscarPedido(filas.getInt("pedido_id"));
                DetallePedido detalle = pedido.buscarDetalle(filas.getInt("linea"));
                Producto producto = (Producto) sistema.buscarArticulo(filas.getInt("producto_id"));
                detalle.cargarComponente(producto, new ComponenteCocina(filas.getString("nombre_producto"),
                        filas.getInt("cantidad_por_unidad")));
            }
        }
    }

    private void cargarFacturas(SistemaPOS sistema)
            throws SQLException, OperacionNoPermitidaException {
        try (Statement consulta = conexion.createStatement();
                ResultSet filas = consulta.executeQuery("SELECT * FROM facturas ORDER BY numero")) {
            while (filas.next()) {
                Factura factura = new Factura(filas.getInt("numero"),
                        sistema.buscarPedido(filas.getInt("pedido_id")), filas.getString("fecha_hora"),
                        filas.getString("cliente"), filas.getString("cajero"), filas.getString("sucursal"),
                        filas.getString("desglose"), filas.getDouble("tasa_impuesto"),
                        filas.getInt("subtotal_centimos"), filas.getInt("impuesto_centimos"),
                        filas.getInt("total_centimos"), filas.getInt("recibido_centimos"),
                        filas.getInt("vuelto_centimos"));
                sistema.cargarFactura(factura);
            }
        }
    }

    @Override
    public synchronized void guardar(SistemaPOS sistema) throws IOException {
        try {
            conexion.setAutoCommit(false);
            try {
                // Las tablas se actualizan juntas para conservar los vínculos y los montos de cada pedido.
                limpiarTablas();
                guardarSucursalesYUsuarios(sistema);
                guardarCatalogo(sistema);
                guardarPedidos(sistema);
                guardarFacturas(sistema);
                conexion.commit();
            } catch (SQLException error) {
                conexion.rollback();
                throw error;
            }
        } catch (SQLException error) {
            throw new IOException("No se pudieron guardar los datos en MySQL.", error);
        }
    }

    private void limpiarTablas() throws SQLException {
        try (Statement consulta = conexion.createStatement()) {
            consulta.executeUpdate("DELETE FROM facturas");
            consulta.executeUpdate("DELETE FROM componentes_pedido");
            consulta.executeUpdate("DELETE FROM detalles_pedido");
            consulta.executeUpdate("DELETE FROM pedidos");
            consulta.executeUpdate("DELETE FROM componentes_combo");
            consulta.executeUpdate("DELETE FROM articulos");
            consulta.executeUpdate("DELETE FROM usuarios");
            consulta.executeUpdate("DELETE FROM sucursales");
        }
    }

    private void guardarSucursalesYUsuarios(SistemaPOS sistema) throws SQLException {
        try (PreparedStatement consulta = conexion.prepareStatement(
                "INSERT INTO sucursales (id, nombre, direccion, activa) VALUES (?, ?, ?, ?)")) {
            for (Sucursal sucursal : sistema.sucursalesGuardadas()) {
                agregarFila(consulta, sucursal.getIdSucursal(), sucursal.getNombre(),
                        sucursal.getDireccion(), sucursal.isActiva());
            }
            consulta.executeBatch();
        }
        try (PreparedStatement consulta = conexion.prepareStatement(
                "INSERT INTO usuarios (id, nombre_completo, nombre_usuario, contrasena_hash, sal, "
                + "rol, sucursal_id, activo) VALUES (?, ?, ?, ?, ?, ?, ?, ?)")) {
            for (Usuario usuario : sistema.usuariosGuardados()) {
                usuario.protegerContrasena();
                agregarFila(consulta, usuario.getIdUsuario(), usuario.getNombreCompleto(),
                        usuario.getNombreUsuario(), usuario.getHashContrasena(), usuario.getSalContrasena(),
                        usuario.getRol().name(), usuario.getSucursal().getIdSucursal(), usuario.isActivo());
            }
            consulta.executeBatch();
        }
    }

    private void guardarCatalogo(SistemaPOS sistema) throws SQLException {
        ArrayList<ArticuloVenta> catalogo = sistema.catalogoGuardado();
        try (PreparedStatement consulta = conexion.prepareStatement(
                "INSERT INTO articulos (id, tipo, nombre, precio_centimos, activo, descripcion, categoria) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)")) {
            for (ArticuloVenta articulo : catalogo) {
                if (articulo instanceof Producto) {
                    Producto producto = (Producto) articulo;
                    agregarFila(consulta, producto.getIdArticulo(), "PRODUCTO", producto.getNombre(),
                            producto.getPrecioCentimos(), producto.isActivo(), producto.getDescripcion(),
                            producto.getCategoria());
                } else {
                    agregarFila(consulta, articulo.getIdArticulo(), "COMBO", articulo.getNombre(),
                            articulo.getPrecioCentimos(), articulo.isActivo(), null, null);
                }
            }
            consulta.executeBatch();
        }
        try (PreparedStatement consulta = conexion.prepareStatement(
                "INSERT INTO componentes_combo (combo_id, posicion, producto_id, cantidad) VALUES (?, ?, ?, ?)")) {
            for (ArticuloVenta articulo : catalogo) {
                if (articulo instanceof Combo) {
                    int posicion = 0;
                    for (DetalleCombo detalle : ((Combo) articulo).getComponentes()) {
                        agregarFila(consulta, articulo.getIdArticulo(), ++posicion,
                                detalle.getProducto().getIdArticulo(), detalle.getCantidad());
                    }
                }
            }
            consulta.executeBatch();
        }
    }

    private void guardarPedidos(SistemaPOS sistema) throws SQLException {
        try (PreparedStatement pedidos = conexion.prepareStatement(
                "INSERT INTO pedidos (id, fecha_hora, cliente, cajero_id, sucursal_id, estado, siguiente_linea) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)");
                PreparedStatement detalles = conexion.prepareStatement(
                        "INSERT INTO detalles_pedido (pedido_id, linea, articulo_id, nombre_articulo, "
                        + "precio_centimos, cantidad, observaciones) VALUES (?, ?, ?, ?, ?, ?, ?)");
                PreparedStatement componentes = conexion.prepareStatement(
                        "INSERT INTO componentes_pedido (pedido_id, linea, posicion, producto_id, "
                        + "nombre_producto, cantidad_por_unidad) VALUES (?, ?, ?, ?, ?, ?)")) {
            for (Pedido pedido : sistema.pedidosGuardados()) {
                int identificador = pedido.getIdPedido();
                agregarFila(pedidos, identificador, pedido.getFechaHora(), pedido.getNombreCliente(),
                        pedido.getCajero().getIdUsuario(), pedido.getSucursal().getIdSucursal(),
                        pedido.getEstado().name(), pedido.getConsecutivoLinea());
                for (DetallePedido detalle : pedido.getDetalles()) {
                    agregarFila(detalles, identificador, detalle.getNumeroLinea(),
                            detalle.getArticulo().getIdArticulo(), detalle.getNombreArticulo(),
                            detalle.getPrecioUnitarioCentimos(), detalle.getCantidad(), detalle.getObservaciones());
                    guardarComponentes(componentes, identificador, detalle);
                }
            }
            pedidos.executeBatch();
            detalles.executeBatch();
            componentes.executeBatch();
        }
    }

    private void guardarComponentes(PreparedStatement consulta, int pedido, DetallePedido detalle)
            throws SQLException {
        ArrayList<ComponenteCocina> componentes = detalle.getComponentesCocina();
        ArrayList<Producto> productos = detalle.getProductosOriginales();
        if (componentes.size() != productos.size()) {
            throw new SQLException("Una línea del pedido tiene un desglose incompleto.");
        }
        for (int posicion = 0; posicion < componentes.size(); posicion++) {
            ComponenteCocina componente = componentes.get(posicion);
            agregarFila(consulta, pedido, detalle.getNumeroLinea(), posicion + 1,
                    productos.get(posicion).getIdArticulo(), componente.getNombreProducto(),
                    componente.getCantidadPorUnidad());
        }
    }

    private void guardarFacturas(SistemaPOS sistema) throws SQLException {
        try (PreparedStatement consulta = conexion.prepareStatement(
                "INSERT INTO facturas (numero, pedido_id, fecha_hora, cliente, cajero, sucursal, "
                + "desglose, tasa_impuesto, subtotal_centimos, impuesto_centimos, total_centimos, "
                + "recibido_centimos, vuelto_centimos) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)")) {
            for (Factura factura : sistema.facturasGuardadas()) {
                agregarFila(consulta, factura.getNumeroFactura(), factura.getPedido().getIdPedido(),
                        factura.getFechaHora(), factura.getCliente(), factura.getNombreCajero(),
                        factura.getNombreSucursal(), factura.getDesglose(), factura.getTasaImpuesto(),
                        factura.getSubtotalCentimos(), factura.getImpuestoCentimos(), factura.calcularTotal(),
                        factura.getMontoRecibidoCentimos(), factura.calcularVuelto());
            }
            consulta.executeBatch();
        }
    }

    private void agregarFila(PreparedStatement consulta, Object... columnas) throws SQLException {
        for (int posicion = 0; posicion < columnas.length; posicion++) {
            consulta.setObject(posicion + 1, columnas[posicion]);
        }
        consulta.addBatch();
    }

    @Override
    public synchronized void close() throws SQLException {
        conexion.close();
    }
}