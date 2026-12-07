package ar.edu.unq.epersgeist;

import ar.edu.unq.epersgeist.modelo.*;
import ar.edu.unq.epersgeist.modelo.excepciones.DominacionInvalidaException;
import ar.edu.unq.epersgeist.modelo.excepciones.EspirituConectadoException;
import ar.edu.unq.epersgeist.modelo.excepciones.EspirituDominadoException;
import ar.edu.unq.epersgeist.persistencia.excepciones.PersistenciaException;
import ar.edu.unq.epersgeist.servicios.EspirituService;
import ar.edu.unq.epersgeist.servicios.MediumService;
import ar.edu.unq.epersgeist.servicios.UbicacionService;
import ar.edu.unq.epersgeist.servicios.excepciones.EntidadNoEncontradaException;
import ar.edu.unq.epersgeist.servicios.excepciones.EspirituDuplicadoException;
import ar.edu.unq.epersgeist.servicios.excepciones.EspirituMuyLejanoException;
import ar.edu.unq.epersgeist.servicios.impl.DatabaseCleanupService;
import ar.edu.unq.epersgeist.servicios.impl.Direccion;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class SpringEspirituServiceTest {
    @Autowired
    private DatabaseCleanupService cleaner;
    @Autowired
    private EspirituService espirituService;
    @Autowired
    private UbicacionService ubicacionService;
    private Espiritu espiritu;
    @Autowired
    private MediumService mediumService;
    private Ubicacion unq;
    private Ubicacion unlp;
    private Espiritu espiritu2;
    private Espiritu espiritu3;
    private Espiritu espiritu4;
    private Espiritu espiritu5;
    private Ubicacion santuario;
    private Espiritu angel1;
    private Espiritu angel2;
    private Espiritu angel3;
    private Medium medium1;
    private Medium medium2;
    private Medium medium3;
    private Medium medium4;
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

    @BeforeEach
    void crearModelo() {
        unq = new Cementerio("unq", 75, "Era del Despertar. Una fosa abierta durante el primer éxodo de almas malditas que no encontraron el camino hacia el descanso final.");
        unlp = new Cementerio("unlp", 50, "Era del Gran Eclipse. El suelo quedó maldito cuando una traición ancestral sepultó la luz, dando origen a un pozo de sombras vivientes.");
        santuario = new Santuario("santuario", 50, "Era del Despertar. Erigido sobre el primer destello de luz que rasgó las tinieblas primordiales, conservando un calor eterno.");
        medium1 = new Medium("Medium1", "Vidente. Posee una sensibilidad innata para percibir presencias del más allá.", 30, 10, unlp);
        medium2 = new Medium("Medium2", "Chamán. Actúa como puente entre el mundo terrenal y el plano astral.", 30, 10, unq);
        medium3 = new Medium("Medium3", "Nigromante. Domina las artes oscuras para dialogar con las almas de los muertos.", 30, 10, unq);
        medium4 = new Medium("Medium4", "Vidente. Posee una sensibilidad innata para percibir presencias del más allá.", 50, 25, santuario);
        espiritu = new Demonio("Uri", "Pereza. Induce a la apatía, desanimando a las personas de cumplir sus propósitos.",unq);
        espiritu2 = new Demonio("Manu", "Envidia. Su rol es sembrar el resentimiento y el caos en el corazón de las personas.",unq);
        espiritu3 = new Demonio("Fran", "Avaricia. Su rol es generar codicia obsesiva por el dinero y los bienes materiales.",unq);
        espiritu4 = new Demonio("Sabri", "Lujuria. Se encarga de corromper los deseos carnales y destruir relaciones.",unq);
        espiritu5 = new Demonio("Nico", "Gula. Fomenta el consumo excesivo, no solo de comida, sino de cualquier vicio.",unq);
        angel1 = new Angel("Gabriel", "Mensajero divino. Portador de buenas nuevas y protector de la esperanza.", santuario);
        angel2 = new Angel("Miguel", "Guerrero celestial. Líder de los ejércitos divinos contra las fuerzas del mal.", santuario);
        angel3 = new Angel("Rafael", "Sanador divino. Restaura cuerpos y almas con la luz celestial.", santuario);
    }

    @Test
    void alGuardarVariosEspiritusSePuedenRecuperarTodos() {
        ubicacionService.guardar(unq, poligonoUnq);
        espirituService.guardar(espiritu, coordenadaGenericaUnq);
        espirituService.guardar(espiritu2, coordenadaGenericaUnq);
        List<Espiritu> espiritusRecuperados = espirituService.recuperarTodos();
        assertTrue(espiritusRecuperados.contains(espiritu));
        assertTrue(espiritusRecuperados.contains(espiritu2));
    }

    @Test
    void alGuardarYEliminarUnEspirituNoSePuedeRecuperar() {
        ubicacionService.guardar(unq, poligonoUnq);
        espirituService.guardar(espiritu, coordenadaGenericaUnq);
        espirituService.eliminar(espiritu);
        assertThrows(EntidadNoEncontradaException.class, () -> espirituService.recuperar(espiritu.getId()));
    }

    @Test
    void alIntentarConectarUnEspirituLibreAUnMediumConDistintaUbicacionLanzaUnaExcepcion(){
        ubicacionService.guardar(unq, poligonoUnq);
        ubicacionService.guardar(unlp, poligonoUnlp);
        espirituService.guardar(espiritu2, coordenadaGenericaUnq);
        mediumService.guardar(medium1, coordenadaGenericaUnlp);
        assertThrows(EspirituConectadoException.class, () -> {
            espirituService.conectar(espiritu2.getId(), medium1.getId());
        });
    }

    @Test
    void alIntentarConectarUnEspirituNoLibreAUnMediumConIgualUbicacionLanzaUnaExcepcion(){
        ubicacionService.guardar(unq, poligonoUnq);
        espirituService.guardar(espiritu3, coordenadaGenericaUnq);
        mediumService.guardar(medium2, coordenadaGenericaUnq);
        mediumService.guardar(medium3, coordenadaGenericaUnq);
        espirituService.conectar(espiritu3.getId(), medium2.getId());
        assertThrows(EspirituConectadoException.class, () -> {
            espirituService.conectar(espiritu3.getId(), medium3.getId());
        });
    }

    @Test
    void alConectarUnEspirituLibreAUnMediumConIgualUbicacionAumentaElNivelDeConexion(){
        ubicacionService.guardar(unq, poligonoUnq);
        espirituService.guardar(espiritu4, coordenadaGenericaUnq);
        mediumService.guardar(medium2, coordenadaGenericaUnq);
        espirituService.conectar(espiritu4.getId(), medium2.getId());
        Espiritu espirituRecuperado = espirituService.recuperar(espiritu4.getId());
        assertEquals(2 , espirituRecuperado.getNivelDeConexion());
    }

    @Test
    void alConectarUnEspirituLibreAUnMediumConIgualUbicacionSeAgregaElEspirituALaListaDeEspiritusDelMedium(){
        ubicacionService.guardar(unq, poligonoUnq);
        espirituService.guardar(espiritu2, coordenadaGenericaUnq);
        mediumService.guardar(medium2, coordenadaGenericaUnq);
        Medium mediumConectado = espirituService.conectar(espiritu2.getId(), medium2.getId());
        assertEquals(1, mediumConectado.getEspiritus().size());
        assertTrue(mediumConectado.getEspiritus().stream().anyMatch(espiritu -> espiritu2.getId().equals(espiritu.getId())));
    }

    @Test
    void alConectarElEspirituDejaDeEstarLibre(){
        ubicacionService.guardar(unq, poligonoUnq);
        espirituService.guardar(espiritu5, coordenadaGenericaUnq);
        mediumService.guardar(medium2, coordenadaGenericaUnq);
        espirituService.conectar(espiritu5.getId(), medium2.getId());
        Espiritu espirituRecuperado = espirituService.recuperar(espiritu5.getId());
        assertFalse(espirituRecuperado.estaLibre());
    }

    @Test
    void alIntentarGuardarMasDeUnaVezAlMismoEspirituSeLevantaUnaExcepcion() {
        ubicacionService.guardar(unq, poligonoUnq);
        espirituService.guardar(espiritu, coordenadaGenericaUnq);
        assertThrows(EspirituDuplicadoException.class, () -> espirituService.guardar(espiritu, coordenadaGenericaUnq), "Ya está persistido el Espíritu dado.");
    }

    @Test
    void espiritusDemoniacosRetornaTodosLosEspiritusDemoniacosOrdenadosPorSuNivelDeConexion(){
        ubicacionService.guardar(unq, poligonoUnq);
        espirituService.guardar(espiritu2, coordenadaGenericaUnq);
        espirituService.guardar(espiritu3, coordenadaGenericaUnq);
        espirituService.guardar(espiritu4, coordenadaGenericaUnq);
        mediumService.guardar(medium2, coordenadaGenericaUnq);
        Medium mediumAConectar = espirituService.conectar(espiritu3.getId(), medium2.getId());
        mediumService.descansar(mediumAConectar.getId());
        espirituService.conectar(espiritu4.getId(), mediumAConectar.getId());
        mediumService.descansar(mediumAConectar.getId());

        List<Espiritu> espiritusDemoniacos = espirituService.espiritusDemoniacos(Direccion.DESCENDENTE, 1, 10);

        assertEquals(espiritu3, espiritusDemoniacos.getFirst());
        assertTrue(espiritusDemoniacos.contains(espiritu4));
        assertEquals(espiritu2, espiritusDemoniacos.getLast());
    }

    @Test
    void espiritusDemoniacosRetornaAlgunosEspiritusDemoniacosOrdenadosPorSuNivelDeConexionDeManeraPaginada(){
        ubicacionService.guardar(unq, poligonoUnq);
        espirituService.guardar(espiritu2, coordenadaGenericaUnq);
        espirituService.guardar(espiritu3, coordenadaGenericaUnq);
        espirituService.guardar(espiritu4, coordenadaGenericaUnq);
        mediumService.guardar(medium2, coordenadaGenericaUnq);
        Medium mediumAConectar = espirituService.conectar(espiritu3.getId(), medium2.getId());
        mediumService.descansar(mediumAConectar.getId());
        espirituService.conectar(espiritu4.getId(), mediumAConectar.getId());
        mediumService.descansar(mediumAConectar.getId());

        List<Espiritu> espiritusDemoniacosPag1 = espirituService.espiritusDemoniacos(Direccion.ASCENDENTE, 1, 2);
        List<Espiritu> espiritusDemoniacosPag2 = espirituService.espiritusDemoniacos(Direccion.ASCENDENTE, 2, 2);

        assertEquals(espiritu2, espiritusDemoniacosPag1.getFirst());
        assertEquals(espiritu4, espiritusDemoniacosPag1.getLast());
        assertFalse(espiritusDemoniacosPag1.contains(espiritu3));

        assertEquals(espiritu3, espiritusDemoniacosPag2.getFirst());
    }

    @Test
    void espiritusAngelicalesRetornaTodosLosEspiritusAngelicalesOrdenadosPorSuNivelDeConexion(){
        ubicacionService.guardar(santuario, poligonoUnq);
        espirituService.guardar(angel1, coordenadaGenericaUnq);
        espirituService.guardar(angel2, coordenadaGenericaUnq);
        espirituService.guardar(angel3, coordenadaGenericaUnq);
        mediumService.guardar(medium4, coordenadaGenericaUnq);
        Medium mediumAConectar = espirituService.conectar(angel2.getId(), medium4.getId());
        mediumService.descansar(mediumAConectar.getId());
        espirituService.conectar(angel3.getId(), mediumAConectar.getId());
        mediumService.descansar(mediumAConectar.getId());

        List<Espiritu> espiritusAngelicales = espirituService.espiritusAngelicales(Direccion.DESCENDENTE, 1, 10);

        assertEquals(angel2, espiritusAngelicales.getFirst());
        assertTrue(espiritusAngelicales.contains(angel3));
        assertEquals(angel1, espiritusAngelicales.getLast());
    }

    @Test
    void espiritusAngelicalesRetornaAlgunosEspiritusAngelicalesOrdenadosPorSuNivelDeConexionDeManeraPaginada(){
        ubicacionService.guardar(santuario, poligonoUnq);
        espirituService.guardar(angel1, coordenadaGenericaUnq);
        espirituService.guardar(angel2, coordenadaGenericaUnq);
        espirituService.guardar(angel3, coordenadaGenericaUnq);
        mediumService.guardar(medium4, coordenadaGenericaUnq);
        Medium mediumAConectar = espirituService.conectar(angel2.getId(), medium4.getId());
        mediumService.descansar(mediumAConectar.getId());
        espirituService.conectar(angel3.getId(), mediumAConectar.getId());
        mediumService.descansar(mediumAConectar.getId());

        List<Espiritu> espiritusAngelicalesPag1 = espirituService.espiritusAngelicales(Direccion.ASCENDENTE, 1, 2);
        List<Espiritu> espiritusAngelicalesPag2 = espirituService.espiritusAngelicales(Direccion.ASCENDENTE, 2, 2);

        assertEquals(angel1, espiritusAngelicalesPag1.getFirst());
        assertEquals(angel3, espiritusAngelicalesPag1.getLast());
        assertFalse(espiritusAngelicalesPag1.contains(angel2));

        assertEquals(angel2, espiritusAngelicalesPag2.getFirst());
    }

    @Test
    void alIntentarGuardarUnEspirituSinNombre_SeLevantaUnaExcepcion() {
        ubicacionService.guardar(unq, poligonoUnq);
        Espiritu espirituSinNombre = new Demonio(null, " ",unq);
        assertThrows(PersistenciaException.class, () -> espirituService.guardar(espirituSinNombre, coordenadaGenericaUnq), "No se puede guardar un Espíritu sin nombre...");
    }

    @Test
    void alActualizarElNivelDeConexionDeUnEspiritu_CambiaLaMisma() {
        ubicacionService.guardar(unq, poligonoUnq);
        espirituService.guardar(espiritu, coordenadaGenericaUnq);
        Espiritu recuperado = espirituService.recuperar(espiritu.getId());
        recuperado.setNivelDeConexion(50);
        Espiritu actualizado = espirituService.actualizar(recuperado);
        assertEquals(50, actualizado.getNivelDeConexion());
    }

    @Test
    void unEspirituLibrePuedeDominarAOtroEspirituLibreQueEsteEntre2Y5KilometrosDeDistancia() {
        Coordenada coordValida = new Coordenada(0, 0.03);
        ubicacionService.guardar(unq, poligonoUnq);
        espirituService.guardar(espiritu, coordenadaGenericaUnq);
        espirituService.guardar(espiritu2, coordValida);
        espirituService.dominar(espiritu.getId(), espiritu2.getId());
        Espiritu dominado = espirituService.recuperar(espiritu2.getId());
        assertTrue(dominado.estaDominado());
        assertTrue(dominado.estaDominadoPor(espiritu));
    }

    @Test
    void noSePuedeDominarUnEspirituConectadoAUnMedium() {
        Coordenada coordValida = new Coordenada(0, 0.03);
        ubicacionService.guardar(unq, poligonoUnq);
        espirituService.guardar(espiritu, coordenadaGenericaUnq);
        espirituService.guardar(espiritu2, coordValida);
        mediumService.guardar(medium2, coordenadaGenericaUnq);
        espirituService.conectar(espiritu2.getId(), medium2.getId());
        assertThrows(EspirituConectadoException.class, () ->
                espirituService.dominar(espiritu.getId(), espiritu2.getId()), "El espíritu no está libre...");
    }

    @Test
    void unEspirituNoPuedeDominarAlEspirituQueLoDomina() {
        Coordenada coordValida = new Coordenada(0, 0.03);
        ubicacionService.guardar(unq, poligonoUnq);
        espirituService.guardar(espiritu, coordenadaGenericaUnq);
        espirituService.guardar(espiritu2, coordValida);
        espirituService.dominar(espiritu.getId(), espiritu2.getId());
        assertThrows(EspirituDominadoException.class, () ->
                espirituService.dominar(espiritu2.getId(), espiritu.getId()), "No se puede generar una dominacion circular");
    }

    @Test
    void noSePuedeDominarUnEspirituYaDominado() {
        Coordenada coordValida = new Coordenada(0, 0.03);
        Coordenada coordValida2 = new Coordenada(0, 0.02);
        ubicacionService.guardar(unq, poligonoUnq);
        espirituService.guardar(espiritu, coordenadaGenericaUnq);
        espirituService.guardar(espiritu2, coordValida);
        espirituService.guardar(espiritu3, coordValida2);
        espirituService.dominar(espiritu.getId(), espiritu2.getId());
        assertThrows(EspirituDominadoException.class, () ->
                espirituService.dominar(espiritu3.getId(), espiritu2.getId()), "Un espiritu no puede dominar a otro espiritu ya dominado");
    }

    @Test
    void unEspirituPuedeDominarAOtroSiEstaEntreDosYCincoKilometros() {
        Coordenada coordValida = new Coordenada(0, 0.03);
        ubicacionService.guardar(unq, poligonoUnq);
        espirituService.guardar(espiritu, coordenadaGenericaUnq);
        espirituService.guardar(espiritu2, coordValida);
        espirituService.dominar(espiritu.getId(), espiritu2.getId());
        Espiritu dominado = espirituService.recuperar(espiritu2.getId());
        assertTrue(dominado.estaDominado());
        assertTrue(dominado.estaDominadoPor(espiritu));
    }

    @Test
    void noSePuedeDominarUnEspirituAMasDeCincoKilometros() {
        Espiritu espiritu6 = new Demonio("Pepe", "Antiguo Querubin. Busca fomentar la ignorancia, la blasfemia y empujar a los humanos a utilizar el intelecto para la destrucción.",unlp);
        ubicacionService.guardar(unq, poligonoUnq);
        ubicacionService.guardar(unlp, poligonoUnlp);
        espirituService.guardar(espiritu, coordenadaGenericaUnq);
        espirituService.guardar(espiritu6, coordenadaGenericaUnlp);
        assertThrows(DominacionInvalidaException.class, () ->
                espirituService.dominar(espiritu.getId(), espiritu6.getId()), "Los espíritus deben estar entre 2 y 5 kilómetros de distancia");
    }

    @Test
    void noSePuedeDominarUnEspirituAMenosDeDosKilometros() {
        Coordenada coordCercana = new Coordenada(0, 0.01);
        ubicacionService.guardar(unq, poligonoUnq);
        espirituService.guardar(espiritu, coordenadaGenericaUnq);
        espirituService.guardar(espiritu2, coordCercana);
        assertThrows(DominacionInvalidaException.class, () ->
                espirituService.dominar(espiritu.getId(), espiritu2.getId()), "Los espíritus deben estar entre 2 y 5 kilómetros de distancia");
    }

    @Test
    void noSePuedeConectarUnEspirituDominadoAUnMedium() {
        Coordenada coordDominado = new Coordenada(0, 0.04);
        ubicacionService.guardar(unq, poligonoUnq);
        espirituService.guardar(espiritu, coordenadaGenericaUnq);
        espirituService.guardar(espiritu2, coordDominado);
        mediumService.guardar(medium2, coordenadaGenericaUnq);
        espirituService.dominar(espiritu.getId(), espiritu2.getId());
        assertThrows(EspirituDominadoException.class, () ->
                espirituService.conectar(espiritu2.getId(), medium2.getId()),"No se puede conectar un espíritu dominado a un médium");
    }

    @AfterEach
    void cleanup() {
        cleaner.limpiarBases();
    }
}
