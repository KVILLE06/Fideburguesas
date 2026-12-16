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
public abstract class ArticuloVenta implements Comparable<ArticuloVenta>, Serializable {
    private static final long serialVersionUID = 1L;
    private int idArticulo;
    private String nombre;
    private int precioCentimos;
    private boolean activo;

    public ArticuloVenta(int idArticulo, String nombre, int precioCentimos)
            throws OperacionNoPermitidaException {
        this.idArticulo = idArticulo;
        actualizarDatos(nombre, precioCentimos);
        activo = true;
    }

    void actualizarDatos(String nombre, int precioCentimos) throws OperacionNoPermitidaException {
        String nombreValidado = Validaciones.textoObligatorio(nombre, "el nombre del artículo");
        Dinero.validarMonto(precioCentimos);
        this.nombre = nombreValidado;
        this.precioCentimos = precioCentimos;
    }

    void actualizarPrecio(int precioCentimos) throws OperacionNoPermitidaException {
        this.precioCentimos = Dinero.validarMonto(precioCentimos);
    }

    public void validarDisponible() throws OperacionNoPermitidaException {
        if (!activo) {
            throw new OperacionNoPermitidaException("El artículo " + nombre + " está inactivo.");
        }
    }

    public abstract ArrayList<ComponenteCocina> crearComponentesCocina();
    public abstract ArrayList<Producto> consultarProductos();
    void desactivar() { activo = false; }
    public int getIdArticulo() { return idArticulo; }
    public String getNombre() { return nombre; }
    public int getPrecioCentimos() { return precioCentimos; }
    public boolean isActivo() { return activo; }

    @Override
    public int compareTo(ArticuloVenta otro) {
        return nombre.compareToIgnoreCase(otro.nombre);
    }

    @Override
    public String toString() {
        return idArticulo + " - " + nombre + " | " + Dinero.formato(precioCentimos)
                + (activo ? "" : " [inactivo]");
    }
}
