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
public class DetallePedido implements Serializable {
    private static final long serialVersionUID = 1L;
    private int numeroLinea;
    private ArticuloVenta articulo;
    private String nombreArticulo;
    private ArrayList<ComponenteCocina> componentesCocina;
    private ArrayList<Producto> productosOriginales;
    private int cantidad;
    private int precioUnitarioCentimos;
    private String observaciones;

    public DetallePedido(int numeroLinea, ArticuloVenta articulo, int cantidad, String observaciones)
            throws OperacionNoPermitidaException {
        if (articulo == null) {
            throw new OperacionNoPermitidaException("Seleccione un artículo.");
        }
        articulo.validarDisponible();
        this.numeroLinea = numeroLinea;
        this.articulo = articulo;
        nombreArticulo = articulo.getNombre();
        precioUnitarioCentimos = articulo.getPrecioCentimos();
        // El desglose es una copia: editar un combo no cambia una orden ya tomada.
        componentesCocina = articulo.crearComponentesCocina();
        productosOriginales = articulo.consultarProductos();
        this.observaciones = observaciones == null ? "" : observaciones.trim();
        cambiarCantidad(cantidad);
    }

    DetallePedido(int numeroLinea, ArticuloVenta articulo, String nombreArticulo,
            int precioUnitarioCentimos, int cantidad, String observaciones) {
        this.numeroLinea = numeroLinea;
        this.articulo = articulo;
        this.nombreArticulo = nombreArticulo;
        this.precioUnitarioCentimos = precioUnitarioCentimos;
        this.cantidad = cantidad;
        this.observaciones = observaciones;
        componentesCocina = new ArrayList<>();
        productosOriginales = new ArrayList<>();
    }

    void cargarComponente(Producto producto, ComponenteCocina componente) {
        productosOriginales.add(producto);
        componentesCocina.add(componente);
    }

    ArticuloVenta getArticulo() { return articulo; }
    ArrayList<ComponenteCocina> getComponentesCocina() { return new ArrayList<>(componentesCocina); }
    ArrayList<Producto> getProductosOriginales() { return new ArrayList<>(productosOriginales); }

    void validarCantidad(int cantidad) throws OperacionNoPermitidaException {
        Validaciones.cantidadPositiva(cantidad);
        Dinero.validarMonto((long) precioUnitarioCentimos * cantidad);
        for (ComponenteCocina componente : componentesCocina) {
            componente.calcularCantidad(cantidad);
        }
    }

    void cambiarCantidad(int cantidad) throws OperacionNoPermitidaException {
        validarCantidad(cantidad);
        this.cantidad = cantidad;
    }

    void validarDisponible() throws OperacionNoPermitidaException {
        articulo.validarDisponible();
        // También se revisan los productos que tenía el combo al agregar esta línea.
        for (Producto producto : productosOriginales) {
            producto.validarDisponible();
        }
    }

    public int calcularImporte() {
        return precioUnitarioCentimos * cantidad;
    }

    public String mostrarLinea() {
        return numeroLinea + ". " + cantidad + " x " + nombreArticulo + " @ "
                + Dinero.formato(precioUnitarioCentimos) + " = " + Dinero.formato(calcularImporte());
    }

    public String mostrarDetalleCocina() throws OperacionNoPermitidaException {
        String texto = cantidad + " x " + nombreArticulo + "\n";
        for (ComponenteCocina componente : componentesCocina) {
            texto += "    " + componente.mostrarComponente(cantidad) + "\n";
        }
        if (!observaciones.isEmpty()) {
            texto += "    Observaciones: " + observaciones + "\n";
        }
        return texto;
    }

    public int getNumeroLinea() { return numeroLinea; }
    public int getCantidad() { return cantidad; }
    public String getNombreArticulo() { return nombreArticulo; }
    public int getPrecioUnitarioCentimos() { return precioUnitarioCentimos; }
    public String getObservaciones() { return observaciones; }

    @Override
    public String toString() { return mostrarLinea(); }
}
