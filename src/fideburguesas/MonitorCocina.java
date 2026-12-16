/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package fideburguesas;

import java.util.ArrayList;

/**
 *
 * @author kevin
 */
public class MonitorCocina {
    private Sucursal sucursal;
    private ConexionPOS sistema;

    public MonitorCocina(Sucursal sucursal, ConexionPOS sistema) {
        this.sucursal = sucursal;
        this.sistema = sistema;
    }

    public ArrayList<Pedido> consultarPendientes() throws OperacionNoPermitidaException {
        ArrayList<Pedido> pendientes = new ArrayList<>();
        for (Pedido pedido : sistema.consultarPedidos(sucursal)) {
            if (pedido.getEstado() == EstadoPedido.PENDIENTE || pedido.getEstado() == EstadoPedido.EN_PREPARACION) {
                pendientes.add(pedido);
            }
        }
        return pendientes;
    }

    public String mostrarPedidos() throws OperacionNoPermitidaException {
        String texto = "Cocina - " + sucursal.getNombre() + "\n\n";
        for (Pedido pedido : consultarPendientes()) {
            texto += pedido + "\n";
            for (DetallePedido detalle : pedido.getDetalles()) {
                texto += detalle.mostrarDetalleCocina();
            }
            texto += "----------------------------------------\n";
        }
        return texto;
    }

    public void iniciarPreparacion(int idPedido) throws OperacionNoPermitidaException {
        validarPedidoDelMonitor(idPedido);
        sistema.cambiarEstadoPedido(idPedido, EstadoPedido.EN_PREPARACION);
    }

    public void marcarListo(int idPedido) throws OperacionNoPermitidaException {
        validarPedidoDelMonitor(idPedido);
        sistema.cambiarEstadoPedido(idPedido, EstadoPedido.LISTO);
    }

    private void validarPedidoDelMonitor(int idPedido) throws OperacionNoPermitidaException {
        for (Pedido pedido : consultarPendientes()) {
            if (pedido.getIdPedido() == idPedido) { return; }
        }
        throw new OperacionNoPermitidaException("Seleccione un pedido pendiente de esta sucursal.");
    }
}
