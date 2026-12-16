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
public class Sucursal implements Serializable {
    private static final long serialVersionUID = 1L;
    private int idSucursal;
    private String nombre;
    private String direccion;
    private boolean activa;

    public Sucursal(int idSucursal, String nombre, String direccion)
            throws OperacionNoPermitidaException {
        this.idSucursal = idSucursal;
        actualizarDatos(nombre, direccion);
        activa = true;
    }

    void actualizarDatos(String nombre, String direccion) throws OperacionNoPermitidaException {
        String nombreValidado = Validaciones.textoObligatorio(nombre, "el nombre de la sucursal");
        String direccionValidada = Validaciones.textoObligatorio(direccion, "la dirección");
        this.nombre = nombreValidado;
        this.direccion = direccionValidada;
    }

    void desactivar() { activa = false; }
    public int getIdSucursal() { return idSucursal; }
    public String getNombre() { return nombre; }
    public String getDireccion() { return direccion; }
    public boolean isActiva() { return activa; }

    @Override
    public String toString() {
        return idSucursal + " - " + nombre + (activa ? "" : " [inactiva]");
    }
}
