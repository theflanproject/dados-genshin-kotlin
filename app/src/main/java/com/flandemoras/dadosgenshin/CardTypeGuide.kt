package com.flandemoras.dadosgenshin

internal data class GuideTopic(val title: String, val rule: String, val example: String? = null)

internal data class CardGuideSection(
    val id: String, val title: String, val summary: String, val topics: List<GuideTopic>
)

internal data class GuideSource(val title: String, val url: String)

internal val cardGuide = listOf(
    CardGuideSection("reading", "Cómo leer una carta", "Identifica el tipo, el momento y la procedencia.", listOf(
        GuideTopic("Tipo y zona", "Identifica qué es la carta y a qué zona va al resolverse."),
        GuideTopic("Momento", "Comprueba cuándo se juega o qué condición dispara su efecto. «Acción de combate» indica que al resolver cedes el turno. Es una regla de turno."),
        GuideTopic("Procedencia", "Distingue si venía en el mazo inicial o si un efecto la creó durante la partida. En ambos casos conserva su tipo, como evento, apoyo o equipamiento. El texto específico de la carta prevalece.")
    )),
    CardGuideSection("character", "Personaje", "Empieza en mesa y usa las habilidades de su ficha.", listOf(
        GuideTopic("En mesa", "Tus tres personajes empiezan en mesa, separados de las treinta cartas de acción. Uno está en combate y los otros en reserva. Pierdes si te quedas sin personajes."),
        GuideTopic("Vida, Energía y habilidades", "La Vida mide cuánto daño soporta el personaje. La Energía se usa para la Definitiva si su ficha la exige. Ataque Normal, Habilidad Elemental y Habilidad Definitiva son habilidades de la ficha. Paga los dados y la Energía que indique cada habilidad. Las pasivas se disparan al cumplir su propia condición."),
        GuideTopic("Recursos especiales y etiquetas", "El tipo de arma, el elemento y las afiliaciones sirven para equipamiento, requisitos y efectos.",
            "*Astucia Serpentina* es un recurso de Skirk con reglas propias, separado de la Energía.")
    )),
    CardGuideSection("action", "Cartas de acción", "Se juegan desde la mano durante tu turno.", listOf(
        GuideTopic("Mazo y condiciones", "El mazo tiene 30 cartas de acción elegibles. El límite general es dos copias de cada carta, con excepciones. En tu turno, paga el coste indicado y cumple los requisitos de condición y objetivo antes de resolver."),
        GuideTopic("Dados y costes", "Un coste elemental pide el elemento indicado u Omni. Para dados del mismo elemento, elige un único elemento y usa Omni para suplirlo. Los dados indefinidos se pueden mezclar. Distingue entre coste original impreso y coste actual modificado según lo que diga el efecto.",
            "Dos dados del mismo elemento se pueden pagar con dos Pyro o con un Pyro y un Omni."),
        GuideTopic("Acción rápida y de combate", "Jugar una carta suele ser una acción rápida: conservas el turno y no se abre una ventana para reaccionar durante el turno del rival. Usar una habilidad o cambiar voluntariamente de personaje suele ser una acción de combate. Algunas cartas o efectos alteran esas reglas. Con una carta marcada «Acción de combate», resuelve su texto y cede el turno. Si el rival ya terminó la ronda, sigues siendo la única persona que puede actuar.",
            "Una carta de coste 0 sigue siendo acción de combate si el texto así lo indica."),
        GuideTopic("Sintonizar", "Descarta una carta para convertir un dado elegible al elemento de tu personaje en combate. El descarte para sintonizar no activa el efecto de jugar la carta.")
    )),
    CardGuideSection("equipment", "Equipamiento", "Permanece asociado al personaje que lo equipa.", listOf(
        GuideTopic("Colocación", "El equipo queda asociado al objetivo aunque cambie el personaje en combate. Comprueba el objetivo y el límite indicados."),
        GuideTopic("Arma", "Equipa una compatible con el tipo de arma del personaje: espada ligera, mandoble, lanza, arco o catalizador. Cada personaje admite un arma. La nueva sustituye a la anterior."),
        GuideTopic("Artefacto", "Cada personaje admite un artefacto. El nuevo sustituye al anterior. Según su texto puede proteger, mejorar daño, dar recursos o modificar costes."),
        GuideTopic("Talento", "Para incluirlo en el mazo necesitas al personaje indicado. Algunos talentos ejecutan una habilidad al equiparlos y son acción de combate. Otros se equipan y conservas el turno. Lee el requisito, como tener al personaje en combate, y el efecto persistente. Si el talento es un evento, se resuelve como evento y no se equipa."),
        GuideTopic("Técnica especial", "Ocupa su propio espacio, con un máximo de una por personaje, y concede una habilidad adicional. Equipar la carta y ejecutar la técnica son acciones distintas. Paga el coste propio de la habilidad cuando la ejecutes, cuenta sus usos y trátala como acción de combate salvo texto en contrario.",
            "Un personaje puede conservar su arma al equipar una técnica especial.")
    )),
    CardGuideSection("support", "Apoyo", "Se coloca en su propia zona, con cuatro espacios normalmente.", listOf(
        GuideTopic("Zona y duración", "Colócalo en tu zona de apoyo, separada de personajes e invocaciones. Puede activarse al entrar, en una fase o al cumplir una condición. Sigue sus usos, rondas o regla impresa. Si los cuatro espacios están ocupados, retira un apoyo propio para colocar el nuevo."),
        GuideTopic("Ubicación", "Representa un efecto asociado a un lugar. Zona de aventura es una etiqueta de ciertas ubicaciones que se colocan en la misma zona de apoyo.", "*Vanarana* conserva dados según su texto."),
        GuideTopic("Acompañante", "Un personaje o NPC ayuda desde la zona de apoyo y no recibe turnos de personaje.", "*Liben* cambia dados sobrantes por recursos."),
        GuideTopic("Objeto", "Es una herramienta que se coloca en la zona de apoyo.", "*Transmutador paramétrico* acumula progreso."),
        GuideTopic("Transmutación elemental", "Es un apoyo de reacción con requisitos elementales y efecto propio. Su bendición resultante puede ser otro apoyo y queda fuera del mazo inicial si se obtiene por efecto.",
            "*Bendición de la Superconducción* condiciona los dados de la tirada. Al activar esa reacción se descarta para elegir una de sus dos bendiciones. Sigue el texto para el momento y el destino.")
    )),
    CardGuideSection("event", "Evento", "Resuelve su efecto y deja la mano.", listOf(
        GuideTopic("Resolución", "Juega el evento desde la mano y descártalo al terminar, salvo que indique otro destino. Si crea un estado o una invocación, lo que permanece es ese resultado."),
        GuideTopic("Sin subtipo", "Puede crear dados, robar, ajustar costes o aplicar un estado.",
            "*Entrenamiento de armas recíproco* cuesta 0, aplica *Distorsión heptafásica* y conserva el turno. Si su disparador lo descarta mientras sigue en mano, eso no equivale a jugarlo."),
        GuideTopic("Carta de evento / Acción de combate", "El evento conserva su tipo y cede el turno al resolverse.",
            "*Fisura del vacío* cuesta 0 y requiere una carta de coste actual exactamente 3. El juego descarta al azar una elegible y Skirk gana 2 puntos de *Astucia Serpentina*. Al jugarla cedes el turno. *Caos: Exterminio* es la Definitiva temporal de Skirk mientras esté bajo *Distorsión heptafásica*. Se usa desde la ficha de personaje, sin sacar una carta adicional."),
        GuideTopic("Comida", "Aplica el efecto a los objetivos válidos. Un personaje afectado queda saciado esa ronda y no recibe otros efectos de comida salvo excepción expresa. Si un alimento se activa al entrar en mano, sigue su texto: el disparador resuelve el efecto sin jugarlo manualmente ni colocarlo como apoyo."),
        GuideTopic("Consonancia elemental", "Normalmente exige dos personajes del elemento indicado para incluir la carta en el mazo. El requisito comprueba el mazo. Las reacciones comprueban los elementos aplicados."),
        GuideTopic("Técnica secreta", "También llamada «Leyenda arcana» en el catálogo (Arcane Legend). Puedes incluir una copia de cada técnica secreta distinta. Si llevas alguna, la mano inicial incluye una de ellas. Cada jugador puede jugar solo una durante toda la partida. La técnica especial, en cambio, es un equipamiento que concede una habilidad."),
        GuideTopic("Talento y etiquetas", "Un evento de talento se resuelve como evento. Las etiquetas de colección o afiliación sirven para elegibilidad y efectos.",
            "La etiqueta Simulanka no cambia por sí sola cómo se resuelve un evento.")
    )),
    CardGuideSection("board-effects", "Invocaciones y estados", "Llegan a la mesa por un efecto que los crea.", listOf(
        GuideTopic("Invocación", "Las invocaciones quedan fuera de las treinta cartas de acción y no se juegan desde la mano como eventos. Aparecen en su zona al resolver el efecto que las crea, con un límite normal de cuatro por lado. Muchas actúan en fase final. Otras tienen sus propios disparadores. Marca sus usos o duración y retíralas cuando corresponda. Su texto decide si se renuevan, acumulan o cambian de objetivo."),
        GuideTopic("Estado de personaje y de combate", "El estado de personaje sigue unido a su personaje al cambiar. El estado de combate pertenece al equipo y se aplica al objetivo indicado, que puede ser el personaje que esté en combate en ese momento."),
        GuideTopic("Usos, rondas y contadores", "Los usos bajan al dispararse el efecto. Las rondas bajan al avanzar la partida. «Una vez por ronda» es un límite que se reinicia.",
            "Representa escudos, infusiones, marcas o estados de reacciones con contadores cuando no necesites una carta.")
    )),
    CardGuideSection("table", "Mesa", "Adaptación de Ellie y del catálogo físico para jugar en mesa.", listOf(
        GuideTopic("Extra Deck", "Es una reserva física fuera de las 30 cartas. Coloca las cartas adicionales donde diga su efecto: mano, juego, mazo, apoyo o invocación. El robo de turno se hace del mazo. Las comidas comunes quedan en su propio conjunto fuera del Extra Deck."),
        GuideTopic("Marcadores y Reacciones", "Si otra carta ya explica el efecto, usa un marcador. Consulta Reacciones para el efecto de cada reacción."),
        GuideTopic("Selector de efectos y Mano", "Para efectos que crean cartas al azar sin nombrarlas, usa el Selector de efectos cuando tenga la regla correspondiente. La Mano registra solo lo que el selector añade a la mano. Si el efecto envía el resultado a otra zona, colócalo allí."),
        GuideTopic("Edición y disparadores", "La ficha impresa de la edición usada prevalece. El catálogo de mesa puede adaptar disparadores respecto al cliente digital. «Al robarla», «al entrar en tu mano» y «al descartarla» describen cuándo ocurre un efecto. Un disparador que se cumple en mano o al descartar no equivale a jugar la carta.")
    ))
)

internal val cardGuideSources = listOf(
    GuideSource("Reglas generales · HoYoverse", "https://genshin.hoyoverse.com/es/news/detail/26027"),
    GuideSource("Reglas avanzadas · HoYoverse", "https://genshin.hoyoverse.com/m/en/news/detail/26076"),
    GuideSource("Técnica secreta · HoYoverse", "https://www.hoyolab.com/article/19815297"),
    GuideSource("Catálogo 7.2 · HoYoverse", "https://genshin.hoyoverse.com/es/news/detail/167187"),
    GuideSource("Caso Skirk · Implementación comunitaria",
        "https://github.com/piovium/genius-invokation/blob/main/packages/data/src/characters/cryo/skirk.gts")
)
