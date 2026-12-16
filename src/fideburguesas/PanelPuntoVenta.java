/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package fideburguesas;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.swing.DefaultListModel;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;

/**
 *
 * @author kevin
 */
public class PanelPuntoVenta extends JPanel implements ActionListener {
    private static final long serialVersionUID = 1L;
    private ConexionPOS sistema;
    private VentanaPrincipal ventana;
    private Pedido pedidoActual;
    private DefaultListModel<ArticuloVenta> modeloCatalogo = new DefaultListModel<>();
    private JList<ArticuloVenta> listaCatalogo = new JList<>(modeloCatalogo);
    private DefaultListModel<DetallePedido> modeloDetalles = new DefaultListModel<>();
    private JList<DetallePedido> listaDetalles = new JList<>(modeloDetalles);
    private JTextField campoCantidad = new JTextField("1", 5);
    private JTextField campoObservaciones = new JTextField(20);
    private JLabel resumen = new JLabel("Cree un pedido o retome un borrador.");

    public PanelPuntoVenta(ConexionPOS sistema, VentanaPrincipal ventana) throws OperacionNoPermitidaException {
        this.sistema = sistema;
        this.ventana = ventana;
        setLayout(new BorderLayout(10, 10));
        JPanel barra = new JPanel();
        barra.add(Interfaz.boton("Nuevo pedido", "nuevo", this));
        barra.add(Interfaz.boton("Retomar borrador", "retomar", this));
        barra.add(Interfaz.boton("Actualizar catálogo", "actualizar", this));
        add(barra, BorderLayout.NORTH);
        JPanel columnas = new JPanel(new GridLayout(1, 2, 12, 12));
        JPanel catalogo = Interfaz.panelConTitulo("Productos y combos disponibles");
        listaCatalogo.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        catalogo.add(new JScrollPane(listaCatalogo), BorderLayout.CENTER);
        JPanel campos = Interfaz.formulario();
        Interfaz.campo(campos, "Cantidad", campoCantidad);
        Interfaz.campo(campos, "Observaciones por línea", campoObservaciones);
        campos.add(Interfaz.boton("Agregar al pedido", "agregar", this));
        campos.add(Interfaz.boton("Ver composición", "composicion", this));
        catalogo.add(campos, BorderLayout.SOUTH);
        columnas.add(catalogo);
        JPanel pedido = Interfaz.panelConTitulo("Pedido actual");
        listaDetalles.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        pedido.add(new JScrollPane(listaDetalles), BorderLayout.CENTER);
        JPanel acciones = new JPanel(new GridLayout(2, 2, 6, 6));
        acciones.add(Interfaz.boton("Cambiar cantidad", "cantidad", this));
        acciones.add(Interfaz.boton("Quitar línea", "quitar", this));
        acciones.add(Interfaz.boton("Cobrar", "cobrar", this));
        acciones.add(Interfaz.boton("Cancelar pedido", "cancelar", this));
        pedido.add(acciones, BorderLayout.SOUTH);
        columnas.add(pedido);
        add(columnas, BorderLayout.CENTER);
        add(resumen, BorderLayout.SOUTH);
        actualizarCatalogo();
    }

    private String fechaActual() { return new SimpleDateFormat("dd/MM/yyyy HH:mm").format(new Date()); }

    private void actualizarCatalogo() throws OperacionNoPermitidaException {
        modeloCatalogo.clear();
        for (ArticuloVenta articulo : sistema.consultarCatalogo()) {
            try {
                articulo.validarDisponible();
                modeloCatalogo.addElement(articulo);
            } catch (OperacionNoPermitidaException error) {
                // Un combo con un componente inactivo tampoco puede venderse.
            }
        }
    }

    private void actualizarPedido() {
        modeloDetalles.clear();
        if (pedidoActual == null) {
            resumen.setText("Cree un pedido o retome un borrador.");
            return;
        }
        for (DetallePedido detalle : pedidoActual.getDetalles()) { modeloDetalles.addElement(detalle); }
        resumen.setText("Pedido " + pedidoActual.getIdPedido() + " | " + pedidoActual.getNombreCliente()
                + " | " + pedidoActual.getEstado() + " | Subtotal: " + Dinero.formato(pedidoActual.calcularSubtotal()));
    }

