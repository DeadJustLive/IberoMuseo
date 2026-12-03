# ================================================================================================
# Archivo   : app.py
# Propósito : API REST de posts, compatible con la app Android de la Guía 14. Reemplaza a
#             JSONPlaceholder, pero aquí los cambios SÍ ocurren mientras el servidor esté activo.
# Ejecutar  : python app.py
# ================================================================================================
from flask import Blueprint, Flask, jsonify, request  # Piezas de Flask que se usan

from semilla import cargar_semilla  # Datos de prueba iniciales

app = Flask(__name__)                # Crea la aplicación Flask
app.json.ensure_ascii = False        # Muestra las tildes tal cual en el JSON
app.json.sort_keys = False           # Respeta el orden: userId, id, title, body
app.url_map.strict_slashes = False   # Acepta /posts y también /posts/

posts_api = Blueprint("posts", __name__)  # Agrupa las rutas de los posts

# "Base de datos" en memoria: se limpia y se vuelve a poblar cada vez que inicia el servidor.
posts = cargar_semilla()  # Lista de posts


# ================================================================================================
# Función   : buscar_post
# Propósito : Busca un post por su ID.
# Retorna   : El post (diccionario) o None si no existe.
# ================================================================================================
def buscar_post(post_id):                                      # ID del post buscado
    return next((p for p in posts if p["id"] == post_id), None)  # Primer post que coincide


# ================================================================================================
# Función   : leer_datos
# Propósito : Lee y valida el JSON recibido en el cuerpo de la petición.
# Retorna   : Diccionario con userId, title y body, o None si los datos no son válidos.
# ================================================================================================
def leer_datos():                                       # Datos enviados por el cliente
    datos = request.get_json(silent=True)               # silent: None si no es JSON válido
    if not isinstance(datos, dict):                     # Debe ser un objeto JSON
        return None                                     # Datos no válidos
    if not all(k in datos for k in ("userId", "title", "body")):  # Revisa las tres claves
        return None                                     # Falta algún campo
    return {                                            # Solo se toman los campos del modelo
        "userId": datos["userId"],                      # Autor del post
        "title": datos["title"],                        # Título del post
        "body": datos["body"],                          # Cuerpo del post
    }


# ================================================================================================
# Función   : listar_posts
# Propósito : GET /posts -> lista con todos los posts. Código 200.
# ================================================================================================
@posts_api.get("/posts")   # Ruta y método HTTP
def listar_posts():        # La usa getPosts() de la app
    return jsonify(posts)  # Devuelve la lista como JSON


# ================================================================================================
# Función   : obtener_post
# Propósito : GET /posts/{id} -> un post (200), o un objeto vacío si no existe (404).
# ================================================================================================
@posts_api.get("/posts/<int:post_id>")  # <int:post_id> toma el ID de la URL
def obtener_post(post_id):              # La usa getPost() de la app
    post = buscar_post(post_id)         # Busca el post
    if post is None:                    # No existe
        return jsonify({}), 404         # Igual que JSONPlaceholder
    return jsonify(post)                # Devuelve el post


# ================================================================================================
# Función   : crear_post
# Propósito : POST /posts -> crea un post y lo devuelve con su id nuevo (201).
#             El id que envía el cliente se ignora; lo asigna el servidor.
#             Se usa "mayor id + 1" porque la app calcula igual el id de su lista local, y así
#             Ver, Editar y Eliminar apuntan al mismo post en ambos lados.
# ================================================================================================
@posts_api.post("/posts")                                # Ruta y método HTTP
def crear_post():                                        # La usa createPost() de la app
    datos = leer_datos()                                 # Lee el JSON recibido
    if datos is None:                                    # JSON incompleto o inválido
        return jsonify({"error": "Se requiere userId, title y body"}), 400  # Solicitud incorrecta
    nuevo_id = max((p["id"] for p in posts), default=0) + 1  # Siguiente id libre
    post = {"userId": datos["userId"], "id": nuevo_id,   # Arma el post nuevo
            "title": datos["title"], "body": datos["body"]}
    posts.append(post)                                   # Lo guarda en la lista
    return jsonify(post), 201                            # 201 = creado


# ================================================================================================
# Función   : actualizar_post
# Propósito : PUT /posts/{id} -> reemplaza un post existente y lo devuelve (200).
# ================================================================================================
@posts_api.put("/posts/<int:post_id>")          # Ruta y método HTTP
def actualizar_post(post_id):                   # La usa updatePost() de la app
    post = buscar_post(post_id)                 # Busca el post
    if post is None:                            # No existe
        return jsonify({}), 404                 # No encontrado
    datos = leer_datos()                        # Lee el JSON recibido
    if datos is None:                           # JSON incompleto o inválido
        return jsonify({"error": "Se requiere userId, title y body"}), 400  # Solicitud incorrecta
    post.update(datos)                          # Reemplaza los datos; el id no cambia
    return jsonify(post)                        # Devuelve el post actualizado


# ================================================================================================
# Función   : eliminar_post
# Propósito : DELETE /posts/{id} -> elimina un post y responde un objeto vacío (200).
# ================================================================================================
@posts_api.delete("/posts/<int:post_id>")  # Ruta y método HTTP
def eliminar_post(post_id):                # La usa deletePost() de la app
    post = buscar_post(post_id)            # Busca el post
    if post is None:                       # No existe
        return jsonify({}), 404            # No encontrado
    posts.remove(post)                     # Lo quita de la lista
    return jsonify({})                     # Igual que JSONPlaceholder


# Retrofit agrega "posts" a la URL base de la app, por lo que se publican las mismas rutas bajo
# tres prefijos. Así, estas tres URL base funcionan:
#   http://localhost:3000/            -> /posts
#   http://localhost:3000/api/        -> /api/posts
#   http://localhost:3000/api/posts/  -> /api/posts/posts
for numero, prefijo in enumerate(["", "/api", "/api/posts"]):                  # Un registro por prefijo
    app.register_blueprint(posts_api, url_prefix=prefijo, name=f"posts{numero}")  # Publica las rutas


if __name__ == "__main__":                 # Solo al ejecutar: python app.py
    # 0.0.0.0 permite conectarse desde un teléfono en la misma red Wi-Fi.
    # debug queda apagado: el modo debug no debe exponerse a la red.
    app.run(host="0.0.0.0", port=3000)     # Inicia el servidor en el puerto 3000
