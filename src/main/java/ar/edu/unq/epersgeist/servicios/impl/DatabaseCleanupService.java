package ar.edu.unq.epersgeist.servicios.impl;

import ar.edu.unq.epersgeist.persistencia.dao.neo.UbicacionNeo4JDAO;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DatabaseCleanupService {

    @PersistenceContext
    private EntityManager entityManager;

    private final UbicacionNeo4JDAO ubicacionNeo4JDAO;
    private final MongoTemplate mongoTemplate;

    public DatabaseCleanupService(UbicacionNeo4JDAO ubicacionNeo4JDAO, MongoTemplate mongoTemplate) {
        this.ubicacionNeo4JDAO = ubicacionNeo4JDAO;
        this.mongoTemplate = mongoTemplate;
    }

    @Transactional
    public void limpiarBases() {
        mongoTemplate.remove(new Query(), "medium_coordenadas");
        mongoTemplate.remove(new Query(), "espiritu_coordenadas");
        mongoTemplate.remove(new Query(), "datos_sensores");
        mongoTemplate.remove(new Query(), "datos_normalizados");
        mongoTemplate.remove(new Query(), "ubicacion_coordenadas");
        ubicacionNeo4JDAO.detachDeleteAll();
        entityManager.createNativeQuery("DELETE FROM epersgeist_conocimiento").executeUpdate();
        entityManager.createNativeQuery("DELETE FROM Medium_Espiritus").executeUpdate();
        entityManager.createNativeQuery("DELETE FROM Espiritu").executeUpdate();
        entityManager.createNativeQuery("DELETE FROM Medium").executeUpdate();
        entityManager.createNativeQuery("DELETE FROM Ubicacion").executeUpdate();
    }
}
