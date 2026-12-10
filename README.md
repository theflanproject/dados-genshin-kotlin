# Dados Genshin para Android

Proyecto nativo en Kotlin y Jetpack Compose. La variante de prueba se instala como **Dados Genshin · Prueba**, con el identificador `com.flandemoras.geniusdice.kotlinpreview`. La versión 0.1.1 usa `versionCode = 2` y requiere Android 8.0 o posterior.

## Uso

- **Dados.** «+» añade un dado Omni. Tócalo para avanzar una cara o arrástralo entre la tirada y la reserva. El botón triangular tira los dados activos. Un toque en «−» quita el último dado activo. Mantén «−» pulsado y suelta para vaciar ambas zonas. Si sostienes un dado, aparece una X en el botón triangular. Soltar el dado sobre ese botón lo borra, incluso si el arrastre fue rápido.
- **Hora de la cosecha.** Sortea tres comidas diferentes y elige una. «Ver carta» abre la carta local en español. El sorteo toma 3 de las 25 entradas del grupo «Comida de mazo» mediante un barajado uniforme. El Brebaje fantástico como carta de mazo forma parte del inventario. Sus resultados y las comidas generadas quedan fuera del sorteo.
- **Reacciones.** Consulta las reacciones elementales básicas de la guía de mesa en español.
- El botón **Menú** abre el cajón de navegación. Las tres pantallas funcionan sin conexión.

## Código y compilación

`Game.kt` contiene la lógica del tablero y el sorteo. `DiceScreen.kt` implementa la pantalla y los gestos. `DiceAudio.kt` reproduce los WAV originales. `LocalData.kt` contiene la referencia de reacciones y el lector del inventario. El arte y el audio están en `app/src/main/res`, y el catálogo con sus cartas está en `app/src/main/assets`.

Abre esta carpeta en Android Studio con el SDK de Android 35. Desde la terminal, con el JDK y el SDK configurados:

```sh
./gradlew :app:assembleDebug :app:testDebugUnitTest
```

Gradle genera `app/build/outputs/apk/debug/app-debug.apk`. La APK entregada se firma por separado con el certificado de prueba de este proyecto. Para generar una actualización compatible en la ThinkPad, sube `versionCode`, compila y ejecuta `bash work/sign-preview.sh` desde la carpeta de trabajo de Codex. Hay que conservar los archivos privados de `work/signing` para mantener el mismo certificado. El proyecto y la APK entregada excluyen la clave y su contraseña.

## Distribución

Esta compilación usa los recursos locales para la prueba personal. Está pendiente verificar que se puedan redistribuir las ilustraciones de las cartas, además de cualquier arte o audio de terceros utilizado en el tablero. La descarga pública en GitHub Releases y su verificación con Obtainium dependen de contar con recursos autorizados para ese uso. [Políticas de contenido de fans de HoYoverse](https://support.hoyoverse.com/hc/en-us/articles/51005649400729-What-are-the-guidelines-for-creating-and-selling-fan-made-content)

## Verificación en la ThinkPad

- **Pruebas unitarias.** Gradle ejecutó 3 pruebas sin errores. Cubren las ocho caras posibles, la integridad de la reserva al tirar, añadir y quitar dados, el cambio de cara, los movimientos entre zonas y 200 sorteos de tres comidas distintas del catálogo local.
- **Gestos Android.** Instalé la APK firmada en el emulador aislado Medium Phone con API 37 y la abrí por su actividad de lanzador. Con eventos táctiles de Android comprobé añadir, tocar para cambiar de cara, arrastrar en ambos sentidos, tirar con dados reservados, quitar un dado activo, mostrar la X al sostener un dado, arrastrarlo a la X y mantener pulsado «−» para vaciar ambas zonas.
- **Sin conexión.** En modo avión comprobé el cajón por botón, tres resultados distintos, la confirmación de la elección, la apertura de una carta en español y la pantalla de reacciones básicas.
- **Alcance.** La comparación con el original se basó en los eventos GML y los recursos del proyecto indicado. Quedan pendientes la comparación directa de gestos con una compilación Android del original, la prueba en un dispositivo físico y la comprobación auditiva de los WAV. El proyecto GameMaker y la app de producción se conservaron.
- **Firma de la APK.** Certificado de prueba RSA de 3072 bits con SHA-256 `3a34703079c004ad5f4de6e123f6596c47dbb18ae42aedca496cac18255d7dc2`. Suma SHA-256 de la APK 0.1.0 `5077b648e5ae6ccaa5880fa21691384174adde2b14115f181d12820479630d10`.

## APK 0.1.1

Compilación de compatibilidad, sin depuración, con las bibliotecas nativas empaquetadas para extracción durante la instalación. Usa el mismo identificador y certificado de prueba que la 0.1.0.
