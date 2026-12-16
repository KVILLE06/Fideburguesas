/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package fideburguesas;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.HashMap;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;

/**
 *
 * @author kevin
 */
public class HiloServidorPOS extends Thread {

    public interface Guardado {
        void guardar(SistemaPOS sistema) throws IOException;
    }

    static final int TAMANO_MAXIMO = 262144;

    private final ServerSocket servidor;
    private final JTextArea eventos;
    private final Guardado guardado;
    private final HashMap<String, Integer> sesiones = new HashMap<>();
    private final java.security.SecureRandom generadorSesiones = new java.security.SecureRandom();
    private SistemaPOS sistema;
    private byte[] estadoGuardado;

    public HiloServidorPOS(String direccion, int puerto, SistemaPOS sistema, Guardado guardado,
            JTextArea eventos) throws IOException {
        this.sistema = sistema;
        this.guardado = guardado;
        this.eventos = eventos;
        estadoGuardado = serializar(sistema);
        generadorSesiones.nextBytes(new byte[24]);
        servidor = new ServerSocket();
        try {
            servidor.bind(new InetSocketAddress(direccion, puerto));
        } catch (IOException error) {
            servidor.close();
            throw error;
        }
    }

    public int getPuerto() {
        return servidor.getLocalPort();
    }

    public void cerrarServidor() throws IOException {
        servidor.close();
    }

    @Override
    public void run() {
        registrarEvento("Servidor en escucha en el puerto " + getPuerto() + ".");
        while (!servidor.isClosed()) {
            try {
                Socket conexion = servidor.accept();
                Thread hiloCliente = new Thread(new Runnable() {
                    @Override
                    public void run() {
                        atender(conexion);
                    }
                });
                hiloCliente.start();
            } catch (IOException error) {
                if (!servidor.isClosed()) {
                    registrarEvento("Se interrumpió la recepción de conexiones.");
                    break;
                }
            }
        }
    }

    private void atender(Socket conexion) {
        try (Socket cliente = conexion) {
            cliente.setSoTimeout(5000);
            DataInputStream entradaRed = new DataInputStream(cliente.getInputStream());
            int longitud = entradaRed.readInt();
            if (longitud < 1 || longitud > TAMANO_MAXIMO) {
                return;
            }
            byte[] datos = new byte[longitud];
            entradaRed.readFully(datos);
            DataInputStream entrada = new DataInputStream(new ByteArrayInputStream(datos));
            cliente.getOutputStream().write(procesar(entrada));
            cliente.getOutputStream().flush();
        } catch (IOException error) {
            registrarEvento("La conexión se cerró antes de terminar la solicitud.");
        }
    }

    private synchronized byte[] procesar(DataInputStream entrada) throws IOException {
        String operacion = entrada.readUTF();
        String sesion = entrada.readUTF();
        try {
            if (operacion.equals("iniciarSesion")) {
                Usuario usuario = sistema.iniciarSesion(entrada.readUTF(), entrada.readUTF());
                byte[] clave = new byte[24];
                generadorSesiones.nextBytes(clave);
                String claveSesion = java.util.HexFormat.of().formatHex(clave);
                sesiones.put(claveSesion, usuario.getIdUsuario());
                registrarEvento("Sesión iniciada. Rol: " + usuario.getRol() + ".");
                return responder("", claveSesion, usuario.copiaParaCliente());
            }
            if (operacion.equals("cerrarSesion")) {
                sesiones.remove(sesion);
                return responder("", "", null);
            }

            Integer identificador = sesiones.get(sesion);
            if (identificador == null) {
                return responder("Inicie sesión para continuar.", "", null);
            }
            sistema.activarSesion(identificador);
            switch (operacion) {
                case "consultarSucursales":
                    return responder("", "", sistema.consultarSucursales());
                case "consultarUsuarios":
                    return responder("", "", usuariosParaCliente());
                case "consultarCatalogo":
                    return responder("", "", sistema.consultarCatalogo());
                case "consultarPedidos":
                    return responder("", "", pedidosParaCliente(entrada.readInt()));
                case "consultarPedido":
                    return responder("", "", sistema.consultarPedido(entrada.readInt()).copiaParaCliente());
                case "consultarFactura":
                    return responder("", "", sistema.consultarFactura(entrada.readInt()).copiaParaCliente());
                default:
                    Object dato = aplicarCambio(operacion, entrada);
                    registrarEvento("Operación guardada: " + operacion + ".");
                    return responder("", "", dato);
            }
        } catch (OperacionNoPermitidaException | AutenticacionException error) {
            return responder(error.getMessage(), "", null);
        } catch (IllegalArgumentException error) {
            return responder("La solicitud contiene datos incorrectos.", "", null);
        } finally {
            sistema.cerrarSesion();
        }
    }

    private Object aplicarCambio(String operacion, DataInputStream entrada)
            throws OperacionNoPermitidaException, IOException {
        try {
            Object resultado = cambiar(operacion, entrada);
            byte[] estadoNuevo = serializar(sistema);
            guardado.guardar(sistema);
            estadoGuardado = estadoNuevo;
            return resultado;
        } catch (OperacionNoPermitidaException | IllegalArgumentException error) {
            restaurarEstado();
            throw error;
        } catch (IOException error) {
            restaurarEstado();
            registrarEvento("No se guardó la operación " + operacion + ".");
            throw new OperacionNoPermitidaException("No se pudo guardar el cambio. Revise el servidor.");
        }
    }

