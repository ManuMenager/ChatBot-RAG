package ar.edu.unq.epersgeist.controller.DTOs.response;

import ar.edu.unq.epersgeist.modelo.Medium;

import java.util.List;

public record MediumResponse(Long id, String nombre, int mana, int manaMaximo, UbicacionResponse ubicacion, List<EspirituResponse> espiritus) {

    public static MediumResponse desdeModelo(Medium medium) {
        UbicacionResponse ubicacionDTO = UbicacionResponse.desdeModelo(medium.getUbicacion());
        List<EspirituResponse> espiritusDTOs = medium.getEspiritus().stream().map(EspirituResponse::desdeModelo).toList();
        return new MediumResponse(medium.getId(), medium.getNombre(), medium.getMana(), medium.getManaMax(), ubicacionDTO, espiritusDTOs);
    }
}