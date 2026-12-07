package ar.edu.unq.epersgeist;

import ar.edu.unq.epersgeist.modelo.*;
import ar.edu.unq.epersgeist.modelo.excepciones.ConexionYaExistenteException;
import ar.edu.unq.epersgeist.modelo.excepciones.CoordenadaInvalidaException;
import ar.edu.unq.epersgeist.modelo.excepciones.CostoInvalidoException;
import ar.edu.unq.epersgeist.modelo.excepciones.MismaUbicacionException;
import ar.edu.unq.epersgeist.persistencia.excepciones.PersistenciaException;
import ar.edu.unq.epersgeist.servicios.DTOs.UbicacionNeoDTO;
import ar.edu.unq.epersgeist.servicios.DTOs.UbicacionSQLDTO;
import ar.edu.unq.epersgeist.servicios.excepciones.*;
import ar.edu.unq.epersgeist.servicios.impl.DatabaseCleanupService;
import ar.edu.unq.epersgeist.servicios.impl.UbicacionServiceImpl;
import org.junit.jupiter.api.AfterEach;
import ar.edu.unq.epersgeist.servicios.impl.EspirituServiceImpl;
import ar.edu.unq.epersgeist.servicios.impl.MediumServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.neo4j.core.Neo4jClient;
import org.springframework.jdbc.core.JdbcTemplate;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
@SpringBootTest
public class SpringUbicacionServiceTest {
    @Autowired
    private DatabaseCleanupService cleaner;
    @Autowired
    private UbicacionServiceImpl ubicacionService;
    @Autowired
    private EspirituServiceImpl espirituService;
    @Autowired
    private MediumServiceImpl mediumService;
    @Autowired
    private Neo4jClient neo4jClient;
    @Autowired
    private JdbcTemplate jdbcTemplate;
    private Ubicacion unq;
    private Ubicacion unlp;
    private Ubicacion utn;
    private Ubicacion uba;

    private Espiritu espiritu1;
    private Espiritu espiritu2;
    private Espiritu espiritu3;
    private Medium medium1;
    private Medium medium2;
    private Coordenada coordenadaGenericaUnq = new Coordenada(0, 0);
    private Coordenada coordenadaGenericaUnlp = new Coordenada(0, 0.4);

    private List<Coordenada> poligonoUnq = List.of(
            new Coordenada(-0.2, -0.2),
            new Coordenada(-0.2,  0.2),
            new Coordenada( 0.2,  0.2),
            new Coordenada( 0.2, -0.2),
            new Coordenada(-0.2, -0.2)
    );

    private List<Coordenada> poligonoUnlp = List.of(
            new Coordenada(-0.2, 0.21),
            new Coordenada(-0.2, 0.61),
            new Coordenada( 0.2, 0.61),
            new Coordenada( 0.2, 0.21),
            new Coordenada(-0.2, 0.21)
    );

    private Coordenada coordenadaCercanaAUnlpDesdeUnq = new Coordenada(0, 0.21);
    private Coordenada coordenadaCercanaAUnqDesdeUnlp = new Coordenada(0, 0.2);

    private List<Coordenada> poligonoGenerico = List.of(
            new Coordenada(-0.61, -0.2),
            new Coordenada(-0.61, 0.61),
            new Coordenada( -0.21, 0.61),
            new Coordenada( -0.21, -0.2),
            new Coordenada(-0.61, -0.2)
    );

    private List<Coordenada> poligonoGenerico2 = List.of(
            new Coordenada(0.21, -0.2),
            new Coordenada(0.21, 0.61),
            new Coordenada(0.61, 0.61),
            new Coordenada(0.61, -0.2),
            new Coordenada(0.21, -0.2)
    );

    private List<Coordenada> poligonoGenerico3 = List.of(
            new Coordenada(0.62, -0.2),
            new Coordenada(0.62, 0.61),
            new Coordenada(1.02, 0.61),
            new Coordenada(1.02, -0.2),
            new Coordenada(0.62, -0.2)
    );

    private List<Coordenada> poligonoGenerico4 = List.of(
            new Coordenada(1.03, -0.2),
            new Coordenada(1.03, 0.61),
            new Coordenada(1.43, 0.61),
            new Coordenada(1.43, -0.2),
            new Coordenada(1.03, -0.2)
    );
    
