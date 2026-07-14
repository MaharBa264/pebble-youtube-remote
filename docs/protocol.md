# Protocolo watchapp - Android

UUID de la watchapp: `0de45a1a-c121-4e7d-9a39-e106a89a7ce1`.

## Reloj a telefono

| Clave | Nombre | Tipo | Descripcion |
|---:|---|---|---|
| 1 | `QUERY` | cstring | Texto reconocido por el dictado |
| 2 | `SELECT_RESULT` | uint8 | Indice 0..2 elegido en el reloj |
| 3 | `CANCEL` | uint8 | Cancelacion de una seleccion |

## Telefono a reloj

| Clave | Nombre | Tipo | Descripcion |
|---:|---|---|---|
| 10 | `STATE` | uint8 | Estado del procesamiento |
| 11 | `MESSAGE` | cstring | Mensaje principal para el usuario |
| 12 | `RESULT_COUNT` | uint8 | Cantidad de opciones recibidas |
| 20..22 | `RESULT_N` | cstring | Titulo abreviado de cada opcion |

Estados: `0=LISTO`, `1=BUSCANDO`, `2=OPCIONES`, `3=REPRODUCIENDO`,
`4=ERROR`.

