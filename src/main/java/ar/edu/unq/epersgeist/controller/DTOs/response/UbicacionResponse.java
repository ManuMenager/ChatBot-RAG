package ar.edu.unq.epersgeist.controller.DTOs.response;

import ar.edu.unq.epersgeist.modelo.TipoUbicacion;
import ar.edu.unq.epersgeist.modelo.Ubicacion;

import java.util.Set;
import java.util.stream.Collectors;

public record UbicacionResponse(Long id, String nombre, TipoUbicacion tipo, int nivelDeEnergia, Set<UbicacionConectadaDTO> ubicacionesConectadas) {
    public static UbicacionResponse desdeModelo(Ubicacion ubicacion) {
        return new UbicacionResponse(
                ubicacion.getId(),
                ubicacion.getNombre(),
                ubicacion.getTipo(),
                ubicacion.getEnergia(),
                ubicacion.getUbicacionesConectadas().stream().map(u -> new UbicacionConectadaDTO(u.getId(), u.getNombre(), u.getTipo()))
                        .collect(Collectors.toSet())
        );
    }
}
