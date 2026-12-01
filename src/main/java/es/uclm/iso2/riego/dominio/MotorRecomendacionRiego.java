package es.uclm.iso2.riego.dominio;

import java.time.LocalTime;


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

        if (humedad > UMBRAL_HUMEDAD_ALTA && temperatura < UMBRAL_TEMPERATURA_HELADA) {
            return Recomendacion.DRENAJE_EMERGENCIA;
        }

        if (esFranjaInsolacion(lectura.getHora())) {
            if (humedad < UMBRAL_HUMEDAD_CRITICA) {
                return Recomendacion.RIEGO_CRITICO;
            }
            Recomendacion base = evaluarReglasRiego(humedad, temperatura, lluvia);
            return base.implicaRiego() ? Recomendacion.POSPONER_RIEGO : base;
        }

        return evaluarReglasRiego(humedad, temperatura, lluvia);
    }

    Recomendacion evaluarReglasRiego(double humedad, double temperatura, boolean lluvia) {
        if (humedad < UMBRAL_HUMEDAD_MEDIA && lluvia) {
            return Recomendacion.NO_REGAR;
        }

        if (humedad < UMBRAL_HUMEDAD_BAJA && temperatura > UMBRAL_TEMPERATURA_ALTA && !lluvia) {
            return Recomendacion.RIEGO_INTENSO;
        }

        if (humedad >= UMBRAL_HUMEDAD_BAJA && humedad <= UMBRAL_HUMEDAD_MEDIA
                && temperatura > UMBRAL_TEMPERATURA_ALTA && !lluvia) {
            return Recomendacion.RIEGO_LIGERO;
        }
        return Recomendacion.SIN_ACCION;
    }

    boolean esFranjaInsolacion(LocalTime hora) {
        return !hora.isBefore(INICIO_INSOLACION) && hora.isBefore(FIN_INSOLACION);
    }
}
