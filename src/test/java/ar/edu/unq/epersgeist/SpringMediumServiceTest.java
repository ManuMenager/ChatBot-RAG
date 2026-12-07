package ar.edu.unq.epersgeist;

import ar.edu.unq.epersgeist.modelo.*;
import ar.edu.unq.epersgeist.modelo.excepciones.*;
import ar.edu.unq.epersgeist.servicios.excepciones.EspirituMuyLejanoException;
import ar.edu.unq.epersgeist.persistencia.dao.mongo.EspirituMongoDAO;
import ar.edu.unq.epersgeist.persistencia.dao.mongo.MediumMongoDAO;
import ar.edu.unq.epersgeist.persistencia.dao.mongo.entity.EspirituMongo;
import ar.edu.unq.epersgeist.persistencia.dao.mongo.entity.MediumMongo;
import ar.edu.unq.epersgeist.persistencia.excepciones.PersistenciaException;
import ar.edu.unq.epersgeist.servicios.EspirituService;
import ar.edu.unq.epersgeist.servicios.MediumService;
import ar.edu.unq.epersgeist.servicios.UbicacionService;
import ar.edu.unq.epersgeist.servicios.excepciones.DistintaUbicacionException;
import ar.edu.unq.epersgeist.servicios.excepciones.EntidadNoEncontradaException;
import ar.edu.unq.epersgeist.servicios.excepciones.ExorcistaSinAngelesException;
import ar.edu.unq.epersgeist.servicios.impl.DatabaseCleanupService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.mongodb.core.geo.GeoJsonPoint;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class SpringMediumServiceTest {
    @Autowired
    private DatabaseCleanupService cleaner;
    @Autowired
    private MediumService mediumService;
    @Autowired
    private EspirituService espirituService;
    @Autowired
    private UbicacionService ubicacionService;
    @Autowired
    private MediumMongoDAO mediumMongoDAO;
    @Autowired
    private EspirituMongoDAO espirituMongoDAO;
    private Ubicacion unq;
    private Ubicacion unlp;
    private Medium medium1;
    private Medium medium2;
    private Medium medium3;
    private Medium mediumExorcista, mediumAExorcizar;
    private Espiritu espiritu1;
    private Espiritu espiritu2;
    private Espiritu espiritu3;
    private Espiritu espirituAngel, espirituAngel2, espirituAngel3;
    private Espiritu espirituDemonio, espirituDemonio2, espirituDemonio3;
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

    @BeforeEach
    void crearModelo() {
        unq = new Santuario("unq", 100, "Era del Despertar. Erigido sobre el primer destello de luz que rasgó las tinieblas primordiales, conservando un calor eterno.");
        unlp = new Cementerio("unlp", 50, "Era del Despertar. Una fosa abierta durante el primer éxodo de almas malditas que no encontraron el camino hacia el descanso final.");
        medium1 = new Medium("Pepito", "Vidente. Posee una sensibilidad innata para percibir presencias del más allá.", 250, 200, unq);
        medium2 = new Medium("Fulanito", "Chamán. Actúa como puente entre el mundo terrenal y el plano astral.", 750, 40, unlp);
        medium3 = new Medium("Menganito", "Nigromante. Domina las artes oscuras para dialogar con las almas de los muertos.", 300, 10, unq);
        espiritu1 = new Angel("Uri", "Arcangel. Lider de los ejércitos celestiales.",unq);
        espiritu2 = new Demonio("Manu", "Envidia. Su rol es sembrar el resentimiento y el caos en el corazón de las personas.",unlp);
        espiritu3 = new Angel("Fran", "Arcangel. Sanador de la humanidad y la tierra.",unq);
        espirituDemonio = new Demonio("Tomi", "Gula. Fomenta el consumo excesivo, no solo de comida, sino de cualquier vicio.",unlp);
        espirituDemonio2 = new Demonio("Tobi", "Avaricia. Su rol es generar codicia obsesiva por el dinero y los bienes materiales.",unlp);
        espirituDemonio3 = new Demonio("Valen", "Lujuria. Se encarga de corromper los deseos carnales y destruir relaciones.",unlp);
        espirituAngel = new Angel("Emi", "Serafina. Arde de amor por lo divino y purifica todo su alrededor con su luz y fuego espiritual.",unq);
        espirituAngel2 = new Angel("Pablo", "Querubin. guardián del conocimiento, la luz y las estrellas. Encargado de custodiar los santuarios.",unq);
        espirituAngel3 = new Angel("Lolo", "Angel. Ejecutor de la voluntad divina. Su rol es guiar y proteger a los mediums.",unq);
        ubicacionService.guardar(unq, poligonoUnq);
        ubicacionService.guardar(unlp, poligonoUnlp);
    }

    @Test
    void alGuardarUnMediumSePuedeRecuperarElMismoMedium() {
        mediumService.guardar(medium1, coordenadaGenericaUnq);
        Medium mediumRecuperado = mediumService.recuperar(medium1.getId());
        assertEquals(mediumRecuperado, medium1);
    }

    @Test
    void alRecuperarUnMediumConIdInexistenteSeLanzaUnaExcepcion() {
        assertThrows(EntidadNoEncontradaException.class, () -> mediumService.recuperar(123L));
    }

    @Test
    void alGuardarVariosMediumsSePuedenRecuperarTodos() {
        mediumService.guardar(medium1, coordenadaGenericaUnq);
        mediumService.guardar(medium2, coordenadaGenericaUnlp);
        List<Medium> mediumsRecuperados = mediumService.recuperarTodos();
        assertTrue(mediumsRecuperados.contains(medium1));
        assertTrue(mediumsRecuperados.contains(medium2));
    }

    @Test
    void alGuardarYEliminarUnMediumNoSePuedeRecuperar() {
        mediumService.guardar(medium1, coordenadaGenericaUnq);
        mediumService.eliminar(medium1);
        assertThrows(EntidadNoEncontradaException.class, () -> mediumService.recuperar(medium1.getId()));
    }

    @Test
    void alEliminarUnMediumQueNoExisteNoSeLevantaNingunaExcepcion() {
        mediumService.guardar(medium1, coordenadaGenericaUnq);
        mediumService.eliminar(medium1);
        assertDoesNotThrow(() -> mediumService.eliminar(medium1));
    }

    @Test
    void alEliminarTodosLosMediumsNoSePuedeRecuperarNinguno() {
        mediumService.guardar(medium1, coordenadaGenericaUnq);
        mediumService.guardar(medium2, coordenadaGenericaUnlp);
        mediumService.eliminarTodos();
        List<Medium> mediumsRecuperados = mediumService.recuperarTodos();
        assertTrue(mediumsRecuperados.isEmpty());
    }

    @Test
    void alEliminarUnMedium_SusEspiritusAsociadosSeDesconectan() {
        mediumService.guardar(medium1, coordenadaGenericaUnq);
        espirituService.guardar(espiritu1, coordenadaGenericaUnq);

        espirituService.conectar(espiritu1.getId(), medium1.getId());

        mediumService.eliminar(medium1);
        Espiritu recuperado = espirituService.recuperar(espiritu1.getId());
        assertTrue(recuperado.estaLibre());
    }

    @Test
    void sePuedenRecuperarLosEspiritusDeUnMediumPersistido() {
        medium1.conectarseAEspiritu(espiritu1);
        medium1.conectarseAEspiritu(espiritu2);
        medium1.conectarseAEspiritu(espiritu3);
        espirituService.guardar(espiritu1, coordenadaGenericaUnq);
        espirituService.guardar(espiritu2, coordenadaGenericaUnlp);
        espirituService.guardar(espiritu3, coordenadaGenericaUnq);
        mediumService.guardar(medium1, coordenadaGenericaUnq);
        List<Espiritu> espiritusDelMedium = mediumService.espiritus(medium1.getId());
        assertEquals(3, espiritusDelMedium.size());
        assertTrue(espiritusDelMedium.contains(espiritu1));
        assertTrue(espiritusDelMedium.contains(espiritu2));
        assertTrue(espiritusDelMedium.contains(espiritu3));
    }

    @Test
    void seObtieneUnaListaDeEspiritusVaciaSiElMediumNoEstaPersistido() {
        assertEquals(List.of(), mediumService.espiritus(999L));
    }

    @Test
    void seInvocaAlEspirituEnLaUbicacionDelMedium_CuandoEsteUltimoTieneManaSuficiente() {
        mediumService.guardar(medium2, coordenadaGenericaUnlp);
        espirituService.guardar(espiritu2, coordenadaGenericaUnlp);
        mediumMongoDAO.save(new MediumMongo(medium2.getId(), new GeoJsonPoint(0.0, 0.0)));
        espirituMongoDAO.save(new EspirituMongo(espiritu2.getId(), new GeoJsonPoint(0.0, 0.0)));

        Espiritu invocado = mediumService.invocar(medium2.getId(), espiritu2.getId());
        assertEquals(unlp, invocado.getUbicacion());
    }

    @Test
    void alInvocarAUnEspirituEnLaUbicacionDelMedium_ElMediumPierde10PuntosDeMana() {
        mediumService.guardar(medium2, coordenadaGenericaUnlp);
        espirituService.guardar(espiritu2, coordenadaGenericaUnlp);
        mediumMongoDAO.save(new MediumMongo(medium2.getId(), new GeoJsonPoint(0.0, 0.0)));
        espirituMongoDAO.save(new EspirituMongo(espiritu2.getId(), new GeoJsonPoint(0.0, 0.0)));

        mediumService.invocar(medium2.getId(), espiritu2.getId());
        Medium mediumPostInvocacion = mediumService.recuperar(medium2.getId());
        assertEquals(40, medium2.getMana());
        assertEquals(30, mediumPostInvocacion.getMana());
    }

    @Test
    void noSeInvocaAlEspirituEnLaUbicacionDelMediumCuandoEsteUltimoTieneManaInsuficiente() {
        Ubicacion otroCementerio = new Cementerio("otroCementerio", 50, "Era del Gran Eclipse. El suelo quedó maldito cuando una traición ancestral sepultó la luz, dando origen a un pozo de sombras vivientes.");
        ubicacionService.guardar(otroCementerio, poligonoGenerico);
        Medium mediumConManaInsuficiente = new Medium("Mediumcito", "Oráculo. Interpreta las señales que los espíritus dejan en el mundo material.", 100, 8, otroCementerio);
        mediumService.guardar(mediumConManaInsuficiente, new Coordenada(-0.26, 0.26));
        espirituService.guardar(espiritu2, coordenadaGenericaUnlp);
        mediumMongoDAO.save(new MediumMongo(mediumConManaInsuficiente.getId(), new GeoJsonPoint(0.0, 0.0)));
        espirituMongoDAO.save(new EspirituMongo(espiritu2.getId(), new GeoJsonPoint(0.0, 0.0)));

        Espiritu invocado = mediumService.invocar(mediumConManaInsuficiente.getId(), espiritu2.getId());
        assertEquals(unlp, invocado.getUbicacion());
    }

    @Test
    void seLevantaUnaExcepcionSiSeIntentaInvocarEnLaUbicacionDelMediumAUnEspirituQueNoEstaLibre() {
        espiritu1.conectar(medium1);
        espirituService.guardar(espiritu1, coordenadaGenericaUnq);
        mediumService.guardar(medium1, coordenadaGenericaUnq);
        mediumService.guardar(medium2, coordenadaGenericaUnlp);
        mediumMongoDAO.save(new MediumMongo(medium2.getId(), new GeoJsonPoint(0.0, 0.0)));
        espirituMongoDAO.save(new EspirituMongo(espiritu1.getId(), new GeoJsonPoint(0.0, 0.0)));

        assertThrows(EspirituConectadoException.class, () -> mediumService.invocar(medium2.getId(), espiritu1.getId()));
    }

    @Test
    void seLevantaUnaExcepcionSiSeIntentaInvocarUnAngelEnUnCementerio() {
        espirituService.guardar(espirituAngel, coordenadaGenericaUnq);
        mediumService.guardar(medium2, coordenadaGenericaUnlp);
        mediumMongoDAO.save(new MediumMongo(medium2.getId(), new GeoJsonPoint(0.0, 0.0)));
        espirituMongoDAO.save(new EspirituMongo(espirituAngel.getId(), new GeoJsonPoint(0.0, 0.0)));

        assertThrows(EspirituNoInvocableException.class, () -> mediumService.invocar(medium2.getId(), espirituAngel.getId()));
    }

    @Test
    void seLevantaUnaExcepcionSiSeIntentaInvocarUnDemonioEnUnSantuario() {
        espirituService.guardar(espirituDemonio, coordenadaGenericaUnlp);
        mediumService.guardar(medium1, coordenadaGenericaUnq);
        mediumMongoDAO.save(new MediumMongo(medium1.getId(), new GeoJsonPoint(0.0, 0.0)));
        espirituMongoDAO.save(new EspirituMongo(espirituDemonio.getId(), new GeoJsonPoint(0.0, 0.0)));
        assertThrows(EspirituNoInvocableException.class, () -> mediumService.invocar(medium1.getId(), espirituDemonio.getId()));
    }

    @Test
    void cuandoUnMediumDescansa_SuManaAumentaYSusEspiritusIncrementanSuConexion() {
        mediumService.guardar(medium3, coordenadaGenericaUnq);
        espirituService.guardar(espiritu1, coordenadaGenericaUnq);
        espirituService.guardar(espiritu3, coordenadaGenericaUnq);
        Medium mediumCansado = espirituService.conectar(espiritu1.getId(), medium3.getId());
        espirituService.conectar(espiritu3.getId(), mediumCansado.getId());

        mediumService.descansar(mediumCansado.getId());
        Medium mediumDescansado = mediumService.recuperar(mediumCansado.getId());
        Espiritu espirituDescansado1 = espirituService.recuperar(espiritu1.getId());
        Espiritu espirituDescansado2 = espirituService.recuperar(espiritu3.getId());

        assertEquals(mediumCansado.getMana() + 150, mediumDescansado.getMana());
        assertEquals(100, espirituDescansado1.getNivelDeConexion());
        assertEquals(100, espirituDescansado2.getNivelDeConexion());
    }

    @Test
    void cuandoUnMediumDescansaEnUnSantuario_SuManaAumentaEnFuncionALaEnergiaDelMismo_SusAngelesIncrementanSuConexionYSusDemoniosNo() {
        mediumService.guardar(medium2, coordenadaGenericaUnlp);
        espirituService.guardar(espiritu1, coordenadaGenericaUnq);
        espirituService.guardar(espiritu2, coordenadaGenericaUnlp);
        espirituService.conectar(espiritu2.getId(), medium2.getId());
        ubicacionService.conectar(unlp.getId(), unq.getId(), 0L);
        mediumService.descansar(medium2.getId());
        Medium mediumCansado = mediumService.recuperar(medium2.getId());
        mediumService.mover(mediumCansado.getId(), coordenadaCercanaAUnqDesdeUnlp.latitud(), coordenadaCercanaAUnqDesdeUnlp.longitud());
        espirituService.conectar(espiritu1.getId(), mediumCansado.getId());
        Espiritu demonioCansado = espirituService.recuperar(espiritu2.getId());

        mediumService.descansar(mediumCansado.getId());
        Medium mediumDescansado = mediumService.recuperar(mediumCansado.getId());
        Espiritu angelDescansado = espirituService.recuperar(espiritu1.getId());
        Espiritu demonioDescansado = espirituService.recuperar(espiritu2.getId());

        assertEquals(mediumCansado.getMana() + 150, mediumDescansado.getMana());
        assertEquals(100, angelDescansado.getNivelDeConexion());
        assertEquals(demonioCansado.getNivelDeConexion(), demonioDescansado.getNivelDeConexion());
    }

    @Test
    void cuandoUnMediumDescansaEnUnCementerio_SuManaAumentaEnFuncionALaEnergiaDelMismo_SusDemoniosIncrementanSuConexionYSusAngelesNo() {
        mediumService.guardar(medium1, coordenadaGenericaUnq);
        Espiritu angelCansado = new Angel("Aura", "Principado. Protector de naciones, ciudades y líderes. Guia el destino hacia la paz.",unq);
        Espiritu demonioCansado = new Demonio("Laura", "Pereza. Induce a la apatía, desanimando a las personas de cumplir sus propósitos.",unlp);
        espirituService.guardar(angelCansado, coordenadaGenericaUnq);
        espirituService.guardar(demonioCansado, coordenadaGenericaUnlp);
        Medium mediumCansado = espirituService.conectar(angelCansado.getId(), medium1.getId());
        ubicacionService.conectar(unq.getId(), unlp.getId(), 0L);
        mediumService.mover(mediumCansado.getId(), coordenadaCercanaAUnlpDesdeUnq.latitud(), coordenadaCercanaAUnlpDesdeUnq.longitud());
        espirituService.conectar(demonioCansado.getId(), mediumCansado.getId());

        mediumService.descansar(mediumCansado.getId());
        Medium mediumDescansado = mediumService.recuperar(mediumCansado.getId());
        Espiritu angelDescansado = espirituService.recuperar(angelCansado.getId());
        Espiritu demonioDescansado = espirituService.recuperar(demonioCansado.getId());

        assertEquals(mediumCansado.getMana() + 25, mediumDescansado.getMana());
        assertEquals(35, angelDescansado.getNivelDeConexion());
        assertEquals(90, demonioDescansado.getNivelDeConexion());
    }

    @Test
    void unMediumNoPuedeExcederSuManaMaximo() {
        mediumService.guardar(medium3, coordenadaGenericaUnq);
        Medium mediumCansado = mediumService.recuperar(medium3.getId());

        mediumService.descansar(mediumCansado.getId());
        mediumService.descansar(mediumCansado.getId());
        Medium mediumDescansado = mediumService.recuperar(medium3.getId());

        assertEquals(mediumDescansado.getMana(), medium3.getManaMax());
    }

    @Test
    void alExorcizarSiElExorcistaNoTieneAngelesLanzaUnaExcepcion() {
        mediumService.guardar(medium1, coordenadaGenericaUnq);
        mediumService.guardar(medium3, coordenadaGenericaUnq);
        assertThrows(ExorcistaSinAngelesException.class, () -> {
            mediumService.exorcizar(medium1.getId(), medium3.getId());
        });
    }

    @Test
    void alExorcizarSiElExorcistaNoEstaPersistidoLanzaUnaExcepcion() {
        mediumService.guardar(medium2, coordenadaGenericaUnlp);
        assertThrows(EntidadNoEncontradaException.class, () -> {
            mediumService.exorcizar(999L, medium2.getId());
        });
    }

    @Test
    void alExorcizarSiElMediumAExorcizarNoEstaPersistidoLanzaUnaExcepcion() {
        mediumService.guardar(medium1, coordenadaGenericaUnq);
        assertThrows(EntidadNoEncontradaException.class, () -> {
            mediumService.exorcizar(medium1.getId(), 999L);
        });
    }

    @Test
    void alExorcizarElAngelGanaYElDemonioSeDesconecta() {
        EstrategiaDePelea.setNivelDeAtaque(9);
        EstrategiaDePelea.setNivelDeDefensa(0);
        mediumAExorcizar = new Medium("Sabri", "Vidente. Sus visiones le permiten anticipar la llegada de fuerzas sobrenaturales.", 100, 100, unlp);
        mediumExorcista = new Medium("Nico", "Chamán. Recorre los caminos del mundo en busca de almas perdidas.", 200, 200, unq);
        mediumService.guardar(mediumExorcista, coordenadaGenericaUnq);
        mediumService.guardar(mediumAExorcizar, coordenadaGenericaUnlp);
        espirituService.guardar(espirituAngel, coordenadaGenericaUnq);
        espirituService.guardar(espirituDemonio, coordenadaGenericaUnlp);

        espirituService.conectar(espirituAngel.getId(), mediumExorcista.getId());
        espirituService.conectar(espirituDemonio.getId(), mediumAExorcizar.getId());
        ubicacionService.conectar(unlp.getId(), unq.getId(), 0L);
        mediumService.mover(mediumAExorcizar.getId(), coordenadaCercanaAUnqDesdeUnlp.latitud(), coordenadaCercanaAUnqDesdeUnlp.longitud());

        mediumService.exorcizar(mediumExorcista.getId(), mediumAExorcizar.getId());

        List<Espiritu> demoniosRestantes = mediumService.espiritus(mediumAExorcizar.getId());
        assertFalse(demoniosRestantes.contains(espirituDemonio));
    }

    @Test
    void alExorcizarElDemonioGanaYElAngelPierdeConexion() {
        EstrategiaDePelea.setNivelDeAtaque(0);
        EstrategiaDePelea.setNivelDeDefensa(100);
        mediumAExorcizar = new Medium("Sabri", "Vidente. Sus visiones le permiten anticipar la llegada de fuerzas sobrenaturales.", 100, 100, unlp);
        mediumExorcista = new Medium("Nico","Chamán. Recorre los caminos del mundo en busca de almas perdidas." , 200, 200, unq);
        espirituService.guardar(espirituAngel, coordenadaGenericaUnq);
        espirituService.guardar(espirituDemonio, coordenadaGenericaUnlp);
        mediumService.guardar(mediumExorcista, coordenadaGenericaUnq);
        mediumService.guardar(mediumAExorcizar, coordenadaGenericaUnlp);

        espirituService.conectar(espirituAngel.getId(), mediumExorcista.getId());
        espirituService.conectar(espirituDemonio.getId(), mediumAExorcizar.getId());
        ubicacionService.conectar(unlp.getId(), unq.getId(), 0L);
        mediumService.mover(mediumAExorcizar.getId(), coordenadaCercanaAUnqDesdeUnlp.latitud(), coordenadaCercanaAUnqDesdeUnlp.longitud());

        mediumService.exorcizar(mediumExorcista.getId(), mediumAExorcizar.getId());

        Espiritu angelRecuperado = espirituService.recuperar(espirituAngel.getId());
        assertEquals(35, angelRecuperado.getNivelDeConexion());
    }

    @Test
    void alExorcizarTodosLosAngelesAtacanATodosLosDemoniosYElPrimeroSeDesconecta() {
        EstrategiaDePelea.setNivelDeAtaque(9);
        EstrategiaDePelea.setNivelDeDefensa(0);
        mediumAExorcizar = new Medium("Sabri", "Vidente. Sus visiones le permiten anticipar la llegada de fuerzas sobrenaturales.", 100, 100, unlp);
        mediumExorcista = new Medium("Nico", "Chamán. Recorre los caminos del mundo en busca de almas perdidas.", 200, 80, unq);
        mediumService.guardar(mediumExorcista, coordenadaGenericaUnq);
        mediumService.guardar(mediumAExorcizar, coordenadaGenericaUnlp);
        espirituService.guardar(espirituAngel, coordenadaGenericaUnq);
        espirituService.guardar(espirituAngel2, coordenadaGenericaUnq);
        espirituService.guardar(espirituAngel3, coordenadaGenericaUnq);
        espirituService.guardar(espirituDemonio, coordenadaGenericaUnlp);
        espirituService.guardar(espirituDemonio2, coordenadaGenericaUnlp);
        espirituService.guardar(espirituDemonio3, coordenadaGenericaUnlp);

        espirituService.conectar(espirituAngel.getId(), mediumExorcista.getId());
        espirituService.conectar(espirituAngel2.getId(), mediumExorcista.getId());
        espirituService.conectar(espirituAngel3.getId(), mediumExorcista.getId());
        espirituService.conectar(espirituDemonio.getId(), mediumAExorcizar.getId());
        espirituService.conectar(espirituDemonio2.getId(), mediumAExorcizar.getId());
        espirituService.conectar(espirituDemonio3.getId(), mediumAExorcizar.getId());
        ubicacionService.conectar(unlp.getId(), unq.getId(), 0L);
        mediumService.mover(mediumAExorcizar.getId(), coordenadaCercanaAUnqDesdeUnlp.latitud(), coordenadaCercanaAUnqDesdeUnlp.longitud());


        mediumService.exorcizar(mediumExorcista.getId(), mediumAExorcizar.getId());

        List<Espiritu> demoniosRestantes = mediumService.espiritus(mediumAExorcizar.getId());
        assertFalse(demoniosRestantes.contains(espirituDemonio));
        assertTrue(demoniosRestantes.contains(espirituDemonio2));
        assertTrue(demoniosRestantes.contains(espirituDemonio3));
        Espiritu demonio2Recuperado = espirituService.recuperar(espirituDemonio2.getId());
        Espiritu demonio3Recuperado = espirituService.recuperar(espirituDemonio3.getId());
        assertEquals(2, demonio2Recuperado.getNivelDeConexion());
        assertEquals(10, demonio3Recuperado.getNivelDeConexion());
    }

    @Test
    void alExorcizarTodosLosAngelesAtancanATodosLosDemoniosPeroTodosLosAngelesPierdenYSeDesconectan() {
        EstrategiaDePelea.setNivelDeAtaque(0);
        EstrategiaDePelea.setNivelDeDefensa(100);
        mediumAExorcizar = new Medium("Sabri", "Vidente. Sus visiones le permiten anticipar la llegada de fuerzas sobrenaturales.", 200, 200, unlp);
        mediumExorcista = new Medium("Nico", "Chamán. Recorre los caminos del mundo en busca de almas perdidas.",20, 10, unq);
        mediumService.guardar(mediumExorcista, coordenadaGenericaUnq);
        mediumService.guardar(mediumAExorcizar, coordenadaGenericaUnlp);
        espirituService.guardar(espirituAngel, coordenadaGenericaUnq);
        espirituService.guardar(espirituAngel2, coordenadaGenericaUnq);
        espirituService.guardar(espirituAngel3, coordenadaGenericaUnq);
        espirituService.guardar(espirituDemonio, coordenadaGenericaUnlp);
        espirituService.guardar(espirituDemonio2, coordenadaGenericaUnlp);
        espirituService.guardar(espirituDemonio3, coordenadaGenericaUnlp);

        espirituService.conectar(espirituAngel.getId(), mediumExorcista.getId());
        espirituService.conectar(espirituAngel2.getId(), mediumExorcista.getId());
        espirituService.conectar(espirituAngel3.getId(), mediumExorcista.getId());
        espirituService.conectar(espirituDemonio.getId(), mediumAExorcizar.getId());
        espirituService.conectar(espirituDemonio2.getId(), mediumAExorcizar.getId());
        espirituService.conectar(espirituDemonio3.getId(), mediumAExorcizar.getId());
        ubicacionService.conectar(unlp.getId(), unq.getId(), 0L);
        mediumService.mover(mediumAExorcizar.getId(), coordenadaCercanaAUnqDesdeUnlp.latitud(), coordenadaCercanaAUnqDesdeUnlp.longitud());

        mediumService.exorcizar(mediumExorcista.getId(), mediumAExorcizar.getId());

        List<Espiritu> angelesRestantes = mediumService.espiritus(mediumExorcista.getId());
        assertFalse(angelesRestantes.contains(espirituAngel));
        assertFalse(angelesRestantes.contains(espirituAngel2));
        assertFalse(angelesRestantes.contains(espirituAngel3));
        Espiritu angelRecuperado = espirituService.recuperar(espirituAngel.getId());
        Espiritu angel2Recuperado = espirituService.recuperar(espirituAngel2.getId());
        Espiritu angel3Recuperado = espirituService.recuperar(espirituAngel3.getId());
        assertEquals(0, angelRecuperado.getNivelDeConexion());
        assertEquals(0, angel2Recuperado.getNivelDeConexion());
        assertEquals(0, angel3Recuperado.getNivelDeConexion());
    }

    @Test
    void alIntentarExorcizarAUnMediumConDistintaUbicacion_SeLevantaUnaExcepcion() {
        mediumAExorcizar = new Medium("Chiqui Tapia", "Nigromante. Lee el destino en las cenizas de antiguos rituales prohibidos.", 200, 200, unlp);
        mediumExorcista = new Medium("Dios", "Oráculo. Su trance le revela secretos que escapan a la comprensión mortal.", 20, 10, unq);
        mediumService.guardar(mediumExorcista, coordenadaGenericaUnq);
        mediumService.guardar(mediumAExorcizar, coordenadaGenericaUnlp);
        assertThrows(DistintaUbicacionException.class, () -> mediumService.exorcizar(mediumExorcista.getId(), mediumAExorcizar.getId()));
    }

    @Test
    void alIntentarGuardarMasDeUnaVezAlMismoMedium_SeLevantaUnaExcepcion() {
        mediumService.guardar(medium1, coordenadaGenericaUnq);
        assertThrows(PersistenciaException.class, () -> mediumService.guardar(medium1, coordenadaGenericaUnq), "Ya está persistido el Medium dado.");
    }

    @Test
    void alIntentarGuardarUnMediumSinNombre_SeLevantaUnaExcepcion() {
        Medium mediumSinNombre = new Medium(null, "Vidente. Ve más allá del velo que separa lo visible de lo invisible.", 100, 25, unq);
        assertThrows(PersistenciaException.class, () -> mediumService.guardar(mediumSinNombre, coordenadaGenericaUnq), "No se puede guardar un Medium sin nombre...");
    }

    @Test
    void alIntentarGuardarUnMediumSinManaMax_SeLevantaUnaExcepcion() {
        Medium mediumSinManaMax = new Medium("Mariano Closs","Vidente. Ve más allá del velo que separa lo visible de lo invisible.", null, 25, unq);
        assertThrows(PersistenciaException.class, () -> mediumService.guardar(mediumSinManaMax, coordenadaGenericaUnq), "No se puede guardar un Medium sin manaMax...");
    }

    @Test
    void alIntentarGuardarUnMediumSinMana_SeLevantaUnaExcepcion() {
        Medium mediumSinMana = new Medium("Pollo Vignolo","Vidente. Ve más allá del velo que separa lo visible de lo invisible.", 100, null, unq);
        assertThrows(PersistenciaException.class, () -> mediumService.guardar(mediumSinMana, coordenadaGenericaUnq), "No se puede guardar un Medium sin mana...");
    }

    @Test
    void alCambiarLaUbicacionDeUnMedium_SeActualizaSuUbicacion() {
        espirituService.guardar(espiritu1, coordenadaGenericaUnq);
        mediumService.guardar(medium1, coordenadaGenericaUnq);
        Medium recuperado = mediumService.recuperar(medium1.getId());
        Ubicacion elPato = new Santuario("El Pato", 0, "");
        recuperado.setUbicacion(elPato);
        Medium actualizado = mediumService.actualizar(recuperado);
        assertEquals(recuperado.getId(), actualizado.getId());
        assertEquals(elPato, actualizado.getUbicacion());
    }

    @Test
    void unMediumAlMoverseAUnaUbicacion_SuUbicacionCambia(){
        mediumService.guardar(medium2, coordenadaGenericaUnlp);
        ubicacionService.conectar(unlp.getId(), unq.getId(), 0L);

        mediumService.mover(medium2.getId(), coordenadaCercanaAUnqDesdeUnlp.latitud(), coordenadaCercanaAUnqDesdeUnlp.longitud());
        Medium mediumDesplazado = mediumService.recuperar(medium2.getId());

        assertEquals(mediumDesplazado.getUbicacion(), unq);
    }

    @Test
    void unMediumAlMoverseAUnaUbicacion_LaUbicacionDeSusEspiritusCambia(){
        mediumService.guardar(medium2, coordenadaGenericaUnlp);
        espirituService.guardar(espiritu2, coordenadaGenericaUnlp);
        espirituService.guardar(espirituDemonio, coordenadaGenericaUnlp);

        espirituService.conectar(espiritu2.getId(), medium2.getId());
        espirituService.conectar(espirituDemonio.getId(), medium2.getId());
        ubicacionService.conectar(unlp.getId(), unq.getId(), 0L);
        mediumService.descansar(medium2.getId());

        mediumService.mover(medium2.getId(), coordenadaCercanaAUnqDesdeUnlp.latitud(), coordenadaCercanaAUnqDesdeUnlp.longitud());
        Espiritu espirituDesplazado = espirituService.recuperar(espiritu2.getId());
        Espiritu espirituDesplazado2 = espirituService.recuperar(espirituDemonio.getId());

        assertEquals(espirituDesplazado.getUbicacion(), unq);
        assertEquals(espirituDesplazado2.getUbicacion(), unq);
    }

    @Test
    void unMediumAlMoverseAUnSantuario_ElNivelDeConexionDeSusDemoniosDisminuyePeroElDeSusAngelesNo(){
        Ubicacion otroSantuario = new Santuario("Mi casa", 20, "");
        ubicacionService.guardar(otroSantuario, poligonoGenerico);
        mediumService.guardar(medium2, coordenadaGenericaUnlp);
        espirituService.guardar(espiritu2, coordenadaGenericaUnlp);
        espirituService.guardar(espiritu1, coordenadaGenericaUnq);

        espirituService.conectar(espiritu2.getId(), medium2.getId());
        ubicacionService.conectar(unlp.getId(), unq.getId(), 0L);
        ubicacionService.conectar(unq.getId(), otroSantuario.getId(), 0L);
        mediumService.descansar(medium2.getId());

        mediumService.mover(medium2.getId(), coordenadaCercanaAUnqDesdeUnlp.latitud(), coordenadaCercanaAUnqDesdeUnlp.longitud());
        espirituService.conectar(espiritu1.getId(), medium2.getId());
        Espiritu espirituSinDesplazar = espirituService.recuperar(espiritu2.getId());
        Espiritu espirituSinDesplazar2 = espirituService.recuperar(espiritu1.getId());

        mediumService.mover(medium2.getId(), -0.211, 0.2);
        Espiritu espirituDesplazado = espirituService.recuperar(espiritu2.getId());
        Espiritu espirituDesplazado2 = espirituService.recuperar(espiritu1.getId());

        assertEquals(espirituSinDesplazar.getNivelDeConexion() - 10, espirituDesplazado.getNivelDeConexion());
        assertEquals(espirituSinDesplazar2.getNivelDeConexion(), espirituDesplazado2.getNivelDeConexion());
    }

    @Test
    void unMediumAlMoverseAUnCementerio_ElNivelDeConexionDeSusAngelesDisminuyePeroElDeSusDemoniosNo(){
        Ubicacion otroCementerio = new Cementerio("Funcional", 20, "");
        ubicacionService.guardar(otroCementerio, poligonoGenerico);
        mediumService.guardar(medium1, coordenadaGenericaUnq);
        espirituService.guardar(espiritu1, coordenadaGenericaUnq);
        espirituService.guardar(espiritu2, coordenadaGenericaUnlp);

        espirituService.conectar(espiritu1.getId(), medium1.getId());
        ubicacionService.conectar(unq.getId(), unlp.getId(), 0L);
        ubicacionService.conectar(unlp.getId(), otroCementerio.getId(), 0L);
        mediumService.mover(medium1.getId(), coordenadaCercanaAUnlpDesdeUnq.latitud(), coordenadaCercanaAUnlpDesdeUnq.longitud());
        espirituService.conectar(espiritu2.getId(), medium1.getId());
        Espiritu espirituSinDesplazar = espirituService.recuperar(espiritu1.getId());
        Espiritu espirituSinDesplazar2 = espirituService.recuperar(espiritu2.getId());

        mediumService.mover(medium1.getId(), -0.211, 0.21);
        Espiritu espirituDesplazado = espirituService.recuperar(espiritu1.getId());
        Espiritu espirituDesplazado2 = espirituService.recuperar(espiritu2.getId());

        assertEquals(espirituSinDesplazar.getNivelDeConexion() - 5, espirituDesplazado.getNivelDeConexion());
        assertEquals(espirituSinDesplazar2.getNivelDeConexion(), espirituDesplazado2.getNivelDeConexion());
    }

    @Test
    void alPerderTodoSuNivelDeConexionPorMoverse_UnEspirituQuedaLibre(){
        Ubicacion otroSantuario = new Santuario("Mi casa", 20, "");
        ubicacionService.guardar(otroSantuario, poligonoGenerico);
        mediumService.guardar(medium2, coordenadaGenericaUnlp);
        espirituService.guardar(espiritu2, coordenadaGenericaUnlp);

        espirituService.conectar(espiritu2.getId(), medium2.getId());
        ubicacionService.conectar(unlp.getId(), unq.getId(), 0L);

        mediumService.mover(medium2.getId(), coordenadaCercanaAUnqDesdeUnlp.latitud(), coordenadaCercanaAUnqDesdeUnlp.longitud());
        Espiritu espirituDesplazado = espirituService.recuperar(espiritu2.getId());

        assertTrue(espirituDesplazado.estaLibre());
        assertFalse(medium2.tieneEspiritusConectados());
    }

    @Test
    void alMoverseAUnaUbicacionDondeVariosEspiritusQuedanLibresTodosSeDesconectanDelMedium() {
        mediumService.guardar(medium2, coordenadaGenericaUnlp);
        espirituService.guardar(espirituDemonio, coordenadaGenericaUnlp);
        espirituService.guardar(espirituDemonio2, coordenadaGenericaUnlp);

        espirituService.conectar(espirituDemonio.getId(), medium2.getId());
        espirituService.conectar(espirituDemonio2.getId(), medium2.getId());
        ubicacionService.conectar(unlp.getId(), unq.getId(), 0L);

        mediumService.mover(medium2.getId(), coordenadaCercanaAUnqDesdeUnlp.latitud(), coordenadaCercanaAUnqDesdeUnlp.longitud());

        List<Espiritu> conectados = mediumService.espiritus(medium2.getId());
        assertTrue(conectados.isEmpty());
    }

    @Test
    void unMediumGastaTantoManaComoCostoTieneLaConexionDeUbicacionesAlMoverseEntreEllas(){
        mediumService.guardar(medium1, coordenadaGenericaUnq);

        ubicacionService.conectar(unq.getId(), unlp.getId(), 10L);
        mediumService.mover(medium1.getId(), coordenadaCercanaAUnlpDesdeUnq.latitud(), coordenadaCercanaAUnlpDesdeUnq.longitud());
        Medium mediumDesplazado = mediumService.recuperar(medium1.getId());

        assertEquals(medium1.getMana() - 10, mediumDesplazado.getMana());
    }

    @Test
    void siUnMediumSeQuedaSinManaAlMoverse_EsteEsEliminado(){
        mediumService.guardar(medium2, coordenadaGenericaUnlp);

        ubicacionService.conectar(unlp.getId(), unq.getId(), 40L);
        mediumService.mover(medium2.getId(), coordenadaCercanaAUnqDesdeUnlp.latitud(), coordenadaCercanaAUnqDesdeUnlp.longitud());

        assertThrows(EntidadNoEncontradaException.class, () -> mediumService.recuperar(medium2.getId()));
    }

    @Test
    void siAUnMediumLeCuestaMasManaDeLaQueTieneAlMoverseSeLanzaUnError(){
        mediumService.guardar(medium2, coordenadaGenericaUnlp);

        ubicacionService.conectar(unlp.getId(), unq.getId(), 50L);

        assertThrows(ManaInsuficienteException.class, () -> mediumService.mover(medium2.getId(), coordenadaCercanaAUnqDesdeUnlp.latitud(), coordenadaCercanaAUnqDesdeUnlp.longitud()));
    }

    @Test
    void siUnMediumEsEliminadoPorMoverse_SusEspiritusSeDesconectanDeEl() {
        mediumService.guardar(medium3, coordenadaGenericaUnq);
        espirituService.guardar(espiritu1, coordenadaGenericaUnq);

        espirituService.conectar(espiritu1.getId(), medium3.getId());
        ubicacionService.conectar(unq.getId(), unlp.getId(), 10L);
        mediumService.mover(medium3.getId(), coordenadaCercanaAUnlpDesdeUnq.latitud(), coordenadaCercanaAUnlpDesdeUnq.longitud());

        Espiritu espirituDesplazado = espirituService.recuperar(espiritu1.getId());

        assertThrows(EntidadNoEncontradaException.class, () -> mediumService.recuperar(medium3.getId()));
        assertTrue(espirituDesplazado.estaLibre());
    }

    @Test
    void unMediumNoSePuedeMoverAUnaUbicacionQueNoEsteConectadaASuUbicacionActual(){
        mediumService.guardar(medium1, coordenadaGenericaUnq);

        assertThrows(UbicacionLejanaException.class, () -> mediumService.mover(medium1.getId(), coordenadaCercanaAUnlpDesdeUnq.latitud(), coordenadaCercanaAUnlpDesdeUnq.longitud()));
    }

    @Test
    void unMediumNoSePuedeMoverAUnaUbicacionQueNoEsteConectadaASuUbicacionActualNiAunqueEstenConectadasOtrasEntreMedio(){
        mediumService.guardar(medium1, coordenadaGenericaUnq);
        Ubicacion unCementerio = new Cementerio("Un cementerio", 50, "");
        ubicacionService.guardar(unCementerio, poligonoGenerico);

        ubicacionService.conectar(unq.getId(), unlp.getId(), 10L);
        ubicacionService.conectar(unlp.getId(), unCementerio.getId(), 10L);

        assertThrows(UbicacionLejanaException.class, () -> mediumService.mover(medium1.getId(), -0.26, 0.25));
    }

    @Test
    void unMediumNoSePuedeMoverAUnaPosicionQueNoPertenezcaANingunaUbicacion(){
        mediumService.guardar(medium1, coordenadaGenericaUnq);

        assertThrows(CoordenadaInvalidaException.class, () -> mediumService.mover(medium1.getId(), 5.5, 5.5));
    }

    @Test
    void unMediumSePuedeMoverAUnaPosicionQuePertenezcaASuPropiaUbicacion(){
        mediumService.guardar(medium1, coordenadaGenericaUnq);

        mediumService.mover(medium1.getId(), 0, 0.2);
        Medium mediumRecuperado = mediumService.recuperar(medium1.getId());

        assertEquals(mediumRecuperado.getUbicacion(), unq);
    }

    @Test
    void unMediumNoSePuedeMoverAUnaPosicionDeMasDe30km(){
        mediumService.guardar(medium1, coordenadaGenericaUnq);
        Ubicacion ubicacionLejana = new Cementerio("Lejos", 40, "");
        ubicacionService.guardar(ubicacionLejana, List.of(new Coordenada(5,5), new Coordenada(5, 6), new Coordenada(6, 6), new Coordenada(6, 5), new Coordenada(5, 5)));
        ubicacionService.conectar(unq.getId(), ubicacionLejana.getId(), 0L);

        assertThrows(UbicacionLejanaException.class, () -> mediumService.mover(medium1.getId(), 5.5, 5.5));
    }

    @Test
    void seInvocaExitosamenteCuandoElEspirituEstaDentroDeLos50km() {
        mediumService.guardar(medium1, coordenadaGenericaUnq);
        Ubicacion ubicacion = new Santuario("Cementerio con nombre", 5, "");
        ubicacionService.guardar(ubicacion, poligonoGenerico);
        Espiritu espiritu = new Angel("SinNombreUri", "Angel. Encargado de anotar las acciones, buenas y malas, de la humanidad.",ubicacion);
        Coordenada coordenadaDeInvocacion = new Coordenada(-0.22, 0);
        espirituService.guardar(espiritu, coordenadaDeInvocacion);

        Espiritu invocado = mediumService.invocar(medium1.getId(), espiritu.getId());
        assertEquals(unq, invocado.getUbicacion());
    }

    @Test
    void AlInvocarUnEspirituQueEstaAMasDe50kmSeLanzaExcepcion() {
        Ubicacion ubicacion = new Cementerio("Cementerio con nombre", 5, "");
        ubicacionService.guardar(ubicacion, poligonoGenerico);
        Espiritu espiritu = new Demonio("SinNombreUri", "Ira. Su función es encender el odio, la furia ciega y la violencia.",ubicacion);
        Coordenada coordenadaDeInvocacion = new Coordenada(-0.6, -0.15);
        espirituService.guardar(espiritu, coordenadaDeInvocacion);
        mediumService.guardar(medium2, coordenadaGenericaUnlp);
        assertThrows(EspirituMuyLejanoException.class,
                () -> mediumService.invocar(medium2.getId(), espiritu.getId()));
        }

    @AfterEach
    void cleanup() {
        EstrategiaDePelea.reset();
        cleaner.limpiarBases();
    }
}

