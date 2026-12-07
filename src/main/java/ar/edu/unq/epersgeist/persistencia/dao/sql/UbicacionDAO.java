package ar.edu.unq.epersgeist.persistencia.dao.sql;

import ar.edu.unq.epersgeist.modelo.Santuario;
import ar.edu.unq.epersgeist.modelo.Ubicacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import org.springframework.data.domain.Pageable;
import java.util.List;
import java.util.Optional;

@Repository
public interface UbicacionDAO extends JpaRepository<Ubicacion, Long> {
    @Query("select u from Ubicacion u where u.nombre = :nombre")
    List<Ubicacion> ubicacionesConNombre(@Param("nombre")String nombre);

    @Query("select s from Santuario s")
    List<Santuario> findAllSantuarios();

    @Query("select u from Espiritu e join e.ubi u where type(u) = Santuario group by u.id " +
            "having sum(case when type(e) = Demonio then 1 else 0 end) > 0 " +
            "order by (sum(case when type(e) = Demonio then 1 else 0 end) - " +
            "sum(case when type(e) = Angel then 1 else 0 end)) desc, u.id asc")
    List<Santuario> findSantuariosCorruptos(Pageable pageable);

    @Query("select u from Ubicacion u where u.energia > :umbralDeEnergia")
    List<Ubicacion> ubicacionesConEnergiaSuperiorA(@Param("umbralDeEnergia") Integer umbralDeEnergia);

    Optional<Ubicacion> findByNombre(String nombre);
}