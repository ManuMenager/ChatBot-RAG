package ar.edu.unq.epersgeist.persistencia.dao.mongo.dto;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "datos_sensores")
public class DatoSensor {
    @Id
    private String id;
}
