package ar.edu.unq.epersgeist;

import ar.edu.unq.epersgeist.modelo.*;
import ar.edu.unq.epersgeist.servicios.EspirituService;
import ar.edu.unq.epersgeist.servicios.EstadisticaService;
import ar.edu.unq.epersgeist.servicios.MediumService;
import ar.edu.unq.epersgeist.servicios.UbicacionService;
import ar.edu.unq.epersgeist.servicios.excepciones.SantuarioCorruptoException;
import ar.edu.unq.epersgeist.servicios.impl.DatabaseCleanupService;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;
import java.util.Map;

import org.bson.Document;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
public class SpringEstadisticaServiceTest {

    @Autowired
    private DatabaseCleanupService cleaner;
    @Autowired
    private EstadisticaService estadisticaService;
    @Autowired
    private UbicacionService ubicacionService;
    @Autowired
    private EspirituService espirituService;
    @Autowired
    private MediumService mediumService;
    @Autowired
    private MongoTemplate mongoTemplate;

    private DocumentTestFactory docFactory;
    private ReporteSantuarioMasCorrupto reporte;
    private Santuario santuario1;
    private Santuario santuario2;
    private Cementerio cementerio;
    private Medium medium1;
    private Medium medium2;
    private Demonio manu;
    private Demonio fran;
    private Demonio tomi;
    private Angel emi;
    private Angel valen;
    private Coordenada coordenadaGenericaSantuario1 = new Coordenada(0, 0);
    private Coordenada coordenadaGenericaCementerio = new Coordenada(0, 0.4);

