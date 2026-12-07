package ar.edu.unq.epersgeist.servicios.impl;

import ar.edu.unq.epersgeist.controller.excepciones.UbicacionInvalidaException;
import ar.edu.unq.epersgeist.modelo.*;
import ar.edu.unq.epersgeist.modelo.excepciones.CoordenadaInvalidaException;
import ar.edu.unq.epersgeist.persistencia.dao.mongo.UbicacionMongoDAO;
import ar.edu.unq.epersgeist.persistencia.dao.mongo.entity.UbicacionMongo;
import ar.edu.unq.epersgeist.persistencia.dao.sql.EspirituDAO;
import ar.edu.unq.epersgeist.persistencia.dao.sql.MediumDAO;
import ar.edu.unq.epersgeist.persistencia.dao.sql.UbicacionDAO;
import ar.edu.unq.epersgeist.persistencia.dao.neo.UbicacionNeo4JDAO;
import ar.edu.unq.epersgeist.persistencia.dao.neo.entity.UbicacionNeo4J;
import ar.edu.unq.epersgeist.persistencia.excepciones.PersistenciaException;
import ar.edu.unq.epersgeist.servicios.DTOs.UbicacionNeoDTO;
import ar.edu.unq.epersgeist.servicios.DTOs.UbicacionSQLDTO;
import ar.edu.unq.epersgeist.servicios.UbicacionService;
import ar.edu.unq.epersgeist.servicios.excepciones.*;
import ar.edu.unq.epersgeist.modelo.Espiritu;
import ar.edu.unq.epersgeist.modelo.Medium;
import ar.edu.unq.epersgeist.servicios.ia.EmbeddingService;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.mongodb.core.geo.GeoJsonPolygon;
import org.springframework.stereotype.Service;
import org.springframework.data.geo.Point;
import java.util.List;
import java.util.Optional;
import java.util.Map;

@Service
@Transactional
public class UbicacionServiceImpl implements UbicacionService {
    private UbicacionDAO ubicacionDAO;
    private UbicacionNeo4JDAO ubicacionNeo4JDAO;
    private EspirituDAO espirituDAO;
    private MediumDAO mediumDAO;
    private UbicacionMongoDAO ubicacionMongoDAO;
    private EmbeddingService embeddingService;

    public UbicacionServiceImpl(UbicacionDAO ubicacion, EspirituDAO espirituDAO, MediumDAO mediumDAO,  UbicacionNeo4JDAO ubicacionNeo4JDAO, UbicacionMongoDAO ubicacionMongoDAO, EmbeddingService embeddingService) {
        this.ubicacionDAO = ubicacion;
        this.espirituDAO = espirituDAO;
        this.mediumDAO = mediumDAO;
        this.ubicacionNeo4JDAO = ubicacionNeo4JDAO;
        this.ubicacionMongoDAO = ubicacionMongoDAO;
        this.embeddingService = embeddingService;
    }

    @Override
    public void guardar(Ubicacion ubicacion, List<Coordenada> coordenadas) {
        validarUbicacionPersistible(ubicacion);
        //boolean esNueva = ubicacion.getId() == null;
        Ubicacion ubicacionGuardada = this.ubicacionDAO.save(ubicacion);
        this.ubicacionNeo4JDAO.save(new UbicacionNeo4J(ubicacion));
        this.persistirCoordenadas(ubicacion, coordenadas);
        this.indexarDescripcion(ubicacionGuardada);
    }

    private void indexarDescripcion (Ubicacion ubicacion) {
        Map<String, Object> metadata = Map.of(
                "categoria",      "descripcion",
                "tipo_entidad",   "ubicacion",
                "nombre_entidad", ubicacion.getNombre()
        );
        String idDeLaUbicacion = embeddingService.generarVectorId(ubicacion.getId());
        embeddingService.indexar(idDeLaUbicacion, ubicacion.getDescripcion(), metadata);
    }

    private void persistirCoordenadas(Ubicacion ubicacion, List<Coordenada> coordenadas) {
        if (coordenadas.size() < 4) throw new CoordenadaInvalidaException("Deben haber al menos 4 coordenadas para completar un polígono");
        List<Point> puntos = coordenadas.stream().map(coordenada -> new Point(coordenada.longitud(), coordenada.latitud())).toList();
        GeoJsonPolygon areaDeLaUbicacion = new GeoJsonPolygon(puntos);
        if(this.ubicacionMongoDAO.existeInterseccionConElArea(areaDeLaUbicacion)) throw new UbicacionInvalidaException("El área de la ubicación a guardar interfiere con el área de otra ubicación creada...");
        this.ubicacionMongoDAO.save(new UbicacionMongo(ubicacion.getId(), areaDeLaUbicacion));
    }

