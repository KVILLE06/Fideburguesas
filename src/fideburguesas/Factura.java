/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package fideburguesas;

import java.io.Serializable;

/**
 *
 * @author kevin
 */
public class Factura implements Serializable {
    private static final long serialVersionUID = 1L;
    private int numeroFactura;
    private Pedido pedido;
    private String fechaHora;
    private String cliente;
    private String nombreCajero;
    private String nombreSucursal;
    private String desglose;
    private double tasaImpuesto;
    private int subtotalCentimos;
    private int impuestoCentimos;
    private int totalCentimos;
    private int montoRecibidoCentimos;
    private int vueltoCentimos;

    public Factura(int numeroFactura, Pedido pedido, int recibidoCentimos, double tasa,
            String fechaHora) throws OperacionNoPermitidaException {
        this.numeroFactura = numeroFactura;
        this.pedido = pedido;
        this.fechaHora = Validaciones.textoObligatorio(fechaHora, "la fecha de facturación");
        cliente = pedido.getNombreCliente();
        nombreCajero = pedido.getCajero().getNombreCompleto();
        nombreSucursal = pedido.getSucursal().getNombre();
        subtotalCentimos = pedido.calcularSubtotal();
        impuestoCentimos = calcularImpuesto(subtotalCentimos, tasa);
        tasaImpuesto = tasa;
        totalCentimos = Dinero.validarMonto((long) subtotalCentimos + impuestoCentimos);
        montoRecibidoCentimos = Dinero.validarMonto(recibidoCentimos);
        if (recibidoCentimos < totalCentimos) {
            throw new OperacionNoPermitidaException("Efectivo insuficiente. Total: " + Dinero.formato(totalCentimos));
        }
        vueltoCentimos = recibidoCentimos - totalCentimos;
        desglose = "";
        for (DetallePedido detalle : pedido.getDetalles()) {
            desglose += detalle.mostrarLinea() + "\n";
        }
    }

    Factura(int numeroFactura, Pedido pedido, String fechaHora, String cliente, String nombreCajero,
            String nombreSucursal, String desglose, double tasa, int subtotal, int impuesto,
            int total, int recibido, int vuelto) {
        this.numeroFactura = numeroFactura;
        this.pedido = pedido;
        this.fechaHora = fechaHora;
        this.cliente = cliente;
        this.nombreCajero = nombreCajero;
        this.nombreSucursal = nombreSucursal;
        this.desglose = desglose;
        tasaImpuesto = tasa;
        subtotalCentimos = subtotal;
        impuestoCentimos = impuesto;
        totalCentimos = total;
        montoRecibidoCentimos = recibido;
        vueltoCentimos = vuelto;
    }

    String getFechaHora() { return fechaHora; }
    String getCliente() { return cliente; }
    String getNombreCajero() { return nombreCajero; }
    String getNombreSucursal() { return nombreSucursal; }
    String getDesglose() { return desglose; }
    double getTasaImpuesto() { return tasaImpuesto; }
    int getMontoRecibidoCentimos() { return montoRecibidoCentimos; }

    Factura copiaParaCliente() {
        return new Factura(this);
    }

    private Factura(Factura original) {
        numeroFactura = original.numeroFactura;
        pedido = original.pedido.copiaParaCliente();
        fechaHora = original.fechaHora;
        cliente = original.cliente;
        nombreCajero = original.nombreCajero;
        nombreSucursal = original.nombreSucursal;
        desglose = original.desglose;
        tasaImpuesto = original.tasaImpuesto;
        subtotalCentimos = original.subtotalCentimos;
        impuestoCentimos = original.impuestoCentimos;
        totalCentimos = original.totalCentimos;
        montoRecibidoCentimos = original.montoRecibidoCentimos;
        vueltoCentimos = original.vueltoCentimos;
    }

    public static int calcularImpuesto(int subtotalCentimos, double tasa)
            throws OperacionNoPermitidaException {
        Dinero.validarMonto(subtotalCentimos);
        if (Double.isNaN(tasa) || Double.isInfinite(tasa) || tasa < 0 || tasa > 1) {
            throw new OperacionNoPermitidaException("La tasa debe estar entre 0 y 1.");
        }
        return Dinero.validarMonto(Math.round(subtotalCentimos * tasa));
    }

    public int calcularTotal() { return totalCentimos; }
    public int calcularVuelto() { return vueltoCentimos; }

    public String generarComprobante() {
        // Todo el texto proviene de valores copiados al cobrar, incluso el encabezado.
        return "FideBurguesas - " + nombreSucursal + "\n"
                + "FACTURA " + numeroFactura + " | Pedido " + pedido.getIdPedido() + "\n"
                + "Fecha: " + fechaHora + "\nCajero: " + nombreCajero + "\nCliente: " + cliente
                + "\n--------------------------------------------------\n" + desglose
                + "--------------------------------------------------\n"
                + "Subtotal: " + Dinero.formato(subtotalCentimos) + "\n"
                + "Impuesto (" + (tasaImpuesto * 100) + "%): " + Dinero.formato(impuestoCentimos) + "\n"
                + "TOTAL: " + Dinero.formato(totalCentimos) + "\n"
                + "Pago: Efectivo\nRecibido: " + Dinero.formato(montoRecibidoCentimos) + "\n"
                + "Vuelto: " + Dinero.formato(vueltoCentimos) + "\n\n"
                + "Gracias por su visita. Comprobante académico de demostración.\n";
    }

    public int getNumeroFactura() { return numeroFactura; }
    public Pedido getPedido() { return pedido; }
    public int getSubtotalCentimos() { return subtotalCentimos; }
    public int getImpuestoCentimos() { return impuestoCentimos; }

    @Override
    public String toString() {
        return "Factura " + numeroFactura + " | Pedido " + pedido.getIdPedido()
                + " | Total " + Dinero.formato(totalCentimos);
    }
}
