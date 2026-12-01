package es.uclm.iso2.riego.dominio;

import java.time.LocalTime;

/**
 * Datos de entrada del sistema: una lectura de los sensores del invernadero.
 *
 * Es inmutable y valida todos sus datos en el constructor, de forma que
 * nunca puede existir una lectura en estado inválido.
 */
public final class LecturaSensores {

    public static final double HUMEDAD_MIN = 0.0;
    public static final double HUMEDAD_MAX = 100.0;
    public static final double TEMPERATURA_MIN = -50.0;
    public static final double TEMPERATURA_MAX = 60.0;

    private final double humedadSuelo;
    private final double temperatura;
    private final boolean lluviaPrevista;
    private final LocalTime hora;

    /**
     * @param humedadSuelo   humedad del suelo en %, en [0, 100]
     * @param temperatura    temperatura ambiente en ºC, en [-50, 60]
     * @param lluviaPrevista true si hay previsión de lluvia en las próximas 24 h
     * @param hora           hora del día de la lectura (no nula)
     * @throws LecturaInvalidaException si algún dato no es válido
     */
    public LecturaSensores(double humedadSuelo, double temperatura,
                           boolean lluviaPrevista, LocalTime hora)
            throws LecturaInvalidaException {
        this.humedadSuelo = validarHumedad(humedadSuelo);
        this.temperatura = validarTemperatura(temperatura);
        this.lluviaPrevista = lluviaPrevista;
        this.hora = validarHora(hora);
    }

    private static double validarHumedad(double humedad) throws LecturaInvalidaException {
        if (Double.isNaN(humedad) || humedad < HUMEDAD_MIN || humedad > HUMEDAD_MAX) {
            throw new LecturaInvalidaException(
                    "La humedad del suelo debe estar entre " + HUMEDAD_MIN + " y " + HUMEDAD_MAX
                            + " %, valor recibido: " + humedad);
        }
        return humedad;
    }

    private static double validarTemperatura(double temperatura) throws LecturaInvalidaException {
        if (Double.isNaN(temperatura) || temperatura < TEMPERATURA_MIN || temperatura > TEMPERATURA_MAX) {
            throw new LecturaInvalidaException(
                    "La temperatura debe estar entre " + TEMPERATURA_MIN + " y " + TEMPERATURA_MAX
                            + " ºC, valor recibido: " + temperatura);
        }
        return temperatura;
    }

    private static LocalTime validarHora(LocalTime hora) throws LecturaInvalidaException {
        if (hora == null) {
            throw new LecturaInvalidaException("La hora no puede ser nula");
        }
        return hora;
    }

    public double getHumedadSuelo() {
        return humedadSuelo;
    }

    public double getTemperatura() {
        return temperatura;
    }

    public boolean isLluviaPrevista() {
        return lluviaPrevista;
    }

    public LocalTime getHora() {
        return hora;
    }

    @Override
    public String toString() {
        return "LecturaSensores[humedad=" + humedadSuelo + "%, temperatura=" + temperatura
                + "ºC, lluviaPrevista=" + lluviaPrevista + ", hora=" + hora + "]";
    }
}