    @BeforeEach
    void crearModelo(){
        unq = new Santuario("unq", 100, "Era del Despertar. Erigido sobre el primer destello de luz que rasgó las tinieblas primordiales, conservando un calor eterno.");
        unlp = new Cementerio("unlp", 50, "Era del Despertar. Una fosa abierta durante el primer éxodo de almas malditas que no encontraron el camino hacia el descanso final.");
        utn = new Santuario("utn", 75, "Era del Gran Eclipse. Fundado como un refugio místico donde los sabios antiguos lograron resguardar la gracia divina mientras el sol moría.");
        uba = new Cementerio("uba", 25, "Era del Gran Eclipse. El suelo quedó maldito cuando una traición ancestral sepultó la luz, dando origen a un pozo de sombras vivientes.");
        espiritu1 = new Angel("Uri", "Arcangel. Lider de los ejércitos celestiales.",unq);
        espiritu2 = new Angel("Manu", "Potestad. Mantiene el equilibrio entre el bien y el mal, protegiendo la creación de fuerzas destructivas o demoníacas.",unq);
        espiritu3 = new Demonio("Fran", "Avaricia. Su rol es generar codicia obsesiva por el dinero y los bienes materiales.",unlp);
        medium1 = new Medium("Sabri", "Vidente. Ve más allá del velo que separa lo visible de lo invisible.", 100, 10, unq);
        medium2 = new Medium("Nico","Chamán. Recorre los caminos del mundo en busca de almas perdidas.", 100, 20, unq);
    }

    @Test
    void alGuardarUnaUbicacionSeLeAsignaUnId(){
        ubicacionService.guardar(unq, poligonoUnq);
        assertNotNull(unq.getId());
    }

    @Test
    void sePuedeGuardarYRecuperarUnaUbicacion(){
        ubicacionService.guardar(unq, poligonoUnq);
        Ubicacion ubiRecuperada = ubicacionService.recuperar(unq.getId());
        assertEquals("unq", ubiRecuperada.getNombre());
    }

    @Test
    void sePuedeEliminarUnaUbicacion(){
        ubicacionService.guardar(unq, poligonoUnq);
        ubicacionService.eliminar(unq);
        assertThrows(EntidadNoEncontradaException.class, () -> ubicacionService.recuperar(unq.getId()));
    }

    @Test
    void sePuedenRecuperarTodasLasUbicaciones(){
        ubicacionService.guardar(unq, poligonoUnq);
        ubicacionService.guardar(unlp, poligonoUnlp);
        ubicacionService.guardar(utn, poligonoGenerico);
        List<Ubicacion> ubis = ubicacionService.recuperarTodos();
        assertEquals(3, ubis.size());
    }

    @Test
    void alIntentarGuardarUnaUbicacionSinNombre_SeLevantaUnaExcepcion() {
        Ubicacion ubicacionSinNombre = new Cementerio(null, 50, "");
        assertThrows(PersistenciaException.class, () -> ubicacionService.guardar(ubicacionSinNombre, poligonoGenerico), "No se puede guardar una Ubicacion sin nombre...");
    }

    @Test
    void noSePuedeGuardarUnaUbicacionConNombreRepetido(){
        Ubicacion unq2 = new Santuario("unq", 10, "");
        ubicacionService.guardar(unq, poligonoUnq);
        assertThrows(UbicacionNombreRepetidoException.class, () -> {
            ubicacionService.guardar(unq2, poligonoGenerico);
        });
    }

    @Test
    void hayDosEspiritusQueSeEncuentranEnLaMismaUbicacion() {
        ubicacionService.guardar(unq, poligonoUnq);
        ubicacionService.guardar(unlp, poligonoUnlp);
        espirituService.guardar(espiritu1, coordenadaGenericaUnq);
        espirituService.guardar(espiritu2, coordenadaGenericaUnq);
        espirituService.guardar(espiritu3, coordenadaGenericaUnlp);
        List<Espiritu> resultado = ubicacionService.espiritusEn(unq.getId());
        assertEquals(2, resultado.size());
    }

