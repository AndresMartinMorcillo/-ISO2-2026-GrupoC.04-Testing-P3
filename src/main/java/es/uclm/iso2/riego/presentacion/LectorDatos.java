package es.uclm.iso2.riego.presentacion;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class LectorDatos {
    private static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("H:mm");
    private final EntradaSalida es;

    public LectorDatos(EntradaSalida es) {
        if (es == null) {
            throw new IllegalArgumentException("La entrada/salida no puede ser nula");
        }
        this.es = es;
    }

    public double leerDecimal(String mensaje) throws EntradaFinalizadaException {
        while (true) {
            String linea = leer(mensaje);
            try {
                return Double.parseDouble(linea.replace(',', '.'));
            } catch (NumberFormatException e) {
                es.escribir("Error: '" + linea + "' no es un número válido.");
            }
        }
    }

    public boolean leerSiNo(String mensaje) throws EntradaFinalizadaException {
        while (true) {
            String linea = leer(mensaje).toLowerCase();
            switch (linea) {
                case "s", "si", "sí":
                    return true;
                case "n", "no":
                    return false;
                default:
                    es.escribir("Error: responda 's' o 'n'.");
            }
        }
    }

    public LocalTime leerHora(String mensaje) throws EntradaFinalizadaException {
        while (true) {
            String linea = leer(mensaje);
            try {
                return LocalTime.parse(linea, FORMATO_HORA);
            } catch (DateTimeParseException e) {
                es.escribir("Error: '" + linea + "' no es una hora válida (formato HH:mm).");
            }
        }
    }

    private String leer(String mensaje) throws EntradaFinalizadaException {
        String linea = es.leerLinea(mensaje);
        if (linea == null) {
            throw new EntradaFinalizadaException();
        }
        return linea.trim();
    }
}
