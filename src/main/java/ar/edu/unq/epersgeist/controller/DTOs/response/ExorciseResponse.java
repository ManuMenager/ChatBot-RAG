package ar.edu.unq.epersgeist.controller.DTOs.response;

import ar.edu.unq.epersgeist.modelo.Medium;

import java.util.List;

public record ExorciseResponse(List<MediumResponse> mediums) {
    public static ExorciseResponse desdeModelo(Medium exorcista, Medium exorcizado) {
        return new ExorciseResponse(List.of(
                MediumResponse.desdeModelo(exorcista),
                MediumResponse.desdeModelo(exorcizado)
        ));
    }
}

