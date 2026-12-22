# MateMisión Android (proyecto nativo)

Este es un proyecto Android nativo en Kotlin. No es un APK todavía: Android Studio debe compilarlo para generar el APK instalable.

## Cómo abrirlo
1. Extrae el ZIP.
2. Abre Android Studio.
3. Selecciona **Open** y elige la carpeta `MateMisionAndroid` (la que contiene `settings.gradle`).
4. Espera a que termine la sincronización de Gradle.
5. Si Android Studio pide instalar Android SDK 35 o componentes, acepta.
6. Para generar el APK: **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
7. Al terminar, pulsa **locate** en la notificación. El APK suele quedar en `app/build/outputs/apk/debug/app-debug.apk`.

## Instalar en el celular
Pasa `app-debug.apk` al teléfono Android, ábrelo y permite la instalación desde esa fuente si Android lo solicita.

## Contenido
Incluye navegación nativa, temas de Repaso y Nuevo estudio, explicaciones, ejercicios aleatorios básicos, retroalimentación al fallar y puntos guardados localmente.

## Requisitos
Android Studio reciente, Android SDK 35 y conexión a internet durante la primera sincronización de Gradle.
