package es.uclm.iso2.riego.dominio;

import java.time.LocalTime;

/**
 * Implementación de las reglas de negocio del ciclo de riego.
 *
 * Orden de evaluación (prioridad de mayor a menor):
 * <ol>
 *   <li>Drenaje de Emergencia: humedad &gt; 60 % y temperatura &lt; 5 ºC.
 *       Es una medida de seguridad, no un riego, por lo que no se ve
 *       afectada por la franja horaria.</li>
 *   <li>Franja de máxima insolación [12:00, 16:00): si la humedad es
 *       &lt; 10 % se activa el Riego Crítico. Si no, cualquier riego que
 *       correspondiera se pospone (Posponer Riego).</li>
 *   <li>No Regar: humedad &lt; 40 % y lluvia prevista.</li>
 *   <li>Riego Intenso: humedad &lt; 20 %, temperatura &gt; 25 ºC y sin lluvia.</li>
 *   <li>Riego Ligero: 20 % &lt;= humedad &lt;= 40 %, temperatura &gt; 25 ºC y sin lluvia.</li>
 *   <li>Sin Acción: en cualquier otro caso.</li>
 * </ol>
 */
public class MotorRecomendacionRiego implements ServicioRecomendacion {

    public static final double UMBRAL_HUMEDAD_CRITICA = 10.0;
    public static final double UMBRAL_HUMEDAD_BAJA = 20.0;
    public static final double UMBRAL_HUMEDAD_MEDIA = 40.0;
    public static final double UMBRAL_HUMEDAD_ALTA = 60.0;
    public static final double UMBRAL_TEMPERATURA_ALTA = 25.0;
    public static final double UMBRAL_TEMPERATURA_HELADA = 5.0;
    public static final LocalTime INICIO_INSOLACION = LocalTime.of(12, 0);
    public static final LocalTime FIN_INSOLACION = LocalTime.of(16, 0);

    @Override
    public Recomendacion recomendar(LecturaSensores lectura) throws LecturaInvalidaException {
        if (lectura == null) {
            throw new LecturaInvalidaException("La lectura de sensores no puede ser nula");
        }

        double humedad = lectura.getHumedadSuelo();
        double temperatura = lectura.getTemperatura();
        boolean lluvia = lectura.isLluviaPrevista();

        // Regla 4: prevención de congelación de raíces
        if (humedad > UMBRAL_HUMEDAD_ALTA && temperatura < UMBRAL_TEMPERATURA_HELADA) {
            return Recomendacion.DRENAJE_EMERGENCIA;
        }

        // Regla 5: franja horaria de máxima insolación
        if (esFranjaInsolacion(lectura.getHora())) {
            if (humedad < UMBRAL_HUMEDAD_CRITICA) {
                return Recomendacion.RIEGO_CRITICO;
            }
            Recomendacion base = evaluarReglasRiego(humedad, temperatura, lluvia);
            return base.implicaRiego() ? Recomendacion.POSPONER_RIEGO : base;
        }

        return evaluarReglasRiego(humedad, temperatura, lluvia);
    }

    /**
     * Reglas 1, 2 y 3 (riego intenso, riego ligero y no regar).
     */
    Recomendacion evaluarReglasRiego(double humedad, double temperatura, boolean lluvia) {
        // Regla 3: lluvia inminente
        if (humedad < UMBRAL_HUMEDAD_MEDIA && lluvia) {
            return Recomendacion.NO_REGAR;
        }
        // Regla 1: riego intenso
        if (humedad < UMBRAL_HUMEDAD_BAJA && temperatura > UMBRAL_TEMPERATURA_ALTA && !lluvia) {
            return Recomendacion.RIEGO_INTENSO;
        }
        // Regla 2: riego ligero
        if (humedad >= UMBRAL_HUMEDAD_BAJA && humedad <= UMBRAL_HUMEDAD_MEDIA
                && temperatura > UMBRAL_TEMPERATURA_ALTA && !lluvia) {
            return Recomendacion.RIEGO_LIGERO;
        }
        return Recomendacion.SIN_ACCION;
    }

    /**
     * La franja de máxima insolación incluye las 12:00 y excluye las 16:00.
     */
    boolean esFranjaInsolacion(LocalTime hora) {
        return !hora.isBefore(INICIO_INSOLACION) && hora.isBefore(FIN_INSOLACION);
    }
}
