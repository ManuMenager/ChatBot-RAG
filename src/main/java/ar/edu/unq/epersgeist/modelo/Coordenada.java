package ar.edu.unq.epersgeist.modelo;

import ar.edu.unq.epersgeist.modelo.excepciones.CoordenadaInvalidaException;

public record Coordenada(double latitud, double longitud) {
    public Coordenada {
        if(latitud > 90 || latitud < -90) throw new CoordenadaInvalidaException("La latitud debe estar entre -90 y 90");
        if(longitud < -180 || longitud > 180) throw new CoordenadaInvalidaException("La longitud debe estar entre -180 y 180");
    }
}