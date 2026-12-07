package ar.edu.unq.epersgeist.persistencia.dao.mongo.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.geo.GeoJsonPolygon;
import org.springframework.data.mongodb.core.index.GeoSpatialIndexType;
import org.springframework.data.mongodb.core.index.GeoSpatialIndexed;
import org.springframework.data.mongodb.core.mapping.Document;


@Document(collection = "ubicacion_coordenadas")
@Getter
@Setter
@NoArgsConstructor
public class UbicacionMongo {
    @Id
    private Long id;
    @GeoSpatialIndexed(type = GeoSpatialIndexType.GEO_2DSPHERE)
    private GeoJsonPolygon area;

    public UbicacionMongo(Long id, GeoJsonPolygon area) {
        this.id = id;
        this.area = area;
    }
}
