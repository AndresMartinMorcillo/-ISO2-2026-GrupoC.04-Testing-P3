package es.uclm.iso2.riego.presentacion;

import es.uclm.iso2.riego.dominio.MotorRecomendacionRiego;

/**
 * Punto de entrada: compone los objetos y arranca la aplicación.
 */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        new AplicacionRiego(new Consola(), new MotorRecomendacionRiego()).ejecutar();
    }
}
