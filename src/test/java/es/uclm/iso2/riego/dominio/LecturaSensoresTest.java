package es.uclm.iso2.riego.dominio;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalTime;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * Unidad U2: constructor de LecturaSensores (validaciones de humedad, temperatura y hora).
 */
class LecturaSensoresTest {

    private static void comprobar(double humedad, double temperatura, boolean lluvia,
                                  LocalTime hora, boolean valido) {
        if (valido) {
            LecturaSensores lectura = assertDoesNotThrow(
                    () -> new LecturaSensores(humedad, temperatura, lluvia, hora));
            assertEquals(humedad, lectura.getHumedadSuelo());
            assertEquals(temperatura, lectura.getTemperatura());
            assertEquals(lluvia, lectura.isLluviaPrevista());
            assertEquals(hora, lectura.getHora());
        } else {
            assertThrows(LecturaInvalidaException.class,
                    () -> new LecturaSensores(humedad, temperatura, lluvia, hora));
        }
    }

    // Apartado 6: each use (EU-C1 a EU-C7)
    @ParameterizedTest(name = "{0}: h={1} t={2} lluvia={3} hora={4} valido={5}")
    @CsvSource(nullValues = "null", value = {
        "EU-C1, -10,    -80,    true,  12:00, false",
        "EU-C2, -0.01,  -50.01, false, null,  false",
        "EU-C3, 0,      -50,    true,  12:00, true",
        "EU-C4, 50,     20,     false, null,  false",
        "EU-C5, 100,    60,     true,  12:00, true",
        "EU-C6, 100.01, 60.01,  false, null,  false",
        "EU-C7, NaN,    NaN,    true,  12:00, false"
    })
    @DisplayName("Apartado 6 - each use")
    void eachUse(String id, double h, double t, boolean lluvia, LocalTime hora, boolean valido) {
        comprobar(h, t, lluvia, hora, valido);
    }

    // Apartado 7: pairwise (PC-1 a PC-49)
    @ParameterizedTest(name = "{0}: h={1} t={2} lluvia={3} hora={4} valido={5}")
    @CsvFileSource(resources = "/pairwise_constructor.csv", numLinesToSkip = 1, nullValues = "null")
    @DisplayName("Apartado 7 - pairwise")
    void pairwise(String id, double h, double t, boolean lluvia, LocalTime hora, boolean valido) {
        comprobar(h, t, lluvia, hora, valido);
    }

    // Apartado 8: cobertura de decisiones (DC-C1 a DC-C4)
    @ParameterizedTest(name = "{0}: h={1} t={2} lluvia={3} hora={4} valido={5}")
    @CsvSource(nullValues = "null", value = {
        "DC-C1, 50,    20,    true, 12:00, true",
        "DC-C2, -0.01, 20,    true, 12:00, false",
        "DC-C3, 50,    60.01, true, 12:00, false",
        "DC-C4, 50,    20,    true, null,  false"
    })
    @DisplayName("Apartado 8 - cobertura de decisiones")
    void decisiones(String id, double h, double t, boolean lluvia, LocalTime hora, boolean valido) {
        comprobar(h, t, lluvia, hora, valido);
    }

    // Apartado 9: MC/DC (MC-C1 a MC-C8)
    @ParameterizedTest(name = "{0}: h={1} t={2} lluvia={3} hora={4} valido={5}")
    @CsvSource(nullValues = "null", value = {
        "MC-C1, 50,     20,     true, 12:00, true",
        "MC-C2, -0.01,  20,     true, 12:00, false",
        "MC-C3, 100.01, 20,     true, 12:00, false",
        "MC-C4, NaN,    20,     true, 12:00, false",
        "MC-C5, 50,     -50.01, true, 12:00, false",
        "MC-C6, 50,     60.01,  true, 12:00, false",
        "MC-C7, 50,     NaN,    true, 12:00, false",
        "MC-C8, 50,     20,     true, null,  false"
    })
    @DisplayName("Apartado 9 - MC/DC")
    void mcdc(String id, double h, double t, boolean lluvia, LocalTime hora, boolean valido) {
        comprobar(h, t, lluvia, hora, valido);
    }
}
