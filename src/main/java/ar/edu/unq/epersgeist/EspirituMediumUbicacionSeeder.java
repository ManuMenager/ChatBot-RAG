package ar.edu.unq.epersgeist;

import ar.edu.unq.epersgeist.modelo.*;
import ar.edu.unq.epersgeist.servicios.EspirituService;
import ar.edu.unq.epersgeist.servicios.MediumService;
import ar.edu.unq.epersgeist.servicios.UbicacionService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

@Component
@RequiredArgsConstructor
@Profile("!test")
@Order(1)
public class EspirituMediumUbicacionSeeder implements CommandLineRunner {

    private final UbicacionService ubicacionService;
    private final MediumService mediumService;
    private final EspirituService espirituService;
    private final Random random = new Random();

    private final List<String> nombresSantuarios = List.of(
            "Santuario de la Aurora", "Templo del Alba", "Catedral de Cristal", "Refugio de los Justos",
            "Altar de la Esperanza", "Cúpula de Plata", "Santuario del Sol Naciente",
            "Basílica de la Paz", "Monasterio del Viento Sagrado", "Capilla de la Redención"
    );

    private final List<String> nombresCementerios = List.of(
            "Cementerio del Lamento", "Cripta de las Sombras", "Panteón del Ocaso", "Jardín de los Caídos",
            "Mausoleo de Cenizas", "Necrópolis del Olvido", "Fosa de las Ánimas",
            "Valle del Silencio", "Catacumbas del Abismo", "Osario del Crepúsculo"
    );

    private final List<String> nombresAngeles = List.of(
            "Miguel", "Gabriel", "Rafael", "Uriel", "Cassiel", "Zadkiel", "Sachiel", "Jofiel", "Metatrón", "Raziel",
            "Chamuel", "Sandalfón", "Sariel", "Azrael", "Barachiel", "Jehudiel", "Sealtiel", "Ariel", "Haniel", "Jeremiel",
            "Camael", "Muriel", "Pahaliah", "Nanael", "Mebahel", "Hariel", "Hakamiah", "Caliel", "Leuviah", "Nelchael",
            "Yeiayel", "Melahel", "Haheuiah", "Nith-Haiah", "Haaiah", "Yerathel", "Seheiah", "Reiyel", "Omael", "Lecabel",
            "Vasariah", "Yehuiah", "Lehahiah", "Chavaquiah", "Menadel", "Aniel", "Haamiah", "Rehael", "Ieiazel", "Hahahel"
    );

    private final List<String> nombresDemonios = List.of(
            "Lucifer", "Belcebú", "Asmodeo", "Leviatán", "Mammon", "Belfegor", "Amón", "Astaroth", "Azazel", "Baphomet",
            "Lilith", "Abadón", "Belial", "Semyazza", "Behemoth", "Dagon", "Moloch", "Pazuzu", "Baal", "Paimon",
            "Zepar", "Sitri", "Byleth", "Eligos", "Zagan", "Ose", "Andras", "Flauros", "Andrealphus", "Kimaris",
            "Amdusias", "Decarabia", "Seere", "Dantalion", "Andromalius", "Agares", "Vassago", "Samigina", "Marbas", "Valefor",
            "Foras", "Asmoday", "Gaap", "Furfur", "Marchosias", "Stolas", "Phenex", "Halphas", "Malphas", "Raum"
    );

    private final List<String> nombresMediums = List.of(
            "Morgana", "Thaddeus", "Isolde", "Cornelius", "Selene", "Alaric", "Ravenna", "Maximilian", "Ophelia", "Dorian",
            "Lysandra", "Balthazar", "Seraphine", "Octavian", "Vesper", "Theron", "Calantha", "Lucian", "Wilhelmina", "Severin",
            "Adelais", "Mortimer", "Isadora", "Ambrose", "Nocturna", "Casimir", "Evangelina", "Roderick", "Cassia", "Ignatius",
            "Persephone", "Aldric", "Ravensworth", "Thessaly", "Vasilis", "Carmilla", "Orpheus", "Wynter", "Augustin", "Liliana",
            "Edmund", "Maeve", "Solomon", "Anneliese", "Cyrus", "Rosalind", "Demetrius", "Aurelia", "Algernon", "Vivienne"
    );