    private List<Coordenada> poligonoSantuario1 = List.of(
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

    private Coordenada coordenadaCercanaACementerioDesdeSantuario1 = new Coordenada(0, 0.21);
    private Coordenada coordenadaCercanaASantuario1DesdeCementerio = new Coordenada(0, 0.2);

    private List<Coordenada> poligonoSantuario2 = List.of(
            new Coordenada(-0.61, -0.2),
            new Coordenada(-0.61, 0.61),
            new Coordenada( -0.21, 0.61),
            new Coordenada( -0.21, -0.2),
            new Coordenada(-0.61, -0.2)
    );

    @BeforeEach
    void crearModelo() {
        santuario1 = new Santuario("Santuario Unq", 100, "Era del Despertar. Erigido sobre el primer destello de luz que rasgó las tinieblas primordiales, conservando un calor eterno.");
        santuario2 = new Santuario("Santuario Uba", 80, "Era del Gran Eclipse. Fundado como un refugio místico donde los sabios antiguos lograron resguardar la gracia divina mientras el sol moría.");
        cementerio  = new Cementerio("Cementerio Unla", 50, "Era del Despertar. Una fosa abierta durante el primer éxodo de almas malditas que no encontraron el camino hacia el descanso final.");

        medium1 = new Medium("Uri", "Vidente. Posee una sensibilidad innata para percibir presencias del más allá.", 100, 50, cementerio);
        medium2 = new Medium("Nico", "Chamán. Actúa como puente entre el mundo terrenal y el plano astral.", 100, 50, cementerio);

        manu = new Demonio("Manu", "Envidia. Su rol es sembrar el resentimiento y el caos en el corazón de las personas.",cementerio);
        fran = new Demonio("Fran", "Avaricia. Su rol es generar codicia obsesiva por el dinero y los bienes materiales.",cementerio);
        tomi = new Demonio("Tomi", "Lujuria. Se encarga de corromper los deseos carnales y destruir relaciones.",cementerio);
        emi = new Angel("Emi", "Serafina. Arde de amor por lo divino y purifica todo su alrededor con su luz y fuego espiritual.", santuario1);
        valen = new Angel("Valen", "Querubin. guardián del conocimiento, la luz y las estrellas. Encargado de custodiar los santuarios.", santuario1);

        docFactory = new DocumentTestFactory();
    }

    @Test
    void noSePuedeGenerarElReporteSiNoHaySantuariosRegistrados() {
        assertThrows(SantuarioCorruptoException.class, () -> {
            estadisticaService.santuarioCorrupto();
        });
    }

    @Test
    void noSePuedeGenerarElReporteSiNoHaySantuariosCorruptos() {
        ubicacionService.guardar(santuario1, poligonoSantuario1);
        espirituService.guardar(emi, coordenadaGenericaSantuario1);
        espirituService.guardar(valen, coordenadaGenericaSantuario1);

        assertThrows(SantuarioCorruptoException.class, () -> {
            estadisticaService.santuarioCorrupto();
        });
    }

    @Test
    void santuarioCorruptoContabilizaCorrectamenteDemoniosLibres() {
        ubicacionService.guardar(cementerio, poligonoCementerio);
        ubicacionService.guardar(santuario1, poligonoSantuario1);
        ubicacionService.guardar(santuario2, poligonoSantuario2);
        mediumService.guardar(medium1, coordenadaGenericaCementerio);
        mediumService.guardar(medium2, coordenadaGenericaCementerio);
        espirituService.guardar(manu, coordenadaGenericaCementerio);
        espirituService.guardar(fran, coordenadaGenericaCementerio);
        espirituService.guardar(tomi, coordenadaGenericaCementerio);

        espirituService.conectar(fran.getId(), medium1.getId());
        espirituService.conectar(manu.getId(), medium1.getId());
        espirituService.conectar(tomi.getId(), medium2.getId());
        ubicacionService.conectar(cementerio.getId(), santuario1.getId(), 1L);

        mediumService.descansar(medium1.getId());
        mediumService.mover(medium1.getId(), coordenadaCercanaASantuario1DesdeCementerio.latitud(), coordenadaCercanaASantuario1DesdeCementerio.longitud());

        mediumService.mover(medium2.getId(), coordenadaCercanaASantuario1DesdeCementerio.latitud(), coordenadaCercanaASantuario1DesdeCementerio.longitud());

        ReporteSantuarioMasCorrupto reporte = estadisticaService.santuarioCorrupto();
        assertEquals(1, reporte.getTotalDemoniosLibres());
    }

    @Test
    void santuarioCorruptoDevuelveElMediumConMasDemonios() {
        ubicacionService.guardar(cementerio, poligonoCementerio);
        ubicacionService.guardar(santuario1, poligonoSantuario1);
        mediumService.guardar(medium1, coordenadaGenericaCementerio);
        mediumService.guardar(medium2, coordenadaGenericaCementerio);
        espirituService.guardar(manu, coordenadaGenericaCementerio);
        espirituService.guardar(fran, coordenadaGenericaCementerio);
        espirituService.guardar(tomi, coordenadaGenericaCementerio);

        espirituService.conectar(fran.getId(), medium1.getId());
        espirituService.conectar(manu.getId(), medium1.getId());
        espirituService.conectar(tomi.getId(), medium2.getId());
        ubicacionService.conectar(cementerio.getId(), santuario1.getId(), 1L);

        mediumService.descansar(medium1.getId());
        mediumService.mover(medium1.getId(), coordenadaCercanaASantuario1DesdeCementerio.latitud(), coordenadaCercanaASantuario1DesdeCementerio.longitud());

        mediumService.descansar(medium2.getId());
        mediumService.mover(medium2.getId(), coordenadaCercanaASantuario1DesdeCementerio.latitud(), coordenadaCercanaASantuario1DesdeCementerio.longitud());

        ReporteSantuarioMasCorrupto reporte = estadisticaService.santuarioCorrupto();
        assertEquals("Uri", reporte.getMediumConMasDemonios().getNombre());
    }

    @Test
    void santuarioCorruptoDevuelveNullSiNoHayMediumsEnElSantuario() {
        ubicacionService.guardar(cementerio, poligonoCementerio);
        ubicacionService.guardar(santuario1, poligonoSantuario1);
        espirituService.guardar(manu, coordenadaGenericaCementerio);
        espirituService.guardar(fran, coordenadaGenericaCementerio);
        mediumService.guardar(medium1, coordenadaGenericaCementerio);

        espirituService.conectar(fran.getId(), medium1.getId());
        espirituService.conectar(manu.getId(), medium1.getId());
        ubicacionService.conectar(cementerio.getId(), santuario1.getId(), 1L);
        ubicacionService.conectar(santuario1.getId(), cementerio.getId(), 1L);

        mediumService.mover(medium1.getId(), coordenadaCercanaASantuario1DesdeCementerio.latitud(), coordenadaCercanaASantuario1DesdeCementerio.longitud());

        mediumService.mover(medium1.getId(), coordenadaCercanaACementerioDesdeSantuario1.latitud(), coordenadaCercanaACementerioDesdeSantuario1.longitud());


        ReporteSantuarioMasCorrupto reporte = estadisticaService.santuarioCorrupto();
        assertNull(reporte.getMediumConMasDemonios());
    }

    @Test
    void santuarioCorruptoSinDemoniosLibres() {
        ubicacionService.guardar(cementerio, poligonoCementerio);
        ubicacionService.guardar(santuario2, poligonoSantuario2);
        mediumService.guardar(medium1, coordenadaGenericaCementerio);
        espirituService.guardar(manu, coordenadaGenericaCementerio);

        espirituService.conectar(manu.getId(), medium1.getId());
        ubicacionService.conectar(cementerio.getId(), santuario2.getId(), 1L);

        mediumService.descansar(medium1.getId());
        mediumService.mover(medium1.getId(), -0.211, 0.4);

        ReporteSantuarioMasCorrupto reporte = estadisticaService.santuarioCorrupto();
        assertEquals(0, reporte.getTotalDemoniosLibres());
    }

    @Test
    void santuarioCorruptoConIgualDiferenciaDeDemoniosSobreAngelesDevuelveElSantuarioDeMenorID() {
        ubicacionService.guardar(santuario1, poligonoSantuario1);
        ubicacionService.guardar(santuario2, poligonoSantuario2);
        ubicacionService.guardar(cementerio, poligonoCementerio);
        mediumService.guardar(medium1, coordenadaGenericaCementerio);
        mediumService.guardar(medium2, coordenadaGenericaCementerio);
        espirituService.guardar(valen, coordenadaGenericaSantuario1);
        espirituService.guardar(manu, coordenadaGenericaCementerio);
        espirituService.guardar(fran, coordenadaGenericaCementerio);
        espirituService.guardar(tomi, coordenadaGenericaCementerio);

        espirituService.conectar(manu.getId(), medium1.getId());
        espirituService.conectar(fran.getId(), medium1.getId());
        espirituService.conectar(tomi.getId(), medium2.getId());
        ubicacionService.conectar(cementerio.getId(), santuario1.getId(), 1L);
        ubicacionService.conectar(cementerio.getId(), santuario2.getId(), 1L);

        mediumService.mover(medium1.getId(), coordenadaCercanaASantuario1DesdeCementerio.latitud(), coordenadaCercanaASantuario1DesdeCementerio.longitud());
        mediumService.mover(medium2.getId(), -0.211, 0.4);

        ReporteSantuarioMasCorrupto reporte = estadisticaService.santuarioCorrupto();
        assertEquals("Santuario Unq", reporte.getNombreSantuario());
    }

    @Test
    void ubicacionesFriasDevuelveUbicacionesCuyaTemperaturaPromedioEsMenorA5(){
        Document docTemperatura1 = docFactory.crearDocTemp("Cementerio Oscuro", -3.2);
        Document docTemperatura2 = docFactory.crearDocTemp("Cementerio Oscuro", 1.0);

        Document docTemperatura3 = docFactory.crearDocTemp("Bosque Tenebroso", 10.0);
        Document docTemperatura4 = docFactory.crearDocTemp("Bosque Tenebroso", 20.0);

        Document docTemperatura5 = docFactory.crearDocTemp("Caverna del Demonio", 4.2);

        mongoTemplate.insert(List.of(docTemperatura1, docTemperatura2, docTemperatura3, docTemperatura4, docTemperatura5), "datos_sensores");

        List<String> ubicacionesFrias = estadisticaService.ubicacionesFrias();
        assertEquals(2, ubicacionesFrias.size());
        assertTrue(ubicacionesFrias.contains("Cementerio Oscuro"));
        assertTrue(ubicacionesFrias.contains("Caverna del Demonio"));
    }

    @Test
    void cuandoNoHayPromediosDeUbicacionesFriasRetornaUnaListaVacia(){
        Document docTemperatura1 = docFactory.crearDocTemp("Cementerio Oscuro", 15.0);
        Document docTemperatura2 = docFactory.crearDocTemp("Cementerio Oscuro", 3.0);

        Document docTemperatura3 = docFactory.crearDocTemp("Bosque Tenebroso", 10.0);
        Document docTemperatura4 = docFactory.crearDocTemp("Bosque Tenebroso", 20.0);

        Document docTemperatura5 = docFactory.crearDocTemp("Caverna del Demonio", 7.2);

        mongoTemplate.insert(List.of(docTemperatura1, docTemperatura2, docTemperatura3, docTemperatura4, docTemperatura5), "datos_sensores");

        List<String> ubicacionesFrias = estadisticaService.ubicacionesFrias();
        assertTrue(ubicacionesFrias.isEmpty());
    }

    @Test
    void ubicacionesConflictivasDevuelveUbicacionesConExorcismos() {
        Document docDesconocido = docFactory.crearDocDesconocido("Cripta Olvidada");
        Document docSonido = docFactory.crearDocSonido("Jardín Sagrado", 95.4);
        Document docSonido2 = docFactory.crearDocSonido("Jardín Sagrado", 1.4);
        Document docTemperatura = docFactory.crearDocTemp("Catedral Oscura", 15.0);
        Document docSonido3 = docFactory.crearDocSonido("Caverna Sangrienta", 40.4);
        Document docSonido4 = docFactory.crearDocSonido("Caverna Sangrienta", 83.4);

        mongoTemplate.insert(List.of(docDesconocido, docSonido, docSonido2, docSonido3, docSonido4, docTemperatura), "datos_sensores");

        List<String> ubicacionesConflictivas = estadisticaService.ubicacionesConflictivas();

        assertEquals(1, ubicacionesConflictivas.size());
        assertTrue(ubicacionesConflictivas.contains("Jardín Sagrado"));
    }

    @Test
    void normalizeProcesaDocumentoSonidoCorrectamente() {
        Document docSonido = docFactory.crearDocSonido("TEST_SONIDO", 97.4);
        mongoTemplate.insert(docSonido, "datos_sensores");

        estadisticaService.normalize();

        Document doc = mongoTemplate.getCollection("datos_normalizados").find(new Document("ubicacion", "TEST_SONIDO")).first();
        assertNotNull(doc);
        assertEquals("TEST_SONIDO", doc.getString("ubicacion"));
        assertEquals(Integer.valueOf(12), doc.getInteger("sensor_id"));
        assertEquals("sonido", doc.getString("medicion"));
        assertEquals("Exorcismo", doc.getString("evento"));
        Document resultadoSensor = doc.get("resultado_sensor", Document.class);
        assertNotNull(resultadoSensor);
        assertEquals(97.4, resultadoSensor.getDouble("valor"), 0.01);
        assertEquals("dB", resultadoSensor.getString("medida"));
    }

    @Test
    void normalizeProcesaDocumentoTemperaturaCorrectamente() {
        Document docTemperatura = docFactory.crearDocTemp("TEST_TEMPERATURA", -5.0);
        mongoTemplate.insert(docTemperatura, "datos_sensores");

        estadisticaService.normalize();

        Document doc = mongoTemplate.getCollection("datos_normalizados")
                .find(new Document("ubicacion", "TEST_TEMPERATURA")).first();
        assertNotNull(doc);
        assertEquals("TEST_TEMPERATURA", doc.getString("ubicacion"));
        assertEquals(Integer.valueOf(5), doc.getInteger("sensor_id"));
        assertEquals("temperatura", doc.getString("medicion"));
        assertEquals("Invocacion", doc.getString("evento"));
        Document resultadoSensor = doc.get("resultado_sensor", Document.class);
        assertNotNull(resultadoSensor);
        assertEquals(-5.0, resultadoSensor.getDouble("valor"), 0.01);
        assertEquals("°C", resultadoSensor.getString("medida"));
    }

    @Test
    void normalizeProcesaDocumentoPresionCorrectamente() {
        Document docPresion = docFactory.crearDocPresion("TEST_PRESION", 1010);
        mongoTemplate.insert(docPresion, "datos_sensores");

        estadisticaService.normalize();

        Document doc = mongoTemplate.getCollection("datos_normalizados").find(new Document("ubicacion", "TEST_PRESION")).first();
        assertNotNull(doc);
        assertEquals("TEST_PRESION", doc.getString("ubicacion"));
        assertEquals(Integer.valueOf(5), doc.getInteger("sensor_id"));
        assertEquals("presion", doc.getString("medicion"));
        assertEquals("Ubicacion detectada", doc.getString("evento"));
        Document resultadoSensor = doc.get("resultado_sensor", Document.class);
        assertNotNull(resultadoSensor);
        assertEquals(1010, resultadoSensor.getInteger("valor"));
        assertEquals("hPa", resultadoSensor.getString("medida"));
    }

    @Test
    void normalizeProcesaDocumentoDesconocidoCorrectamente() {
        Document docDesconocido = docFactory.crearDocDesconocido("TEST_DESCONOCIDO");
        mongoTemplate.insert(docDesconocido, "datos_sensores");

        estadisticaService.normalize();

        Document doc = mongoTemplate.getCollection("datos_normalizados").find(new Document("ubicacion", "TEST_DESCONOCIDO")).first();
        assertNotNull(doc);
        assertEquals("TEST_DESCONOCIDO", doc.getString("ubicacion"));
        assertNull(doc.get("sensor_id"));
        assertNull(doc.getString("medicion"));
        assertEquals("Desconocida", doc.getString("evento"));
        assertNull(doc.get("resultado_sensor"));
    }

    @Test
    void normalizeProcesaTodosLosTiposSimultaneamente() {
        Document docTemperatura = docFactory.crearDocTemp("TEST_ALL_TEMPERATURA", 25.0);
        Document docSonido = docFactory.crearDocSonido("TEST_ALL_SONIDO", 80.0);
        Document docPresion = docFactory.crearDocPresion("TEST_ALL_PRESION", 1020);
        Document docDesconocido = docFactory.crearDocDesconocido("TEST_ALL_DESCONOCIDO");
        mongoTemplate.insert(List.of(docTemperatura, docSonido, docPresion, docDesconocido), "datos_sensores");

        estadisticaService.normalize();

        assertEquals("sonido", mongoTemplate.getCollection("datos_normalizados").find(new Document("ubicacion", "TEST_ALL_SONIDO")).first().getString("medicion"));
        assertEquals("Exorcismo", mongoTemplate.getCollection("datos_normalizados").find(new Document("ubicacion", "TEST_ALL_SONIDO")).first().getString("evento"));
        assertEquals("temperatura", mongoTemplate.getCollection("datos_normalizados").find(new Document("ubicacion", "TEST_ALL_TEMPERATURA")).first().getString("medicion"));
        assertEquals("Invocacion", mongoTemplate.getCollection("datos_normalizados").find(new Document("ubicacion", "TEST_ALL_TEMPERATURA")).first().getString("evento"));
        assertEquals("presion", mongoTemplate.getCollection("datos_normalizados").find(new Document("ubicacion", "TEST_ALL_PRESION")).first().getString("medicion"));
        assertEquals("Ubicacion detectada", mongoTemplate.getCollection("datos_normalizados").find(new Document("ubicacion", "TEST_ALL_PRESION")).first().getString("evento"));
        assertNull(mongoTemplate.getCollection("datos_normalizados").find(new Document("ubicacion", "TEST_ALL_DESCONOCIDO")).first().getString("medicion"));
        assertEquals("Desconocida", mongoTemplate.getCollection("datos_normalizados").find(new Document("ubicacion", "TEST_ALL_DESCONOCIDO")).first().getString("evento"));
    }

    @Test
    void sucesosCuentaCorrectamenteExorcismos() {
        Document docExorcismo1 = docFactory.crearDocSonido("Ubicacion A", 90.0);
        Document docExorcismo2 = docFactory.crearDocSonido("Ubicacion B", 100.0);
        Document docNoExorcismo = docFactory.crearDocSonido("Ubicacion C", 50.0);
        mongoTemplate.insert(List.of(docExorcismo1, docExorcismo2, docNoExorcismo), "datos_sensores");

        Map<String, Integer> resultado = estadisticaService.sucesos();

        assertEquals(2, resultado.get("exorcismos"));
        assertEquals(0, resultado.get("invocaciones demoniacas"));
        assertEquals(0, resultado.get("sucesos desconocidos"));
    }

    @Test
    void sucesosCuentaCorrectamenteInvocacionesDemoniacas() {
        Document docInvoc1 = docFactory.crearDocTemp("Ubicacion A", -5.0);
        Document docInvoc2 = docFactory.crearDocTemp("Ubicacion B", -10.0);
        Document docNoInvoc = docFactory.crearDocTemp("Ubicacion C", 15.0);
        mongoTemplate.insert(List.of(docInvoc1, docInvoc2, docNoInvoc), "datos_sensores");

        Map<String, Integer> resultado = estadisticaService.sucesos();

        assertEquals(0, resultado.get("exorcismos"));
        assertEquals(2, resultado.get("invocaciones demoniacas"));
        assertEquals(0, resultado.get("sucesos desconocidos"));
    }

    @Test
    void sucesosCuentaCorrectamenteSucesosDesconocidos() {
        Document docDesc1 = docFactory.crearDocDesconocido("Ubicacion A");
        Document docDesc2 = docFactory.crearDocDesconocido("Ubicacion B");
        Document docNormal = docFactory.crearDocTemp("Ubicacion C", 5.0);
        mongoTemplate.insert(List.of(docDesc1, docDesc2, docNormal), "datos_sensores");

        Map<String, Integer> resultado = estadisticaService.sucesos();

        assertEquals(0, resultado.get("exorcismos"));
        assertEquals(0, resultado.get("invocaciones demoniacas"));
        assertEquals(2, resultado.get("sucesos desconocidos"));
    }

    @Test
    void sucesosNoIncluyeTipoOtroYTodosQuedanEnCero() {
        Document docOtro1 = docFactory.crearDocTemp("Ubicacion A", 10.0);
        Document docOtro2 = docFactory.crearDocPresion("Ubicacion B", 1010);
        mongoTemplate.insert(List.of(docOtro1, docOtro2), "datos_sensores");

        Map<String, Integer> resultado = estadisticaService.sucesos();

        assertEquals(0, resultado.get("exorcismos"));
        assertEquals(0, resultado.get("invocaciones demoniacas"));
        assertEquals(0, resultado.get("sucesos desconocidos"));
    }

    @Test
    void sucesosConTodosLosTiposSimultaneamente() {
        Document docExorcismo = docFactory.crearDocSonido("Ubicacion A", 95.0);
        Document docInvoc1 = docFactory.crearDocTemp("Ubicacion B", -3.0);
        Document docInvoc2 = docFactory.crearDocTemp("Ubicacion C", -7.0);
        Document docDesconocido = docFactory.crearDocDesconocido("Ubicacion D");
        Document docOtro1 = docFactory.crearDocSonido("Ubicacion E", 50.0);
        Document docOtro2 = docFactory.crearDocTemp("Ubicacion F", 25.0);
        mongoTemplate.insert(List.of(docExorcismo, docInvoc1, docInvoc2, docDesconocido, docOtro1, docOtro2), "datos_sensores");

        Map<String, Integer> resultado = estadisticaService.sucesos();

        assertEquals(3, resultado.size());
        assertEquals(1, resultado.get("exorcismos"));
        assertEquals(2, resultado.get("invocaciones demoniacas"));
        assertEquals(1, resultado.get("sucesos desconocidos"));
    }

    @Test
    void sucesosSinDatosDevuelveMapConCeros() {
        Map<String, Integer> resultado = estadisticaService.sucesos();

        assertEquals(3, resultado.size());
        assertEquals(0, resultado.get("exorcismos"));
        assertEquals(0, resultado.get("invocaciones demoniacas"));
        assertEquals(0, resultado.get("sucesos desconocidos"));
    }

    @AfterEach
    void cleanup() {
        cleaner.limpiarBases();
    }
}
