/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package fideburguesas;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.ObjectInputFilter;
import java.io.ObjectInputStream;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.util.ArrayList;

/**
 *
 * @author kevin
 */
public class ConexionPOS {

    private final String direccion;
    private final int puerto;
    private String sesion = "";
    private Usuario usuarioActual;

    public ConexionPOS(String direccion, int puerto) {
        this.direccion = direccion;
        this.puerto = puerto;
    }

    public Usuario iniciarSesion(String usuario, String contrasena) throws AutenticacionException {
        try {
            usuarioActual = (Usuario) consultar("iniciarSesion", usuario, contrasena);
            return usuarioActual;
        } catch (OperacionNoPermitidaException error) {
            throw new AutenticacionException(error.getMessage());
        }
    }

    public void cerrarSesion() {
        try {
            if (!sesion.isEmpty()) {
                consultar("cerrarSesion");
            }
        } catch (OperacionNoPermitidaException error) {
            // Se descarta la sesión local aunque el servidor ya se haya cerrado.
        } finally {
            sesion = "";
            usuarioActual = null;
        }
    }

    public Usuario getUsuarioActual() {
        return usuarioActual;
    }

    public void guardarCambios() throws OperacionNoPermitidaException {
        consultar("guardarCambios");
    }

    public ArrayList<Sucursal> consultarSucursales() throws OperacionNoPermitidaException {
        return consultarLista("consultarSucursales");
    }

    public ArrayList<Usuario> consultarUsuarios() throws OperacionNoPermitidaException {
        return consultarLista("consultarUsuarios");
    }

    public ArrayList<ArticuloVenta> consultarCatalogo() throws OperacionNoPermitidaException {
        return consultarLista("consultarCatalogo");
    }

    public ArrayList<Pedido> consultarPedidos(Sucursal sucursal) throws OperacionNoPermitidaException {
        return consultarLista("consultarPedidos", sucursal.getIdSucursal());
    }

    public Pedido consultarPedido(int identificador) throws OperacionNoPermitidaException {
        return (Pedido) consultar("consultarPedido", identificador);
    }

    public Factura consultarFactura(int identificador) throws OperacionNoPermitidaException {
        return (Factura) consultar("consultarFactura", identificador);
    }

    public void registrarSucursal(String nombre, String direccion)
            throws OperacionNoPermitidaException {
        consultar("registrarSucursal", nombre, direccion);
    }

    public void actualizarSucursal(int identificador, String nombre, String direccion)
            throws OperacionNoPermitidaException {
        consultar("actualizarSucursal", identificador, nombre, direccion);
    }

    public void desactivarSucursal(int identificador) throws OperacionNoPermitidaException {
        consultar("desactivarSucursal", identificador);
    }

    public void registrarUsuario(String nombre, String usuario, String clave, RolUsuario rol,
            Sucursal sucursal) throws OperacionNoPermitidaException {
        consultar("registrarUsuario", nombre, usuario, clave, rol.name(), sucursal.getIdSucursal());
    }

    public void actualizarUsuario(int identificador, String nombre, String usuario, String clave,
            RolUsuario rol, Sucursal sucursal) throws OperacionNoPermitidaException {
        consultar("actualizarUsuario", identificador, nombre, usuario, clave, rol.name(),
                sucursal.getIdSucursal());
    }

    public void desactivarUsuario(int identificador) throws OperacionNoPermitidaException {
        consultar("desactivarUsuario", identificador);
    }

    public void registrarProducto(String nombre, int precio, String descripcion, String categoria)
            throws OperacionNoPermitidaException {
        consultar("registrarProducto", nombre, precio, descripcion, categoria);
    }

    public void actualizarProducto(int identificador, String nombre, int precio, String descripcion,
            String categoria) throws OperacionNoPermitidaException {
        consultar("actualizarProducto", identificador, nombre, precio, descripcion, categoria);
    }

    public void guardarCombo(int identificador, String nombre, int precio, ArrayList<DetalleCombo> componentes)
            throws OperacionNoPermitidaException {
        ArrayList<Object> datos = new ArrayList<>();
        datos.add(identificador);
        datos.add(nombre);
        datos.add(precio);
        datos.add(componentes.size());
        for (DetalleCombo detalle : componentes) {
            datos.add(detalle.getProducto().getIdArticulo());
            datos.add(detalle.getCantidad());
        }
        consultar("guardarCombo", datos.toArray());
    }

