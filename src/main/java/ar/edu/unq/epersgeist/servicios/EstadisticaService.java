package ar.edu.unq.epersgeist.servicios;

import ar.edu.unq.epersgeist.modelo.ReporteSantuarioMasCorrupto;

import java.util.List;
import java.util.Map;

public interface EstadisticaService {
    ReporteSantuarioMasCorrupto santuarioCorrupto();
    List<String> ubicacionesFrias();
    void normalize();
    List<String> ubicacionesConflictivas();
    Map<String, Integer> sucesos();
}