    @Test
    void siNoSeEncuentraNingunEspirituEnLaUbicacionDevuelveUnaListaVacia() {
        ubicacionService.guardar(uba, poligonoGenerico);
        List<Espiritu> resultado = ubicacionService.espiritusEn(uba.getId());
        assertTrue(resultado.isEmpty());
    }

    @Test
    void espiritusEnRecuperaLosDatosCorrectosDelEspiritu() {
        ubicacionService.guardar(unq, poligonoUnq);
        espirituService.guardar(espiritu1, coordenadaGenericaUnq);
        List<Espiritu> resultado = ubicacionService.espiritusEn(unq.getId());
        assertEquals("Angelical", resultado.getFirst().getTipo());
        assertEquals("Uri", resultado.getFirst().getNombre());
    }

    @Test
    void espiritusEnRecuperaTodosLosEspiritusQueSeEncuentrenEnDichaUbicacion() {
        ubicacionService.guardar(unq, poligonoUnq);
        ubicacionService.guardar(unlp, poligonoUnlp);
        espirituService.guardar(espiritu1, coordenadaGenericaUnq);
        espirituService.guardar(espiritu2, coordenadaGenericaUnq);
        espirituService.guardar(espiritu3, coordenadaGenericaUnlp);
        List<Espiritu> resultadoUnq  = ubicacionService.espiritusEn(unq.getId());
        List<Espiritu> resultadoUnlp = ubicacionService.espiritusEn(unlp.getId());
        assertEquals(2, resultadoUnq.size());
        assertEquals(1, resultadoUnlp.size());
    }
  
    @Test
    void hayUnMediumSinEspiritusEnUnq() {
        ubicacionService.guardar(unq, poligonoUnq);
        espiritu1.conectar(medium2);
        espirituService.guardar(espiritu1, coordenadaGenericaUnq);
        mediumService.guardar(medium1, coordenadaGenericaUnq);
        mediumService.guardar(medium2, coordenadaGenericaUnq);
        List<Medium> resultado = ubicacionService.mediumsSinEspiritusEn(unq.getId());
        assertEquals(1, resultado.size());
    }

    @Test
    void ubicacionSinMediumsDevuelveListaVacia() {
        ubicacionService.guardar(uba, poligonoGenerico);
        List<Medium> resultado = ubicacionService.mediumsSinEspiritusEn(uba.getId());
        assertTrue(resultado.isEmpty());
    }

    @Test
    void todosLosMediumsTienenEspiritusEnUnq() {
        ubicacionService.guardar(unq, poligonoUnq);
        espiritu1.conectar(medium2);
        espiritu2.conectar(medium1);
        espirituService.guardar(espiritu1, coordenadaGenericaUnq);
        mediumService.guardar(medium2, coordenadaGenericaUnq);
        espirituService.guardar(espiritu2, coordenadaGenericaUnq);
        mediumService.guardar(medium1, coordenadaGenericaUnq);
        List<Medium> resultado = ubicacionService.mediumsSinEspiritusEn(unq.getId());
        assertEquals(0, resultado.size());
    }
    
    @Test
    void ningunMediumTieneEspiritusEnUnq() {
        ubicacionService.guardar(unq, poligonoUnq);
        espirituService.guardar(espiritu1, coordenadaGenericaUnq);
        mediumService.guardar(medium2, coordenadaGenericaUnq);
        espirituService.guardar(espiritu2, coordenadaGenericaUnq);
        mediumService.guardar(medium1, coordenadaGenericaUnq);
        List<Medium> resultado = ubicacionService.mediumsSinEspiritusEn(unq.getId());
        assertEquals(2, resultado.size());
    }

    @Test
    void alActualizarElNombreDeUnaUbicacion_SeCambiaElNombre() {
        ubicacionService.guardar(unq, poligonoUnq);
        Ubicacion recuperada = ubicacionService.recuperar(unq.getId());
        recuperada.setNombre("unq2");
        Ubicacion actualizada = ubicacionService.actualizar(recuperada);
        assertEquals("unq2", actualizada.getNombre());
    }

