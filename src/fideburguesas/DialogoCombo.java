/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package fideburguesas;

import java.awt.BorderLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import javax.swing.DefaultListModel;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;

/**
 *
 * @author kevin
 */
public class DialogoCombo extends JDialog implements ActionListener {
    private static final long serialVersionUID = 1L;
    private ConexionPOS sistema;
    private int idCombo;
    private JTextField campoNombre = new JTextField(25);
    private JTextField campoPrecio = new JTextField(12);
    private JTextField campoCantidad = new JTextField("1", 6);
    private JComboBox<Producto> productos = new JComboBox<>();
    private DefaultListModel<DetalleCombo> modeloComponentes = new DefaultListModel<>();
    private JList<DetalleCombo> listaComponentes = new JList<>(modeloComponentes);

    public DialogoCombo(VentanaPrincipal ventana, ConexionPOS sistema, Combo combo)
            throws OperacionNoPermitidaException {
        super(ventana, "Definir combo", true);
        this.sistema = sistema;
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        JPanel contenido = Interfaz.panelConTitulo("Al menos dos productos distintos. El combo tiene un precio propio.");
        JPanel campos = Interfaz.formulario();
        Interfaz.campo(campos, "Nombre del combo", campoNombre);
        Interfaz.campo(campos, "Precio del combo", campoPrecio);
        Interfaz.campo(campos, "Producto", productos);
        Interfaz.campo(campos, "Cantidad por combo", campoCantidad);
        contenido.add(campos, BorderLayout.NORTH);
        contenido.add(new JScrollPane(listaComponentes), BorderLayout.CENTER);
        JPanel botones = new JPanel();
        botones.add(Interfaz.boton("Agregar producto", "agregar", this));
        botones.add(Interfaz.boton("Cambiar cantidad", "cantidad", this));
        botones.add(Interfaz.boton("Quitar", "quitar", this));
        botones.add(Interfaz.boton("Guardar combo", "guardar", this));
        contenido.add(botones, BorderLayout.SOUTH);
        for (ArticuloVenta articulo : sistema.consultarCatalogo()) {
            if (articulo instanceof Producto && articulo.isActivo()) { productos.addItem((Producto) articulo); }
        }
        if (combo != null) {
            idCombo = combo.getIdArticulo();
            campoNombre.setText(combo.getNombre());
            campoPrecio.setText(Dinero.formato(combo.getPrecioCentimos()));
            for (DetalleCombo detalle : combo.getComponentes()) {
                // El editor usa detalles propios y no modifica el catálogo al cancelar.
                modeloComponentes.addElement(new DetalleCombo(detalle));
            }
        }
        setContentPane(contenido);
        setSize(820, 480);
        setLocationRelativeTo(ventana);
    }

    @Override
    public void actionPerformed(ActionEvent evento) {
        try {
            String accion = evento.getActionCommand();
            if (accion.equals("guardar")) {
                ArrayList<DetalleCombo> componentes = new ArrayList<>();
                for (int posicion = 0; posicion < modeloComponentes.size(); posicion++) {
                    componentes.add(modeloComponentes.get(posicion));
                }
                sistema.guardarCombo(idCombo, campoNombre.getText(), Dinero.leerMonto(campoPrecio.getText()), componentes);
                dispose();
            } else if (accion.equals("agregar")) {
                Producto producto = (Producto) productos.getSelectedItem();
                int cantidad = Interfaz.leerCantidad(campoCantidad.getText());
                DetalleCombo nuevoDetalle = new DetalleCombo(producto, cantidad);
                for (int posicion = 0; posicion < modeloComponentes.size(); posicion++) {
                    DetalleCombo detalle = modeloComponentes.get(posicion);
                    if (detalle.getProducto() == producto) {
                        detalle.cambiarCantidad(Dinero.validarMonto((long) detalle.getCantidad() + cantidad));
                        listaComponentes.repaint();
                        return;
                    }
                }
                modeloComponentes.addElement(nuevoDetalle);
            } else {
                DetalleCombo detalle = listaComponentes.getSelectedValue();
                if (detalle == null) { throw new OperacionNoPermitidaException("Seleccione un componente."); }
                if (accion.equals("quitar")) { modeloComponentes.removeElement(detalle); }
                else { detalle.cambiarCantidad(Interfaz.leerCantidad(campoCantidad.getText())); }
                listaComponentes.repaint();
            }
        } catch (OperacionNoPermitidaException error) {
            Interfaz.error(this, error);
        }
    }
}