    private final List<String> descripcionesAngeles = List.of(
            "Serafina. Arde de amor por lo divino y purifica todo su alrededor con su luz.",
            "Querubin. Guardián del conocimiento y las estrellas, custodia los santuarios antiguos.",
            "Angel. Ejecutor de la voluntad divina. Su rol es guiar y proteger a los mediums.",
            "Arcangel. Líder de los ejércitos celestiales en la batalla contra el abismo.",
            "Serafina. Irradia una calidez celestial que sana las heridas del alma de los devotos.",
            "Querubin. Vigila los portales sagrados para evitar la entrada de entidades impuras.",
            "Angel. Mensajero de la paz, encargado de llevar consuelo a los corazones afligidos.",
            "Arcangel. Empuña la espada de luz para desterrar la oscuridad de los territorios malditos.",
            "Serafina. Canta alabanzas eternas que elevan la energía de los santuarios al máximo.",
            "Querubin. Observador de los astros, decodifica el destino escrito en el firmamento.",
            "Angel. Escudo invisible que protege a los inocentes de las influencias demoníacas.",
            "Arcangel. Comandante de las legiones de plata, estratega de la guerra espiritual.",
            "Serafina. Sus lágrimas de compasión purifican las aguas corruptas del mundo terrenal.",
            "Querubin. Custodio de los secretos antiguos y las profecías del fin de los tiempos.",
            "Angel. Guía a las almas perdidas hacia el descanso eterno en la luz.",
            "Arcangel. Imparte justicia divina con una balanza que pesa las acciones de los hombres.",
            "Serafina. Su presencia disipa las sombras y llena de esperanza los lugares desolados.",
            "Querubin. Protector de la inocencia, vela por los sueños de los justos.",
            "Angel. Fortalece la fe de los mediums en los momentos de mayor duda.",
            "Arcangel. Patrón de las tormentas celestiales, limpia los cielos de nubes tóxicas.",
            "Serafina. Tejedora de hilos de luz que conectan el plano terrenal con el astral.",
            "Querubin. Centinela incansable que nunca cierra los ojos ante el mal.",
            "Angel. Brinda inspiración y valor a quienes enfrentan miedos paralizantes.",
            "Arcangel. Rompe las cadenas espirituales que atan a las almas cautivas.",
            "Serafina. Su aura dorada transforma el dolor en una profunda serenidad.",
            "Querubin. Archivista de las buenas acciones de la humanidad a lo largo de los siglos.",
            "Angel. Portador de la antorcha sagrada que ilumina los caminos más oscuros.",
            "Arcangel. Defensor inquebrantable de la verdad frente a las mentiras del enemigo.",
            "Serafina. Armoniza las energías discordantes en los lugares de conflicto.",
            "Querubin. Descifra los enigmas divinos para guiar a los profetas.",
            "Angel. Consuela a los caídos y les da fuerzas para levantarse una vez más.",
            "Arcangel. Convoca relámpagos purificadores para limpiar los campos de batalla.",
            "Serafina. Susurra melodías celestiales que calman a las bestias salvajes.",
            "Querubin. Guardián de las reliquias sagradas ocultas en el mundo material.",
            "Angel. Abre caminos de oportunidad para aquellos que actúan con rectitud.",
            "Arcangel. Señor de los vientos sagrados que barren la podredumbre espiritual.",
            "Serafina. Enciende la chispa de la caridad en los corazones más fríos.",
            "Querubin. Observador silencioso que anota cada acto de genuino sacrificio.",
            "Angel. Restaura la vitalidad mermada de los mediums tras un exorcismo.",
            "Arcangel. Lidera la vanguardia luminosa en la hora más oscura de la noche.",
            "Serafina. Su abrazo disuelve la desesperanza y siembra la fe incondicional.",
            "Querubin. Protector de las bibliotecas místicas y los tomos de magia blanca.",
            "Angel. Revela la verdad oculta a quienes buscan con intenciones puras.",
            "Arcangel. Creador de escudos de maná que repelen los ataques de las sombras.",
            "Serafina. Fuente inagotable de gracia que florece la vida en tierras yermas.",
            "Querubin. Vigila el equilibrio entre la luz y la oscuridad desde lo alto.",
            "Angel. Compañero invisible en las pruebas más duras de la vida.",
            "Arcangel. Heraldo del juicio final, cuya trompeta anuncia la llegada de la luz.",
            "Serafina. Bendice los altares sagrados, recargándolos de energía prístina.",
            "Angel. Guardián final que asegura la paz en los recintos más puros de la tierra."
    );

