package ar.edu.unq.epersgeist.servicios.impl;

import ar.edu.unq.epersgeist.modelo.Medium;
import ar.edu.unq.epersgeist.modelo.ReporteSantuarioMasCorrupto;
import ar.edu.unq.epersgeist.modelo.Santuario;
import ar.edu.unq.epersgeist.persistencia.dao.mongo.EstadisticaMongoDAO;
import ar.edu.unq.epersgeist.persistencia.dao.mongo.dto.SucesoConteo;
import ar.edu.unq.epersgeist.persistencia.dao.sql.EspirituDAO;
import ar.edu.unq.epersgeist.persistencia.dao.sql.MediumDAO;
import ar.edu.unq.epersgeist.persistencia.dao.sql.UbicacionDAO;
import ar.edu.unq.epersgeist.servicios.EstadisticaService;
import ar.edu.unq.epersgeist.servicios.excepciones.SantuarioCorruptoException;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;


import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Transactional
public class EstadisticaServiceImpl implements EstadisticaService {

    private UbicacionDAO ubicacionDAO;
    private EspirituDAO espirituDAO;
    private MediumDAO mediumDAO;
    private EstadisticaMongoDAO estadisticaMongoDAO;

    public EstadisticaServiceImpl( UbicacionDAO ubicacionDAO, EspirituDAO espirituDAO, MediumDAO mediumDAO, EstadisticaMongoDAO estadisticaMongoDAO) {
        this.ubicacionDAO = ubicacionDAO;
        this.espirituDAO = espirituDAO;
        this.mediumDAO = mediumDAO;
        this.estadisticaMongoDAO = estadisticaMongoDAO;
    }

    public ReporteSantuarioMasCorrupto santuarioCorrupto() {
        if (ubicacionDAO.findAllSantuarios().isEmpty()) throw new SantuarioCorruptoException("No hay santuarios registrados");
        Santuario santuarioCorrupto = ubicacionDAO.findSantuariosCorruptos(PageRequest.of(0, 1))
                .stream()
                .findFirst()
                .orElseThrow(() -> new SantuarioCorruptoException("No se pudo determinar el santuario corrupto"));

        String nombreSantuario = santuarioCorrupto.getNombre();

        long cantDemonios = espirituDAO.contarDemoniosEnLaUbicacion(nombreSantuario);
        long cantLibres = espirituDAO.contarDemoniosLibresEnLaUbicacion(nombreSantuario);
        Medium medium = mediumDAO.mediumsConMasDemoniosEn(nombreSantuario, PageRequest.of(0, 1))
                                    .stream()
                                   .findFirst()
                                    .orElse(null);

        return new ReporteSantuarioMasCorrupto(nombreSantuario, medium, cantDemonios, cantLibres);
    }

    public List<String> ubicacionesFrias(){
        return estadisticaMongoDAO.ubicacionesFrias();
    }

    @Override
    public void normalize() {
        estadisticaMongoDAO.normalize();
    }

    public List<String> ubicacionesConflictivas() { return estadisticaMongoDAO.ubicacionesConflictivas();}

    @Override
    public Map<String, Integer> sucesos() {
        Map<String, Integer> sucesos = new HashMap<>();
        sucesos.put("exorcismos", 0);
        sucesos.put("invocaciones demoniacas", 0);
        sucesos.put("sucesos desconocidos", 0);

        estadisticaMongoDAO.contarPorTipoDeSuceso()
                .stream()
                .filter(s -> !s.getTipo().equals("otro"))
                .forEach(s -> sucesos.put(s.getTipo(), s.getCantidad()));

        return sucesos;
    }

}
