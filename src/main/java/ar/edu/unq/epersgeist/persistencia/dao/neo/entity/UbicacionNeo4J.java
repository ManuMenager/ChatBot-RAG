package ar.edu.unq.epersgeist.persistencia.dao.neo.entity;

import ar.edu.unq.epersgeist.modelo.Cementerio;
import ar.edu.unq.epersgeist.modelo.Santuario;
import ar.edu.unq.epersgeist.modelo.TipoUbicacion;
import ar.edu.unq.epersgeist.modelo.Ubicacion;
import org.springframework.data.neo4j.core.schema.Id;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.neo4j.core.schema.Node;
import org.springframework.data.neo4j.core.schema.Relationship;

import java.util.Set;
import java.util.stream.Collectors;

@Setter
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Node(primaryLabel = "Ubicacion")
public class UbicacionNeo4J {
    @Id
    private Long id;
    private String nombre;
    private TipoUbicacion tipo;

    @Relationship(type = "CONECTADA_CON")
    private Set<UbicacionNeo4J> ubicacionesConectadas;

    public UbicacionNeo4J(Ubicacion ubicacion) {
        this.id = ubicacion.getId();
        this.nombre = ubicacion.getNombre();
        this.tipo = ubicacion.getTipo();
        this.ubicacionesConectadas = ubicacion.getUbicacionesConectadas().stream()
                .map(ubicacionConectada -> {
                    UbicacionNeo4J ubicacionConectadaNeo4J = new UbicacionNeo4J();
                    ubicacionConectadaNeo4J.setId(ubicacionConectada.getId());
                    ubicacionConectadaNeo4J.setNombre(ubicacionConectada.getNombre());
                    ubicacionConectadaNeo4J.setTipo(ubicacionConectada.getTipo());
                    return ubicacionConectadaNeo4J;
                })
                .filter(ubicacionConectada -> !ubicacionConectada.getId().equals(ubicacion.getId()))
                .collect(Collectors.toSet());
    }

    public void proyectarConexiones(Ubicacion ubicacion) {
        ubicacion.setUbicacionesConectadas(this.ubicacionesConectadas.stream()
                .map(ubicacionNeo4J -> {
                    Ubicacion ubicacionConectada = ubicacionNeo4J.getTipo().crear();
                    ubicacionConectada.setId(ubicacionNeo4J.getId());
                    ubicacionConectada.setNombre(ubicacionNeo4J.getNombre());
                    return ubicacionConectada;
                })
                .collect(Collectors.toSet()));
    }
}
