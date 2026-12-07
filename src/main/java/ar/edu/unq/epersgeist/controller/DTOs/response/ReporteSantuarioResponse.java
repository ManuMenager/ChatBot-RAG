package ar.edu.unq.epersgeist.controller.DTOs.response;

import ar.edu.unq.epersgeist.modelo.ReporteSantuarioMasCorrupto;

public record ReporteSantuarioResponse(String nombreSantuario, Long mediumConMasDemonios, long totalDemonios, long totalDemoniosLibres) {

    public static ReporteSantuarioResponse desdeModelo(ReporteSantuarioMasCorrupto reporte) {
        return new ReporteSantuarioResponse(
                reporte.getNombreSantuario(),
                reporte.getMediumConMasDemonios()!= null ? reporte.getMediumConMasDemonios().getId() : null,
                reporte.getTotalDemonios(),
                reporte.getTotalDemoniosLibres()
        );
    }
}