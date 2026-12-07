package ar.edu.unq.epersgeist.servicios.impl;

import ar.edu.unq.epersgeist.modelo.*;
import ar.edu.unq.epersgeist.modelo.excepciones.CoordenadaInvalidaException;
import ar.edu.unq.epersgeist.persistencia.dao.mongo.UbicacionMongoDAO;
import ar.edu.unq.epersgeist.persistencia.dao.mongo.entity.UbicacionMongo;
import ar.edu.unq.epersgeist.persistencia.dao.mongo.entity.EspirituMongo;
import ar.edu.unq.epersgeist.persistencia.dao.mongo.entity.MediumMongo;
import ar.edu.unq.epersgeist.persistencia.dao.mongo.EspirituMongoDAO;
import ar.edu.unq.epersgeist.persistencia.dao.mongo.MediumMongoDAO;
import ar.edu.unq.epersgeist.persistencia.dao.sql.EspirituDAO;
import ar.edu.unq.epersgeist.persistencia.dao.sql.MediumDAO;
import ar.edu.unq.epersgeist.persistencia.dao.sql.UbicacionDAO;
import ar.edu.unq.epersgeist.persistencia.dao.neo.UbicacionNeo4JDAO;
import ar.edu.unq.epersgeist.persistencia.excepciones.PersistenciaException;
import ar.edu.unq.epersgeist.servicios.MediumService;
import ar.edu.unq.epersgeist.servicios.excepciones.EntidadNoEncontradaException;
import ar.edu.unq.epersgeist.servicios.excepciones.MovimientoInvalidoException;
import ar.edu.unq.epersgeist.servicios.ia.EmbeddingService;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.core.geo.GeoJsonPoint;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;


@Service
@Transactional
public class MediumServiceImpl implements MediumService {

    private MediumDAO dao;
    private EspirituDAO daoEspiritu;
    private UbicacionDAO daoUbicacion;
    private UbicacionNeo4JDAO daoUbicacionNeo4J;
    private MediumMongoDAO mediumMongoDAO;
    private EspirituMongoDAO espirituMongoDAO;
    private UbicacionMongoDAO ubicacionMongoDAO;
    private EmbeddingService embeddingService;

    public MediumServiceImpl(MediumDAO dao, EspirituDAO daoEspiritu, UbicacionDAO daoUbicacion, UbicacionNeo4JDAO daoUbicacionNeo4J, MediumMongoDAO mediumMongoDAO, EspirituMongoDAO espirituMongoDAO, UbicacionMongoDAO ubicacionMongoDAO, EmbeddingService embeddingService) {
        this.dao = dao;
        this.daoEspiritu = daoEspiritu;
        this.daoUbicacion = daoUbicacion;
        this.daoUbicacionNeo4J = daoUbicacionNeo4J;
        this.mediumMongoDAO = mediumMongoDAO;
        this.espirituMongoDAO = espirituMongoDAO;
        this.ubicacionMongoDAO = ubicacionMongoDAO;
        this.embeddingService = embeddingService;
    }

    @Override
    public void guardar(Medium medium, Coordenada coordenada) {
        validarMediumPersistible(medium);
        //boolean esNuevo = medium.getId() == null;
        Medium mediumGuardado = this.dao.save(medium);
        this.persistirCoordenadas(mediumGuardado, coordenada);
        indexarDescripcion(mediumGuardado);
    }

    private void indexarDescripcion(Medium medium) {
        Map<String, Object> metadata = Map.of(
                "categoria", "medium",
                "nombre_entidad", medium.getNombre()
        );
        String idDelMedium = embeddingService.generarVectorId(medium.getId());
        embeddingService.indexar(idDelMedium, medium.getDescripcion(), metadata);
    }

    private void persistirCoordenadas(Medium medium, Coordenada coordenada) {
        GeoJsonPoint posicionDelMedium = new GeoJsonPoint(coordenada.longitud(), coordenada.latitud());
        if(!this.ubicacionMongoDAO.formaParteDelAreaDe(posicionDelMedium, medium.getUbicacion().getId())) throw new CoordenadaInvalidaException("La coordenada no forma parte del área de la ubicación del Medium");
        this.mediumMongoDAO.save(new MediumMongo(medium.getId(), posicionDelMedium));
    }

