package ar.edu.unq.epersgeist.persistencia.dao.mongo;

import ar.edu.unq.epersgeist.persistencia.dao.mongo.dto.DistanciaResult;
import ar.edu.unq.epersgeist.persistencia.dao.mongo.entity.MediumMongo;
import org.springframework.data.mongodb.core.geo.GeoJsonPoint;
import org.springframework.data.mongodb.repository.Aggregation;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface MediumMongoDAO extends MongoRepository<MediumMongo, Long> {
    @Aggregation(pipeline = {
            "{ $geoNear: { " +
                    "near: ?0, " +
                    "distanceField: 'distancia', " +
                    "spherical: true, " +
                    "query: { _id: ?1 } " +
                    "} }"
    })
    DistanciaResult calcularDistanciaHasta(GeoJsonPoint posicionAMoverse, Long mediumId);
}
