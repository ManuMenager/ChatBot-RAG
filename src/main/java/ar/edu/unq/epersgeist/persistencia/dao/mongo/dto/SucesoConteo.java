package ar.edu.unq.epersgeist.persistencia.dao.mongo.dto;


import lombok.Data;
import org.springframework.data.mongodb.core.mapping.Field;

@Data
public class SucesoConteo {
    @Field("_id")
    private String tipo;
    private Integer cantidad;
}
