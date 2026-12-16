/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package fideburguesas;

import java.awt.BorderLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.DefaultListModel;
import javax.swing.JComboBox;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;

/**
 *
 * @author kevin
 */
public class PanelAdministracion extends JPanel implements ActionListener {
    private static final long serialVersionUID = 1L;
    private ConexionPOS sistema;
    private VentanaPrincipal ventana;
    private DefaultListModel<Sucursal> modeloSucursales = new DefaultListModel<>();
    private DefaultListModel<Usuario> modeloUsuarios = new DefaultListModel<>();
    private DefaultListModel<Producto> modeloProductos = new DefaultListModel<>();
    private DefaultListModel<Combo> modeloCombos = new DefaultListModel<>();
    private JList<Sucursal> listaSucursales = new JList<>(modeloSucursales);
    private JList<Usuario> listaUsuarios = new JList<>(modeloUsuarios);
    private JList<Producto> listaProductos = new JList<>(modeloProductos);
    private JList<Combo> listaCombos = new JList<>(modeloCombos);

    public PanelAdministracion(ConexionPOS sistema, VentanaPrincipal ventana)
            throws OperacionNoPermitidaException {
        this.sistema = sistema;
        this.ventana = ventana;
        setLayout(new BorderLayout(10, 10));
        JTabbedPane pestanas = new JTabbedPane();
        pestanas.addTab("Sucursales", crearPanel(listaSucursales, "sucursal"));
        pestanas.addTab("Usuarios", crearPanel(listaUsuarios, "usuario"));
        pestanas.addTab("Productos", crearPanel(listaProductos, "producto"));
        pestanas.addTab("Combos", crearPanel(listaCombos, "combo"));
        add(pestanas, BorderLayout.CENTER);
        actualizar();
    }

    private JPanel crearPanel(JList<?> lista, String tipo) {
        lista.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        JPanel panel = Interfaz.panelConTitulo("Seleccione un registro para editarlo o desactivarlo");
        panel.add(new JScrollPane(lista), BorderLayout.CENTER);
        JPanel botones = new JPanel();
        botones.add(Interfaz.boton("Nuevo", tipo + "Nuevo", this));
        botones.add(Interfaz.boton("Editar", tipo + "Editar", this));
        botones.add(Interfaz.boton("Desactivar", tipo + "Desactivar", this));
        panel.add(botones, BorderLayout.SOUTH);
        return panel;
    }

    private void actualizar() throws OperacionNoPermitidaException {
        modeloSucursales.clear();
        modeloUsuarios.clear();
        modeloProductos.clear();
        modeloCombos.clear();
        for (Sucursal sucursal : sistema.consultarSucursales()) { modeloSucursales.addElement(sucursal); }
        for (Usuario usuario : sistema.consultarUsuarios()) { modeloUsuarios.addElement(usuario); }
        for (ArticuloVenta articulo : sistema.consultarCatalogo()) {
            if (articulo instanceof Producto) { modeloProductos.addElement((Producto) articulo); }
            if (articulo instanceof Combo) { modeloCombos.addElement((Combo) articulo); }
        }
    }

