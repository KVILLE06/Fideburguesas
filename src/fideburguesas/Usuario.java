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
public class Usuario implements Serializable {
    private static final long serialVersionUID = 1L;
    private int idUsuario;
    private String nombreCompleto;
    private String nombreUsuario;
    private String contrasena;
    private String salContrasena;
    private RolUsuario rol;
    private Sucursal sucursal;
    private boolean activo;

    public Usuario(int idUsuario, String nombreCompleto, String nombreUsuario,
            String contrasena, RolUsuario rol, Sucursal sucursal) throws OperacionNoPermitidaException {
        this.idUsuario = idUsuario;
        actualizarDatos(nombreCompleto, nombreUsuario, rol, sucursal);
        cambiarContrasena(contrasena);
        activo = true;
    }

    Usuario(int identificador, String nombre, String usuario, String hash, String sal,
            RolUsuario rol, Sucursal sucursal, boolean activo) {
        idUsuario = identificador;
        nombreCompleto = nombre;
        nombreUsuario = usuario;
        contrasena = hash;
        salContrasena = sal;
        this.rol = rol;
        this.sucursal = sucursal;
        this.activo = activo;
    }

    void protegerContrasena() {
        if (salContrasena == null) {
            salContrasena = java.util.UUID.randomUUID().toString();
            contrasena = calcularHash(contrasena);
        }
    }

    String getHashContrasena() { return contrasena; }
    String getSalContrasena() { return salContrasena; }

    private String calcularHash(String clave) {
        try {
            java.security.MessageDigest digest = java.security.MessageDigest.getInstance("SHA-256");
            byte[] resultado = digest.digest((salContrasena + ":" + clave)
                    .getBytes(java.nio.charset.StandardCharsets.UTF_8));
            return java.util.HexFormat.of().formatHex(resultado);
        } catch (java.security.NoSuchAlgorithmException error) {
            throw new IllegalStateException("SHA-256 no está disponible.", error);
        }
    }

    Usuario copiaParaCliente() {
        return new Usuario(this);
    }

    private Usuario(Usuario original) {
        idUsuario = original.idUsuario;
        nombreCompleto = original.nombreCompleto;
        nombreUsuario = original.nombreUsuario;
        rol = original.rol;
        sucursal = original.sucursal;
        activo = original.activo;
    }

    void actualizarDatos(String nombreCompleto, String nombreUsuario, RolUsuario rol,
            Sucursal sucursal) throws OperacionNoPermitidaException {
        String nombreValidado = Validaciones.textoObligatorio(nombreCompleto, "el nombre completo");
        String usuarioValidado = Validaciones.textoObligatorio(nombreUsuario, "el usuario");
        if (rol == null || sucursal == null || !sucursal.isActiva()) {
            throw new OperacionNoPermitidaException("Seleccione un rol y una sucursal activa.");
        }
        this.nombreCompleto = nombreValidado;
        this.nombreUsuario = usuarioValidado;
        this.rol = rol;
        this.sucursal = sucursal;
    }

    public boolean validarCredenciales(String usuario, String clave) {
        return activo && sucursal.isActiva() && nombreUsuario.equalsIgnoreCase(usuario)
                && contrasena != null
                && contrasena.equals(salContrasena == null ? clave : calcularHash(clave));
    }

    void cambiarContrasena(String clave) throws OperacionNoPermitidaException {
        Validaciones.contrasenaValida(clave);
        contrasena = clave;
        salContrasena = null;
        protegerContrasena();
    }

    void desactivar() { activo = false; }
    public int getIdUsuario() { return idUsuario; }
    public String getNombreCompleto() { return nombreCompleto; }
    public String getNombreUsuario() { return nombreUsuario; }
    public RolUsuario getRol() { return rol; }
    public Sucursal getSucursal() { return sucursal; }
    public boolean isActivo() { return activo; }

    @Override
    public String toString() {
        return idUsuario + " - " + nombreCompleto + " (" + nombreUsuario + ", " + rol + ")"
                + (activo ? "" : " [inactivo]");
    }
}