    @Test
    void alIntentarGuardarUnaUbicacionSinEnergia_SeLevantaUnaExcepcion() {
        Ubicacion ubicacionSinEnergia = new Santuario("Mi casa", null, "");
        assertThrows(PersistenciaException.class, () -> ubicacionService.guardar(ubicacionSinEnergia, poligonoGenerico), "No se puede guardar una ubicación sin energía...");
    }

    @Test
    void alIntentarConectarUnaUbicacionConOrigenNuloSeLanzaUnaExcepcion() {
        Ubicacion ubicacionDestino = new Santuario("Un Santuario", 50, "");
        Long costo = 50L;
        ubicacionService.guardar(ubicacionDestino, poligonoGenerico);
        assertThrows(ConexionInvalidaException.class, () -> ubicacionService.conectar(null, ubicacionDestino.getId(), costo), "No se puede conectar una Ubicación nula...");
    }

    @Test
    void alIntentarConectarUnaUbicacionConDestinoNuloSeLanzaUnaExcepcion() {
        Ubicacion ubicacionOrigen = new Cementerio("Un Cementerio", 50, "");
        Long costo = 50L;
        ubicacionService.guardar(ubicacionOrigen, poligonoGenerico);
        assertThrows(ConexionInvalidaException.class, () -> ubicacionService.conectar(ubicacionOrigen.getId(), null, costo), "No se puede conectar una Ubicación nula...");
    }

    @Test
    void alIntentarConectarUnaUbicacionConCostoNuloSeLanzaUnaExcepcion() {
        Ubicacion ubicacionOrigen = new Cementerio("Un Cementerio", 50, "");
        Ubicacion ubicacionDestino = new Santuario("Un Santuario", 50, "");
        ubicacionService.guardar(ubicacionOrigen, poligonoGenerico);
        ubicacionService.guardar(ubicacionDestino, poligonoGenerico2);
        assertThrows(ConexionInvalidaException.class, () -> ubicacionService.conectar(ubicacionOrigen.getId(), ubicacionDestino.getId(), null), "No se puede conectar una Ubicación nula...");
    }

    @Test
    void alIntentarConectarDosUbicaciones_ConOrigenInexistenteSeLanzaUnaExcepcion() {
        ubicacionService.guardar(unlp, poligonoUnlp);

        assertThrows(EntidadNoEncontradaException.class,
                () -> ubicacionService.conectar(999L, unlp.getId(), 30L));
    }

    @Test
    void alIntentarConectarDosUbicaciones_ConDestinoInexistenteSeLanzaUnaExcepcion() {
        ubicacionService.guardar(unq, poligonoUnq);

        assertThrows(EntidadNoEncontradaException.class,
                () -> ubicacionService.conectar(unq.getId(), 999L, 30L));
    }

    @Test
    void alConsultarConexion_ConOrigenInexistenteSeLanzaUnaExcepcion() {
        ubicacionService.guardar(unlp, poligonoUnlp);

        assertThrows(EntidadNoEncontradaException.class, () -> {
            ubicacionService.estanConectadas(999L, unlp.getId());
        });
    }

    @Test
    void alConsultarConexion_ConDestinoInexistenteSeLanzaUnaExcepcion() {
        ubicacionService.guardar(unq, poligonoUnq);

        assertThrows(EntidadNoEncontradaException.class, () -> {
            ubicacionService.estanConectadas(unq.getId(), 999L);
        });
    }


    @Test
    void alIntentarConectarUbicacionesYaConectadasSeLanzaExcepcion() {
        ubicacionService.guardar(unq, poligonoUnq);
        ubicacionService.guardar(unlp, poligonoUnlp);

        ubicacionService.conectar(unq.getId(), unlp.getId(), 30L);

        assertThrows(ConexionYaExistenteException.class, () -> {
            ubicacionService.conectar(unq.getId(), unlp.getId(), 30L);
        });
    }

    @Test
    void alIntentarConectarUnaUbicacionConsigoMismaSeLanzaExcepcion() {
        ubicacionService.guardar(unq, poligonoUnq);

        assertThrows(MismaUbicacionException.class, () -> {
            ubicacionService.conectar(unq.getId(), unq.getId(), 30L);
        });
    }

