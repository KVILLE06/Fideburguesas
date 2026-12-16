/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package fideburguesas;

import java.io.Serializable;
import java.util.ArrayList;

/**
 *
 * @author kevin
 */
public class Pedido implements Serializable {
    private static final long serialVersionUID = 1L;
    private int idPedido;
    private String fechaHora;
    private String nombreCliente;
    private Usuario cajero;
    private Sucursal sucursal;
    private EstadoPedido estado;
    private ArrayList<DetallePedido> detalles = new ArrayList<>();
    private int consecutivoLinea = 1;

    public Pedido(int idPedido, String fechaHora, String nombreCliente, Usuario cajero)
            throws OperacionNoPermitidaException {
        this.idPedido = idPedido;
        this.fechaHora = Validaciones.textoObligatorio(fechaHora, "la fecha");
        this.nombreCliente = nombreCliente == null || nombreCliente.trim().isEmpty()
                ? "Consumidor final" : nombreCliente.trim();
        this.cajero = cajero;
        sucursal = cajero.getSucursal();
        estado = EstadoPedido.BORRADOR;
    }

    Pedido(int idPedido, String fechaHora, String nombreCliente, Usuario cajero, Sucursal sucursal,
            EstadoPedido estado, int consecutivoLinea) {
        this.idPedido = idPedido;
        this.fechaHora = fechaHora;
        this.nombreCliente = nombreCliente;
        this.cajero = cajero;
        this.sucursal = sucursal;
        this.estado = estado;
        this.consecutivoLinea = consecutivoLinea;
    }

    void cargarDetalle(DetallePedido detalle) { detalles.add(detalle); }
    int getConsecutivoLinea() { return consecutivoLinea; }

    Pedido copiaParaCliente() {
        return new Pedido(this);
    }

    private Pedido(Pedido original) {
        idPedido = original.idPedido;
        fechaHora = original.fechaHora;
        nombreCliente = original.nombreCliente;
        cajero = original.cajero.copiaParaCliente();
        sucursal = original.sucursal;
        estado = original.estado;
        detalles = new ArrayList<>(original.detalles);
        consecutivoLinea = original.consecutivoLinea;
    }

    private void exigirBorrador() throws OperacionNoPermitidaException {
        if (estado != EstadoPedido.BORRADOR) {
            throw new OperacionNoPermitidaException("Solo se puede modificar o cancelar un borrador.");
        }
    }

    void agregarArticulo(ArticuloVenta articulo, int cantidad, String observaciones)
            throws OperacionNoPermitidaException {
        exigirBorrador();
        DetallePedido detalle = new DetallePedido(consecutivoLinea, articulo, cantidad, observaciones);
        Dinero.validarMonto((long) calcularSubtotal() + detalle.calcularImporte());
        detalles.add(detalle);
        consecutivoLinea++;
    }

    void cambiarCantidad(int numeroLinea, int cantidad) throws OperacionNoPermitidaException {
        exigirBorrador();
        DetallePedido detalle = buscarDetalle(numeroLinea);
        detalle.validarCantidad(cantidad);
        long nuevoSubtotal = (long) calcularSubtotal() - detalle.calcularImporte()
                + (long) detalle.getPrecioUnitarioCentimos() * cantidad;
        Dinero.validarMonto(nuevoSubtotal);
        detalle.cambiarCantidad(cantidad);
    }

    void quitarDetalle(int numeroLinea) throws OperacionNoPermitidaException {
        exigirBorrador();
        detalles.remove(buscarDetalle(numeroLinea));
    }

    DetallePedido buscarDetalle(int numeroLinea) throws OperacionNoPermitidaException {
        for (DetallePedido detalle : detalles) {
            if (detalle.getNumeroLinea() == numeroLinea) {
                return detalle;
            }
        }
        throw new OperacionNoPermitidaException("Seleccione una línea del pedido.");
    }

    public int calcularSubtotal() {
        int subtotal = 0;
        for (DetallePedido detalle : detalles) {
            subtotal += detalle.calcularImporte();
        }
        return subtotal;
    }

    void validarParaCobro() throws OperacionNoPermitidaException {
        exigirBorrador();
        if (detalles.isEmpty()) {
            throw new OperacionNoPermitidaException("No se puede cobrar un pedido vacío.");
        }
        for (DetallePedido detalle : detalles) {
            detalle.validarDisponible();
        }
    }

    void confirmar() throws OperacionNoPermitidaException {
        validarParaCobro();
        estado = EstadoPedido.PENDIENTE;
    }

    void cancelar() throws OperacionNoPermitidaException {
        exigirBorrador();
        estado = EstadoPedido.CANCELADO;
    }

    void iniciarPreparacion() throws OperacionNoPermitidaException {
        cambiarEstado(EstadoPedido.PENDIENTE, EstadoPedido.EN_PREPARACION);
    }

    void marcarListo() throws OperacionNoPermitidaException {
        cambiarEstado(EstadoPedido.EN_PREPARACION, EstadoPedido.LISTO);
    }

    void entregar() throws OperacionNoPermitidaException {
        cambiarEstado(EstadoPedido.LISTO, EstadoPedido.ENTREGADO);
    }

    private void cambiarEstado(EstadoPedido requerido, EstadoPedido siguiente)
            throws OperacionNoPermitidaException {
        if (estado != requerido) {
            throw new OperacionNoPermitidaException("Para pasar a " + siguiente + ", el pedido debe estar en " + requerido + ".");
        }
        estado = siguiente;
    }

    public String mostrarPedido() {
        String texto = "Pedido " + idPedido + " | " + estado + "\n" + fechaHora
                + " | " + sucursal.getNombre() + "\nCliente: " + nombreCliente + "\n\n";
        for (DetallePedido detalle : detalles) {
            texto += detalle.mostrarLinea() + "\n";
            if (!detalle.getObservaciones().isEmpty()) {
                texto += "   " + detalle.getObservaciones() + "\n";
            }
        }
        return texto + "\nSubtotal: " + Dinero.formato(calcularSubtotal());
    }

    public int getIdPedido() { return idPedido; }
    public String getFechaHora() { return fechaHora; }
    public String getNombreCliente() { return nombreCliente; }
    public Usuario getCajero() { return cajero; }
    public Sucursal getSucursal() { return sucursal; }
    public EstadoPedido getEstado() { return estado; }
    public ArrayList<DetallePedido> getDetalles() { return new ArrayList<>(detalles); }

    @Override
    public String toString() {
        return "Pedido " + idPedido + " | " + estado + " | " + nombreCliente + " | " + fechaHora;
    }
}