    private void validarUbicacionPersistible(Ubicacion ubicacion) {
        if(ubicacion.getNombre() == null) throw new PersistenciaException("No se puede guardar una Ubicación sin nombre...");
        if(!ubicacionDAO.ubicacionesConNombre(ubicacion.getNombre()).isEmpty()){
            throw new UbicacionNombreRepetidoException("No se puede guardar una ubicacion con un nombre ya existente: " + ubicacion.getNombre());
        }
        if(ubicacion.getEnergia() == null){throw new PersistenciaException("No se puede guardar una ubicación sin energía...");}
    }

    @Override
    public Ubicacion recuperar(Long ubicacionId) {
        Ubicacion ubicacion = this.ubicacionDAO.findById(ubicacionId)
                .orElseThrow(() -> new EntidadNoEncontradaException(Ubicacion.class, ubicacionId));
        ubicacionNeo4JDAO.findById(ubicacionId)
                .ifPresent(neo -> neo.proyectarConexiones(ubicacion));
        return ubicacion;
    }

    @Override
    public void eliminar(Ubicacion ubicacion) {
        boolean tieneMediums = mediumDAO.existeMediumEnUbicacion(ubicacion.getId());
        boolean tieneEspiritus = espirituDAO.existeEspirituEnUbicacion(ubicacion.getId());
        if (tieneMediums || tieneEspiritus) {
            throw new UbicacionNoEliminableException("No se puede eliminar una ubicación con mediums o espíritus");
        }
        this.ubicacionDAO.delete(ubicacion);
        this.ubicacionNeo4JDAO.detachDelete(ubicacion.getId());
        this.ubicacionMongoDAO.deleteById(ubicacion.getId());
        this.embeddingService.desindexar(ubicacion.getId());
    }

    @Override
    public List<Ubicacion> recuperarTodos() {
        var ubicaciones = this.ubicacionDAO.findAll();
        var ubicacionesNeo4J = this.ubicacionNeo4JDAO.findAll();
        return ubicaciones.stream().map(ubicacion -> {
            var neo = ubicacionesNeo4J.stream()
                    .filter(u -> u.getId().equals(ubicacion.getId()))
                    .findFirst()
                    .orElseThrow(() -> new EntidadNoEncontradaException(UbicacionNeo4J.class, ubicacion.getId()));
            neo.proyectarConexiones(ubicacion);
            return ubicacion;
        }).toList();
    }

    @Override
    public List<Espiritu> espiritusEn(Long ubicacionId) {
        this.ubicacionDAO.findById(ubicacionId).orElseThrow(() -> new EntidadNoEncontradaException(Ubicacion.class, ubicacionId));
        return espirituDAO.buscarPorUbicacion(ubicacionId);
    }

    @Override
    public List<Medium> mediumsSinEspiritusEn(Long ubicacionId) {
        this.ubicacionDAO.findById(ubicacionId).orElseThrow(() -> new EntidadNoEncontradaException(Ubicacion.class, ubicacionId));
        return mediumDAO.mediumsSinEspiritusEn(ubicacionId);
    }

    @Override
    public void eliminarTodos() {
        this.ubicacionDAO.deleteAll();
        this.ubicacionNeo4JDAO.detachDeleteAll();
        this.ubicacionMongoDAO.deleteAll();
    }

    @Override
    public Ubicacion actualizar(Ubicacion ubicacionParaActualizar) {
        this.ubicacionDAO.save(ubicacionParaActualizar);
        return ubicacionParaActualizar;
    }

    @Override
    public void conectar(Long idOrigen, Long idDestino, Long costo) {
        this.validarConexionPersistible(idOrigen, idDestino, costo);
        Ubicacion origen = ubicacionDAO.findById(idOrigen)
                .orElseThrow(() -> new EntidadNoEncontradaException(Ubicacion.class, idOrigen));
        Ubicacion destino = ubicacionDAO.findById(idDestino)
                .orElseThrow(() -> new EntidadNoEncontradaException(Ubicacion.class, idDestino));
        ubicacionNeo4JDAO.findById(idOrigen)
                .ifPresent(neo -> neo.proyectarConexiones(origen));

        origen.conectarCon(destino, costo);

        ubicacionNeo4JDAO.conectar(idOrigen, idDestino, costo);
    }

