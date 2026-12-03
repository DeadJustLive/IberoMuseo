# api-server: backend Flask para la app ApiRest

Backend mínimo que reemplaza a JSONPlaceholder para la app de la **Guía 14**. Publica los mismos
endpoints con los mismos datos JSON, pero aquí los verbos HTTP **sí modifican los datos**.

Los posts son 100 noticias ficticias sobre inteligencia artificial, guardadas en una lista en
memoria. Se limpian y se vuelven a cargar cada vez que inicia el servidor.

## Archivos

| Archivo | Contenido |
|---|---|
| `app.py` | Servidor y rutas |
| `semilla.py` | Las 100 noticias de prueba |
| `requirements.txt` | Dependencia: Flask |

## Iniciar el servidor

Desde esta carpeta, una sola vez:

```bash
python -m venv .venv
```

```bash
.venv\Scripts\python -m pip install -r requirements.txt
```

Y cada vez que quieras iniciarlo:

```bash
.venv\Scripts\python app.py
```

Para comprobarlo, abre <http://localhost:3000/posts> en el navegador.

## Conectar un dispositivo Android por USB

El comprimido del laboratorio incluye `api-server`, un servidor de prueba de ejemplo hecho en Flask
sobre el puerto 3000. **Este procedimiento aplica exactamente igual a una API desarrollada en Spring
Boot, conforme a los requerimientos de la asignatura de Desarrollo de Aplicaciones Móviles.** Solo
cambian el puerto y la ruta:

| | Flask (`api-server`) | Spring Boot |
|---|---|---|
| Puerto habitual | 3000 | 8080 |
| Iniciar | `.venv\Scripts\python app.py` | `mvnw.cmd spring-boot:run` |
| `adb reverse` | `adb reverse tcp:3000 tcp:3000` | `adb reverse tcp:8080 tcp:8080` |
| `BASE_URL` | `http://localhost:3000/api/posts/` | `http://localhost:8080/api/` (si el controlador publica `/api/posts`) |

La API debe responder las mismas rutas y el mismo JSON que espera `ApiService`. La URL base **siempre
debe terminar en `/`**.

### Preparar el dispositivo

1. En **Ajustes > Acerca del teléfono**, toca 7 veces **Número de compilación**. La ruta exacta varía
   según la marca.
2. En **Opciones de desarrollador**, activa **Depuración USB**.
3. Conecta el cable (debe permitir datos, no solo carga) y acepta la autorización en el teléfono.
4. Comprueba la conexión. El dispositivo debe aparecer con el estado `device`:

```bash
adb devices
```

### Opción A: `adb reverse` (recomendada)

Dentro del teléfono, `localhost` es el propio teléfono, no tu PC. `adb reverse` redirige por el cable
un puerto del teléfono hacia el mismo puerto del PC:

```bash
adb reverse tcp:3000 tcp:3000
```

```kotlin
private const val BASE_URL = "http://localhost:3000/api/posts/"
```

- No requiere Wi-Fi ni cambios en el manifest de la app.
- Hay que repetir el comando cada vez que se reconecte el cable o se reinicie el dispositivo.
- Si hay más de un dispositivo conectado, indica cuál: `adb -s <dispositivo> reverse tcp:3000 tcp:3000`.
- Sirve igual en el emulador.

### Opción B: IP local del PC

Aquí el tráfico viaja **por Wi-Fi, no por el cable**. La depuración USB solo sirve para instalar y
depurar la app, y el teléfono y el PC deben estar en la misma red.

1. Averigua la IP del PC con `ipconfig` (por ejemplo, `192.168.1.50`).
2. Usa esa IP en la URL base: `http://192.168.1.50:3000/api/posts/`.
3. Android bloquea HTTP sin cifrar hacia otros equipos. Para permitirlo durante el desarrollo, la app
   `api` ya incluye este atributo en `<application>`, dentro de `AndroidManifest.xml`. Si usas otra
   app, agrégalo, y quítalo antes de publicar una app real:

   ```xml
   android:usesCleartextTraffic="true"
   ```