    public void desactivarArticulo(int identificador) throws OperacionNoPermitidaException {
        consultar("desactivarArticulo", identificador);
    }

    public Pedido crearPedido(String cliente, String fecha) throws OperacionNoPermitidaException {
        return (Pedido) consultar("crearPedido", cliente, fecha);
    }

    public Pedido agregarArticulo(int pedido, int articulo, int cantidad, String observaciones)
            throws OperacionNoPermitidaException {
        return (Pedido) consultar("agregarArticulo", pedido, articulo, cantidad, observaciones);
    }

    public Pedido cambiarCantidad(int pedido, int linea, int cantidad)
            throws OperacionNoPermitidaException {
        return (Pedido) consultar("cambiarCantidad", pedido, linea, cantidad);
    }

    public Pedido quitarDetalle(int pedido, int linea) throws OperacionNoPermitidaException {
        return (Pedido) consultar("quitarDetalle", pedido, linea);
    }

    public Pedido cambiarEstadoPedido(int pedido, EstadoPedido estado)
            throws OperacionNoPermitidaException {
        return (Pedido) consultar("cambiarEstadoPedido", pedido, estado.name());
    }

    public Factura cobrarPedido(int pedido, int recibido, double tasa, String fecha)
            throws OperacionNoPermitidaException {
        return (Factura) consultar("cobrarPedido", pedido, recibido, tasa, fecha);
    }

    @SuppressWarnings("unchecked")
    private <Dato> ArrayList<Dato> consultarLista(String operacion, Object... argumentos)
            throws OperacionNoPermitidaException {
        return (ArrayList<Dato>) consultar(operacion, argumentos);
    }

    private Object consultar(String operacion, Object... argumentos) throws OperacionNoPermitidaException {
        try (Socket conexion = new Socket()) {
            conexion.connect(new InetSocketAddress(direccion, puerto), 4000);
            conexion.setSoTimeout(8000);
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            DataOutputStream salida = new DataOutputStream(bytes);
            salida.writeUTF(operacion);
            salida.writeUTF(sesion);
            for (Object argumento : argumentos) {
                if (argumento instanceof Integer) {
                    salida.writeInt((Integer) argumento);
                } else if (argumento instanceof Double) {
                    salida.writeDouble((Double) argumento);
                } else {
                    salida.writeUTF(argumento == null ? "" : (String) argumento);
                }
            }
            salida.flush();
            if (bytes.size() > HiloServidorPOS.TAMANO_MAXIMO) {
                throw new OperacionNoPermitidaException("La solicitud contiene demasiados datos.");
            }
            DataOutputStream salidaRed = new DataOutputStream(conexion.getOutputStream());
            salidaRed.writeInt(bytes.size());
            bytes.writeTo(salidaRed);
            salidaRed.flush();

            ObjectInputStream entrada = new ObjectInputStream(conexion.getInputStream());
            entrada.setObjectInputFilter(ObjectInputFilter.Config.createFilter(
                    "maxdepth=24;maxrefs=100000;maxarray=50000;java.lang.Object;java.lang.Enum;"
                    + "java.util.ArrayList;fideburguesas.Usuario;fideburguesas.Sucursal;"
                    + "fideburguesas.ArticuloVenta;fideburguesas.Producto;fideburguesas.Combo;"
                    + "fideburguesas.DetalleCombo;fideburguesas.Pedido;fideburguesas.DetallePedido;"
                    + "fideburguesas.ComponenteCocina;fideburguesas.Factura;"
                    + "fideburguesas.RolUsuario;fideburguesas.EstadoPedido;!*"));
            String mensaje = entrada.readUTF();
            if (!mensaje.isEmpty()) {
                throw new OperacionNoPermitidaException(mensaje);
            }
            String nuevaSesion = entrada.readUTF();
            Object dato = entrada.readObject();
            if (operacion.equals("iniciarSesion")) {
                sesion = nuevaSesion;
            }
            return dato;
        } catch (IOException | ClassNotFoundException error) {
            throw new OperacionNoPermitidaException(
                    "No se recibió confirmación del servidor. Actualice los datos antes de reintentar.");
        }
    }
}