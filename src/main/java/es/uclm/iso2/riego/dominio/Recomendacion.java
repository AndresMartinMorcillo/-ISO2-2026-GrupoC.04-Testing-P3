package es.uclm.iso2.riego.dominio;

public enum Recomendacion {

    RIEGO_INTENSO("Riego Intenso"),
    RIEGO_LIGERO("Riego Ligero"),
    NO_REGAR("No Regar"),
    DRENAJE_EMERGENCIA("Drenaje de Emergencia"),
    RIEGO_CRITICO("Riego Crítico"),
    POSPONER_RIEGO("Posponer Riego"),
    SIN_ACCION("Sin Acción");

    private final String descripcion;

    Recomendacion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public boolean implicaRiego() {
        return this == RIEGO_INTENSO || this == RIEGO_LIGERO || this == RIEGO_CRITICO;
    }

    @Override
    public String toString() {
        return descripcion;
    }
}