    private final List<String> descripcionesDemonios = List.of(
            "Envidia. Su rol es sembrar el resentimiento y el caos en el corazón de las personas.",
            "Gula. Fomenta el consumo excesivo, no solo de comida, sino de cualquier vicio material.",
            "Avaricia. Genera codicia obsesiva por el dinero y destruye la generosidad.",
            "Lujuria. Se encarga de corromper los afectos genuinos convirtiéndolos en obsesiones carnales.",
            "Ira. Desata la furia incontrolable y provoca conflictos violentos sin razón.",
            "Soberbia. Ciega a los líderes con orgullo, llevándolos a la ruina y al aislamiento.",
            "Pereza. Drena la motivación vital, hundiendo a las personas en la apatía total.",
            "Mentira. Teje ilusiones y engaños que rompen la confianza entre los aliados.",
            "Traición. Incita a romper los juramentos más sagrados para obtener beneficio propio.",
            "Crueldad. Se deleita en el dolor ajeno y fomenta el sufrimiento gratuito.",
            "Odio. Alimenta rencores antiguos hasta que consumen el alma por completo.",
            "Rencor. Impide el perdón, manteniendo abiertas las heridas espirituales por años.",
            "Falsedad. Oculta la verdadera naturaleza de las cosas detrás de máscaras de virtud.",
            "Hipocresía. Corrompe a los justos haciéndoles predicar lo que no practican.",
            "Cobardía. Infunde un miedo paralizante en los momentos donde se requiere valor.",
            "Egoísmo. Aísla a los individuos convenciéndolos de que solo importan ellos mismos.",
            "Mezquindad. Seca la empatía, haciendo que se niegue ayuda incluso a los desesperados.",
            "Desesperación. Roba toda esperanza, convenciendo a sus víctimas de que no hay salida.",
            "Discordia. Planta semillas de duda para enfrentar a hermanos contra hermanos.",
            "Venganza. Convierte a las víctimas en verdugos, perpetuando el ciclo de dolor.",
            "Resentimiento. Amarga los corazones haciéndoles creer que el mundo les debe todo.",
            "Corrupción. Ensucia las instituciones justas mediante sobornos espirituales.",
            "Vanidad. Distrae a los poderosos con espejismos de su propia grandeza.",
            "Maldad. Actúa sin motivo aparente, causando desgracias solo por puro placer.",
            "Engaño. Tergiversa las profecías divinas para confundir a los videntes.",
            "Blasfemia. Profana los lugares sagrados y debilita la conexión con la luz.",
            "Injusticia. Inclina la balanza hacia los opresores y silencia a los inocentes.",
            "Apatía. Adormece la conciencia para que se tolere pasivamente el mal.",
            "Temor. Proyecta pesadillas en la mente de los mediums para quebrar su sanidad.",
            "Angustia. Oprime el pecho de sus víctimas con un peso emocional insoportable.",
            "Celos. Transforma el amor en una prisión de paranoia y sospecha constante.",
            "Arrogancia. Hace creer a los hechiceros que pueden dominar fuerzas que no comprenden.",
            "Tiranía. Inspira a los gobernantes a subyugar a los débiles con mano de hierro.",
            "Intolerancia. Cierra las mentes a la comprensión y fomenta la persecución.",
            "Necedad. Impide aprender de los errores, condenando a repetir tragedias pasadas.",
            "Cinismo. Destruye la inocencia mostrando solo el lado más oscuro del mundo.",
            "Liviandad. Hace que se tomen a la ligera los peligros reales del plano astral.",
            "Perversión. Retuerce las buenas intenciones hasta convertirlas en actos monstruosos.",
            "Herejía. Fomenta el desvío de la luz creando sectas de adoración al abismo.",
            "Hostilidad. Hace que cualquier acercamiento pacífico sea visto como un ataque.",
            "Deslealtad. Premia el abandono de los compañeros en el campo de batalla.",
            "Desprecio. Hace que las personas miren a los demás como simples herramientas.",
            "Frivolidad. Vacía de sentido las ceremonias espirituales, dejándolas sin poder.",
            "Ignorancia. Borra el conocimiento antiguo para mantener al mundo en la oscuridad.",
            "Pesimismo. Pinta el futuro de negro, saboteando cualquier intento de mejora.",
            "Amargura. Envenena el agua bendita y marchita las flores de los santuarios.",
            "Caos. Desestabiliza las líneas ley, causando desastres naturales impredecibles.",
            "Brutalidad. Inspira actos de violencia desmedida que dejan cicatrices imborrables.",
            "Frenesí. Acelera los pensamientos hasta provocar la locura en mentes frágiles.",
            "Locura. Desconecta el espíritu de la realidad, perdiéndolo en un laberinto mental."
    );

