package es.uclm.iso2.riego.presentacion;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.charset.Charset;

/**
 * Implementación de {@link EntradaSalida} sobre flujos de entrada y salida
 * (por defecto, teclado y pantalla).
 */
public class Consola implements EntradaSalida {

    private final BufferedReader entrada;
    private final PrintStream salida;

    public Consola() {
        this(System.in, System.out);
    }

    public Consola(InputStream entrada, PrintStream salida) {
        if (entrada == null || salida == null) {
            throw new IllegalArgumentException("Los flujos de entrada y salida no pueden ser nulos");
        }
        this.entrada = new BufferedReader(new InputStreamReader(entrada, Charset.defaultCharset()));
        this.salida = salida;
    }

    @Override
    public void escribir(String mensaje) {
        salida.println(mensaje);
    }

    @Override
    public String leerLinea(String mensaje) {
        salida.print(mensaje);
        salida.flush();
        try {
            return entrada.readLine();
        } catch (IOException e) {
            return null;
        }
    }
}
