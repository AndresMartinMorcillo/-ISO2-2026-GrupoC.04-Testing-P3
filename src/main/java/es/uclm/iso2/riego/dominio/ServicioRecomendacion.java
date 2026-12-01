package es.uclm.iso2.riego.dominio;

public interface ServicioRecomendacion {
    Recomendacion recomendar(LecturaSensores lectura) throws LecturaInvalidaException;
}
