package ar.edu.unq.epersgeist.persistencia.dao.mongo.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.geo.GeoJsonPoint;
import org.springframework.data.mongodb.core.index.GeoSpatialIndexType;
import org.springframework.data.mongodb.core.index.GeoSpatialIndexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "medium_coordenadas")
@Getter
@Setter
@NoArgsConstructor
public class MediumMongo {
    @Id
    private Long id;

    @GeoSpatialIndexed(type = GeoSpatialIndexType.GEO_2DSPHERE)
    private GeoJsonPoint posicion;

    public MediumMongo(Long id, GeoJsonPoint posicion) {
        this.id = id;
        this.posicion = posicion;
    }
}