    @Test
    void alIntentarConectarConCostoNegativoSeLanzaExcepcion() {
        ubicacionService.guardar(unq, poligonoUnq);
        ubicacionService.guardar(unlp, poligonoUnlp);

        assertThrows(CostoInvalidoException.class, () -> {
            ubicacionService.conectar(unq.getId(), unlp.getId(), -1L);
        });
    }

    @Test
    void alIntentarConectarConCostoMayorACienSeLanzaExcepcion() {
        ubicacionService.guardar(unq, poligonoUnq);
        ubicacionService.guardar(unlp, poligonoUnlp);

        assertThrows(CostoInvalidoException.class, () -> {
            ubicacionService.conectar(unq.getId(), unlp.getId(), 101L);
        });
    }

    @Test
    void alConectarUbicacionesQuedanConectadas() {
        ubicacionService.guardar(unq, poligonoUnq);
        ubicacionService.guardar(unlp, poligonoUnlp);

        ubicacionService.conectar(unq.getId(), unlp.getId(), 30L);

        assertTrue(ubicacionService.estanConectadas(unq.getId(), unlp.getId()));
    }

    @Test
    void alConectarDosUbicaciones_laConexionNoEsBidireccional() {
        ubicacionService.guardar(unq, poligonoUnq);
        ubicacionService.guardar(unlp, poligonoUnlp);

        ubicacionService.conectar(unq.getId(), unlp.getId(), 30L);

        assertFalse(ubicacionService.estanConectadas(unlp.getId(), unq.getId()));
    }

    @Test
    void alConectarAmbasUbicacionesEntreSi_SeGeneraUnaConexionBidireccional() {
        ubicacionService.guardar(unq, poligonoUnq);
        ubicacionService.guardar(unlp, poligonoUnlp);

        ubicacionService.conectar(unq.getId(), unlp.getId(), 30L);
        ubicacionService.conectar(unlp.getId(), unq.getId(), 30L);

        assertTrue(ubicacionService.estanConectadas(unq.getId(), unlp.getId()));
        assertTrue(ubicacionService.estanConectadas(unlp.getId(), unq.getId()));
    }

    //para ver si se guarda bien el costo
    @Test
    void alConectarUbicacionesSeGuardaElCostoDeLaConexion() {
        ubicacionService.guardar(unq, poligonoUnq);
        ubicacionService.guardar(unlp, poligonoUnlp);

        ubicacionService.conectar(unq.getId(), unlp.getId(), 30L);

        Long costo = ubicacionService.obtenerCosto(unq.getId(), unlp.getId());

        assertEquals(30, costo);
    }

    @Test
    void alObtenerElCaminoMasRentable_ElMasRentableEsElDirecto() {
        ubicacionService.guardar(unq, poligonoUnq);
        ubicacionService.guardar(unlp, poligonoUnlp);
        ubicacionService.guardar(utn, poligonoGenerico);

        ubicacionService.conectar(unq.getId(), unlp.getId(), 10L);
        ubicacionService.conectar(unq.getId(), utn.getId(), 50L);
        ubicacionService.conectar(unlp.getId(), utn.getId(), 50L);

        List<UbicacionNeoDTO> camino = ubicacionService.caminoMasRentable(unq.getId(), utn.getId());

        assertEquals(2, camino.size());
        assertEquals(unq.getId(), camino.get(0).id());
        assertEquals(utn.getId(), camino.get(1).id());
    }

    @Test
    void alObtenerElCaminoMasRentable_ElMasRentableEsElIndirecto() {
        ubicacionService.guardar(unq, poligonoUnq);
        ubicacionService.guardar(unlp, poligonoUnlp);
        ubicacionService.guardar(utn, poligonoGenerico);
        ubicacionService.guardar(uba, poligonoGenerico2);

        ubicacionService.conectar(unq.getId(), uba.getId(), 100L);
        ubicacionService.conectar(unq.getId(), unlp.getId(), 10L);
        ubicacionService.conectar(unlp.getId(), utn.getId(), 10L);
        ubicacionService.conectar(utn.getId(), uba.getId(), 10L);

        List<UbicacionNeoDTO> camino = ubicacionService.caminoMasRentable(unq.getId(), uba.getId());

        assertEquals(4, camino.size());
        assertEquals(unq.getId(), camino.get(0).id());
        assertEquals(unlp.getId(), camino.get(1).id());
        assertEquals(utn.getId(), camino.get(2).id());
        assertEquals(uba.getId(), camino.get(3).id());
    }