    private void validarConexionPersistible(Long idOrigen, Long idDestino, Long costo) {
        if(idOrigen == null || idDestino == null) throw new ConexionInvalidaException("No se puede conectar una Ubicación nula...");
        if(costo == null) throw new ConexionInvalidaException("No se puede conectar con un costo nulo...");
    }

    @Override
    public Boolean estanConectadas(Long idOrigen, Long idDestino) {
        ubicacionDAO.findById(idOrigen)
                .orElseThrow(() -> new EntidadNoEncontradaException(Ubicacion.class, idOrigen));
        ubicacionDAO.findById(idDestino)
                .orElseThrow(() -> new EntidadNoEncontradaException(Ubicacion.class, idDestino));

        return ubicacionNeo4JDAO.estanConectadas(idOrigen, idDestino);
    }

    @Override
    public Long obtenerCosto(Long idOrigen, Long idDestino) {
        return ubicacionNeo4JDAO.obtenerCosto(idOrigen, idDestino);
    }

    @Override
    public List<UbicacionSQLDTO> ubicacionesSobrecargadas(Integer umbralDeEnergia) {
        if (umbralDeEnergia < 0 || umbralDeEnergia > 99) { throw new UmbralInvalidoException("El umbral de energía debe ser entre 0 y 99"); }
        return this.ubicacionDAO.ubicacionesConEnergiaSuperiorA(umbralDeEnergia).stream().map(
                ubicacion -> new UbicacionSQLDTO(ubicacion.getId(), ubicacion.getNombre(), ubicacion.getTipo(), ubicacion.getEnergia())
        ).toList();
    }

    @Override
    public List<UbicacionNeoDTO> caminoMasCorto(Long idOrigen, Long idDestino) {
        this.ubicacionDAO.findById(idOrigen).orElseThrow(() -> new EntidadNoEncontradaException(Ubicacion.class, idOrigen));
        this.ubicacionDAO.findById(idDestino).orElseThrow(() -> new EntidadNoEncontradaException(Ubicacion.class, idDestino));

        List<UbicacionNeoDTO> caminoMasCorto = this.ubicacionNeo4JDAO.caminoMasCorto(idOrigen, idDestino).stream().map(
                ubicacionNeo4J -> new UbicacionNeoDTO(ubicacionNeo4J.getId(), ubicacionNeo4J.getNombre(), ubicacionNeo4J.getTipo())
        ).toList();
        if(caminoMasCorto.isEmpty()) throw new UbicacionesNoConectadasException("Las ubicaciones no se encuentran conectadas.");

        return caminoMasCorto;
    }

    @Override
    public List<UbicacionNeoDTO> caminoMasRentable(Long idOrigen, Long idDestino) {
        ubicacionDAO.findById(idOrigen).orElseThrow(() -> new EntidadNoEncontradaException(Ubicacion.class, idOrigen));
        ubicacionDAO.findById(idDestino).orElseThrow(() -> new EntidadNoEncontradaException(Ubicacion.class, idDestino));

        List<UbicacionNeo4J> caminoNeo4J = this.ubicacionNeo4JDAO.caminoMasRentable(idOrigen, idDestino);

        if (caminoNeo4J == null || caminoNeo4J.isEmpty()) {
            throw new UbicacionesNoConectadasException("Las ubicaciones no se encuentran conectadas.");
        }

        return caminoNeo4J.stream().map(n -> new UbicacionNeoDTO(n.getId(), n.getNombre(), n.getTipo())).toList();
    }

    @Override
    public List<HarmonicResult> harmonicResult(List<Long> ids) {
        if(ids == null) throw new HarmonicResultInvalidoException("No se puede crear un HarmonicResult de una lista nula");
        List<Ubicacion> ubicaciones = ubicacionDAO.findAllById(ids);
        if (ubicaciones.size() != ids.size()) {
            throw new EntidadNoEncontradaException("Algún id de la lista no corresponde a una Ubicación existente.");
        }
        return ubicacionNeo4JDAO.harmonicResult(ids);
    }

    @Override
    public Optional<Ubicacion> recuperarPorNombre(String nombre) {
        return this.ubicacionDAO.findByNombre(nombre);
    }
}