    private final List<String> descripcionesMediums = List.of(
            "Vidente. Posee una sensibilidad innata para percibir presencias del más allá.",
            "Sacerdotisa. Canaliza energías espirituales para comunicarse con los espíritus.",
            "Chamán. Actúa como puente entre el mundo terrenal y el plano astral.",
            "Exorcista. Entrena su voluntad para resistir la posesión de entidades hostiles.",
            "Nigromante. Domina las artes oscuras para dialogar con las almas de los muertos.",
            "Hechicera. Teje rituales ancestrales que abren grietas hacia el plano astral.",
            "Curandero. Utiliza su don para sanar las heridas que dejan los espíritus malignos.",
            "Espiritista. Convoca presencias en sesiones donde la línea entre mundos se difumina.",
            "Brujo. Lee el destino en las cenizas de antiguos rituales prohibidos.",
            "Adivina. Sus visiones le permiten anticipar la llegada de fuerzas sobrenaturales.",
            "Sanador. Restaura el equilibrio espiritual de quienes han sido tocados por la oscuridad.",
            "Médium errante. Recorre los caminos del mundo en busca de almas perdidas.",
            "Conjurador. Domina antiguos cánticos capaces de atraer o repeler espíritus.",
            "Pitonisa. Su trance le revela secretos que escapan a la comprensión mortal.",
            "Guardián astral. Protege su cuerpo físico mientras su mente vaga entre los planos.",
            "Invocador. Especialista en abrir portales temporales hacia el más allá.",
            "Clarividente. Ve más allá del velo que separa lo visible de lo invisible.",
            "Sensitivo. Percibe la energía residual que dejan los espíritus en cada lugar.",
            "Médium errático. Su don se manifiesta de forma impredecible, sin previo aviso.",
            "Vidente nocturna. Solo bajo la luna logra escuchar con claridad a los espíritus.",
            "Sacerdote del umbral. Custodia el límite entre el mundo de los vivos y los muertos.",
            "Encantador. Su voz tiene el poder de calmar o enfurecer a las entidades cercanas.",
            "Médium ancestral. Hereda su don de generaciones dedicadas al contacto espiritual.",
            "Trance-vidente. Entra en estados alterados para comunicarse con el más allá.",
            "Médium urbano. Encuentra espíritus inquietos entre las sombras de la ciudad.",
            "Pastor de almas. Guía espíritus desorientados hacia su descanso final.",
            "Médium errabundo. Vive entre santuarios y cementerios buscando respuestas.",
            "Lector de auras. Detecta la naturaleza de un espíritu antes de cruzar palabra con él.",
            "Médium consagrado. Ha jurado proteger los lugares sagrados de toda corrupción.",
            "Cazador de espíritus. Rastrea presencias peligrosas para neutralizar su influencia.",
            "Médium silencioso. Prefiere observar antes de intervenir en el plano espiritual.",
            "Vínculo viviente. Su cuerpo sirve de ancla para espíritus que buscan manifestarse.",
            "Médium errante del abismo. Se aventura en cementerios olvidados sin temor.",
            "Custodio espiritual. Vela por el equilibrio entre las fuerzas angelicales y demoníacas.",
            "Médium novicio. Recién descubre el alcance de su conexión con el más allá.",
            "Vidente del ocaso. Su percepción se agudiza en las horas de transición del día.",
            "Médium veterano. Años de experiencia le han enseñado a controlar su don.",
            "Susurrador de espíritus. Calma a las entidades más hostiles con palabras certeras.",
            "Médium itinerante. No tiene hogar fijo, solo el llamado de los espíritus a seguir.",
            "Receptor astral. Su mente capta frecuencias que otros mediums no logran percibir.",
            "Médium del crepúsculo. Trabaja en las horas donde el velo entre mundos se debilita.",
            "Domador de espíritus. Aprende a controlar entidades para que sirvan su voluntad.",
            "Médium melancólico. Atrae espíritus afligidos que buscan consuelo en su presencia.",
            "Portavoz del más allá. Transmite mensajes de espíritus a quienes los necesitan oír.",
            "Médium temerario. Se enfrenta a entidades poderosas sin medir las consecuencias.",
            "Tejedor de almas. Conecta espíritus fragmentados para devolverles su esencia.",
            "Médium contemplativo. Medita largas horas para fortalecer su vínculo astral.",
            "Centinela del velo. Vigila que ningún espíritu cruce sin ser detectado.",
            "Médium consumado. Domina tanto el contacto con ángeles como con demonios.",
            "Medium perezoso. Sin ganas de realizar conexiones con ningún espíritu"
    );

