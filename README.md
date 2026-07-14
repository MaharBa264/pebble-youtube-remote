# Voz al TV

Control experimental de YouTube en un Android TV mediante dictado desde un
Pebble Time.

## Objetivo inicial

1. Dictar una busqueda desde el reloj.
2. Enviarla a la aplicacion Android del telefono.
3. Resolver la busqueda de YouTube con un modo combinado:
   - reproducir directamente cuando el resultado sea inequivoco;
   - devolver hasta tres opciones al reloj cuando haya ambiguedad.
4. Abrir el video elegido en el Android TV que ya esta encendido.

## Componentes

- `pebble/`: watchapp nativa para Pebble Time (plataforma Basalt).
- `android/`: aplicacion companera para Android 12 o posterior.
- `docs/`: decisiones de arquitectura y protocolo.

El proyecto usa PebbleKit Android 2, compatible con la nueva aplicacion oficial
Pebble/Core.

## Funcionamiento

La watchapp obtiene texto mediante la API de dictado del Pebble Time y lo envia
a la aplicacion del telefono. El telefono consulta YouTube Data API v3. Si la
coincidencia es clara abre el video; si no, devuelve tres titulos al reloj para
elegir con los botones. Un receptor minimo instalado en Android TV recibe la
orden firmada y abre el enlace en la aplicacion oficial de YouTube.

El receptor no enciende el televisor ni controla otras aplicaciones. Escucha en
UDP 42424 dentro de la red local y solo acepta mensajes que incluyan el codigo
de vinculacion mostrado en pantalla y una marca de tiempo reciente.

## Compilacion Android

Requisitos: JDK 17 y Android SDK 36.

```bash
cd android
./gradlew :app:assembleDebug :tv:assembleDebug
```

Artefactos esperados:

- `android/app/build/outputs/apk/debug/app-debug.apk`: telefono.
- `android/tv/build/outputs/apk/debug/tv-debug.apk`: Android TV.

## Configuracion inicial

1. Instalar `tv-debug.apk` en el Android TV, abrir **Voz al TV receptor** y
   conceder `Mostrar sobre otras aplicaciones`.
2. Anotar la IP y el codigo de seis digitos mostrados por el receptor.
3. Instalar `app-debug.apk` en el telefono.
4. Ingresar una clave de YouTube Data API v3, la IP y el codigo del TV.
5. Pulsar **Probar TV**. Debe abrirse un video de prueba en YouTube.
6. Instalar `pebble.pbw`, abrir **Voz al TV** y pulsar el boton central.

La clave de YouTube y el codigo de vinculacion se guardan solamente en las
preferencias privadas de la aplicacion y nunca se incluyen en Git.
