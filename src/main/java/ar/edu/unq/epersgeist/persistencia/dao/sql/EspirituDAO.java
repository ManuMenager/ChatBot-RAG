package ar.edu.unq.epersgeist.persistencia.dao.sql;

import ar.edu.unq.epersgeist.modelo.Espiritu;
import ar.edu.unq.epersgeist.modelo.Medium;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EspirituDAO extends JpaRepository<Espiritu, Long> {
    @Query("from Espiritu e where e.ubi.id = :ubicacionId")
    List<Espiritu> buscarPorUbicacion(@Param("ubicacionId") Long ubicacionId);

    @Query("select count(e) > 0 from Espiritu e where e.nombre = :nombre and TYPE(e) =:tipo")
    boolean existeConNombreYTipo(@Param("nombre") String nombre,@Param("tipo") Class<?> tipo);

    @Query("from Espiritu e where TYPE(e) = :tipoBuscado")
    Page<Espiritu> espiritusDeTipo(@Param("tipoBuscado") Class<?> tipoEspiritu, Pageable configuracion);

    @Query("select count(e) from Espiritu e where type(e) = Demonio and e.ubi.nombre = :nombreUbicacion")
    long contarDemoniosEnLaUbicacion(@Param("nombreUbicacion") String nombreSantuario);

    @Query("select count(e) from Espiritu e where type(e) = Demonio and e.ubi.nombre = :nombreUbicacion and nivelDeConexion = 0")
    long contarDemoniosLibresEnLaUbicacion(@Param("nombreUbicacion") String nombreSantuario);

    @Modifying
    @Query("update Espiritu e set e.nivelDeConexion = 0 where e.id in (select esp.id from Medium m join m.espiritus esp where m.id =:idMedium)")
    void desconectarLosDelMedium(@Param("idMedium") Long idMedium);

    @Query(" select count(e) > 0 from Espiritu e where e.ubi.id = :ubicacionId")
    boolean existeEspirituEnUbicacion(@Param("ubicacionId") Long ubicacionId);

    Optional<Espiritu> findByNombre(String nombre);
}