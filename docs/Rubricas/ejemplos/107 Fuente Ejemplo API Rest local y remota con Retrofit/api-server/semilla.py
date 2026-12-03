# ================================================================================================
# Archivo   : semilla.py
# Propósito : Datos de prueba: 100 noticias ficticias sobre inteligencia artificial.
#             Son breves, igual que los textos lorem ipsum de JSONPlaceholder.
# ================================================================================================

# Cada elemento es (título, cuerpo). El id y el userId se calculan en cargar_semilla().
NOTICIAS = [
    # ---------------------------------------------------------------- Usuario 1: modelos de lenguaje
    ("Nuevo modelo de lenguaje entiende mejor el español", "Un equipo universitario presentó un modelo entrenado con textos de toda Hispanoamérica.\nReconoce modismos locales con mayor precisión."),
    ("Modelos pequeños ya funcionan sin Internet", "Los teléfonos recientes pueden ejecutar asistentes de texto sin conexión.\nEsto reduce costos y protege los datos del usuario."),
    ("Asistentes de IA aprenden a citar sus fuentes", "Las nuevas versiones indican de dónde obtienen cada dato.\nEl objetivo es que el lector pueda comprobar la información."),
    ("Traducción automática alcanza a lenguas originarias", "Un proyecto comunitario entrena traductores para lenguas con pocos textos digitales.\nLos hablantes revisan cada resultado."),
    ("Chatbots reducen la espera en servicios públicos", "Un municipio atiende consultas frecuentes con un asistente virtual.\nLos casos complejos siguen en manos de funcionarios."),
    ("Resumen automático llega a los documentos legales", "Una herramienta resume contratos extensos en lenguaje simple.\nLos abogados destacan el ahorro de tiempo, pero piden revisar siempre."),
    ("Estudio mide las alucinaciones de los modelos", "Investigadores evaluaron cuántas respuestas incluyen datos inventados.\nLa tasa baja cuando el modelo consulta documentos verificados."),
    ("Modelos de código abierto ganan terreno", "Cada vez más empresas adaptan modelos abiertos a sus necesidades.\nLa comunidad comparte mejoras y conjuntos de datos."),
    ("La IA ya corrige textos con mirada pedagógica", "Un corrector explica cada error en lugar de solo marcarlo.\nLos docentes lo usan como apoyo en la escritura."),
    ("Asistentes de voz entienden conversaciones más naturales", "Los sistemas actuales toleran pausas e interrupciones.\nHablar con ellos se parece cada vez más a una charla real."),

    # ---------------------------------------------------------------- Usuario 2: salud
    ("IA ayuda a detectar retinopatía en zonas rurales", "Una cámara portátil y un modelo de visión apoyan el examen de la retina.\nLos casos sospechosos se derivan a un especialista."),
    ("Algoritmo anticipa complicaciones en cuidados intensivos", "El sistema analiza los signos vitales de forma continua.\nEl equipo médico recibe una alerta temprana."),
    ("Modelos aceleran la búsqueda de nuevos antibióticos", "La IA filtra millones de moléculas en pocos días.\nLas candidatas más prometedoras pasan al laboratorio."),
    ("Radiólogos prueban un segundo lector artificial", "El programa revisa mamografías junto con el especialista.\nLa decisión final siempre es del profesional."),
    ("Aplicación usa IA para apoyar la adherencia a tratamientos", "Recuerda las dosis y detecta patrones de olvido.\nLos pacientes pueden compartir el informe con su médico."),
    ("Predicción de proteínas abre nuevas terapias", "Conocer la forma de una proteína ayuda a diseñar fármacos.\nLos modelos entregan estructuras en minutos."),
    ("IA transcribe consultas médicas automáticamente", "El sistema redacta la ficha mientras el médico conversa.\nEsto le permite mirar más al paciente y menos a la pantalla."),
    ("Modelo apoya el diagnóstico de enfermedades raras", "Compara síntomas con miles de casos publicados.\nSugiere posibilidades que el equipo médico debe evaluar."),
    ("Sensores e IA vigilan la salud de adultos mayores", "Un sistema detecta caídas y cambios en la rutina diaria.\nAvisa a la familia solo cuando es necesario."),
    ("Hospitales debaten reglas para usar IA clínica", "Un comité propone exigir pruebas locales antes de cada uso.\nTambién pide informar a los pacientes."),

    # ---------------------------------------------------------------- Usuario 3: educación
    ("Tutores virtuales refuerzan matemáticas en secundaria", "Un piloto escolar adapta los ejercicios al nivel de cada estudiante.\nLos profesores reciben un resumen del avance."),
    ("Universidades actualizan sus reglas sobre IA", "Las nuevas normas exigen declarar el uso de asistentes.\nSe privilegian evaluaciones orales y proyectos."),
    ("IA genera material accesible para estudiantes ciegos", "Describe imágenes y gráficos de los libros de texto.\nUn docente valida cada descripción."),
    ("Programar con asistentes cambia las clases de informática", "Los estudiantes dedican más tiempo a leer y probar código.\nEntender el programa sigue siendo lo esencial."),
    ("Colegios enseñan a detectar imágenes falsas", "Un nuevo taller muestra cómo verificar fotos y videos.\nEl pensamiento crítico es el foco de la actividad."),
    ("Docentes ahorran horas con planificación asistida", "Un asistente propone actividades alineadas al currículo.\nEl profesor las adapta a su curso."),
    ("Aplicación practica idiomas con conversación artificial", "Los alumnos conversan sobre temas de su interés.\nEl sistema corrige la pronunciación con amabilidad."),
    ("Estudio advierte sobre el exceso de confianza en la IA", "Quienes aceptan respuestas sin revisar aprenden menos.\nLos autores recomiendan usarla como guía, no como atajo."),
    ("Bibliotecas ofrecen talleres gratuitos de IA", "Vecinos de todas las edades aprenden conceptos básicos.\nLas sesiones incluyen privacidad y uso responsable."),
    ("Olimpiada escolar de IA reúne a cientos de jóvenes", "Los equipos crearon soluciones para problemas de su comunidad.\nEl proyecto ganador clasifica residuos con una cámara."),

    # ---------------------------------------------------------------- Usuario 4: industria y trabajo
    ("Visión artificial detecta fallas en líneas de producción", "Las cámaras revisan cada pieza en milisegundos.\nLa fábrica redujo sus desperdicios durante el primer semestre."),
    ("Mantenimiento predictivo evita detenciones costosas", "Sensores y modelos anticipan el desgaste de las máquinas.\nLas reparaciones se programan antes de la falla."),
    ("Encuesta: la IA cambia tareas más que empleos", "La mayoría de los trabajadores usa asistentes para labores repetitivas.\nLas habilidades digitales son las más solicitadas."),
    ("Empresas capacitan a sus equipos en IA generativa", "Los cursos internos enseñan a redactar buenas instrucciones.\nTambién explican qué datos no se deben compartir."),
    ("Robots con IA aprenden tareas observando a personas", "Un brazo robótico imita movimientos tras pocas demostraciones.\nAún necesita supervisión en entornos cambiantes."),
    ("Logística optimiza rutas con aprendizaje automático", "Los camiones recorren menos kilómetros vacíos.\nEl ahorro de combustible también reduce las emisiones."),
    ("Atención al cliente combina agentes humanos e IA", "El asistente sugiere respuestas durante la conversación.\nEl agente decide cuál enviar."),
    ("Nuevos perfiles laborales surgen en torno a la IA", "Crecen los puestos de evaluación y gobernanza de modelos.\nMuchos no requieren programar."),
    ("Construcción usa drones e IA para medir avances", "Las imágenes se comparan con los planos de la obra.\nLos desvíos se detectan a tiempo."),
    ("Pequeñas empresas adoptan IA para su contabilidad", "Una herramienta clasifica facturas de forma automática.\nEl contador se concentra en revisar y asesorar."),

    # ---------------------------------------------------------------- Usuario 5: ciencia y clima
    ("IA mejora los pronósticos meteorológicos de corto plazo", "Un modelo anticipa lluvias intensas con horas de ventaja.\nLa información ayuda a preparar a las comunidades."),
    ("Modelos detectan incendios forestales desde satélites", "El sistema identifica focos de calor en pocos minutos.\nLos equipos de emergencia reciben la ubicación."),
    ("Astrónomos hallan exoplanetas con redes neuronales", "El modelo revisó años de observaciones archivadas.\nVarios candidatos serán confirmados con telescopios."),
    ("IA ayuda a diseñar materiales para mejores baterías", "Los modelos proponen combinaciones nunca probadas.\nEl laboratorio sintetiza las más prometedoras."),
    ("Monitoreo acústico protege especies en peligro", "Micrófonos en la selva registran los sonidos de la fauna.\nUn modelo reconoce cada especie por su canto."),
    ("Centros de datos buscan reducir su consumo de agua", "Nuevos sistemas de refrigeración ajustan su uso en tiempo real.\nEl impacto ambiental de la IA es parte del debate."),
    ("Modelos más eficientes gastan menos energía", "Técnicas de compresión reducen el cálculo necesario.\nEl rendimiento se mantiene en muchas tareas."),
    ("Agricultura de precisión ahorra agua con IA", "Sensores en el suelo indican cuándo y cuánto regar.\nLos agricultores consultan todo desde el teléfono."),
    ("IA analiza el retroceso de los glaciares", "Compara imágenes satelitales de varias décadas.\nLos resultados apoyan la planificación hídrica."),
    ("Físicos usan IA para controlar plasma en reactores", "El modelo ajusta los campos magnéticos en milisegundos.\nEs un paso más en la investigación de fusión."),

    # ---------------------------------------------------------------- Usuario 6: ética y regulación
    ("Parlamento debate una ley de inteligencia artificial", "El proyecto clasifica los sistemas según su nivel de riesgo.\nLos usos de alto riesgo tendrían más exigencias."),
    ("Marcas de agua buscan identificar contenido sintético", "Las imágenes generadas incluirían una señal invisible.\nExpertos advierten que no es una solución definitiva."),
    ("Auditorías revelan sesgos en sistemas de selección", "Un estudio detectó diferencias injustas entre candidatos.\nLos autores piden revisar los datos de entrenamiento."),
    ("Artistas exigen transparencia sobre datos de entrenamiento", "Piden saber si sus obras fueron usadas sin permiso.\nEl debate sobre derechos de autor continúa."),
    ("Crece la preocupación por las estafas con voz clonada", "Los delincuentes imitan la voz de familiares con pocos segundos de audio.\nSe recomienda acordar una palabra clave."),
    ("Empresas publican informes de seguridad de sus modelos", "Los documentos describen pruebas y riesgos conocidos.\nInvestigadores valoran la medida y piden más detalles."),
    ("Periódicos definen normas para usar IA en sus notas", "Toda pieza debe contar con revisión humana.\nEl uso de estas herramientas se informa al lector."),
    ("Expertos piden explicar las decisiones automatizadas", "Las personas afectadas deberían conocer los motivos.\nEsto es clave en créditos y prestaciones sociales."),
    ("Privacidad: aprender sin centralizar los datos", "El aprendizaje federado entrena modelos en cada dispositivo.\nLos datos personales nunca salen del teléfono."),
    ("Organismo internacional propone principios comunes de IA", "El documento promueve seguridad, equidad y transparencia.\nCada país decidirá cómo aplicarlos."),

    # ---------------------------------------------------------------- Usuario 7: agentes y programación
    ("Agentes de IA ya completan tareas de varios pasos", "Buscan información, llenan formularios y preparan informes.\nLas acciones sensibles requieren la aprobación del usuario."),
    ("Asistentes de código redactan también las pruebas", "Las herramientas proponen pruebas unitarias para cada función.\nLos equipos encuentran errores antes de publicar."),
    ("Desarrolladores revisan más y escriben menos", "Una encuesta muestra un cambio en la rutina diaria.\nLeer código con criterio es más importante que nunca."),
    ("Protocolos abiertos conectan a la IA con otras aplicaciones", "Un estándar común evita integraciones a medida.\nCada herramienta se conecta de la misma manera."),
    ("Modelos multimodales entienden texto, imagen y audio", "Pueden explicar un gráfico o describir una fotografía.\nSe abren usos para la accesibilidad."),
    ("IA automatiza la documentación de proyectos", "Un asistente genera guías a partir del código fuente.\nLos autores las revisan y ajustan."),
    ("Evaluaciones comparan a los agentes en tareas reales", "Una prueba abierta mide cuántas tareas se terminan sin ayuda.\nLos resultados mejoran, pero con grandes diferencias."),
    ("Búsqueda semántica mejora los sistemas internos", "Los empleados encuentran documentos usando sus propias palabras.\nYa no hace falta recordar el nombre exacto del archivo."),
    ("La IA en el dispositivo llega a más aplicaciones", "Los procesadores móviles incluyen unidades especializadas.\nLas funciones responden más rápido y sin conexión."),
    ("Ataques de inyección de instrucciones preocupan a expertos", "Un texto malicioso puede engañar a un agente.\nSe recomienda limitar sus permisos."),

    # ---------------------------------------------------------------- Usuario 8: cultura y medios
    ("Música generada por IA abre un debate creativo", "Algunos compositores la usan para probar ideas.\nOtros temen por el futuro de sus ingresos."),
    ("Museos usan IA para restaurar obras dañadas", "El modelo propone cómo completar las zonas perdidas.\nLos conservadores aprueban cada intervención."),
    ("Subtítulos automáticos hacen más accesible el cine", "Las plataformas generan subtítulos en varios idiomas.\nLas personas sordas valoran la mayor oferta."),
    ("Videojuegos prueban personajes que conversan libremente", "Los diálogos ya no siguen un guion fijo.\nLos estudios cuidan que el personaje no rompa la historia."),
    ("Archivos históricos se digitalizan con IA", "Un modelo lee manuscritos antiguos con letra difícil.\nLos investigadores pueden buscar por palabras."),
    ("Fotografía: concurso aclara reglas sobre imágenes sintéticas", "Las obras generadas tendrán una categoría propia.\nLos participantes deben declarar sus herramientas."),
    ("Doblaje automático acerca contenidos a nuevas audiencias", "La voz traducida conserva el tono del hablante.\nLos actores de doblaje piden reglas claras."),
    ("Escritores usan IA como compañero de lluvia de ideas", "La herramienta sugiere giros para una historia.\nLa voz propia sigue siendo del autor."),
    ("Bibliotecas digitales organizan colecciones con IA", "Los modelos etiquetan millones de fotografías antiguas.\nEl público las encuentra con mayor facilidad."),
    ("Noticieros verifican videos con ayuda de algoritmos", "Las herramientas buscan señales de manipulación.\nLa última palabra la tienen los periodistas."),

    # ---------------------------------------------------------------- Usuario 9: movilidad y ciudades
    ("Semáforos inteligentes reducen los tiempos de viaje", "La IA ajusta las luces según el tráfico real.\nUn piloto urbano redujo la congestión en horas punta."),
    ("Conducción autónoma avanza con pruebas en ciudades", "Los vehículos operan en zonas delimitadas.\nLas autoridades publican sus reportes de seguridad."),
    ("Transporte público predice la demanda de pasajeros", "Un modelo ajusta la frecuencia de los buses.\nLos usuarios esperan menos en los paraderos."),
    ("Drones con IA inspeccionan puentes y torres", "Las imágenes revelan grietas difíciles de ver.\nLos trabajadores evitan subir a zonas peligrosas."),
    ("Ciudades usan IA para detectar fugas de agua", "Sensores en la red identifican sonidos anómalos.\nLas cuadrillas llegan directo al punto exacto."),
    ("Gestión de residuos mejora con cámaras inteligentes", "Los contenedores avisan cuando están llenos.\nLos camiones planifican rutas más cortas."),
    ("Mapas actualizados con imágenes y aprendizaje automático", "Los modelos detectan calles y edificios nuevos.\nEsto ayuda a los servicios de emergencia."),
    ("Redes eléctricas equilibran la energía solar con IA", "El sistema anticipa la generación según las nubes.\nLa red aprovecha mejor la energía renovable."),
    ("Debate por cámaras con reconocimiento facial", "Organizaciones civiles piden límites a su uso en espacios públicos.\nEl municipio promete abrir una consulta."),
    ("Aeropuertos agilizan la gestión de equipaje", "La visión artificial sigue cada maleta en la cinta.\nBajan los extravíos y los retrasos."),

    # ---------------------------------------------------------------- Usuario 10: investigación y futuro
    ("Investigadores explican qué ocurre dentro de los modelos", "Nuevas técnicas identifican conceptos en las redes neuronales.\nEntenderlas ayuda a hacerlas más seguras."),
    ("Modelos aprenden con menos datos de entrenamiento", "Una técnica reutiliza conocimientos de tareas parecidas.\nEsto favorece a los proyectos con pocos recursos."),
    ("Chips especializados aceleran la IA", "Los nuevos procesadores priorizan la eficiencia energética.\nLa competencia entre fabricantes se intensifica."),
    ("Datos sintéticos ayudan a proteger la privacidad", "Imitan la estadística real sin exponer a personas.\nSirven para entrenar y probar sistemas."),
    ("Computación cuántica y IA: una promesa aún lejana", "Los experimentos muestran avances en problemas muy específicos.\nFaltan años para sus aplicaciones prácticas."),
    ("Conferencia de IA bate récord de artículos", "Miles de investigadores presentaron sus trabajos este año.\nLa revisión por pares enfrenta un gran desafío."),
    ("Modelos del mundo: IA que anticipa consecuencias", "Estos sistemas simulan qué ocurrirá tras una acción.\nSon prometedores para la robótica."),
    ("Latinoamérica impulsa sus propios modelos de IA", "Varias instituciones colaboran en datos de la región.\nBuscan reflejar mejor su cultura e idiomas."),
    ("Pruebas de razonamiento desafían a los modelos actuales", "Los acertijos nuevos exigen generalizar a partir de pocos ejemplos.\nLos resultados muestran avances y límites."),
    ("¿Qué sigue para la inteligencia artificial?", "Los especialistas esperan modelos más confiables y eficientes.\nCoinciden en que el criterio humano seguirá siendo clave."),
]


# ================================================================================================
# Función   : cargar_semilla
# Propósito : Convierte las noticias en posts con la misma forma que el modelo Post de la app.
#             Reparte 10 posts por usuario, igual que JSONPlaceholder.
# Retorna   : Lista nueva de diccionarios con las claves userId, id, title y body.
# ================================================================================================
def cargar_semilla():                                    # Crea los datos iniciales
    posts = []                                           # Lista de posts a devolver
    for numero, (titulo, cuerpo) in enumerate(NOTICIAS, start=1):  # numero va de 1 a 100
        posts.append({                                   # Agrega un post
            "userId": (numero - 1) // 10 + 1,            # 10 posts por cada usuario
            "id": numero,                                # ID único del post
            "title": titulo,                             # Título de la noticia
            "body": cuerpo,                              # Cuerpo de la noticia
        })
    return posts                                         # Devuelve los 100 posts
