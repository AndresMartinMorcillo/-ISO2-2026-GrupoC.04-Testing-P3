package es.uclm.iso2.riego.presentacion;

import es.uclm.iso2.riego.dominio.LecturaInvalidaException;
import es.uclm.iso2.riego.dominio.LecturaSensores;
import es.uclm.iso2.riego.dominio.Recomendacion;
import es.uclm.iso2.riego.dominio.ServicioRecomendacion;

import java.time.LocalTime;

/**
 * Controlador de la interfaz de línea de comandos. Recibe sus dependencias
 * por constructor, por lo que no está acoplado a la consola real ni a una
 * implementación concreta de las reglas de negocio.
 */
public class AplicacionRiego {

    private final EntradaSalida es;
    private final LectorDatos lector;
    private final ServicioRecomendacion servicio;

    public AplicacionRiego(EntradaSalida es, ServicioRecomendacion servicio) {
        if (es == null || servicio == null) {
            throw new IllegalArgumentException("Las dependencias no pueden ser nulas");
        }
        this.es = es;
        this.lector = new LectorDatos(es);
        this.servicio = servicio;
    }

    /** Bucle principal: pide lecturas y muestra recomendaciones hasta que el usuario decida salir. */
    public void ejecutar() {
        es.escribir("=== Sistema de recomendación de riego para invernaderos ===");
        try {
            boolean continuar = true;
            while (continuar) {
                procesarLectura();
                continuar = lector.leerSiNo("¿Desea realizar otra consulta? (s/n): ");
            }
        } catch (EntradaFinalizadaException e) {
            es.escribir("");
            es.escribir("Fin de la entrada de datos.");
        }
        es.escribir("Hasta pronto.");
    }

    private void procesarLectura() throws EntradaFinalizadaException {
        double humedad = lector.leerDecimal("Humedad del suelo (%): ");
        double temperatura = lector.leerDecimal("Temperatura ambiente (ºC): ");
        boolean lluvia = lector.leerSiNo("¿Hay previsión de lluvia en las próximas 24 h? (s/n): ");
        LocalTime hora = lector.leerHora("Hora actual (HH:mm): ");

        try {
            LecturaSensores lectura = new LecturaSensores(humedad, temperatura, lluvia, hora);
            Recomendacion recomendacion = servicio.recomendar(lectura);
            es.escribir("Recomendación: " + recomendacion.getDescripcion());
        } catch (LecturaInvalidaException e) {
            es.escribir("Error en los datos: " + e.getMessage());
        }
    }
}
