package es.uclm.iso2.riego.presentacion;

/**
 * Abstracción de la entrada/salida de texto. Permite sustituir la consola
 * real por una simulada en las pruebas.
 */
public interface EntradaSalida {

    /** Escribe un mensaje seguido de salto de línea. */
    void escribir(String mensaje);

    /**
     * Muestra un mensaje y lee una línea de texto.
     *
     * @return la línea leída, o null si no hay más entrada
     */
    String leerLinea(String mensaje);
}
