package ar.edu.unq.epersgeist.persistencia.dao.sql;

import ar.edu.unq.epersgeist.modelo.Espiritu;
import ar.edu.unq.epersgeist.modelo.Medium;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MediumDAO extends JpaRepository<Medium, Long> {

    @Query("select m.espiritus from Medium m where m.id = :idBuscado")
    List<Espiritu> espiritusDe(@Param("idBuscado")Long mediumId);

    @Query("from Medium m where m.ubi.id = :ubicacionId and m.espiritus is empty")
    List<Medium> mediumsSinEspiritusEn(@Param("ubicacionId")Long ubicacionId);

    @Query("select e from Medium m join m.espiritus e where m.id = :idBuscado and TYPE(e) = Angel order by e.id")
    List<Espiritu> espiritusAngelicales(@Param("idBuscado")Long idMediumExorcista);

    @Query("select e from Medium m join m.espiritus e where m.id = :idBuscado and TYPE(e) = Demonio  order by e.id")
    List<Espiritu> espiritusDemoniacos(@Param("idBuscado")Long idMediumAExorcizar);

    @Query("select count(m) > 0 from Medium m where m.nombre = :nombre")
    boolean existeConNombre(@Param("nombre") String nombreBuscado);

    @Query("select m from Medium m join m.espiritus e where type(e) = Demonio and e.ubi.nombre = :nombreUbicacion group by m order by count(e) desc")
    List<Medium> mediumsConMasDemoniosEn(@Param("nombreUbicacion")String nombreUbicacion, Pageable pageable);

    @Query("select m from Medium m join m.espiritus e where type(e) = Angel and e.ubi.nombre = :nombreUbicacion group by m order by count(e) desc")
    List<Medium> mediumsConMasAngelesEn(@Param("nombreUbicacion")String nombreUbicacion, Pageable pageable);

    @Query("select count(m) > 0 from Medium m where m.ubi.id = :ubicacionId")
    boolean existeMediumEnUbicacion(@Param("ubicacionId") Long ubicacionId);

    Optional<Medium> findByNombre(String nombre);

    @Query("select m from Medium m join m.espiritus e where type(e) = :tipoEspiritu group by m order by count(e) desc")
    List<Medium> mediumsConMasEspiritusDeTipo(@Param("tipoEspiritu") Class<?> tipoEspiritu, Pageable pageable);
}