/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package fideburguesas;

import java.util.ArrayList;

/**
 *
 * @author kevin
 */
public class Combo extends ArticuloVenta {
    private static final long serialVersionUID = 1L;
    private ArrayList<DetalleCombo> componentes = new ArrayList<>();

    public Combo(int idArticulo, String nombre, int precioCentimos) throws OperacionNoPermitidaException {
        super(idArticulo, nombre, precioCentimos);
    }

    void agregarProducto(Producto producto, int cantidad) throws OperacionNoPermitidaException {
        DetalleCombo nuevoDetalle = new DetalleCombo(producto, cantidad);
        for (DetalleCombo detalle : componentes) {
            if (detalle.getProducto().getIdArticulo() == producto.getIdArticulo()) {
                detalle.cambiarCantidad(Dinero.validarMonto((long) detalle.getCantidad() + cantidad));
                return;
            }
        }
        componentes.add(nuevoDetalle);
    }

    void cargarComponente(DetalleCombo detalle) { componentes.add(detalle); }

    void cambiarCantidad(int idProducto, int cantidad) throws OperacionNoPermitidaException {
        for (DetalleCombo detalle : componentes) {
            if (detalle.getProducto().getIdArticulo() == idProducto) {
                detalle.cambiarCantidad(cantidad);
                return;
            }
        }
        throw new OperacionNoPermitidaException("El producto no pertenece al combo.");
    }

    void quitarProducto(int idProducto) throws OperacionNoPermitidaException {
        for (int posicion = 0; posicion < componentes.size(); posicion++) {
            if (componentes.get(posicion).getProducto().getIdArticulo() == idProducto) {
                componentes.remove(posicion);
                return;
            }
        }
        throw new OperacionNoPermitidaException("El producto no pertenece al combo.");
    }

    @Override
    public void validarDisponible() throws OperacionNoPermitidaException {
        super.validarDisponible();
        if (componentes.size() < 2) {
            throw new OperacionNoPermitidaException("Un combo requiere al menos dos productos distintos.");
        }
        for (DetalleCombo detalle : componentes) {
            detalle.getProducto().validarDisponible();
        }
    }

    @Override
    public ArrayList<ComponenteCocina> crearComponentesCocina() {
        ArrayList<ComponenteCocina> resultado = new ArrayList<>();
        for (DetalleCombo detalle : componentes) {
            resultado.add(new ComponenteCocina(detalle.getProducto().getNombre(), detalle.getCantidad()));
        }
        return resultado;
    }

    @Override
    public ArrayList<Producto> consultarProductos() {
        ArrayList<Producto> productos = new ArrayList<>();
        for (DetalleCombo detalle : componentes) {
            productos.add(detalle.getProducto());
        }
        return productos;
    }

    public ArrayList<DetalleCombo> getComponentes() { return new ArrayList<>(componentes); }
}
