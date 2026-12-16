/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package fideburguesas;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

/**
 *
 * @author kevin
 */
public class Interfaz {
    public static JButton boton(String texto, String accion, ActionListener oyente) {
        JButton boton = new JButton(texto);
        boton.setActionCommand(accion);
        boton.addActionListener(oyente);
        return boton;
    }

    public static JPanel formulario() {
        JPanel panel = new JPanel(new GridLayout(0, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        return panel;
    }

    public static void campo(JPanel formulario, String etiqueta, JComponent control) {
        formulario.add(new JLabel(etiqueta));
        formulario.add(control);
    }

    public static JPanel panelConTitulo(String titulo) {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createTitledBorder(titulo));
        return panel;
    }

    public static JTextArea areaLectura() {
        JTextArea area = new JTextArea();
        area.setEditable(false);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setMargin(new java.awt.Insets(12, 12, 12, 12));
        return area;
    }

    public static void prepararVentana(JFrame ventana, int ancho, int alto) {
        ventana.setSize(ancho, alto);
        ventana.setMinimumSize(new Dimension(ancho, alto));
        ventana.setLocationRelativeTo(null);
    }

    public static void error(java.awt.Component ventana, Exception error) {
        JOptionPane.showMessageDialog(ventana, error.getMessage(), "Revise la operación", JOptionPane.WARNING_MESSAGE);
    }

    public static int leerCantidad(String texto) throws OperacionNoPermitidaException {
        try {
            int cantidad = Integer.parseInt(texto.trim());
            Validaciones.cantidadPositiva(cantidad);
            return cantidad;
        } catch (NumberFormatException error) {
            throw new OperacionNoPermitidaException("Use una cantidad entera mayor que cero.");
        }
    }

    public static void mostrarTexto(java.awt.Component ventana, String titulo, String texto) {
        JTextArea area = areaLectura();
        area.setText(texto);
        area.setCaretPosition(0);
        JScrollPane desplazamiento = new JScrollPane(area);
        desplazamiento.setPreferredSize(new Dimension(650, 420));
        JOptionPane.showMessageDialog(ventana, desplazamiento, titulo, JOptionPane.INFORMATION_MESSAGE);
    }
}
