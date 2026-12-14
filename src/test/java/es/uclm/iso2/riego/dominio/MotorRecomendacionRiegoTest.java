package es.uclm.iso2.riego.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalTime;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * Unidad U1: MotorRecomendacionRiego.recomendar (y los métodos de paquete que usa).
 * Casos tomados del documento de diseño ISO2-2026-GrupoC.04-Testing-P3 (apartados 6 a 9).
 */
class MotorRecomendacionRiegoTest {

    private final MotorRecomendacionRiego motor = new MotorRecomendacionRiego();

    private Recomendacion recomendar(double humedad, double temperatura, boolean lluvia, LocalTime hora)
            throws LecturaInvalidaException {
        return motor.recomendar(new LecturaSensores(humedad, temperatura, lluvia, hora));
    }

    // ------------------------------------------------------------------
    // Lectura nula (EU-15 / DC-1 / MC-01 / PW-119)
    // ------------------------------------------------------------------
    @Test
    @DisplayName("EU-15 / DC-1 / MC-01 / PW-119: lectura nula lanza LecturaInvalidaException")
    void lecturaNulaLanzaExcepcion() {
        LecturaInvalidaException e = assertThrows(LecturaInvalidaException.class,
                () -> motor.recomendar(null));
        assertEquals("La lectura de sensores no puede ser nula", e.getMessage());
    }

    // ------------------------------------------------------------------
    // Apartado 6: each use (EU-01 a EU-14)
    // ------------------------------------------------------------------
    @ParameterizedTest(name = "{0}: h={1} t={2} lluvia={3} hora={4} -> {5}")
    @CsvSource({
        "EU-01, 5,     -10,   true,  08:00, NO_REGAR",
        "EU-02, 15,    15,    false, 14:00, SIN_ACCION",
        "EU-03, 30,    40,    true,  20:00, NO_REGAR",
        "EU-04, 50,    4.99,  false, 11:59, SIN_ACCION",
        "EU-05, 80,    5,     true,  12:00, SIN_ACCION",
        "EU-06, 9.99,  25,    false, 15:59, RIEGO_CRITICO",
        "EU-07, 10,    25.01, true,  16:00, NO_REGAR",
        "EU-08, 19.99, 0,     false, 00:00, SIN_ACCION",
        "EU-09, 20,    -10,   true,  08:00, NO_REGAR",
        "EU-10, 39.99, 15,    false, 14:00, SIN_ACCION",
        "EU-11, 40,    40,    true,  20:00, SIN_ACCION",
        "EU-12, 40.01, 4.99,  false, 11:59, SIN_ACCION",
        "EU-13, 60,    5,     true,  12:00, SIN_ACCION",
        "EU-14, 60.01, 25,    false, 15:59, SIN_ACCION"
    })
    @DisplayName("Apartado 6 - each use")
    void eachUse(String id, double humedad, double temperatura, boolean lluvia,
                 LocalTime hora, Recomendacion esperado) throws LecturaInvalidaException {
        assertEquals(esperado, recomendar(humedad, temperatura, lluvia, hora));
    }

    // ------------------------------------------------------------------
    // Apartado 7: pairwise (PW-1 a PW-118, en un fichero CSV de recursos)
    // ------------------------------------------------------------------
    @ParameterizedTest(name = "{0}: h={1} t={2} lluvia={3} hora={4} -> {5}")
    @CsvFileSource(resources = "/pairwise_recomendar.csv", numLinesToSkip = 1)
    @DisplayName("Apartado 7 - pairwise")
    void pairwise(String id, double humedad, double temperatura, boolean lluvia,
                  LocalTime hora, Recomendacion esperado) throws LecturaInvalidaException {
        assertEquals(esperado, recomendar(humedad, temperatura, lluvia, hora));
    }

    // ------------------------------------------------------------------
    // Apartado 8: cobertura de decisiones (DC-2 a DC-7; DC-1 es la lectura nula)
    // ------------------------------------------------------------------
    @ParameterizedTest(name = "{0}: h={1} t={2} lluvia={3} hora={4} -> {5}")
    @CsvSource({
        "DC-2, 80, -10, false, 08:00, DRENAJE_EMERGENCIA",
        "DC-3, 30, 40,  false, 08:00, RIEGO_LIGERO",
        "DC-4, 15, 40,  false, 14:00, POSPONER_RIEGO",
        "DC-5, 9.99, 15, false, 14:00, RIEGO_CRITICO",
        "DC-6, 30, 15,  true,  14:00, NO_REGAR",
        "DC-7, 50, 15,  false, 08:00, SIN_ACCION"
    })
    @DisplayName("Apartado 8 - cobertura de decisiones")
    void decisiones(String id, double humedad, double temperatura, boolean lluvia,
                    LocalTime hora, Recomendacion esperado) throws LecturaInvalidaException {
        assertEquals(esperado, recomendar(humedad, temperatura, lluvia, hora));
    }

    // ------------------------------------------------------------------
    // Apartado 9: MC/DC (MC-02 a MC-21; MC-01 es la lectura nula)
    // ------------------------------------------------------------------
    @ParameterizedTest(name = "{0}: h={1} t={2} lluvia={3} hora={4} -> {5}")
    @CsvSource({
        "MC-02, 80,    -10, false, 08:00, DRENAJE_EMERGENCIA",
        "MC-03, 80,    15,  false, 08:00, SIN_ACCION",
        "MC-04, 50,    -10, false, 08:00, SIN_ACCION",
        "MC-05, 9.99,  15,  false, 14:00, RIEGO_CRITICO",
        "MC-06, 9.99,  15,  false, 11:59, SIN_ACCION",
        "MC-07, 9.99,  15,  false, 16:00, SIN_ACCION",
        "MC-08, 10,    15,  false, 14:00, SIN_ACCION",
        "MC-09, 15,    40,  false, 14:00, POSPONER_RIEGO",
        "MC-10, 30,    40,  false, 14:00, POSPONER_RIEGO",
        "MC-11, 30,    15,  true,  14:00, NO_REGAR",
        "MC-12, 30,    15,  true,  08:00, NO_REGAR",
        "MC-13, 30,    15,  false, 08:00, SIN_ACCION",
        "MC-14, 50,    15,  true,  08:00, SIN_ACCION",
        "MC-15, 15,    40,  false, 08:00, RIEGO_INTENSO",
        "MC-16, 30,    40,  false, 08:00, RIEGO_LIGERO",
        "MC-17, 15,    15,  false, 08:00, SIN_ACCION",
        "MC-18, 40,    40,  false, 08:00, RIEGO_LIGERO",
        "MC-19, 40.01, 40,  false, 08:00, SIN_ACCION",
        "MC-20, 40,    25,  false, 08:00, SIN_ACCION",
        "MC-21, 40,    40,  true,  08:00, SIN_ACCION"
    })
    @DisplayName("Apartado 9 - MC/DC")
    void mcdc(String id, double humedad, double temperatura, boolean lluvia,
              LocalTime hora, Recomendacion esperado) throws LecturaInvalidaException {
        assertEquals(esperado, recomendar(humedad, temperatura, lluvia, hora));
    }
}
