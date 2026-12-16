/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package fideburguesas;

import java.io.Serializable;

/**
 *
 * @author kevin
 */
public class DetalleCombo implements Serializable {
    private static final long serialVersionUID = 1L;
    private Producto producto;
    private int cantidad;

    public DetalleCombo(Producto producto, int cantidad) throws OperacionNoPermitidaException {
        if (producto == null) {
            throw new OperacionNoPermitidaException("Seleccione un producto.");
        }
        producto.validarDisponible();
        this.producto = producto;
        cambiarCantidad(cantidad);
    }

    DetalleCombo(int cantidad, Producto producto) {
        this.cantidad = cantidad;
        this.producto = producto;
    }

    public DetalleCombo(DetalleCombo original) {
        producto = original.producto;
        cantidad = original.cantidad;
    }

    void cambiarCantidad(int cantidad) throws OperacionNoPermitidaException {
        Validaciones.cantidadPositiva(cantidad);
        this.cantidad = cantidad;
    }

    public Producto getProducto() { return producto; }
    public int getCantidad() { return cantidad; }
    public String mostrarComponente() { return cantidad + " x " + producto.getNombre(); }

    @Override
    public String toString() { return mostrarComponente(); }
}
