package es.uclm.iso2.riego.dominio;

/**
 * Abstracción del servicio que genera recomendaciones de riego
 * (principio de inversión de dependencias: la interfaz de usuario
 * depende de esta interfaz, no de la implementación concreta).
 */
public interface ServicioRecomendacion {

    /**
     * Genera la recomendación de riego para una lectura de sensores.
     *
     * @param lectura lectura de sensores (no nula)
     * @return la recomendación correspondiente
     * @throws LecturaInvalidaException si la lectura es nula
     */
    Recomendacion recomendar(LecturaSensores lectura) throws LecturaInvalidaException;
}
