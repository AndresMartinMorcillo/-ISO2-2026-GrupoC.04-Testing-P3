package es.uclm.iso2.riego.presentacion;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import es.uclm.iso2.riego.dominio.MotorRecomendacionRiego;

/**
 * Prueba de integración mínima de la capa de presentación (solo para alcanzar el 80 % de cobertura).
 */
class AplicacionRiegoTest {

    @Test
    @DisplayName("Una consulta completa muestra la recomendación")
    void consultaCompleta() {
        ByteArrayInputStream entrada = new ByteArrayInputStream("30\n40\nn\n14:00\nn\n".getBytes());
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        Consola consola = new Consola(entrada, new PrintStream(buffer, true));

        new AplicacionRiego(consola, new MotorRecomendacionRiego()).ejecutar();

        assertTrue(buffer.toString().contains("Posponer Riego"));
    }

    @Test
    @DisplayName("Sin datos de entrada la aplicación termina informando del fin de la entrada")
    void sinEntrada() {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        Consola consola = new Consola(new ByteArrayInputStream(new byte[0]), new PrintStream(buffer, true));

        new AplicacionRiego(consola, new MotorRecomendacionRiego()).ejecutar();

        assertTrue(buffer.toString().contains("Fin de la entrada de datos."));
    }
}