    private final List<String> descripcionesSantuarios = List.of(
            "Era del Despertar. Erigido sobre el primer destello de luz que rasgó las tinieblas primordiales, conservando un calor eterno.",
            "Era del Gran Eclipse. Fundado como un refugio místico donde los sabios antiguos lograron resguardar la gracia divina mientras el sol moría.",
            "Era del Pacto Sagrado. Nacido como un bastión inquebrantable para los perseguidos que juraron defender la luz en la hora más oscura.",
            "Era de las Cenizas. Su primera piedra fue colocada tras una profecía celestial que anunció el renacimiento de la fe sobre las ruinas del viejo mundo.",
            "Era del Gran Silencio. Un antiguo edicto de paz celestial cesó los conflictos en este perímetro, convirtiéndolo en un nexo de tregua espiritual.",
            "Era del Despertar. Bendecido por el primer Arcángel que pisó el plano terrenal, dejando un rastro de fuego solar imperecedero.",
            "Era de la Caída. Levantado en el epicentro de un milagro para contener las ondas de choque místicas tras el destierro de las huestes rebeldes.",
            "Era del Gran Eclipse. Sus muros de cristal puro se alzaron para canalizar la energía de los astros alineados y purificar las líneas ley.",
            "Era del Pacto Sagrado. Cimientos consagrados por el martirio de los primeros devotos, cuya fe inquebrantable transmutó el suelo en un faro de guía.",
            "Era de las Cenizas. Forjado en el apogeo de la comunión astral, donde la plata pura brotaba de la tierra para sellar el suelo santo."
    );

    private final List<String> descripcionesCementerios = List.of(
            "Era del Despertar. Una fosa abierta durante el primer éxodo de almas malditas que no encontraron el camino hacia el descanso final.",
            "Era del Gran Eclipse. El suelo quedó maldito cuando una traición ancestral sepultó la luz, dando origen a un pozo de sombras vivientes.",
            "Era de la Caída. Aquí cayeron los primeros heresiarcas; la tierra se abrió para tragárselos, dejando un rastro de lamento eterno.",
            "Era del Pacto Sagrado. Campo de batalla donde un juramento oscuro prohibió a los caídos cruzar el velo, encadenando sus almas a la tierra.",
            "Era de las Cenizas. Nacido de la quema masiva de tomos y reliquias prohibidas, cuyas cenizas corrompieron la pureza del subsuelo para siempre.",
            "Era del Gran Silencio. Fundado tras una purga espiritual masiva que enmudeció los rezos y dejó las lápidas como únicos testigos.",
            "Era de la Caída. Grieta espiritual donde las ánimas en pena se aglutinan, atraídas por la energía residual de antiguos sacrificios oscuros.",
            "Era del Gran Eclipse. Un valle maldito por el paso de un demonio mayor durante la noche eterna, cuyos cimientos secaron toda vida.",
            "Era de las Cenizas. Pasadizos cavados en la roca viva por cultos olvidados que buscaban desenterrar los secretos del inframundo.",
            "Era del Gran Silencio. El último rincón en ser tocado por la gracia divina antes de que la quietud de la muerte reclamara los sepulcros."
    );