    private void validarMediumPersistible(Medium medium) {
        if(medium.getNombre() == null) throw new PersistenciaException("No se puede guardar un Medium sin nombre...");
        if(medium.getManaMax() == null) throw new PersistenciaException("No se puede guardar un Medium sin manaMax...");
        if(medium.getMana() == null) throw new PersistenciaException("No se puede guardar un Medium sin mana...");
        if(this.dao.existeConNombre(medium.getNombre())) throw new PersistenciaException("Ya está persistido el Medium dado.");
    }

    @Override
    public Medium recuperar(Long mediumId) {
        Medium medium = this.dao.findById(mediumId)
                .orElseThrow(() -> new EntidadNoEncontradaException(Medium.class, mediumId));
        return medium;
    }

    @Override
    public void eliminar(Medium medium) {
        this.dao.findById(medium.getId()).ifPresent(mediumRecuperado -> {
            mediumRecuperado.desconectarseDeEspiritus();
            this.dao.delete(mediumRecuperado);
            this.mediumMongoDAO.deleteById(mediumRecuperado.getId());
            this.embeddingService.desindexar(medium.getId());
        });
    }

    @Override
    public void descansar(Long mediumId) {
        Medium mediumRecuperado = this.dao.findById(mediumId).orElseThrow(() -> new EntidadNoEncontradaException(Medium.class, mediumId));
        mediumRecuperado.recuperarse();
    }

    @Override
    public void exorcizar(Long idMediumExorcista, Long idMediumAExorcizar) {
        Medium mediumExorcista = this.dao.findById(idMediumExorcista).orElseThrow(() -> new EntidadNoEncontradaException(Medium.class, idMediumExorcista));
        Medium mediumAExorcizar = this.dao.findById(idMediumAExorcizar).orElseThrow(() -> new EntidadNoEncontradaException(Medium.class, idMediumAExorcizar));
        List<Espiritu> espiritusDemoniacosAExorcizar = this.dao.espiritusDemoniacos(idMediumAExorcizar);
        List<Espiritu> espiritusAngelicalesExorcistas = this.dao.espiritusAngelicales(idMediumExorcista);
        mediumExorcista.exorcizarA(mediumAExorcizar, espiritusAngelicalesExorcistas, espiritusDemoniacosAExorcizar);
    }

    @Override
    public List<Espiritu> espiritus(Long mediumId) {
        return this.dao.espiritusDe(mediumId);
    }

    @Override
    public Espiritu invocar(Long mediumId, Long espirituId) {
        Medium mediumRecuperado = this.dao.findById(mediumId).orElseThrow(() -> new EntidadNoEncontradaException(Medium.class, mediumId));
        Espiritu espirituRecuperado = this.daoEspiritu.findById(espirituId).orElseThrow(() -> new EntidadNoEncontradaException(Espiritu.class, espirituId));

        MediumMongo mediumMongo = mediumMongoDAO.findById(mediumId).orElseThrow(() -> new EntidadNoEncontradaException(MediumMongo.class, mediumId));
        EspirituMongo espirituMongo = espirituMongoDAO.findById(espirituId).orElseThrow(() -> new EntidadNoEncontradaException(EspirituMongo.class, espirituId));

        double distancia = espirituMongoDAO.calcularDistanciaHasta(mediumMongo.getPosicion(), espirituId).distancia();

        mediumRecuperado.invocarA(espirituRecuperado, distancia);

        this.daoEspiritu.save(espirituRecuperado);
        this.dao.save(mediumRecuperado);

        espirituMongo.setPosicion(mediumMongo.getPosicion());
        this.espirituMongoDAO.save(espirituMongo);

        return espirituRecuperado;
    }

    @Override
    public void eliminarTodos() {
        this.dao.deleteAll();
        this.mediumMongoDAO.deleteAll();
    }

