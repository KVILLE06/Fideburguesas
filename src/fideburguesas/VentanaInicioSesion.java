/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package fideburguesas;

import java.awt.BorderLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

/**
 *
 * @author kevin
 */
public class VentanaInicioSesion extends JFrame implements ActionListener {
    private static final long serialVersionUID = 1L;
    private ConexionPOS sistema;
    private JTextField campoUsuario = new JTextField(22);
    private JPasswordField campoContrasena = new JPasswordField(22);

    public VentanaInicioSesion(ConexionPOS sistema) {
        this.sistema = sistema;
        setTitle("FideBurguesas - Inicio de sesión");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        JPanel contenido = new JPanel(new BorderLayout(12, 16));
        contenido.setBorder(BorderFactory.createEmptyBorder(22, 22, 22, 22));
        contenido.add(new JLabel("FideBurguesas | Punto de venta"), BorderLayout.NORTH);

        JPanel entradaUsuario = new JPanel(new BorderLayout(0, 4));
        entradaUsuario.add(campoUsuario, BorderLayout.NORTH);
        JLabel etiquetaUsuarioPrueba = new JLabel("Usuario de prueba: admin");
        entradaUsuario.add(etiquetaUsuarioPrueba, BorderLayout.SOUTH);

        JPanel entradaContrasena = new JPanel(new BorderLayout(0, 4));
        entradaContrasena.add(campoContrasena, BorderLayout.NORTH);
        JLabel etiquetaContrasenaPrueba = new JLabel("Contraseña inicial: Admin123");
        entradaContrasena.add(etiquetaContrasenaPrueba, BorderLayout.SOUTH);

        JPanel campos = Interfaz.formulario();
        Interfaz.campo(campos, "Usuario", entradaUsuario);
        Interfaz.campo(campos, "Contraseña", entradaContrasena);
        JPanel panelAcceso = new JPanel(new BorderLayout(0, 8));
        panelAcceso.add(new JLabel("Cuenta Administrativa de Prueba"), BorderLayout.NORTH);
        panelAcceso.add(campos, BorderLayout.CENTER);
        contenido.add(panelAcceso, BorderLayout.CENTER);
        javax.swing.JButton botonIngresar = Interfaz.boton("Iniciar sesión", "ingresar", this);
        contenido.add(botonIngresar, BorderLayout.SOUTH);
        getRootPane().setDefaultButton(botonIngresar);
        setContentPane(contenido);
        Interfaz.prepararVentana(this, 500, 330);
        setResizable(false);
    }

    @Override
    public void actionPerformed(ActionEvent evento) {
        try {
            sistema.iniciarSesion(campoUsuario.getText(), new String(campoContrasena.getPassword()));
            VentanaPrincipal ventana = new VentanaPrincipal(sistema);
            ventana.setVisible(true);
            dispose();
        } catch (AutenticacionException error) {
            Interfaz.error(this, error);
        } catch (OperacionNoPermitidaException error) {
            sistema.cerrarSesion();
            Interfaz.error(this, error);
        } finally {
            campoContrasena.setText("");
        }
    }
}