4. Permite el puerto en el Firewall de Windows. El backend debe escuchar en todas las interfaces:
   Flask ya usa `0.0.0.0` en `app.py`, y Spring Boot lo hace por defecto.

### Comprobar y solucionar problemas

Abre `http://localhost:3000/posts` en el navegador del teléfono (o la IP del PC, en la opción B). Si
ves el JSON, el teléfono ya llega al backend.

| Síntoma | Solución |
|---|---|
| `adb devices` no muestra el teléfono o dice `unauthorized` | Revisa el cable y acepta la autorización en el teléfono |
| "Failed to connect to localhost" | Inicia el backend y repite `adb reverse` |
| "CLEARTEXT communication not permitted" | Usa la opción A, o revisa que la app tenga el atributo de la opción B |
| "baseUrl must end in /" (la app se cierra) | Agrega la `/` final a `BASE_URL` |
| Error de conexión o tiempo agotado con la IP | Revisa la red Wi-Fi, el firewall y la IP |

Para volver a JSONPlaceholder, restaura `https://jsonplaceholder.typicode.com/`.

### Qué URL base funciona

| URL base | Resultado |
|---|---|
| `http://localhost:3000/api/posts/` | Funciona (ruta `/api/posts/posts`) |
| `http://localhost:3000/api/` | Funciona (ruta `/api/posts`) |
| `http://localhost:3000/` | Funciona (ruta `/posts`) |
| `http://localhost:3000/api/posts` | **La app se cierra al abrir:** Retrofit exige que termine en `/` |
| `http://10.0.2.2:3000/...` (emulador) o la IP del PC | Funciona solo si la app tiene el atributo de la opción B; si no, muestra "CLEARTEXT communication not permitted" |

## Endpoints

Las mismas rutas existen también bajo `/api` y `/api/posts`.

| Método | Ruta | Cuerpo | Respuesta correcta | Si no existe |
|---|---|---|---|---|
| GET | `/posts` | | 200 y la lista | |
| GET | `/posts/{id}` | | 200 y el post | 404 y `{}` |
| POST | `/posts` | `userId`, `title`, `body` | 201 y el post con su id | |
| PUT | `/posts/{id}` | `userId`, `title`, `body` | 200 y el post | 404 y `{}` |
| DELETE | `/posts/{id}` | | 200 y `{}` | 404 y `{}` |

POST y PUT responden 400 si falta algún campo o si el JSON no es válido.

Formato de un post, igual a la clase `Post` de la app:

```json
{ "userId": 1, "id": 1, "title": "...", "body": "..." }
```

## Diferencias con JSONPlaceholder

| Acción | JSONPlaceholder | Este servidor |
|---|---|---|
| POST | No guarda y siempre responde `id = 101` | Guarda el post y responde su id real |
| PUT y DELETE | No cambian nada | Cambian los datos de verdad |
| Ver un post creado | 404 | Funciona |
| Editar un post creado | 500 | Funciona |
| Cerrar y abrir la app | Vuelven los 100 posts | Los cambios se mantienen |
| Reiniciar el servidor | No aplica | Vuelven los 100 posts originales |

## Decisiones del código

- **El id nuevo es "mayor id + 1".** La app calcula igual el id de su lista local y no usa el que
  responde el servidor. Con esta regla ambos coinciden, y Ver, Editar y Eliminar apuntan al mismo
  post. Por eso un id eliminado puede reutilizarse.
- **La misma ruta se publica con tres prefijos**, usando un `Blueprint`, para aceptar las tres URL
  base de la tabla anterior.
- **Sin base de datos.** Una lista de Python es suficiente para aprender; los datos se pierden al
  apagar el servidor.

## Seguridad

Este servidor es solo para desarrollo: no tiene autenticación y usa el servidor de pruebas de
Flask. Escucha en `0.0.0.0`, así que otros equipos de la misma red pueden leer y modificar los
posts mientras esté encendido. Para limitarlo a tu PC, cambia `host` a `127.0.0.1` en `app.py`;
`adb reverse` seguirá funcionando.
