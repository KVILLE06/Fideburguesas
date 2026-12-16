/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package fideburguesas;

import java.awt.BorderLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

/**
 *
 * @author kevin
 */
public class DialogoCobro extends JDialog implements ActionListener {
    private static final long serialVersionUID = 1L;
    private ConexionPOS sistema;
    private VentanaPrincipal ventana;
    private Pedido pedido;
    private JTextField campoPorcentaje = new JTextField("10", 12);
    private JTextField campoEfectivo = new JTextField(12);
    private JTextArea vistaPrevia = Interfaz.areaLectura();

    public DialogoCobro(VentanaPrincipal ventana, ConexionPOS sistema, Pedido pedido)
            throws OperacionNoPermitidaException {
        super(ventana, "Cobro - Pedido " + pedido.getIdPedido(), true);
        pedido.validarParaCobro();
        this.sistema = sistema;
        this.ventana = ventana;
        this.pedido = pedido;
        JPanel contenido = Interfaz.panelConTitulo("Revise el total antes de confirmar el pago");
        vistaPrevia.setText(pedido.mostrarPedido());
        contenido.add(new JScrollPane(vistaPrevia), BorderLayout.CENTER);
        JPanel campos = Interfaz.formulario();
        Interfaz.campo(campos, "Impuesto % (0 a 100)", campoPorcentaje);
        Interfaz.campo(campos, "Efectivo recibido", campoEfectivo);
        campos.add(new JLabel("10% es una tasa ilustrativa del avance 1."));
        campos.add(new JLabel("Pago en efectivo"));
        campos.add(Interfaz.boton("Calcular total y vuelto", "calcular", this));
        campos.add(Interfaz.boton("Cobrar y confirmar", "confirmar", this));
        contenido.add(campos, BorderLayout.SOUTH);
        setContentPane(contenido);
        setSize(800, 560);
        setLocationRelativeTo(ventana);
    }

    private double leerTasa() throws OperacionNoPermitidaException {
        try {
            double tasa = Double.parseDouble(campoPorcentaje.getText().trim().replace(',', '.')) / 100;
            Factura.calcularImpuesto(pedido.calcularSubtotal(), tasa);
            return tasa;
        } catch (NumberFormatException error) {
            throw new OperacionNoPermitidaException("Indique un porcentaje entre 0 y 100.");
        }
    }

    @Override
    public void actionPerformed(ActionEvent evento) {
        try {
            double tasa = leerTasa();
            int efectivo = Dinero.leerMonto(campoEfectivo.getText());
            int impuesto = Factura.calcularImpuesto(pedido.calcularSubtotal(), tasa);
            int total = Dinero.validarMonto((long) pedido.calcularSubtotal() + impuesto);
            if (evento.getActionCommand().equals("calcular")) {
                String pago = efectivo >= total ? "Vuelto: " + Dinero.formato(efectivo - total)
                        : "Falta efectivo: " + Dinero.formato(total - efectivo);
                vistaPrevia.setText(pedido.mostrarPedido() + "\nImpuesto: " + Dinero.formato(impuesto)
                        + "\nTOTAL: " + Dinero.formato(total) + "\n" + pago);
            } else {
                Factura factura = sistema.cobrarPedido(pedido.getIdPedido(), efectivo, tasa,
                        new SimpleDateFormat("dd/MM/yyyy HH:mm").format(new Date()));
                // El archivo se entrega aparte: un error de exportación nunca vuelve a cobrar.
                dispose();
                new DialogoFactura(ventana, factura).setVisible(true);
            }
        } catch (OperacionNoPermitidaException error) {
            Interfaz.error(this, error);
        }
    }
}
