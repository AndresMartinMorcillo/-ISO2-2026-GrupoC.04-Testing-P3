package es.uclm.iso2.riego.dominio;

/**
 * Se lanza cuando los datos de una lectura de sensores no son válidos
 * (valores fuera de rango o nulos).
 */
public class LecturaInvalidaException extends Exception {

    private static final long serialVersionUID = 1L;

    public LecturaInvalidaException(String mensaje) {
        super(mensaje);
    }
}