    private void exigirPedido() throws OperacionNoPermitidaException {
        if (pedidoActual == null || pedidoActual.getEstado() != EstadoPedido.BORRADOR) {
            throw new OperacionNoPermitidaException("Cree o retome un pedido en borrador.");
        }
    }

    private DetallePedido detalleSeleccionado() throws OperacionNoPermitidaException {
        DetallePedido detalle = listaDetalles.getSelectedValue();
        if (detalle == null) { throw new OperacionNoPermitidaException("Seleccione una línea del pedido."); }
        return detalle;
    }

    @Override
    public void actionPerformed(ActionEvent evento) {
        try {
            String accion = evento.getActionCommand();
            if (accion.equals("nuevo")) {
                String cliente = JOptionPane.showInputDialog(this, "Nombre del cliente (opcional)", "Nuevo pedido", JOptionPane.PLAIN_MESSAGE);
                if (cliente == null) { return; }
                pedidoActual = sistema.crearPedido(cliente, fechaActual());
            } else if (accion.equals("retomar")) {
                retomarBorrador();
            } else if (accion.equals("actualizar")) {
                actualizarCatalogo();
            } else if (accion.equals("composicion")) {
                ArticuloVenta articulo = listaCatalogo.getSelectedValue();
                if (articulo == null) { throw new OperacionNoPermitidaException("Seleccione un artículo."); }
                String texto = articulo.getNombre() + "\n";
                for (ComponenteCocina componente : articulo.crearComponentesCocina()) {
                    texto += componente.mostrarComponente(1) + "\n";
                }
                Interfaz.mostrarTexto(this, "Composición de una unidad", texto);
            } else {
                exigirPedido();
                if (accion.equals("agregar")) {
                    ArticuloVenta articulo = listaCatalogo.getSelectedValue();
                    if (articulo == null) { throw new OperacionNoPermitidaException("Seleccione un artículo."); }
                    pedidoActual = sistema.agregarArticulo(pedidoActual.getIdPedido(), articulo.getIdArticulo(),
                            Interfaz.leerCantidad(campoCantidad.getText()), campoObservaciones.getText());
                    campoObservaciones.setText("");
                } else if (accion.equals("cantidad")) {
                    DetallePedido detalle = detalleSeleccionado();
                    String cantidad = JOptionPane.showInputDialog(this, "Nueva cantidad", detalle.getCantidad());
                    if (cantidad == null) { return; }
                    pedidoActual = sistema.cambiarCantidad(pedidoActual.getIdPedido(), detalle.getNumeroLinea(), Interfaz.leerCantidad(cantidad));
                } else if (accion.equals("quitar")) {
                    pedidoActual = sistema.quitarDetalle(pedidoActual.getIdPedido(), detalleSeleccionado().getNumeroLinea());
                } else if (accion.equals("cancelar")) {
                    if (JOptionPane.showConfirmDialog(this, "¿Cancelar este borrador?", "Cancelar pedido",
                            JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) { return; }
                    pedidoActual = sistema.cambiarEstadoPedido(pedidoActual.getIdPedido(), EstadoPedido.CANCELADO);
                } else if (accion.equals("cobrar")) {
                    new DialogoCobro(ventana, sistema, pedidoActual).setVisible(true);
                    pedidoActual = sistema.consultarPedido(pedidoActual.getIdPedido());
                }
            }
            actualizarPedido();
            ventana.actualizarPedidos();
        } catch (OperacionNoPermitidaException error) {
            Interfaz.error(this, error);
        }
    }

    private void retomarBorrador() throws OperacionNoPermitidaException {
        DefaultListModel<Pedido> borradores = new DefaultListModel<>();
        for (Pedido pedido : sistema.consultarPedidos(sistema.getUsuarioActual().getSucursal())) {
            if (pedido.getEstado() == EstadoPedido.BORRADOR && pedido.getCajero().getIdUsuario() == sistema.getUsuarioActual().getIdUsuario()) {
                borradores.addElement(pedido);
            }
        }
        if (borradores.isEmpty()) { throw new OperacionNoPermitidaException("No tiene pedidos en borrador."); }
        JList<Pedido> lista = new JList<>(borradores);
        lista.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        lista.setSelectedIndex(0);
        if (JOptionPane.showConfirmDialog(this, new JScrollPane(lista), "Retomar borrador",
                JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            pedidoActual = lista.getSelectedValue();
        }
    }
}
