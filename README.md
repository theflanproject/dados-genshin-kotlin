# Dados Genshin · Observatorio de Teyvat

Aplicación privada para Android escrita en Kotlin y Jetpack Compose. Esta revisión minimalista parte de la etiqueta `v0.1.1`. La versión `0.1.4` conserva el identificador `com.flandemoras.geniusdice.kotlinpreview`, requiere Android 8.0 o posterior y usa `versionCode = 5`.

## Uso

- **Dados.** «+» añade un dado Omni. Tócalo para avanzar una cara o arrástralo entre Bolsa y Reserva. «Tirar» cambia los dados de la Bolsa. Un toque en «−» quita el último dado activo. Mantén «−» pulsado y suéltalo para vaciar las dos bandejas. Arrastra un dado al botón central para borrarlo. Las acciones de accesibilidad de cada dado permiten cambiarlo, moverlo o borrarlo.
- **Efectos.** Busca por el nombre en español o inglés y toca la carta cuyo efecto estás resolviendo. «Elegir» confirma una opción. «Añadir» confirma todas las cartas que el efecto entrega directamente. El menú incluye un acceso directo a Hora de la cosecha.
- **Mano.** Toca una carta para verla completa en español. Usa dos dedos para ampliar y toca fuera o pulsa Atrás para cerrar. Mantén pulsada una carta y arrástrala a Descarte cuando la uses.
- **Reacciones.** Toca el nombre para desplegar la regla completa. La lista cubre las reacciones elementales básicas.
- **Menú.** El botón abre el cajón. Las secciones y las cartas funcionan sin conexión.

## Compilación local

Configura Android SDK 35 y el JDK, y ejecuta:

```sh
./gradlew :app:assembleRelease :app:testDebugUnitTest
```

El catálogo de efectos y sus imágenes están en `app/src/main/assets/selector`. Para comprobar las referencias y decodificar los WebP, ejecuta `python3 tools/verify-selector.py` con Pillow instalado. Las fuentes Noto se distribuyen con su licencia en `app/src/main/assets/noto-license.txt`.

Gradle genera `app/build/outputs/apk/release/app-release-unsigned.apk`. En la ThinkPad, el script local `work/sign-observatory.sh` firma ese binario con el certificado privado de la versión de prueba anterior. La actualización requiere conservar el archivo de firma existente y subir el código de versión. La compilación de compatibilidad se genera en modo release y conserva las bibliotecas nativas comprimidas para su extracción durante la instalación.