    @Test
    void alObtenerElCaminoMasRentableConConexionBidireccional_NoSeCuelga() {
        Ubicacion unq = new Santuario("A", 100, "");
        Ubicacion unlp = new Santuario("B", 100, "");
        Ubicacion utn = new Santuario("C", 100, "");
        ubicacionService.guardar(unq, poligonoUnq);
        ubicacionService.guardar(unlp, poligonoUnlp);
        ubicacionService.guardar(utn, poligonoGenerico);

        ubicacionService.conectar(unq.getId(), unlp.getId(), 10L);
        ubicacionService.conectar(unlp.getId(), unq.getId(), 10L);
        ubicacionService.conectar(unlp.getId(), utn.getId(), 10L);

        List<UbicacionNeoDTO> camino = ubicacionService.caminoMasRentable(unq.getId(), utn.getId());

        assertEquals(3, camino.size());
        assertEquals(unq.getId(), camino.get(0).id());
        assertEquals(unlp.getId(), camino.get(1).id());
        assertEquals(utn.getId(), camino.get(2).id());
    }

    @Test
    void alObtenerElCaminoMasRentableYNoEstanConectadas_SeLanzaExcepcion() {
        ubicacionService.guardar(unq, poligonoUnq);
        ubicacionService.guardar(unlp, poligonoUnlp);

        assertThrows(UbicacionesNoConectadasException.class, () -> {
            ubicacionService.caminoMasRentable(unq.getId(), unlp.getId());
        });
    }

    @Test
    void alObtenerElCaminoMasRentableYNoEsBidireccional_SeLanzaExcepcion() {
        ubicacionService.guardar(unq, poligonoUnq);
        ubicacionService.guardar(unlp, poligonoUnlp);
        ubicacionService.conectar(unq.getId(), unlp.getId(), 10L);

        List<UbicacionNeoDTO> camino = ubicacionService.caminoMasRentable(unq.getId(), unlp.getId());
        assertEquals(2, camino.size());

        assertThrows(UbicacionesNoConectadasException.class, () -> {
            ubicacionService.caminoMasRentable(unlp.getId(), unq.getId());
        });
    }

    @Test
    void alObtenerElCaminoMasRentableDeUnaUbicacionQueNoExiste_SeLanzaExcepcion() {
        ubicacionService.guardar(unq, poligonoUnq);

        assertThrows(EntidadNoEncontradaException.class, () -> {ubicacionService.caminoMasRentable(unq.getId(), 9999999L);});
    }

    @Test
    void sePuedenObtenerLasUbicacionesQueSuperanUnNivelDeEnergiaDado() {
        ubicacionService.guardar(unlp, poligonoUnlp); //50L
        ubicacionService.guardar(unq, poligonoUnq);  // 100
        ubicacionService.guardar(utn, poligonoGenerico);  // 75
        ubicacionService.guardar(uba, poligonoGenerico2);  // 25
        List<UbicacionSQLDTO> sobreecargadas = ubicacionService.ubicacionesSobrecargadas(50);
        List<String> nombresDeSobreecargadas = sobreecargadas.stream().map(UbicacionSQLDTO::nombre).toList();
        assertTrue(nombresDeSobreecargadas.contains(unq.getNombre()));
        assertTrue(nombresDeSobreecargadas.contains(utn.getNombre()));
        assertFalse(nombresDeSobreecargadas.contains(unlp.getNombre()));
        assertFalse(nombresDeSobreecargadas.contains(uba.getNombre()));
    }

    @Test
    void alIntentarObtenerLasUbicacionesSobrecargadasConUnUmbralNegativoSeLanzaUnaExcepcion() {
        assertThrows(UmbralInvalidoException.class, () -> ubicacionService.ubicacionesSobrecargadas(-1));
    }

    @Test
    void alIntentarObtenerLasUbicacionesSobrecargadasConUnUmbralMayorANoventaYNueveSeLanzaUnaExcepcion() {
        assertThrows(UmbralInvalidoException.class, () -> ubicacionService.ubicacionesSobrecargadas(100));
    }

