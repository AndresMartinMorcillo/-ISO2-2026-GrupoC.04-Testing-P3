package es.uclm.iso2.riego.dominio;

public class LecturaInvalidaException extends Exception {

    private static final long serialVersionUID = 1L;

    public LecturaInvalidaException(String mensaje) {
        super(mensaje);
    }
}
