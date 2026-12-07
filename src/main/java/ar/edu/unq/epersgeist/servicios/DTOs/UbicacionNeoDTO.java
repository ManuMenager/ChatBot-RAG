package ar.edu.unq.epersgeist.servicios.DTOs;


import ar.edu.unq.epersgeist.modelo.TipoUbicacion;

public record UbicacionNeoDTO(Long id, String nombre, TipoUbicacion tipo) {}