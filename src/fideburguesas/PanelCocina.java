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
public class PanelCocina extends JPanel implements ActionListener, ListSelectionListener {
    private static final long serialVersionUID = 1L;
    private transient MonitorCocina monitor;
    private DefaultListModel<Pedido> modeloPedidos = new DefaultListModel<>();
    private JList<Pedido> listaPedidos = new JList<>(modeloPedidos);
    private JTextArea detalle = Interfaz.areaLectura();

    public PanelCocina(ConexionPOS sistema) throws OperacionNoPermitidaException {
        monitor = new MonitorCocina(sistema.getUsuarioActual().getSucursal(), sistema);
        setLayout(new BorderLayout(10, 10));
        JPanel botones = new JPanel();
        botones.add(Interfaz.boton("Actualizar pendientes", "actualizar", this));
        botones.add(Interfaz.boton("Iniciar preparación", "preparar", this));
        botones.add(Interfaz.boton("Marcar listo", "listo", this));
        add(botones, BorderLayout.NORTH);
        JPanel columnas = new JPanel(new GridLayout(1, 2, 10, 10));
        listaPedidos.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        listaPedidos.addListSelectionListener(this);
        columnas.add(new JScrollPane(listaPedidos));
        columnas.add(new JScrollPane(detalle));
        add(columnas, BorderLayout.CENTER);
        add(new javax.swing.JLabel("Pendiente > En preparación > Listo. Caja registra la entrega al cliente."), BorderLayout.SOUTH);
        actualizar();
    }

    private void actualizar() throws OperacionNoPermitidaException {
        modeloPedidos.clear();
        for (Pedido pedido : monitor.consultarPendientes()) { modeloPedidos.addElement(pedido); }
        detalle.setText(modeloPedidos.isEmpty() ? "No hay pedidos pendientes en esta sucursal." : "Seleccione un pedido para ver los alimentos.");
    }

    @Override
    public void actionPerformed(ActionEvent evento) {
        try {
            String accion = evento.getActionCommand();
            if (!accion.equals("actualizar")) {
                Pedido pedido = listaPedidos.getSelectedValue();
                if (pedido == null) { throw new OperacionNoPermitidaException("Seleccione un pedido pendiente."); }
                if (accion.equals("preparar")) { monitor.iniciarPreparacion(pedido.getIdPedido()); }
                else { monitor.marcarListo(pedido.getIdPedido()); }
            }
            actualizar();
        } catch (OperacionNoPermitidaException error) {
            Interfaz.error(this, error);
        }
    }

    @Override
    public void valueChanged(ListSelectionEvent evento) {
        Pedido pedido = listaPedidos.getSelectedValue();
        if (pedido == null) { detalle.setText(""); return; }
        try {
            String texto = pedido + "\nCliente: " + pedido.getNombreCliente() + "\n\n";
            for (DetallePedido linea : pedido.getDetalles()) { texto += linea.mostrarDetalleCocina(); }
            detalle.setText(texto);
            detalle.setCaretPosition(0);
        } catch (OperacionNoPermitidaException error) {
            Interfaz.error(this, error);
        }
    }
}
