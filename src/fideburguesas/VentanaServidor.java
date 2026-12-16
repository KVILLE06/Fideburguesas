/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package fideburguesas;

import java.awt.BorderLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.sql.SQLException;
import java.util.concurrent.ExecutionException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingWorker;

/**
 *
 * @author kevin
 */
public class VentanaServidor extends JFrame {

    private final JTextField campoBase = new JTextField("jdbc:mysql://127.0.0.1:3306/fideburguesas", 28);
    private final JTextField campoUsuario = new JTextField("root", 12);
    private final JPasswordField campoContrasena = new JPasswordField(12);
    private final JTextField campoDireccion = new JTextField(Main.DIRECCION_LOCAL, 12);
    private final JTextField campoPuerto = new JTextField(String.valueOf(Main.PUERTO_PREDETERMINADO), 8);
    private final JTextArea eventos = new JTextArea(12, 40);
    private final JButton botonIniciar = new JButton("Iniciar servidor");
    private HiloServidorPOS servidor;
    private BaseDatos baseDatos;
    private boolean iniciando;

    public VentanaServidor() {
        setTitle("FideBurguesas - Servidor");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent evento) {
                if (!iniciando) {
                    cerrar();
                }
            }
        });

        JPanel campos = Interfaz.formulario();
        Interfaz.campo(campos, "Dirección JDBC", campoBase);
        Interfaz.campo(campos, "Usuario MySQL", campoUsuario);
        Interfaz.campo(campos, "Contraseña MySQL", campoContrasena);
        Interfaz.campo(campos, "Dirección de escucha", campoDireccion);
        Interfaz.campo(campos, "Puerto de FideBurguesas", campoPuerto);
        JPanel contenido = new JPanel(new BorderLayout(8, 8));
        contenido.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        contenido.add(campos, BorderLayout.NORTH);
        eventos.setEditable(false);
        eventos.setLineWrap(true);
        eventos.setWrapStyleWord(true);
        contenido.add(new JScrollPane(eventos), BorderLayout.CENTER);
        botonIniciar.addActionListener(evento -> iniciar());
        contenido.add(botonIniciar, BorderLayout.SOUTH);

        setContentPane(contenido);
        pack();
        setLocationRelativeTo(null);
    }

    private void iniciar() {
        String direccionBase = campoBase.getText().trim();
        String usuario = campoUsuario.getText().trim();
        String contrasena = new String(campoContrasena.getPassword());
        String direccion = campoDireccion.getText().trim();
        int puerto;
        try {
            puerto = Main.leerPuerto(campoPuerto.getText());
        } catch (NumberFormatException error) {
            JOptionPane.showMessageDialog(this, "Usa un puerto entre 1025 y 65535.");
            return;
        }
        if (!direccionBase.startsWith("jdbc:mysql://") || usuario.isEmpty() || direccion.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Revisa la dirección JDBC, el usuario y la dirección de escucha.");
            return;
        }

        iniciando = true;
        botonIniciar.setEnabled(false);
        eventos.append("Conectando a MySQL...\n");
        SwingWorker<HiloServidorPOS, Void> tarea = new SwingWorker<HiloServidorPOS, Void>() {
            @Override
            protected HiloServidorPOS doInBackground() throws Exception {
                BaseDatos nuevaBase = new BaseDatos(direccionBase, usuario, contrasena);
                try {
                    SistemaPOS sistema = nuevaBase.cargar(new ArchivoDatos());
                    HiloServidorPOS hilo = new HiloServidorPOS(direccion, puerto, sistema, nuevaBase, eventos);
                    baseDatos = nuevaBase;
                    return hilo;
                } catch (Exception error) {
                    nuevaBase.close();
                    throw error;
                }
            }

            @Override
            protected void done() {
                iniciando = false;
                try {
                    servidor = get();
                    servidor.start();
                    campoContrasena.setText("");
                    campoContrasena.setEnabled(false);
                    campoBase.setEnabled(false);
                    campoDireccion.setEnabled(false);
                    campoUsuario.setEnabled(false);
                    campoPuerto.setEnabled(false);
                    botonIniciar.setText("Servidor en escucha");
                } catch (InterruptedException error) {
                    Thread.currentThread().interrupt();
                    botonIniciar.setEnabled(true);
                } catch (ExecutionException error) {
                    eventos.append("No se pudo iniciar: " + error.getCause().getMessage() + "\n");
                    botonIniciar.setEnabled(true);
                }
            }
        };
        tarea.execute();
    }

    private void cerrar() {
        try {
            if (servidor != null) {
                servidor.cerrarServidor();
            }
            if (baseDatos != null) {
                baseDatos.close();
            }
            dispose();
        } catch (IOException | SQLException error) {
            JOptionPane.showMessageDialog(this, error.getMessage(), "Cerrar servidor", JOptionPane.ERROR_MESSAGE);
        }
    }
}