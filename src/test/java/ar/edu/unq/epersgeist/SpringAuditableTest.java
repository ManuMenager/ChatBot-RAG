package ar.edu.unq.epersgeist;

import ar.edu.unq.epersgeist.modelo.*;
import ar.edu.unq.epersgeist.servicios.EspirituService;
import ar.edu.unq.epersgeist.servicios.MediumService;
import ar.edu.unq.epersgeist.servicios.UbicacionService;
import ar.edu.unq.epersgeist.servicios.excepciones.EntidadNoEncontradaException;
import ar.edu.unq.epersgeist.servicios.impl.DatabaseCleanupService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class SpringAuditableTest {

    @Autowired
    private DatabaseCleanupService cleaner;
    @Autowired
    private EspirituService espirituService;
    @Autowired
    private UbicacionService ubicacionService;
    @Autowired
    private MediumService mediumService;

    private Santuario santuario;
    private Cementerio cementerio;
    private Demonio demonio;
    private Medium medium;
    private Coordenada coordenadaGenericaSantuario = new Coordenada(0, 0);
    private Coordenada coordenadaGenericaCementerio = new Coordenada(0, 0.4);

    private List<Coordenada> poligonoSantuario = List.of(
            new Coordenada(-0.2, -0.2),
            new Coordenada(-0.2,  0.2),
            new Coordenada( 0.2,  0.2),
            new Coordenada( 0.2, -0.2),
            new Coordenada(-0.2, -0.2)
    );

    private List<Coordenada> poligonoCementerio = List.of(
            new Coordenada(-0.2, 0.21),
            new Coordenada(-0.2, 0.61),
            new Coordenada( 0.2, 0.61),
            new Coordenada( 0.2, 0.21),
            new Coordenada(-0.2, 0.21)
    );

    @BeforeEach
    void setup() {
        santuario = new Santuario("Santuario", 100, "Era del Despertar. Erigido sobre el primer destello de luz que rasgó las tinieblas primordiales, conservando un calor eterno.");
        cementerio = new Cementerio("Cementerio", 50, "Era del Despertar. Una fosa abierta durante el primer éxodo de almas malditas que no encontraron el camino hacia el descanso final.");
        ubicacionService.guardar(santuario, poligonoSantuario);
        ubicacionService.guardar(cementerio, poligonoCementerio);

        demonio = new Demonio("Manu", "Envidia. Su rol es sembrar el resentimiento y el caos en el corazón de las personas.",cementerio);
        espirituService.guardar(demonio, coordenadaGenericaCementerio);

        medium = new Medium("Uri", "Vidente. Posee una sensibilidad innata para percibir presencias del más allá.", 100, 50, santuario);
        mediumService.guardar(medium, coordenadaGenericaSantuario);
    }

    @Test
    void alGuardarUnaEntidadSeSeteaCreatedAtYDeletedAtEsFalse() {
        assertNotNull(demonio.getCreatedAt());
        assertNull(demonio.getUpdatedAt());
        assertFalse(demonio.getDeletedAt());
    }


    @Test
    void alActualizarUnaEntidadSeSeteaUpdatedAt() {
        demonio.setUbicacion(santuario);
        Espiritu actualizado = espirituService.actualizar(demonio);
        assertNull(demonio.getUpdatedAt());
        assertNotNull(actualizado.getUpdatedAt());
    }

    @Test
    void alActualizarUnaEntidadCreatedAtNoCambia(){
        Date fechaActual = medium.getCreatedAt();
        mediumService.actualizar(medium);
        assertEquals(fechaActual, medium.getCreatedAt());
    }

    @Test
    void UnaEntidadEliminadaNoSePuedeRecuperar() {
        espirituService.eliminar(demonio);
        assertThrows(EntidadNoEncontradaException.class, () ->
                espirituService.recuperar(demonio.getId())
        );
    }

    @Test
    void UnaEntidadEliminadaNoApareceAlRecuperarTodos() {
        mediumService.eliminar(medium);
        List<Medium> mediums = mediumService.recuperarTodos();
        assertTrue(mediums.isEmpty());
    }

    @Test
    void unEspirituEliminadoNoApareceEnSuUbicacion() {
        espirituService.eliminar(demonio);
        List<Espiritu> espiritus = ubicacionService.espiritusEn(santuario.getId());
        assertFalse(espiritus.contains(demonio));
    }

    @Test
    void unMediumQueNoTieneEspiritusEliminadoNoApareceEnMediumsSinEspiritus() {
        mediumService.eliminar(medium);
        List<Medium> mediums = ubicacionService.mediumsSinEspiritusEn(santuario.getId());
        assertFalse(mediums.contains(medium));
    }

    @AfterEach
    void cleanup() {
        cleaner.limpiarBases();
    }

}