    @Override
    public void run(String... args) {
        if (!ubicacionService.recuperarTodos().isEmpty()) {
            System.out.println("[Seeder] La base de datos ya contiene ubicaciones. Se omite el seeder.");
            return;
        }

        System.out.println("[Seeder] Iniciando la creación de 20 Ubicaciones, 100 Espíritus y 50 Mediums...");

        List<Ubicacion> ubicacionesCreadas = new ArrayList<>();
        Map<Ubicacion, List<String>> espiritusPorUbicacion = new HashMap<>();
        Map<Ubicacion, List<String>> mediumsPorUbicacion = new HashMap<>();

        int santuarioIndex = 0;
        int cementerioIndex = 0;

        // 1. CREACIÓN DE UBICACIONES
        for (int i = 0; i < 20; i++) {
            boolean esSantuario = i % 2 == 0;

            String nombre = esSantuario ? nombresSantuarios.get(santuarioIndex) : nombresCementerios.get(cementerioIndex);
            String descripcionUbicacion = esSantuario ? descripcionesSantuarios.get(santuarioIndex++) : descripcionesCementerios.get(cementerioIndex++);
            Integer energia = random.nextInt(101);

            Ubicacion ubicacion = esSantuario ? new Santuario(nombre, energia, descripcionUbicacion) : new Cementerio(nombre, energia, descripcionUbicacion);

            double baseLat = -50.0 + (i * 2);
            double baseLon = -60.0 + (i * 2);

            List<Coordenada> coordenadas = List.of(
                    new Coordenada(baseLat, baseLon),
                    new Coordenada(baseLat + 1, baseLon),
                    new Coordenada(baseLat + 1, baseLon + 1),
                    new Coordenada(baseLat, baseLon + 1),
                    new Coordenada(baseLat, baseLon)
            );

            ubicacionService.guardar(ubicacion, coordenadas);
            ubicacionesCreadas.add(ubicacion);
            espiritusPorUbicacion.put(ubicacion, new ArrayList<>());
            mediumsPorUbicacion.put(ubicacion, new ArrayList<>());
        }

        // Guardamos una referencia al Santuario más corrupto (el primero creado)
        Ubicacion santuarioCorrupto = ubicacionesCreadas.stream().filter(u -> u instanceof Santuario).findFirst().orElseThrow();

        // 2. CREACIÓN DE ESPÍRITUS
        int angelIndex = 0;
        int demonioIndex = 0;
        int demoniosEnSantuarioCorrupto = 0;

        // Buscamos un cementerio cualquiera para usar como "cuna" temporal de los demonios
        Ubicacion cementerioTemporal = ubicacionesCreadas.stream()
                .filter(u -> u instanceof Cementerio)
                .findFirst()
                .orElseThrow();

        for (int i = 0; i < 100; i++) {
            boolean esAngel = i % 2 == 0;

            String nombreEspiritu = esAngel ? nombresAngeles.get(angelIndex) : nombresDemonios.get(demonioIndex);
            String descripcion = esAngel ? descripcionesAngeles.get(angelIndex++) : descripcionesDemonios.get(demonioIndex++);

            Ubicacion ubicacionAsignada;
            boolean forzarCorrupcion = false;

            if (!esAngel && demoniosEnSantuarioCorrupto < 15) {
                // TRUCO: Lo instanciamos en un cementerio válido para pasar la validación del constructor
                ubicacionAsignada = cementerioTemporal;
                forzarCorrupcion = true;
                demoniosEnSantuarioCorrupto++;
            } else {
                // El resto de los espíritus sigue la lógica normal
                ubicacionAsignada = ubicacionesCreadas.stream()
                        .filter(u -> esAngel ? u instanceof Santuario : u instanceof Cementerio)
                        .skip(random.nextInt(10))
                        .findFirst()
                        .orElseThrow();
            }

            // Aquí pasamos la validación porque la ubicacionAsignada es válida para el tipo de espíritu
            Espiritu espiritu = esAngel ? new Angel(nombreEspiritu, descripcion, ubicacionAsignada) : new Demonio(nombreEspiritu, descripcion, ubicacionAsignada);

            // Si es parte de los demonios corruptores, le cambiamos la ubicación al Santuario DESPUÉS de crearlo
            if (forzarCorrupcion) {
                espiritu.setUbicacion(santuarioCorrupto);
                ubicacionAsignada = santuarioCorrupto; // Actualizamos la variable para guardar las coordenadas y conexiones correctas
            }

            int indexUbicacion = ubicacionesCreadas.indexOf(ubicacionAsignada);
            double baseLat = -50.0 + (indexUbicacion * 2);
            double baseLon = -60.0 + (indexUbicacion * 2);
            double latRandom = baseLat + 0.1 + (random.nextDouble() * 0.8);
            double lonRandom = baseLon + 0.1 + (random.nextDouble() * 0.8);

            espirituService.guardar(espiritu, new Coordenada(latRandom, lonRandom));
            espiritusPorUbicacion.get(ubicacionAsignada).add(nombreEspiritu);
        }

        // 3. CREACIÓN DE MEDIUMS
        for (int i = 0; i < nombresMediums.size(); i++) {
            String nombreMedium = nombresMediums.get(i);
            String descripcionMedium = descripcionesMediums.get(i);

            // REGLA: El médium con más demonios ("Morgana") y el médium con más espíritus ("Thaddeus")
            // se ubicarán en el santuario corrupto para poder conectarse válidamente respetando la regla de "misma ubicación".
            Ubicacion ubicacionAsignada = (i == 0 || i == 1) ? santuarioCorrupto : ubicacionesCreadas.get(random.nextInt(ubicacionesCreadas.size()));

            Integer manaMax = 50 + random.nextInt(151);
            Integer mana = random.nextInt(manaMax + 1);

            Medium medium = new Medium(nombreMedium, descripcionMedium, manaMax, mana, ubicacionAsignada);

            int indexUbicacion = ubicacionesCreadas.indexOf(ubicacionAsignada);
            double baseLat = -50.0 + (indexUbicacion * 2);
            double baseLon = -60.0 + (indexUbicacion * 2);
            double latRandom = baseLat + 0.1 + (random.nextDouble() * 0.8);
            double lonRandom = baseLon + 0.1 + (random.nextDouble() * 0.8);

            mediumService.guardar(medium, new Coordenada(latRandom, lonRandom));
            mediumsPorUbicacion.get(ubicacionAsignada).add(nombreMedium);
        }

        conectarUbicaciones(ubicacionesCreadas);

        // 4. CONEXIONES ESPECÍFICAS (Cumpliendo los requerimientos)
        configurarMediumsDestacados(santuarioCorrupto);

        // 5. CONEXIONES GENERALES (Para el resto de espíritus y médiums)
        conectarEspiritusConMediumsRestantes(espiritusPorUbicacion, mediumsPorUbicacion);
    }