    @Test
    void alIntentarObtenerElCaminoMasCortoEntreDosUbicacionesQueNoSeEncuentranConectadas_SeLevantaUnaExcepcion() {
        ubicacionService.guardar(unlp, poligonoUnlp);
        ubicacionService.guardar(unq, poligonoUnq);
        assertThrows(UbicacionesNoConectadasException.class, () -> ubicacionService.caminoMasCorto(unlp.getId(), unq.getId()));
    }

    @Test
    void sePuedeObtenerElCaminoMasCortoEntreDosUbicacionesConectadas() {
        ubicacionService.guardar(unlp, poligonoUnlp);
        ubicacionService.guardar(unq, poligonoUnq);
        ubicacionService.guardar(uba, poligonoGenerico);
        ubicacionService.guardar(utn, poligonoGenerico2);

        ubicacionService.conectar(unlp.getId(), unq.getId(), 50L);//             unlp     utn
        ubicacionService.conectar(unq.getId(), uba.getId(), 20L);//              /   \    /
        ubicacionService.conectar(uba.getId(), utn.getId(), 5L);//              /     \  /
        ubicacionService.conectar(unlp.getId(), uba.getId(), 70L);//           unq -- uba

        List<UbicacionNeoDTO> caminoMasCorto = ubicacionService.caminoMasCorto(unlp.getId(), utn.getId());

        assertEquals(3, caminoMasCorto.size());
        assertEquals(unlp.getId(), caminoMasCorto.get(0).id());
        assertEquals(uba.getId(), caminoMasCorto.get(1).id());
        assertEquals(utn.getId(), caminoMasCorto.get(2).id());
    }

    @Test
    void alIntentarObtenerElCaminoMasCortoEntreDosUbicacionesConectadas_EnCasoDeHaberMasDeUnCamino_RetornaElMenosCostoso() {
        Ubicacion unlam = new Santuario("unlam", 35, "");
        Ubicacion jauretche = new Santuario("jauretche", 70, "");
        ubicacionService.guardar(jauretche, poligonoGenerico);
        ubicacionService.guardar(unlam,poligonoGenerico2);
        ubicacionService.guardar(unlp, poligonoUnlp);
        ubicacionService.guardar(unq, poligonoUnq);
        ubicacionService.guardar(uba, poligonoGenerico3);
        ubicacionService.guardar(utn, poligonoGenerico4);

        ubicacionService.conectar(unlam.getId(), unlp.getId(), 100L);
        ubicacionService.conectar(unlp.getId(), unq.getId(), 60L);
        ubicacionService.conectar(unq.getId(), uba.getId(), 50L);

        ubicacionService.conectar(unlam.getId(), utn.getId(), 100L);
        ubicacionService.conectar(utn.getId(), jauretche.getId(), 60L);
        ubicacionService.conectar(jauretche.getId(), uba.getId(), 49L); // Para que sea el menos costoso este camino...

        List<UbicacionNeoDTO> caminoMasCorto = ubicacionService.caminoMasCorto(unlam.getId(), uba.getId());

        assertEquals(4, caminoMasCorto.size());
        assertEquals(unlam.getId(), caminoMasCorto.get(0).id());
        assertEquals(utn.getId(), caminoMasCorto.get(1).id());
        assertEquals(jauretche.getId(), caminoMasCorto.get(2).id());
        assertEquals(uba.getId(), caminoMasCorto.get(3).id());
    }

    @Test
    void noSePuedeCrearUnHarmonicResultDeUnaListaNula(){
        assertThrows(HarmonicResultInvalidoException.class, () -> { ubicacionService.harmonicResult(null); });
    }