    @Override
    public List<Medium> recuperarTodos() {
        return this.dao.findAll();
    }

    @Override
    public Medium actualizar(Medium mediumParaActualizar) {
        return this.dao.save(mediumParaActualizar);
    }

    @Override
    public void mover(Long mediumId, double latitud, double longitud) {
        GeoJsonPoint posicionAMoverse = new GeoJsonPoint(longitud, latitud);
        UbicacionMongo ubicacionMongo = ubicacionMongoDAO.findByPunto(posicionAMoverse).orElseThrow(() -> new CoordenadaInvalidaException("La coordenada no pertenece a ninguna ubicación"));

        this.validarMovimiento(mediumId, ubicacionMongo.getId());
        Medium mediumRecuperado = this.dao.findById(mediumId).orElseThrow(() -> new EntidadNoEncontradaException(Medium.class, mediumId));
        Ubicacion ubicacionRecuperada = this.daoUbicacion.findById(ubicacionMongo.getId()).orElseThrow(() -> new EntidadNoEncontradaException(Ubicacion.class, ubicacionMongo.getId()));
        daoUbicacionNeo4J.findById(mediumRecuperado.getUbicacion().getId()).ifPresent(neo -> neo.proyectarConexiones(mediumRecuperado.getUbicacion()));

        Long costoDeMovimiento = daoUbicacionNeo4J.obtenerCosto(mediumRecuperado.getUbicacion().getId(), ubicacionRecuperada.getId());
        double distancia = mediumMongoDAO.calcularDistanciaHasta(posicionAMoverse, mediumId).distancia();
        mediumRecuperado.moverseA(ubicacionRecuperada, costoDeMovimiento == null ? 0L : costoDeMovimiento, distancia);
        Coordenada coordenada = new Coordenada(latitud, longitud);

        if(!mediumRecuperado.tieneManaDisponible()){
            this.dao.delete(mediumRecuperado);
            this.mediumMongoDAO.deleteById(mediumId);
        } else {
            this.persistirCoordenadas(mediumRecuperado, coordenada);
            espirituMongoDAO.actualizarPosicionDeEspiritusDelMedium(mediumId, posicionAMoverse);
        }
    }

    @Override
    public Optional<Medium> recuperarPorNombre(String nombre) {
        return this.dao.findByNombre(nombre);
    }

    private void validarMovimiento(Long mediumId, Long ubicacionId) {
        if(mediumId == null) throw new MovimientoInvalidoException("El id del medium es inválido...");
        if(ubicacionId == null) throw new MovimientoInvalidoException("El id de la ubicación es inválido...");
    }

    @Override
    public List<Espiritu> espiritusAngelicales(Long idMediumExorcista) {
        return this.dao.espiritusAngelicales(idMediumExorcista);
    }

    @Override
    public List<Espiritu> espiritusDemoniacos(Long idMediumAExorcizar) {
        return this.dao.espiritusDemoniacos(idMediumAExorcizar);
    }

    @Override
    public boolean existeConNombre(String nombreBuscado) {
        return this.dao.existeConNombre(nombreBuscado);
    }

    @Override
    public List<Medium> mediumsConMasDemoniosEn(String nombreUbicacion, Pageable pageable) {
        return this.dao.mediumsConMasDemoniosEn(nombreUbicacion, pageable);
    }

    @Override
    public List<Medium> mediumsConMasAngelesEn(String nombreUbicacion, Pageable pageable) {
        return this.dao.mediumsConMasDemoniosEn(nombreUbicacion, pageable);
    }

    @Override
    public boolean existeMediumEnUbicacion(Long ubicacionId) {
        return this.dao.existeMediumEnUbicacion(ubicacionId);
    }

    @Override
    public List<Medium> mediumsConMasDemonios(Pageable pageable) {
        return this.dao.mediumsConMasEspiritusDeTipo(Demonio.class, pageable);
    }

    @Override
    public List<Medium> mediumsConMasAngeles(Pageable pageable) {
        return this.dao.mediumsConMasEspiritusDeTipo(Angel.class, pageable);
    }
}
