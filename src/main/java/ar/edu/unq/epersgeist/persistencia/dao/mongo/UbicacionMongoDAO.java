package ar.edu.unq.epersgeist.persistencia.dao.mongo;

import ar.edu.unq.epersgeist.persistencia.dao.mongo.entity.UbicacionMongo;
import org.springframework.data.mongodb.core.geo.GeoJsonPoint;
import org.springframework.data.mongodb.core.geo.GeoJsonPolygon;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UbicacionMongoDAO extends MongoRepository<UbicacionMongo, Long> {
    @Query(value = "{ '_id': ?1, 'area': { $geoIntersects: { $geometry: ?0 } } }", exists = true)
    boolean formaParteDelAreaDe(GeoJsonPoint coordenada, Long idUbicacion);

    @Query(value = "{'area': { $geoIntersects: { $geometry: ?0 } } }", exists = true)
    boolean existeInterseccionConElArea(GeoJsonPolygon areaDeLaUbicacion);

    @Query("{ 'area': { $geoIntersects: { $geometry: ?0 } } }")
    Optional<UbicacionMongo> findByPunto(GeoJsonPoint punto);
}
