package es.uclm.iso2.riego.presentacion;

public class EntradaFinalizadaException extends Exception {

    private static final long serialVersionUID = 1L;

    public EntradaFinalizadaException() {
        super("No hay más datos de entrada");
    }
}
