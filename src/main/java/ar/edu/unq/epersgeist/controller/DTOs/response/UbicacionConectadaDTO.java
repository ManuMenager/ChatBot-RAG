package ar.edu.unq.epersgeist.controller.DTOs.response;

import ar.edu.unq.epersgeist.modelo.TipoUbicacion;

public record UbicacionConectadaDTO(Long id, String nombre, TipoUbicacion tipo) {}
