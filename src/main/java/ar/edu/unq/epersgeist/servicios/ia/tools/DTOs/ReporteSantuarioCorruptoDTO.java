package ar.edu.unq.epersgeist.servicios.ia.tools.DTOs;

public record ReporteSantuarioCorruptoDTO(
        String nombreSantuario,
        MediumNombreDTO mediumConMasDemonios,
        long cantidadDemonios,
        long cantidadDemoniosLibres
) {}