    private void configurarMediumsDestacados(Ubicacion santuarioCorrupto) {
        System.out.println("[Seeder] Configurando Médiums destacados en el Santuario Corrupto...");

        // Conseguimos los IDs de Morgana (más demonios) y Thaddeus (más espíritus)
        Long morganaId = mediumService.recuperarPorNombre("Morgana").orElseThrow().getId();
        Long thaddeusId = mediumService.recuperarPorNombre("Thaddeus").orElseThrow().getId();

        // Buscamos los espíritus que instanciamos físicamente en ese santuario
        List<Espiritu> espiritusEnSantuario = espirituService.recuperarTodos().stream()
                .filter(e -> e.getUbicacion().getId().equals(santuarioCorrupto.getId()))
                .toList();

        List<Espiritu> demoniosEnSantuario = espiritusEnSantuario.stream().filter(e -> e instanceof Demonio).toList();
        List<Espiritu> angelesEnSantuario = espiritusEnSantuario.stream().filter(e -> e instanceof Angel).toList();

        // Morgana tendrá la mayor cantidad de demonios (le asignamos por ejemplo 8 demonios)
        int asignadosAMorgana = 0;
        for (Espiritu demonio : demoniosEnSantuario) {
            if (asignadosAMorgana >= 8) break;
            try {
                espirituService.conectar(demonio.getId(), morganaId);
                asignadosAMorgana++;
            } catch (Exception e) {
                System.out.println("[Seeder] Error conectando a Morgana: " + e.getMessage());
            }
        }

        // Thaddeus tendrá la mayor cantidad de espíritus en total (le asignamos el resto de demonios y varios ángeles)
        int asignadosAThaddeus = 0;
        // Le pasamos los demonios restantes del santuario
        for (int i = asignadosAMorgana; i < demoniosEnSantuario.size(); i++) {
            try {
                espirituService.conectar(demoniosEnSantuario.get(i).getId(), thaddeusId);
                asignadosAThaddeus++;
            } catch (Exception e) { System.out.println("Error: " + e.getMessage()); }
        }
        // Le sumamos ángeles para garantizar que sea el que más tiene en total (ej. 10 en total)
        for (Espiritu angel : angelesEnSantuario) {
            if (asignadosAThaddeus >= 12) break;
            try {
                espirituService.conectar(angel.getId(), thaddeusId);
                asignadosAThaddeus++;
            } catch (Exception e) { System.out.println("Error: " + e.getMessage()); }
        }

        System.out.println("[Seeder] Morgana conectada con " + asignadosAMorgana + " demonios.");
        System.out.println("[Seeder] Thaddeus conectado con " + asignadosAThaddeus + " espíritus en total.");
    }

