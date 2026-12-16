/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package fideburguesas;

/**
 *
 * @author kevin
 */
public class Validaciones {
    public static String textoObligatorio(String texto, String nombreCampo)
            throws OperacionNoPermitidaException {
        if (texto == null || texto.trim().isEmpty()) {
            throw new OperacionNoPermitidaException("Debe indicar " + nombreCampo + ".");
        }
        return texto.trim();
    }

    public static void cantidadPositiva(int cantidad) throws OperacionNoPermitidaException {
        if (cantidad <= 0) {
            throw new OperacionNoPermitidaException("La cantidad debe ser mayor que cero.");
        }
    }

    public static void contrasenaValida(String contrasena) throws OperacionNoPermitidaException {
        textoObligatorio(contrasena, "una contraseña");
    }
}
