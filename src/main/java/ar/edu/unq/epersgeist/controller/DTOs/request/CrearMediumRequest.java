package ar.edu.unq.epersgeist.controller.DTOs.request;

import ar.edu.unq.epersgeist.modelo.Coordenada;
import ar.edu.unq.epersgeist.modelo.Medium;
import ar.edu.unq.epersgeist.modelo.Ubicacion;

public record CrearMediumRequest(String nombre, String descripcion, Integer manaMax, Integer mana, Long ubicacionId, Coordenada coordenada) {

    public Medium aModelo(Ubicacion ubicacion) {
        return new Medium(nombre, descripcion, manaMax, mana, ubicacion);
    }
}