    @Test
    void harmonicResultCon100NodosY10ConexionesAleatorias() {
        for (int i = 1; i <= 100; i++) {
            jdbcTemplate.update(
                    "INSERT INTO ubicacion (id, nombre, energia, dtype, deleted_at, created_at, updated_at) VALUES (?, ?, ?, ?, false, ?, ?)",
                    9000 + i, "Ubicacion " + i, 10, TipoUbicacion.SANTUARIO.name(), LocalDateTime.now(), LocalDateTime.now()
            );
        }
        neo4jClient.query("""
             UNWIND range(1, 100) AS i
             MERGE (u:Ubicacion {id: 9000 + i, nombre: 'Ubicacion ' + i, tipo: 'SANTUARIO'})
             WITH u
             MATCH (origen:Ubicacion) WHERE origen.id >= 9001 AND origen.id <= 9100
             MATCH (destino:Ubicacion) WHERE destino.id >= 9001 AND destino.id <= 9100 AND destino <> origen
             WITH origen, destino, rand() AS orden
             ORDER BY orden
             WITH origen, collect(destino)[..10] AS destinosAleatorios
             UNWIND destinosAleatorios AS d
             MERGE (origen)-[:CONECTADA_CON {costo: 10}]->(d)
        """).run();

        List<Long> idsAProbar = java.util.stream.IntStream.rangeClosed(9001, 9100)
                .mapToObj(Long::valueOf).toList();

        List<HarmonicResult> resultado = ubicacionService.harmonicResult(idsAProbar);
        assertEquals(100, resultado.size());
        assertTrue(resultado.get(0).centrality() >= resultado.get(1).centrality());
        assertTrue(resultado.get(0).centrality() >= resultado.get(99).centrality());
    }

    @Test
    public void harmonicResult_ubicacionesConectadas_calculaCentralidadCorrectaYOrdenaDesc() {
        ubicacionService.guardar(uba, poligonoGenerico);
        ubicacionService.guardar(unlp, poligonoUnlp);
        ubicacionService.guardar(unq, poligonoUnq);

        ubicacionService.conectar(uba.getId(), unlp.getId(), 10L);
        ubicacionService.conectar(unlp.getId(), unq.getId(), 10L);

        List<HarmonicResult> resultados = ubicacionService.harmonicResult(
                List.of(uba.getId(), unlp.getId(), unq.getId())
        );
        assertEquals(3, resultados.size());

        assertEquals(uba.getId(), resultados.get(0).id());
        assertEquals(1.5, resultados.get(0).centrality());

        assertEquals(unlp.getId(), resultados.get(1).id());
        assertEquals(1.0, resultados.get(1).centrality());

        assertEquals(unq.getId(), resultados.get(2).id());
        assertEquals(0.0, resultados.get(2).centrality());
    }

    @Test
    public void harmonicResult_conIdInexistente_lanzaExcepcion() {
        assertThrows(EntidadNoEncontradaException.class, () -> {
            ubicacionService.harmonicResult(List.of(9999L));
        });
    }

    @Test
    public void harmonicResult_conListaVacia_retornaListaVacia() {
        List<HarmonicResult> resultado = ubicacionService.harmonicResult(List.of());
        assertTrue(resultado.isEmpty());
    }

    @Test
    public void harmonicResult_conMultiplesCaminosMinimos_noDuplicaCentralidad() {
        ubicacionService.guardar(uba, poligonoGenerico);
        ubicacionService.guardar(unlp, poligonoUnlp);
        ubicacionService.guardar(unq, poligonoUnq);
        ubicacionService.guardar(utn, poligonoGenerico2);

        ubicacionService.conectar(uba.getId(), unlp.getId(), 10L);
        ubicacionService.conectar(uba.getId(), unq.getId(), 10L);
        ubicacionService.conectar(unlp.getId(), utn.getId(), 10L);
        ubicacionService.conectar(unq.getId(), utn.getId(), 10L);

        List<HarmonicResult> resultados =
                ubicacionService.harmonicResult(List.of(uba.getId()));
        HarmonicResult resultadoUBA = resultados.get(0);
        assertEquals(2.5, resultadoUBA.centrality(), 0.001);
    }

    @Test
    public void noSePuedeGuardarUnaUbicacionConMenosDe4Coordenadas(){
        Ubicacion ubicacionSinCerrar = new Cementerio("Tristeza", 6, "");
        assertThrows(CoordenadaInvalidaException.class , () -> ubicacionService.guardar(ubicacionSinCerrar, List.of(new Coordenada(6, 6))));
    }

    @AfterEach
    void limpiarDB() {
        cleaner.limpiarBases();
    }
}