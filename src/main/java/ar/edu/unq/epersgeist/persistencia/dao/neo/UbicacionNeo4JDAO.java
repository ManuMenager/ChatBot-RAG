package ar.edu.unq.epersgeist.persistencia.dao.neo;

import ar.edu.unq.epersgeist.modelo.HarmonicResult;
import ar.edu.unq.epersgeist.persistencia.dao.neo.entity.UbicacionNeo4J;
import org.springframework.data.neo4j.repository.Neo4jRepository;
import org.springframework.data.neo4j.repository.query.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface UbicacionNeo4JDAO extends Neo4jRepository<UbicacionNeo4J, Long> {
    @Query("MATCH(u: Ubicacion) DETACH DELETE u")
    void detachDeleteAll();

    @Query("MATCH(u: Ubicacion {id: $idUbicacion}) DETACH DELETE u")
    void detachDelete(@Param("idUbicacion") Long idUbicacion);

    @Query("MATCH (o:Ubicacion {id: $idOrigen}), (d:Ubicacion {id: $idDestino}) MERGE (o)-[r:CONECTADA_CON {costo: $costo}]->(d)")
    void conectar(@Param("idOrigen") Long idOrigen, @Param("idDestino") Long idDestino, @Param("costo") Long costo);

    @Query("MATCH (o:Ubicacion {id: $idOrigen})-[:CONECTADA_CON]->(d:Ubicacion {id: $idDestino}) RETURN count(*) > 0")
    Boolean estanConectadas(@Param("idOrigen") Long idOrigen, @Param("idDestino") Long idDestino);

    @Query("MATCH (o:Ubicacion {id: $idOrigen})-[r:CONECTADA_CON]->(d:Ubicacion {id: $idDestino}) RETURN r.costo")
    Long obtenerCosto(@Param("idOrigen") Long idOrigen, @Param("idDestino")Long idDestino);

    @Query("""
        MATCH path = allShortestPaths((inicio:Ubicacion {id: $idOrigen})-[:CONECTADA_CON*]->(fin:Ubicacion {id: $idDestino}))
        WHERE inicio <> fin
        WITH path, reduce(total = 0.0, r IN relationships(path) | total + r.costo) AS total
        ORDER BY total ASC
        LIMIT 1
        UNWIND nodes(path) AS nodo
        RETURN nodo
    """)
    List<UbicacionNeo4J> caminoMasCorto(@Param("idOrigen") Long idOrigen, @Param("idDestino") Long idDestino);

    @Query("""
        MATCH camino = (origen: Ubicacion {id: $idOrigen})-[:CONECTADA_CON*]->(destino: Ubicacion {id: $idDestino})
        WHERE origen <> destino
        WITH camino, reduce(costoAcumulado = 0, r in relationships(camino) | costoAcumulado + r.costo) AS costoTotal
        ORDER BY costoTotal ASC
        LIMIT 1
        UNWIND nodes(camino) AS nodo
        RETURN nodo
    """)
    List<UbicacionNeo4J> caminoMasRentable(@Param("idOrigen") Long idOrigen, @Param("idDestino") Long idDestino);

    @Query("""
        UNWIND $ids AS idOrigen
        MATCH (o:Ubicacion {id: idOrigen})
        OPTIONAL MATCH path = shortestPath((o)-[:CONECTADA_CON*]->(destino))
        WHERE o <> destino
        WITH o, sum(CASE WHEN path IS NOT NULL AND length(path) > 0
                            THEN 1.0 / length(path) ELSE 0.0 END) AS centrality
        ORDER BY centrality DESC, o.id ASC
        RETURN o, centrality
    """)
    List<HarmonicResult> harmonicResult(@Param("ids")List<Long> ids);
}
