package es.uclm.iso2.riego.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * Unidad U3: enum Recomendacion (implicaRiego y descripciones).
 */
class RecomendacionTest {

    // Apartados 6, 7 y 9: una clase por constante (7 casos); las decisiones y MC/DC
    // (D9) quedan cubiertas porque están las tres constantes "true" y las cuatro "false".
    @ParameterizedTest(name = "{0}.implicaRiego() = {1}")
    @CsvSource({
        "RIEGO_INTENSO,      true",
        "RIEGO_LIGERO,       true",
        "RIEGO_CRITICO,      true",
        "NO_REGAR,           false",
        "DRENAJE_EMERGENCIA, false",
        "POSPONER_RIEGO,     false",
        "SIN_ACCION,         false"
    })
    @DisplayName("implicaRiego para cada constante")
    void implicaRiego(Recomendacion recomendacion, boolean esperado) {
        assertEquals(esperado, recomendacion.implicaRiego());
    }
}
