/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package fideburguesas;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

/**
 *
 * @author kevin
 */
public class Main {

    static final String DIRECCION_LOCAL = "127.0.0.1";
    static final int PUERTO_PREDETERMINADO = 5000;

    public static void main(String[] argumentos) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                abrir(argumentos);
            }
        });
    }

    private static void abrir(String[] argumentos) {
        String modo;
        if (argumentos.length == 0) {
            String[] opciones = {"Servidor", "Cliente"};
            int eleccion = JOptionPane.showOptionDialog(null, "Selecciona el modo de FideBurguesas.",
                    "FideBurguesas", JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE,
                    null, opciones, opciones[0]);
            if (eleccion < 0) {
                return;
            }
            modo = opciones[eleccion];
        } else {
            modo = argumentos[0];
        }

        if (modo.equalsIgnoreCase("servidor")) {
            new VentanaServidor().setVisible(true);
        } else if (modo.equalsIgnoreCase("cliente")) {
            String direccion = argumentos.length > 1 ? argumentos[1] : DIRECCION_LOCAL;
            try {
                int puerto = argumentos.length > 2 ? leerPuerto(argumentos[2]) : PUERTO_PREDETERMINADO;
                new VentanaInicioSesion(new ConexionPOS(direccion, puerto)).setVisible(true);
            } catch (NumberFormatException error) {
                JOptionPane.showMessageDialog(null, "Usa un puerto entre 1025 y 65535.");
            }
        } else {
            JOptionPane.showMessageDialog(null, "Usa el argumento servidor o cliente.");
        }
    }

    static int leerPuerto(String texto) {
        int puerto = Integer.parseInt(texto.trim());
        if (puerto < 1025 || puerto > 65535) {
            throw new NumberFormatException("Puerto fuera de rango.");
        }
        return puerto;
    }
}