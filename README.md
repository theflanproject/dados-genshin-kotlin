# Dados Genshin · Observatorio de Teyvat

Aplicación privada para Android escrita en Kotlin y Jetpack Compose. Esta revisión minimalista parte de la etiqueta `v0.1.1`. La versión `0.1.5` conserva el identificador `com.flandemoras.geniusdice.kotlinpreview`, requiere Android 8.0 o posterior y usa `versionCode = 6`.

## Créditos y derechos

Este es un proyecto de fans gratuito e independiente. No es una aplicación oficial ni está afiliada, patrocinada o avalada por HoYoverse.

1. **HoYoverse y sus respectivos titulares:** Genshin Impact, Invocación de los Sabios, personajes, arte, iconos, símbolos, textos originales y marcas. Todos los derechos reservados.
2. **Ellie:** creadora del catálogo de cartas de fans en el que se inspira esta herramienta. Sus aportaciones se reconocen por separado de los recursos oficiales.

Consulta [COPYRIGHT.md](COPYRIGHT.md) para los créditos completos, incluida la tipografía. Estos avisos no conceden licencias sobre materiales de terceros.

La 1.0.0 está prevista como la primera versión estable. Las versiones 0.1.x son preliminares.

## Uso

- **Dados.** «+» añade un dado Omni. Tócalo para avanzar una cara o arrástralo entre Bolsa y Reserva. «Tirar» cambia los dados de la Bolsa. Un toque en «−» quita el último dado activo. Mantén «−» pulsado y suéltalo para vaciar las dos bandejas. Arrastra un dado al botón central para borrarlo. Las flechas trasladan todos los dados de un panel al otro. Las acciones de accesibilidad de cada dado permiten cambiarlo, moverlo o borrarlo.
- **Efectos.** Busca por el nombre en español o inglés y toca la carta cuyo efecto estás resolviendo. «Elegir» confirma una opción. «Añadir» confirma todas las cartas que el efecto entrega directamente. Mantén pulsada una opción para ver la carta completa antes de elegir.
- **Mano.** Toca una carta para verla completa en español. Usa dos dedos para ampliar y toca fuera o pulsa Atrás para cerrar. Mantén pulsada una carta y arrástrala a Descarte cuando la uses.
- **Reacciones.** Toca el nombre para desplegar la regla completa. La lista cubre las reacciones elementales básicas.
- **Menú.** El botón abre el cajón. Las secciones y las cartas funcionan sin conexión.

## Compilación local

Configura Android SDK 35 y el JDK, y ejecuta:

```sh
./gradlew :app:assembleRelease :app:testDebugUnitTest
```

El catálogo de efectos y sus imágenes están en `app/src/main/assets/selector`. Para comprobar las referencias y decodificar los WebP, ejecuta `python3 tools/verify-selector.py` con Pillow instalado. La interfaz utiliza un subconjunto latino de HYWenHei-85W.

Gradle genera `app/build/outputs/apk/release/app-release-unsigned.apk`. La revisión local se firma con el certificado de la versión de prueba anterior. La actualización requiere conservar el archivo de firma existente y subir el código de versión. La compilación de compatibilidad se genera en modo release y conserva las bibliotecas nativas comprimidas para su extracción durante la instalación.
