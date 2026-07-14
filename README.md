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