    private void conectarEspiritusConMediumsRestantes(Map<Ubicacion, List<String>> espiritusPorUbicacion,
                                                      Map<Ubicacion, List<String>> mediumsPorUbicacion) {
        System.out.println("[Seeder] Conectando el resto de los espíritus con mediums...");
        int conexionesRealizadas = 0;

        for (Map.Entry<Ubicacion, List<String>> entry : mediumsPorUbicacion.entrySet()) {
            Ubicacion ubicacion = entry.getKey();
            List<String> mediumsEnUbicacion = entry.getValue();
            List<String> espiritusEnUbicacion = espiritusPorUbicacion.get(ubicacion);

            if (mediumsEnUbicacion.isEmpty() || espiritusEnUbicacion.isEmpty()) {
                continue;
            }

            for (String nombreMedium : mediumsEnUbicacion) {
                // Ignoramos a los destacados para mantener intacto su récord de máximos
                if (nombreMedium.equals("Morgana") || nombreMedium.equals("Thaddeus")) {
                    continue;
                }

                Long mediumId = mediumService.recuperarPorNombre(nombreMedium).orElseThrow().getId();

                // Forzamos un máximo controlado (ej: 1 espíritu) para que nunca superen a Morgana ni a Thaddeus
                String nombreEspiritu = espiritusEnUbicacion.get(random.nextInt(espiritusEnUbicacion.size()));
                Long espirituId = espirituService.recuperarPorNombre(nombreEspiritu).orElseThrow().getId();

                try {
                    espirituService.conectar(espirituId, mediumId);
                    conexionesRealizadas++;
                } catch (Exception e) { /**/ }
            }
        }
        System.out.println("[Seeder] Conexiones normales realizadas: " + conexionesRealizadas);
    }

    /**
     * Conecta las ubicaciones formando un anillo (garantiza que el grafo sea navegable
     * de punta a punta) y agrega algunas conexiones extra al azar como atajos.
     */
    private void conectarUbicaciones(List<Ubicacion> ubicacionesCreadas) {
        System.out.println("[Seeder] Conectando ubicaciones...");

        // Recuperamos las entidades ya persistidas para asegurarnos de tener el ID real.
        List<Ubicacion> ubicacionesConId = ubicacionesCreadas.stream()
                .map(u -> ubicacionService.recuperarPorNombre(u.getNombre()).orElseThrow())
                .toList();

        int conexionesAnillo = 0;
        for (int i = 0; i < ubicacionesConId.size(); i++) {
            Ubicacion origen = ubicacionesConId.get(i);
            Ubicacion destino = ubicacionesConId.get((i + 1) % ubicacionesConId.size());
            Long costo = (long) (1 + random.nextInt(20));

            try {
                ubicacionService.conectar(origen.getId(), destino.getId(), costo);
                conexionesAnillo++;
            } catch (Exception e) {
                System.out.println("[Seeder] No se pudo conectar " + origen.getNombre() + " -> " + destino.getNombre() + ": " + e.getMessage());
            }
        }

        int conexionesExtra = 0;
        int intentosExtra = 8;
        for (int i = 0; i < intentosExtra; i++) {
            Ubicacion origen = ubicacionesConId.get(random.nextInt(ubicacionesConId.size()));
            Ubicacion destino = ubicacionesConId.get(random.nextInt(ubicacionesConId.size()));

            if (origen.getId().equals(destino.getId())) {
                continue;
            }

            Long costo = (long) (1 + random.nextInt(30));

            try {
                ubicacionService.conectar(origen.getId(), destino.getId(), costo);
                conexionesExtra++;
            } catch (Exception e) {
                System.out.println("[Seeder] No se pudo conectar " + origen.getNombre() + " -> " + destino.getNombre() + ": " + e.getMessage());
            }
        }

        System.out.println("[Seeder] Ubicaciones conectadas: " + conexionesAnillo + " en anillo + " + conexionesExtra + " extra.");
    }
}