package ar.edu.unq.epersgeist.controller.DTOs.response;

import ar.edu.unq.epersgeist.modelo.Espiritu;

public record EspirituResponse(Long id, String nombre, String tipo, Integer nivelDeConexion, UbicacionResponse ubicacion) {
    public static EspirituResponse desdeModelo(Espiritu espiritu) {
        return new EspirituResponse(
                espiritu.getId(),
                espiritu.getNombre(),
                espiritu.getTipo(),
                espiritu.getNivelDeConexion(),
                UbicacionResponse.desdeModelo(espiritu.getUbicacion())
        );
    }
}
