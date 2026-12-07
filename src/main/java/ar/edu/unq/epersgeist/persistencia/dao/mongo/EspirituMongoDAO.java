package ar.edu.unq.epersgeist.persistencia.dao.mongo;

import ar.edu.unq.epersgeist.persistencia.dao.mongo.dto.DistanciaResult;
import ar.edu.unq.epersgeist.persistencia.dao.mongo.entity.EspirituMongo;
import org.springframework.data.mongodb.core.geo.GeoJsonPoint;
import org.springframework.data.mongodb.repository.Aggregation;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.data.mongodb.repository.Update;

public interface EspirituMongoDAO extends MongoRepository<EspirituMongo, Long> {

    @Aggregation(pipeline = {
            "{ $geoNear: { " +
                    "near: ?0, " +
                    "distanceField: 'distancia', " +
                    "spherical: true, " +
                    "query: { _id: ?1 } " +
                    "} }"
    })
    DistanciaResult calcularDistanciaHasta(GeoJsonPoint posicionMedium, Long espirituId);

    @Query("{ 'mediumId': ?0 }")
    @Update("{ '$set': { 'posicion': ?1 } }")
    void actualizarPosicionDeEspiritusDelMedium(Long mediumId, GeoJsonPoint nuevaPosicion);
}
