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
public class ComponenteCocina implements Serializable {
    private static final long serialVersionUID = 1L;
    private String nombreProducto;
    private int cantidadPorUnidad;

    public ComponenteCocina(String nombreProducto, int cantidadPorUnidad) {
        this.nombreProducto = nombreProducto;
        this.cantidadPorUnidad = cantidadPorUnidad;
    }

    public int calcularCantidad(int unidadesPedidas) throws OperacionNoPermitidaException {
        Validaciones.cantidadPositiva(unidadesPedidas);
        return Dinero.validarMonto((long) cantidadPorUnidad * unidadesPedidas);
    }

    public String mostrarComponente(int unidadesPedidas) throws OperacionNoPermitidaException {
        return calcularCantidad(unidadesPedidas) + " x " + nombreProducto;
    }

    public String getNombreProducto() { return nombreProducto; }
    public int getCantidadPorUnidad() { return cantidadPorUnidad; }
}
