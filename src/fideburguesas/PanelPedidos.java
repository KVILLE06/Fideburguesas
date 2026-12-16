/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package fideburguesas;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.DefaultListModel;
import javax.swing.JComboBox;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;

/**
 *
 * @author kevin
 */
public class PanelPedidos extends JPanel implements ActionListener, ListSelectionListener {
    private static final long serialVersionUID = 1L;
    private ConexionPOS sistema;
    private VentanaPrincipal ventana;
    private JComboBox<Sucursal> sucursales = new JComboBox<>();
    private DefaultListModel<Pedido> modeloPedidos = new DefaultListModel<>();
    private JList<Pedido> listaPedidos = new JList<>(modeloPedidos);
    private JTextArea detalle = Interfaz.areaLectura();

    public PanelPedidos(ConexionPOS sistema, VentanaPrincipal ventana) throws OperacionNoPermitidaException {
        this.sistema = sistema;
        this.ventana = ventana;
        setLayout(new BorderLayout(10, 10));
        JPanel barra = new JPanel();
        barra.add(new javax.swing.JLabel("Sucursal"));
        barra.add(sucursales);
        barra.add(Interfaz.boton("Actualizar pedidos", "actualizar", this));
        barra.add(Interfaz.boton("Ver / guardar factura", "factura", this));
        if (sistema.getUsuarioActual().getRol() == RolUsuario.CAJERO) {
            barra.add(Interfaz.boton("Registrar entrega", "entregar", this));
        }
        add(barra, BorderLayout.NORTH);
        JPanel columnas = new JPanel(new GridLayout(1, 2, 10, 10));
        listaPedidos.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        listaPedidos.addListSelectionListener(this);
        columnas.add(new JScrollPane(listaPedidos));
        columnas.add(new JScrollPane(detalle));
        add(columnas, BorderLayout.CENTER);
        actualizar();
    }

    public void actualizar() throws OperacionNoPermitidaException {
        Sucursal anterior = (Sucursal) sucursales.getSelectedItem();
        sucursales.removeAllItems();
        Usuario usuario = sistema.getUsuarioActual();
        for (Sucursal sucursal : sistema.consultarSucursales()) {
            if (usuario.getRol() == RolUsuario.ADMINISTRADOR
                    || sucursal.getIdSucursal() == usuario.getSucursal().getIdSucursal()) {
                sucursales.addItem(sucursal);
                if (anterior != null && anterior.getIdSucursal() == sucursal.getIdSucursal()) {
                    sucursales.setSelectedItem(sucursal);
                }
            }
        }
        cargarPedidos();
    }

    private void cargarPedidos() throws OperacionNoPermitidaException {
        modeloPedidos.clear();
        detalle.setText("");
        Sucursal sucursal = (Sucursal) sucursales.getSelectedItem();
        if (sucursal != null) {
            for (Pedido pedido : sistema.consultarPedidos(sucursal)) { modeloPedidos.addElement(pedido); }
        }
    }

    @Override
    public void actionPerformed(ActionEvent evento) {
        try {
            String accion = evento.getActionCommand();
            if (accion.equals("actualizar")) { cargarPedidos(); return; }
            Pedido pedido = listaPedidos.getSelectedValue();
            if (pedido == null) { throw new OperacionNoPermitidaException("Seleccione un pedido."); }
            if (accion.equals("factura")) {
                new DialogoFactura(ventana, sistema.consultarFactura(pedido.getIdPedido())).setVisible(true);
            } else {
                sistema.cambiarEstadoPedido(pedido.getIdPedido(), EstadoPedido.ENTREGADO);
                cargarPedidos();
            }
        } catch (OperacionNoPermitidaException error) {
            Interfaz.error(this, error);
        }
    }

    @Override
    public void valueChanged(ListSelectionEvent evento) {
        Pedido pedido = listaPedidos.getSelectedValue();
        detalle.setText(pedido == null ? "" : pedido.mostrarPedido());
        detalle.setCaretPosition(0);
    }
}
