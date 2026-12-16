/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package fideburguesas;

import java.awt.BorderLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.io.IOException;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

/**
 *
 * @author kevin
 */
public class DialogoFactura extends JDialog implements ActionListener {
    private static final long serialVersionUID = 1L;
    private Factura factura;

    public DialogoFactura(VentanaPrincipal ventana, Factura factura) {
        super(ventana, "Factura " + factura.getNumeroFactura(), true);
        this.factura = factura;
        JPanel contenido = Interfaz.panelConTitulo("Comprobante de la venta cobrada");
        JTextArea comprobante = Interfaz.areaLectura();
        comprobante.setText(factura.generarComprobante());
        comprobante.setCaretPosition(0);
        contenido.add(new JScrollPane(comprobante), BorderLayout.CENTER);
        contenido.add(Interfaz.boton("Guardar factura TXT", "guardar", this), BorderLayout.SOUTH);
        setContentPane(contenido);
        setSize(800, 600);
        setLocationRelativeTo(ventana);
    }

    @Override
    public void actionPerformed(ActionEvent evento) {
        JFileChooser selector = new JFileChooser();
        selector.setSelectedFile(new File(String.format("factura_%04d.txt", factura.getNumeroFactura())));
        if (selector.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) { return; }
        File destino = selector.getSelectedFile();
        if (!destino.getName().toLowerCase().endsWith(".txt")) { destino = new File(destino.getPath() + ".txt"); }
        if (destino.exists() && JOptionPane.showConfirmDialog(this, "¿Reemplazar el archivo seleccionado?",
                "Archivo existente", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) { return; }
        try {
            ArchivoDatos.guardarFactura(factura, destino);
            JOptionPane.showMessageDialog(this, "Factura guardada en:\n" + destino.getAbsolutePath());
        } catch (IOException error) {
            Interfaz.error(this, new IOException("No se pudo guardar el TXT. Puede reintentar sin volver a cobrar.\n" + error.getMessage()));
        }
    }
}
