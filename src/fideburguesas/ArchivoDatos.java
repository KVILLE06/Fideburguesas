/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package fideburguesas;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.OutputStreamWriter;

/**
 *
 * @author kevin
 */
public class ArchivoDatos {
    private File carpetaDatos;
    private File archivoSistema;

    public ArchivoDatos() {
        this(new File("datos"));
    }

    public ArchivoDatos(File carpetaDatos) {
        this.carpetaDatos = carpetaDatos;
        archivoSistema = new File(carpetaDatos, "sistema.dat");
    }

    public SistemaPOS cargar() throws IOException, ClassNotFoundException, OperacionNoPermitidaException {
        if (!archivoSistema.exists()) {
            if (new File(carpetaDatos, "sistema.bak").exists()
                    || new File(carpetaDatos, "sistema.tmp").exists()) {
                throw new IOException("Falta sistema.dat, pero existen archivos de respaldo. Revise datos antes de continuar.");
            }
            return new SistemaPOS();
        }
        ObjectInputStream entrada = new ObjectInputStream(new FileInputStream(archivoSistema));
        try {
            Object datos = entrada.readObject();
            if (!(datos instanceof SistemaPOS)) {
                throw new IOException("El archivo no corresponde a FideBurguesas.");
            }
            return (SistemaPOS) datos;
        } finally {
            entrada.close();
        }
    }

    public void guardar(SistemaPOS sistema) throws IOException {
        if (!carpetaDatos.exists() && !carpetaDatos.mkdirs()) {
            throw new IOException("No se pudo crear la carpeta de datos.");
        }
        File temporal = new File(carpetaDatos, "sistema.tmp");
        ObjectOutputStream salida = new ObjectOutputStream(new FileOutputStream(temporal));
        try {
            salida.writeObject(sistema);
        } finally {
            salida.close();
        }
        // Primero se termina la escritura; el archivo anterior queda como respaldo.
        File respaldo = new File(carpetaDatos, "sistema.bak");
        if (respaldo.exists() && !respaldo.delete()) {
            throw new IOException("No se pudo renovar el respaldo de datos.");
        }
        boolean habiaArchivo = archivoSistema.exists();
        if (habiaArchivo && !archivoSistema.renameTo(respaldo)) {
            throw new IOException("No se pudo respaldar el archivo anterior.");
        }
        if (!temporal.renameTo(archivoSistema)) {
            if (habiaArchivo && !respaldo.renameTo(archivoSistema)) {
                throw new IOException("No se pudo guardar. Los datos anteriores permanecen en sistema.bak.");
            }
            throw new IOException("No se pudo reemplazar el archivo de datos.");
        }
    }

    public static void guardarFactura(Factura factura, File destino) throws IOException {
        OutputStreamWriter escritor = new OutputStreamWriter(new FileOutputStream(destino), "UTF-8");
        try {
            escritor.write(factura.generarComprobante());
        } finally {
            escritor.close();
        }
    }
}
