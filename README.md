# Dice for Invokations · Observatorio de Teyvat

Complemento gratuito y no oficial para Invocación de los Sabios en mesa, escrito en Kotlin y Jetpack Compose. La **1.0.0** es la primera versión estable. [Descargar APK firmado](https://github.com/theflanproject/dados-genshin-kotlin/releases/latest). Requiere Android 8.0 o posterior; se instala aparte de Dados Genshin 0.1.x y no migra automáticamente su Mano.

## Créditos y derechos

Este es un proyecto de fans gratuito e independiente. No es una aplicación oficial ni está afiliada, patrocinada o avalada por HoYoverse.

1. **HoYoverse y sus respectivos titulares:** Genshin Impact, Invocación de los Sabios, personajes, arte, iconos, símbolos, textos originales y marcas. Todos los derechos reservados.
2. **Ellie:** creadora del catálogo de cartas de fans en el que se inspira esta herramienta. Sus aportaciones se reconocen por separado de los recursos oficiales.

Consulta [COPYRIGHT.md](COPYRIGHT.md) para los créditos completos, incluida la tipografía. Estos avisos no conceden licencias sobre materiales de terceros.

Las versiones 0.1.x siguen disponibles como preliminares.

La interfaz sigue el idioma del dispositivo: español, inglés o portugués de Brasil (inglés como idioma predeterminado). También se traducen las guías de reacciones y tipos de carta, y las indicaciones del selector. Las imágenes de las cartas conservan el arte y el texto del catálogo físico en español; los nombres de las cartas aparecen en inglés cuando el catálogo aporta ese nombre y la interfaz está en inglés.

## Uso

- **Dados.** «+» añade un dado Omni. Tócalo para avanzar una cara o arrástralo entre Bolsa y Reserva. «Tirar» cambia los dados de la Bolsa. Un toque en «−» quita el último dado activo. Mantén «−» pulsado y suéltalo para vaciar las dos bandejas. Arrastra un dado al botón central para borrarlo. Las flechas trasladan todos los dados de un panel al otro. Las acciones de accesibilidad de cada dado permiten cambiarlo, moverlo o borrarlo.
- **Efectos.** Busca por el nombre en español o inglés y toca la carta cuyo efecto estás resolviendo. «Elegir» confirma una opción. «Añadir» confirma todas las cartas que el efecto entrega directamente. Mantén pulsada una opción para ver la carta completa antes de elegir.
- **Mano.** Toca una carta para verla completa en español. Usa dos dedos para ampliar y toca fuera o pulsa Atrás para cerrar. Mantén pulsada una carta para moverla. Si sueltas fuera de Descarte, vuelve a su hueco; al descartarla, se acomodan las demás.
- **Reacciones.** Toca el nombre para desplegar la regla completa. La lista cubre las reacciones elementales básicas.
- **Tipos de carta.** Consulta la guía desde el menú.
- **Rival.** Desde Menú → Rival → Configurar perfil puedes guardar un apodo opcional y elegir su color. Para jugar, usa dos dispositivos ya vinculados por Bluetooth. En uno elige «Crear partida» y en el otro «Unirse». Tras aceptar, Dados muestra el apodo y color del rival y sus conteos de Bolsa y Reserva. Los cambios de perfil guardados se reflejan durante la partida. Las compilaciones anteriores que ya incluyen Rival intercambian solo conteos y muestran «Rival».
- **Menú.** El botón abre el cajón. La aplicación no necesita conexión a Internet.

## Compilación local

Configura Android SDK 37 y el JDK, y ejecuta:

```sh
./gradlew :app:assembleRelease :app:assembleDebug :app:testDebugUnitTest
```

El catálogo de efectos y sus imágenes están en `app/src/main/assets/selector`. Para comprobar las referencias y decodificar los WebP, ejecuta `python3 tools/verify-selector.py` con Pillow instalado. La interfaz utiliza un subconjunto latino de HYWenHei-85W.

Gradle genera `app/build/outputs/apk/release/app-release-unsigned.apk`. La variante debug se firma con la clave de depuración y usa el paquete `com.flandemoras.diceforinvokations.profiletest`, separado de la versión estable y de la prueba anterior. La actualización requiere conservar el archivo de firma existente y subir el código de versión. La compilación de compatibilidad se genera en modo release y conserva las bibliotecas nativas comprimidas para su extracción durante la instalación.
