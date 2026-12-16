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
public class Producto extends ArticuloVenta {
    private static final long serialVersionUID = 1L;
    private String descripcion;
    private String categoria;

    public Producto(int idArticulo, String nombre, int precioCentimos, String descripcion,
            String categoria) throws OperacionNoPermitidaException {
        super(idArticulo, nombre, precioCentimos);
        actualizarProducto(nombre, precioCentimos, descripcion, categoria);
    }

    void actualizarProducto(String nombre, int precioCentimos, String descripcion,
            String categoria) throws OperacionNoPermitidaException {
        String categoriaValidada = Validaciones.textoObligatorio(categoria, "la categoría");
        actualizarDatos(nombre, precioCentimos);
        this.descripcion = descripcion == null ? "" : descripcion.trim();
        this.categoria = categoriaValidada;
    }

    @Override
    public ArrayList<ComponenteCocina> crearComponentesCocina() {
        ArrayList<ComponenteCocina> componentes = new ArrayList<>();
        componentes.add(new ComponenteCocina(getNombre(), 1));
        return componentes;
    }

    @Override
    public ArrayList<Producto> consultarProductos() {
        ArrayList<Producto> productos = new ArrayList<>();
        productos.add(this);
        return productos;
    }

    public String getDescripcion() { return descripcion; }
    public String getCategoria() { return categoria; }
}