    private Object cambiar(String operacion, DataInputStream entrada)
            throws OperacionNoPermitidaException, IOException {
        switch (operacion) {
            case "guardarCambios":
                break;
            case "registrarSucursal":
                sistema.registrarSucursal(entrada.readUTF(), entrada.readUTF());
                break;
            case "actualizarSucursal":
                sistema.actualizarSucursal(entrada.readInt(), entrada.readUTF(), entrada.readUTF());
                break;
            case "desactivarSucursal":
                sistema.desactivarSucursal(entrada.readInt());
                break;
            case "registrarUsuario":
                sistema.registrarUsuario(entrada.readUTF(), entrada.readUTF(), entrada.readUTF(),
                        RolUsuario.valueOf(entrada.readUTF()), sistema.buscarSucursal(entrada.readInt()));
                break;
            case "actualizarUsuario":
                sistema.actualizarUsuario(entrada.readInt(), entrada.readUTF(), entrada.readUTF(),
                        entrada.readUTF(), RolUsuario.valueOf(entrada.readUTF()),
                        sistema.buscarSucursal(entrada.readInt()));
                break;
            case "desactivarUsuario":
                sistema.desactivarUsuario(entrada.readInt());
                break;
            case "registrarProducto":
                sistema.registrarProducto(entrada.readUTF(), entrada.readInt(), entrada.readUTF(),
                        entrada.readUTF());
                break;
            case "actualizarProducto":
                sistema.actualizarProducto(entrada.readInt(), entrada.readUTF(), entrada.readInt(),
                        entrada.readUTF(), entrada.readUTF());
                break;
            case "guardarCombo":
                guardarCombo(entrada);
                break;
            case "desactivarArticulo":
                sistema.desactivarArticulo(entrada.readInt());
                break;
            case "crearPedido":
                return sistema.crearPedido(entrada.readUTF(), entrada.readUTF()).copiaParaCliente();
            case "agregarArticulo": {
                int pedido = entrada.readInt();
                sistema.agregarArticulo(pedido, entrada.readInt(), entrada.readInt(), entrada.readUTF());
                return sistema.consultarPedido(pedido).copiaParaCliente();
            }
            case "cambiarCantidad": {
                int pedido = entrada.readInt();
                sistema.cambiarCantidad(pedido, entrada.readInt(), entrada.readInt());
                return sistema.consultarPedido(pedido).copiaParaCliente();
            }
            case "quitarDetalle": {
                int pedido = entrada.readInt();
                sistema.quitarDetalle(pedido, entrada.readInt());
                return sistema.consultarPedido(pedido).copiaParaCliente();
            }
            case "cambiarEstadoPedido": {
                int pedido = entrada.readInt();
                sistema.cambiarEstadoPedido(pedido, EstadoPedido.valueOf(entrada.readUTF()));
                return sistema.consultarPedido(pedido).copiaParaCliente();
            }
            case "cobrarPedido":
                return sistema.cobrarPedido(entrada.readInt(), entrada.readInt(), entrada.readDouble(),
                        entrada.readUTF()).copiaParaCliente();
            default:
                throw new OperacionNoPermitidaException("La operación solicitada no existe.");
        }
        return null;
    }

    private void guardarCombo(DataInputStream entrada) throws IOException, OperacionNoPermitidaException {
        int identificador = entrada.readInt();
        String nombre = entrada.readUTF();
        int precio = entrada.readInt();
        int cantidadComponentes = entrada.readInt();
        if (cantidadComponentes < 0 || cantidadComponentes > entrada.available() / 8) {
            throw new OperacionNoPermitidaException("Revise los componentes del combo.");
        }
        ArrayList<DetalleCombo> componentes = new ArrayList<>();
        for (int numero = 0; numero < cantidadComponentes; numero++) {
            ArticuloVenta articulo = sistema.buscarArticulo(entrada.readInt());
            int cantidad = entrada.readInt();
            if (!(articulo instanceof Producto)) {
                throw new OperacionNoPermitidaException("El combo debe usar productos del catálogo.");
            }
            componentes.add(new DetalleCombo((Producto) articulo, cantidad));
        }
        sistema.guardarCombo(identificador, nombre, precio, componentes);
    }

    private ArrayList<Usuario> usuariosParaCliente() throws OperacionNoPermitidaException {
        ArrayList<Usuario> usuarios = new ArrayList<>();
        for (Usuario usuario : sistema.consultarUsuarios()) {
            usuarios.add(usuario.copiaParaCliente());
        }
        return usuarios;
    }

    private ArrayList<Pedido> pedidosParaCliente(int sucursal) throws OperacionNoPermitidaException {
        ArrayList<Pedido> pedidos = new ArrayList<>();
        for (Pedido pedido : sistema.consultarPedidos(sistema.buscarSucursal(sucursal))) {
            pedidos.add(pedido.copiaParaCliente());
        }
        return pedidos;
    }

    private byte[] responder(String mensaje, String sesion, Object dato) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream salida = new ObjectOutputStream(bytes)) {
            salida.writeUTF(mensaje);
            if (mensaje.isEmpty()) {
                salida.writeUTF(sesion);
                salida.writeObject(dato);
            }
        }
        return bytes.toByteArray();
    }

    private byte[] serializar(SistemaPOS estado) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream salida = new ObjectOutputStream(bytes)) {
            salida.writeObject(estado);
        }
        return bytes.toByteArray();
    }

    private void restaurarEstado() throws IOException {
        // Se restaura la última versión guardada si la operación no se confirma.
        try (ObjectInputStream entrada = new ObjectInputStream(new ByteArrayInputStream(estadoGuardado))) {
            sistema = (SistemaPOS) entrada.readObject();
        } catch (ClassNotFoundException error) {
            throw new IOException("No se pudo restaurar el último estado guardado.", error);
        }
    }

    private void registrarEvento(String texto) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                eventos.append(texto + "\n");
                eventos.setCaretPosition(eventos.getDocument().getLength());
            }
        });
    }
}