    private boolean aceptar(JPanel campos, String titulo) {
        return JOptionPane.showConfirmDialog(this, campos, titulo, JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION;
    }

    private void exigirSeleccion(Object seleccionado) throws OperacionNoPermitidaException {
        if (seleccionado == null) { throw new OperacionNoPermitidaException("Seleccione un registro de la lista."); }
    }

    @Override
    public void actionPerformed(ActionEvent evento) {
        String accion = evento.getActionCommand();
        try {
            if (accion.startsWith("sucursal")) { editarSucursal(accion); }
            else if (accion.startsWith("usuario")) { editarUsuario(accion); }
            else if (accion.startsWith("producto")) { editarProducto(accion); }
            else { editarCombo(accion); }
            actualizar();
            ventana.actualizarPedidos();
        } catch (OperacionNoPermitidaException error) {
            Interfaz.error(this, error);
        }
    }

    private void editarSucursal(String accion) throws OperacionNoPermitidaException {
        Sucursal seleccionada = listaSucursales.getSelectedValue();
        if (accion.equals("sucursalNuevo")) { seleccionada = null; }
        else { exigirSeleccion(seleccionada); }
        if (accion.equals("sucursalDesactivar")) {
            if (confirmarDesactivacion()) { sistema.desactivarSucursal(seleccionada.getIdSucursal()); }
            return;
        }
        JTextField nombre = new JTextField(seleccionada == null ? "" : seleccionada.getNombre(), 26);
        JTextField direccion = new JTextField(seleccionada == null ? "" : seleccionada.getDireccion(), 26);
        JPanel campos = Interfaz.formulario();
        Interfaz.campo(campos, "Nombre", nombre);
        Interfaz.campo(campos, "Dirección", direccion);
        if (aceptar(campos, "Sucursal")) {
            if (accion.equals("sucursalNuevo")) { sistema.registrarSucursal(nombre.getText(), direccion.getText()); }
            else { sistema.actualizarSucursal(seleccionada.getIdSucursal(), nombre.getText(), direccion.getText()); }
        }
    }

    private void editarUsuario(String accion) throws OperacionNoPermitidaException {
        Usuario seleccionado = listaUsuarios.getSelectedValue();
        if (accion.equals("usuarioNuevo")) { seleccionado = null; }
        else { exigirSeleccion(seleccionado); }
        if (accion.equals("usuarioDesactivar")) {
            if (confirmarDesactivacion()) { sistema.desactivarUsuario(seleccionado.getIdUsuario()); }
            return;
        }
        JTextField nombre = new JTextField(seleccionado == null ? "" : seleccionado.getNombreCompleto(), 26);
        JTextField usuario = new JTextField(seleccionado == null ? "" : seleccionado.getNombreUsuario(), 26);
        JPasswordField clave = new JPasswordField(26);
        JPasswordField confirmacion = new JPasswordField(26);
        JComboBox<RolUsuario> rol = new JComboBox<>(RolUsuario.values());
        JComboBox<Sucursal> sucursal = new JComboBox<>();
        for (Sucursal registrada : sistema.consultarSucursales()) {
            if (registrada.isActiva()) { sucursal.addItem(registrada); }
        }
        if (seleccionado != null) {
            rol.setSelectedItem(seleccionado.getRol());
            sucursal.setSelectedItem(seleccionado.getSucursal());
        }
        JPanel campos = Interfaz.formulario();
        Interfaz.campo(campos, "Nombre completo", nombre);
        Interfaz.campo(campos, "Usuario único", usuario);
        Interfaz.campo(campos, seleccionado == null ? "Contraseña" : "Nueva clave (vacía: conservar)", clave);
        Interfaz.campo(campos, "Confirmar contraseña", confirmacion);
        Interfaz.campo(campos, "Rol", rol);
        Interfaz.campo(campos, "Sucursal", sucursal);
        if (aceptar(campos, "Cuenta del personal")) {
            String contrasena = new String(clave.getPassword());
            if (!contrasena.equals(new String(confirmacion.getPassword()))) {
                throw new OperacionNoPermitidaException("Las contraseñas no coinciden.");
            }
            if (seleccionado == null) {
                sistema.registrarUsuario(nombre.getText(), usuario.getText(), contrasena,
                        (RolUsuario) rol.getSelectedItem(), (Sucursal) sucursal.getSelectedItem());
            } else {
                sistema.actualizarUsuario(seleccionado.getIdUsuario(), nombre.getText(), usuario.getText(),
                        contrasena, (RolUsuario) rol.getSelectedItem(), (Sucursal) sucursal.getSelectedItem());
            }
        }
    }

    private void editarProducto(String accion) throws OperacionNoPermitidaException {
        Producto seleccionado = listaProductos.getSelectedValue();
        if (accion.equals("productoNuevo")) { seleccionado = null; }
        else { exigirSeleccion(seleccionado); }
        if (accion.equals("productoDesactivar")) {
            if (confirmarDesactivacion()) { sistema.desactivarArticulo(seleccionado.getIdArticulo()); }
            return;
        }
        JTextField nombre = new JTextField(seleccionado == null ? "" : seleccionado.getNombre(), 26);
        JTextField precio = new JTextField(seleccionado == null ? "" : Dinero.formato(seleccionado.getPrecioCentimos()));
        JTextField categoria = new JTextField(seleccionado == null ? "" : seleccionado.getCategoria());
        JTextField descripcion = new JTextField(seleccionado == null ? "" : seleccionado.getDescripcion());
        JPanel campos = Interfaz.formulario();
        Interfaz.campo(campos, "Nombre", nombre);
        Interfaz.campo(campos, "Precio (ejemplo: 4500,00)", precio);
        Interfaz.campo(campos, "Categoría", categoria);
        Interfaz.campo(campos, "Descripción (opcional)", descripcion);
        if (aceptar(campos, "Producto")) {
            if (seleccionado == null) {
                sistema.registrarProducto(nombre.getText(), Dinero.leerMonto(precio.getText()), descripcion.getText(), categoria.getText());
            } else {
                sistema.actualizarProducto(seleccionado.getIdArticulo(), nombre.getText(), Dinero.leerMonto(precio.getText()),
                        descripcion.getText(), categoria.getText());
            }
        }
    }

    private void editarCombo(String accion) throws OperacionNoPermitidaException {
        Combo seleccionado = listaCombos.getSelectedValue();
        if (accion.equals("comboNuevo")) { seleccionado = null; }
        else { exigirSeleccion(seleccionado); }
        if (accion.equals("comboDesactivar")) {
            if (confirmarDesactivacion()) { sistema.desactivarArticulo(seleccionado.getIdArticulo()); }
        } else {
            new DialogoCombo(ventana, sistema, seleccionado).setVisible(true);
        }
    }

    private boolean confirmarDesactivacion() {
        return JOptionPane.showConfirmDialog(this, "¿Desactivar el registro seleccionado? Se conservará el historial.",
                "Desactivar", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }
}
