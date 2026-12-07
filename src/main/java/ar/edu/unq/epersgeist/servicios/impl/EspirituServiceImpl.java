package ar.edu.unq.epersgeist.servicios.impl;

import ar.edu.unq.epersgeist.modelo.*;
import ar.edu.unq.epersgeist.modelo.excepciones.CoordenadaInvalidaException;
import ar.edu.unq.epersgeist.persistencia.dao.mongo.EspirituMongoDAO;
import ar.edu.unq.epersgeist.persistencia.dao.mongo.UbicacionMongoDAO;
import ar.edu.unq.epersgeist.persistencia.dao.mongo.entity.EspirituMongo;
import ar.edu.unq.epersgeist.persistencia.dao.sql.EspirituDAO;
import ar.edu.unq.epersgeist.persistencia.dao.sql.MediumDAO;
import ar.edu.unq.epersgeist.persistencia.excepciones.PersistenciaException;
import ar.edu.unq.epersgeist.servicios.EspirituService;
import ar.edu.unq.epersgeist.servicios.excepciones.EntidadNoEncontradaException;
import ar.edu.unq.epersgeist.servicios.excepciones.EspirituDuplicadoException;
import ar.edu.unq.epersgeist.servicios.ia.EmbeddingService;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.geo.GeoJsonPoint;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@Transactional
public class EspirituServiceImpl implements EspirituService {

    private EspirituDAO espirituDAO;
    private EspirituMongoDAO espirituMongoDAO;
    private MediumDAO mediumDAO;
    private UbicacionMongoDAO ubicacionMongoDAO;
    private EmbeddingService embeddingService;

    public EspirituServiceImpl(EspirituDAO dao, EspirituMongoDAO daoEspirituMongo, MediumDAO mediumDAO, UbicacionMongoDAO daoUbicacionMongo,  EmbeddingService embeddingService) {
        this.mediumDAO = mediumDAO;
        this.espirituDAO = dao;
        this.espirituMongoDAO = daoEspirituMongo;
        this.ubicacionMongoDAO = daoUbicacionMongo;
        this.embeddingService = embeddingService;
    }

    @Override
    public void guardar(Espiritu espiritu, Coordenada coordenada) {
        validarEspirituPersistible(espiritu);
        //boolean esNuevo = espiritu.getId() == null;
        Espiritu espirituGuardado = this.espirituDAO.save(espiritu);
        this.persistirCoordenadas(espiritu, coordenada);
        this.indexarDescripcion(espirituGuardado);
    }

    private void indexarDescripcion (Espiritu espiritu) {
        Map<String, Object> metadata = Map.of(
                "categoria",      "descripcion",
                "tipo_entidad",   "espiritu",
                "nombre_entidad", espiritu.getNombre()
        );
        String idDelEspiritu = embeddingService.generarVectorId(espiritu.getId());
        embeddingService.indexar(idDelEspiritu, espiritu.getDescripcion(), metadata);
    }

    private void persistirCoordenadas(Espiritu espiritu, Coordenada coordenada) {
        GeoJsonPoint coordenadaAPersistir = new GeoJsonPoint(coordenada.longitud(), coordenada.latitud());
        if(!this.ubicacionMongoDAO.formaParteDelAreaDe(coordenadaAPersistir, espiritu.getUbicacion().getId())) throw new CoordenadaInvalidaException("La coordenada no forma parte del área de la ubicación del Espíritu");
        this.espirituMongoDAO.save(new EspirituMongo(espiritu.getId(), coordenadaAPersistir));
    }

    private void validarEspirituPersistible(Espiritu espiritu) {
        if(espiritu.getNombre() == null) throw new PersistenciaException("No se puede guardar un Espíritu sin nombre...");
        if(this.espirituDAO.existeConNombreYTipo(espiritu.getNombre(), espiritu.getClass()))
            throw new EspirituDuplicadoException("Ya está persistido el Espíritu: " + espiritu.getNombre());
    }

    @Override
    public Espiritu recuperar(Long espirituId) {
        return this.espirituDAO.findById(espirituId)
                .orElseThrow(() -> new EntidadNoEncontradaException(Espiritu.class, espirituId));
    }

    @Override
    public void eliminar(Espiritu espiritu) {
        this.espirituDAO.delete(espiritu);
        this.espirituMongoDAO.deleteById(espiritu.getId());
        this.embeddingService.desindexar(espiritu.getId());
    }

    @Override
    public List<Espiritu> recuperarTodos() {
        return this.espirituDAO.findAll();
    }

    @Override
    public Medium conectar(Long espirituId, Long mediumId) {
        Espiritu miEspiritu = this.espirituDAO.findById(espirituId).orElseThrow(() -> new EntidadNoEncontradaException(Espiritu.class, espirituId));
        Medium medium = this.mediumDAO.findById(mediumId).orElseThrow(() -> new EntidadNoEncontradaException(Medium.class, mediumId));
        miEspiritu.conectar(medium);
        return medium;
    }

    @Override
    public void eliminarTodos() {
        this.espirituDAO.deleteAll();
        this.espirituMongoDAO.deleteAll();
    }

    public List<Espiritu> espiritusDemoniacos(Direccion direccion, int pagina, int cantidadPorPagina){
        Pageable configuracion = PageRequest.of(pagina - 1, cantidadPorPagina,
                Sort.by(Sort.Direction.fromString(direccion.getValorSQL()), "nivelDeConexion"));
        Page<Espiritu> paginaResultado = this.espirituDAO.espiritusDeTipo(Demonio.class, configuracion);
        return paginaResultado.getContent();
    }

    @Override
    public List<Espiritu> espiritusAngelicales(Direccion direccion, int pagina, int cantidadPorPagina) {
        Pageable configuracion = PageRequest.of(pagina - 1, cantidadPorPagina,
                Sort.by(Sort.Direction.fromString(direccion.getValorSQL()), "nivelDeConexion"));
        Page<Espiritu> paginaResultado = this.espirituDAO.espiritusDeTipo(Angel.class, configuracion);
        return paginaResultado.getContent();
    }

    @Override
    public Espiritu actualizar(Espiritu espirituParaActualizar) {
        return this.espirituDAO.save(espirituParaActualizar);
    }

    @Override
    public void dominar(Long espirituDominanteId, Long espirituADominarId) {
        Espiritu dominante = espirituDAO.findById(espirituDominanteId).orElseThrow(() ->
                new EntidadNoEncontradaException(Espiritu.class, espirituDominanteId));
        Espiritu dominado = espirituDAO.findById(espirituADominarId).orElseThrow(() ->
                new EntidadNoEncontradaException(Espiritu.class, espirituADominarId));
        EspirituMongo dominanteMongo = espirituMongoDAO.findById(espirituDominanteId).orElseThrow(() ->
                new EntidadNoEncontradaException(EspirituMongo.class, espirituDominanteId));
        double distancia = espirituMongoDAO.calcularDistanciaHasta(dominanteMongo.getPosicion(), espirituADominarId).distancia();
        dominante.dominar(dominado, distancia);
    }

    @Override
    public Optional<Espiritu> recuperarPorNombre(String nombre) {
        return this.espirituDAO.findByNombre(nombre);
    }
}
