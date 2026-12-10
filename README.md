# Dados Genshin · Observatorio de Teyvat

Aplicación privada para Android escrita en Kotlin y Jetpack Compose. Esta revisión minimalista parte de la etiqueta `v0.1.1`. La versión `0.1.3` conserva el identificador `com.flandemoras.geniusdice.kotlinpreview`, requiere Android 8.0 o posterior y usa `versionCode = 4`.

## Uso

- **Dados.** «+» añade un dado Omni. Tócalo para avanzar una cara o arrástralo entre Tirada y Reserva. «Tirar» cambia los dados de Tirada. Un toque en «−» quita el último dado activo. Mantén «−» pulsado y suéltalo para vaciar las dos bandejas. Arrastra un dado al botón central para borrarlo. Las acciones de accesibilidad de cada dado permiten cambiarlo, moverlo o borrarlo.
- **Cosecha.** Abre tres opciones del inventario de 25 comidas de mazo. Selecciona una y pulsa «Elegir» para confirmar. Los controles de cada tarjeta abren su carta en español. Usa dos dedos o el botón del visor para ampliar. El botón también restaura el tamaño inicial.
- **Reacciones.** Toca el nombre para desplegar la regla completa. La lista cubre las reacciones elementales básicas.
- **Menú.** El botón abre el cajón. Las tres secciones y las cartas funcionan sin conexión.

## Compilación local

Configura Android SDK 35 y el JDK, y ejecuta:

```sh
./gradlew :app:assembleRelease :app:testDebugUnitTest
```

El arte aprobado está en `app/src/main/res` y el inventario en `app/src/main/assets`. Las fuentes Noto se distribuyen con su licencia en `app/src/main/assets/noto-license.txt`.

Gradle genera `app/build/outputs/apk/release/app-release-unsigned.apk`. En la ThinkPad, el script local `work/sign-observatory.sh` firma ese binario con el certificado privado de la versión de prueba anterior. La actualización requiere conservar el archivo de firma existente y subir el código de versión. La compilación de compatibilidad se genera en modo release y conserva las bibliotecas nativas comprimidas para su extracción durante la instalación.
