/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package fideburguesas;

import java.awt.BorderLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;

/**
 *
 * @author kevin
 */
public class VentanaPrincipal extends JFrame implements ActionListener {
    private static final long serialVersionUID = 1L;
    private ConexionPOS sistema;
    private PanelPedidos panelPedidos;

    public VentanaPrincipal(ConexionPOS sistema) throws OperacionNoPermitidaException {
        this.sistema = sistema;
        Usuario usuario = sistema.getUsuarioActual();
        setTitle("FideBurguesas - " + usuario.getRol());
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent evento) {
                sistema.cerrarSesion();
                dispose();
            }
        });
        JPanel contenido = new JPanel(new BorderLayout(12, 12));
        contenido.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        JPanel encabezado = new JPanel(new BorderLayout());
        encabezado.add(new JLabel("FideBurguesas | " + usuario.getNombreCompleto() + " | "
                + usuario.getRol() + " | " + usuario.getSucursal().getNombre()), BorderLayout.CENTER);
        JPanel acciones = new JPanel();
        acciones.add(Interfaz.boton("Guardar datos", "guardar", this));
        acciones.add(Interfaz.boton("Cerrar sesión", "salir", this));
        encabezado.add(acciones, BorderLayout.EAST);
        contenido.add(encabezado, BorderLayout.NORTH);
        JTabbedPane pestanas = new JTabbedPane();
        if (usuario.getRol() == RolUsuario.ADMINISTRADOR) {
            pestanas.addTab("Administración", new PanelAdministracion(sistema, this));
        } else if (usuario.getRol() == RolUsuario.CAJERO) {
            pestanas.addTab("Punto de venta", new PanelPuntoVenta(sistema, this));
        } else {
            pestanas.addTab("Monitor de cocina", new PanelCocina(sistema));
        }
        if (usuario.getRol() != RolUsuario.COCINA) {
            panelPedidos = new PanelPedidos(sistema, this);
            pestanas.addTab("Pedidos y facturas", panelPedidos);
        }
        contenido.add(pestanas, BorderLayout.CENTER);
        contenido.add(new JLabel("Montos sin separadores de miles; hasta dos decimales. Pago en efectivo."), BorderLayout.SOUTH);
        setContentPane(contenido);
        Interfaz.prepararVentana(this, 1120, 720);
    }

    public boolean guardarCambios() {
        try {
            sistema.guardarCambios();
            return true;
        } catch (OperacionNoPermitidaException error) {
            JOptionPane.showMessageDialog(this,
                    "No se pudo confirmar el guardado.\n"
                    + error.getMessage(),
                    "Datos sin guardar", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    public void actualizarPedidos() throws OperacionNoPermitidaException {
        if (panelPedidos != null) { panelPedidos.actualizar(); }
    }

    @Override
    public void actionPerformed(ActionEvent evento) {
        if (evento.getActionCommand().equals("guardar")) {
            if (guardarCambios()) {
                JOptionPane.showMessageDialog(this, "Datos guardados correctamente.");
            }
        } else {
            sistema.cerrarSesion();
            new VentanaInicioSesion(sistema).setVisible(true);
            dispose();
        }
    }
}
