/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package fideburguesas;

/**
 *
 * @author kevin
 */
public class Dinero {
    public static int validarMonto(long centimos) throws OperacionNoPermitidaException {
        if (centimos < 0 || centimos > Integer.MAX_VALUE) {
            throw new OperacionNoPermitidaException("El monto está fuera del rango permitido.");
        }
        return (int) centimos;
    }

    public static int leerMonto(String texto) throws OperacionNoPermitidaException {
        String monto = Validaciones.textoObligatorio(texto, "un monto").replace(',', '.');
        int separador = monto.indexOf('.');
        String unidades = monto;
        String fraccion = "00";
        if (separador >= 0) {
            unidades = monto.substring(0, separador);
            fraccion = monto.substring(separador + 1);
            if (fraccion.length() == 1) {
                fraccion += "0";
            }
            if (fraccion.length() != 2) {
                throw new OperacionNoPermitidaException("Use como máximo dos decimales, por ejemplo 4500,50.");
            }
        }
        String digitos = unidades + fraccion;
        if (unidades.isEmpty()) {
            throw new OperacionNoPermitidaException("Indique la parte entera del monto.");
        }
        for (int posicion = 0; posicion < digitos.length(); posicion++) {
            if (digitos.charAt(posicion) < '0' || digitos.charAt(posicion) > '9') {
                throw new OperacionNoPermitidaException("Use un monto positivo sin separadores de miles.");
            }
        }
        try {
            return validarMonto(Long.parseLong(digitos));
        } catch (NumberFormatException error) {
            throw new OperacionNoPermitidaException("El monto es demasiado grande.");
        }
    }

    public static String formato(int centimos) {
        int parteDecimal = centimos % 100;
        String decimales = String.valueOf(parteDecimal);
        if (parteDecimal < 10) {
            decimales = "0" + decimales;
        }
        return (centimos / 100) + "," + decimales;
    }
}
