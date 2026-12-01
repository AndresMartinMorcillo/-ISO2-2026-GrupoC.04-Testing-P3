package es.uclm.iso2.riego.presentacion;

/**
 * Se lanza cuando el usuario cierra la entrada (fin de fichero) mientras
 * el programa espera un dato.
 */
public class EntradaFinalizadaException extends Exception {

    private static final long serialVersionUID = 1L;

    public EntradaFinalizadaException() {
        super("No hay más datos de entrada");
    }
}
