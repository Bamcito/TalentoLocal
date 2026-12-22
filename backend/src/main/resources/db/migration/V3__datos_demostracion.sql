-- Datos de demostración. Las contraseñas se generan con BCrypt mediante pgcrypto.
-- Usuarios demo: ana@talentolocal.co / Talento123*
--                carlos@talentolocal.co / Talento123*
--                admin@talentolocal.co / Admin123*

INSERT INTO usuarios (nombre, correo, password_hash, rol, biografia, institucion, carrera, ciudad)
VALUES
    ('Ana Torres', 'ana@talentolocal.co', crypt('Talento123*', gen_salt('bf', 10)), 'USUARIO',
     'Estudiante de ingeniería de sistemas. Comparto apuntes y proyectos de programación.',
     'Universidad Nacional de Colombia', 'Ingeniería de Sistemas', 'Bogotá'),
    ('Carlos Gómez', 'carlos@talentolocal.co', crypt('Talento123*', gen_salt('bf', 10)), 'USUARIO',
     'Apasionado por las matemáticas y la enseñanza. Siempre aprendiendo algo nuevo.',
     'Universidad de Antioquia', 'Matemáticas', 'Medellín'),
    ('María Rodríguez', 'maria@talentolocal.co', crypt('Talento123*', gen_salt('bf', 10)), 'USUARIO',
     'Diseñadora gráfica y estudiante de artes. Me interesa el diseño con propósito social.',
     'Universidad de los Andes', 'Diseño', 'Bogotá'),
    ('Administrador TalentoLocal', 'admin@talentolocal.co', crypt('Admin123*', gen_salt('bf', 10)), 'ADMINISTRADOR',
     'Cuenta de moderación de la comunidad.', NULL, NULL, 'Colombia')
ON CONFLICT (correo) DO NOTHING;

INSERT INTO publicaciones (usuario_id, titulo, descripcion, contenido, tipo_contenido, categoria_id, enlace_externo, created_at)
SELECT u.id, 'Guía práctica de recursividad en Java',
       'Una explicación sencilla con ejemplos para entender la recursividad y sus casos base.',
       E'La recursividad es una técnica donde una función se llama a sí misma para resolver un problema más pequeño.\n\nTodo algoritmo recursivo necesita:\n1. Un caso base que detenga las llamadas.\n2. Un caso recursivo que reduzca el problema.\n\nEjemplo: calcular el factorial de n.\n\nstatic long factorial(int n) {\n    if (n <= 1) return 1;\n    return n * factorial(n - 1);\n}\n\nErrores comunes: olvidar el caso base, no reducir el problema o repetir cálculos innecesarios. Una buena práctica es dibujar el árbol de llamadas antes de programar.',
       'TUTORIAL', c.id, 'https://docs.oracle.com/javase/tutorial/java/javaOO/methods.html', NOW() - INTERVAL '2 days'
FROM usuarios u, categorias c
WHERE u.correo = 'ana@talentolocal.co' AND c.nombre = 'Programación'
  AND NOT EXISTS (SELECT 1 FROM publicaciones WHERE titulo = 'Guía práctica de recursividad en Java');

INSERT INTO publicaciones (usuario_id, titulo, descripcion, contenido, tipo_contenido, categoria_id, created_at)
SELECT u.id, 'Resumen de derivadas: reglas esenciales',
       'Formulario comentado con las reglas de derivación más usadas en cálculo diferencial.',
       E'Reglas esenciales:\n\n- Potencia: d/dx(x^n) = n·x^(n-1)\n- Producto: (f·g)'' = f''·g + f·g''\n- Cociente: (f/g)'' = (f''·g - f·g'')/g²\n- Cadena: (f(g(x)))'' = f''(g(x))·g''(x)\n\nConsejo: antes de derivar, identifica la estructura de la expresión. Si hay una función dentro de otra, probablemente necesites la regla de la cadena. Practica con funciones trigonométricas y exponenciales para ganar fluidez.',
       'APUNTES', c.id, NOW() - INTERVAL '1 day'
FROM usuarios u, categorias c
WHERE u.correo = 'carlos@talentolocal.co' AND c.nombre = 'Matemáticas'
  AND NOT EXISTS (SELECT 1 FROM publicaciones WHERE titulo = 'Resumen de derivadas: reglas esenciales');

INSERT INTO publicaciones (usuario_id, titulo, descripcion, contenido, tipo_contenido, categoria_id, enlace_externo, created_at)
SELECT u.id, 'Proyecto: identidad visual para una biblioteca comunitaria',
       'Proceso de diseño de marca para un espacio de lectura barrial, desde la investigación hasta el manual.',
       E'Este proyecto explora cómo una biblioteca comunitaria puede construir una identidad visual cercana y accesible.\n\nEtapas del proceso:\n1. Entrevistas con vecinos y lectores.\n2. Análisis de referentes locales.\n3. Construcción de una paleta cálida y tipografía legible.\n4. Diseño de señalética y piezas de comunicación.\n\nEl resultado busca que la comunidad reconozca la biblioteca como un lugar propio. El manual incluye usos correctos del logotipo, colores y aplicaciones en redes sociales.',
       'PROYECTO', c.id, 'https://www.behance.net/', NOW() - INTERVAL '5 hours'
FROM usuarios u, categorias c
WHERE u.correo = 'maria@talentolocal.co' AND c.nombre = 'Arte y Diseño'
  AND NOT EXISTS (SELECT 1 FROM publicaciones WHERE titulo = 'Proyecto: identidad visual para una biblioteca comunitaria');

INSERT INTO publicaciones (usuario_id, titulo, descripcion, contenido, tipo_contenido, categoria_id, created_at)
SELECT u.id, 'Taller de bases de datos: consultas con JOIN',
       'Ejercicios guiados para practicar INNER JOIN, LEFT JOIN y agregaciones en SQL.',
       E'Objetivo: practicar la combinación de tablas y el análisis de datos.\n\nEsquema de ejemplo:\nestudiantes(id, nombre)\ncursos(id, nombre)\ninscripciones(estudiante_id, curso_id, nota)\n\nEjercicio 1: listar cada estudiante con los cursos en los que está inscrito.\nSELECT e.nombre, c.nombre FROM estudiantes e JOIN inscripciones i ON i.estudiante_id = e.id JOIN cursos c ON c.id = i.curso_id;\n\nEjercicio 2: mostrar todos los cursos, incluso los que no tienen inscritos.\nUsa LEFT JOIN desde cursos.\n\nEjercicio 3: promedio de notas por curso usando GROUP BY y HAVING.',
       'TALLER', c.id, NOW() - INTERVAL '3 days'
FROM usuarios u, categorias c
WHERE u.correo = 'ana@talentolocal.co' AND c.nombre = 'Programación'
  AND NOT EXISTS (SELECT 1 FROM publicaciones WHERE titulo = 'Taller de bases de datos: consultas con JOIN');

INSERT INTO publicaciones (usuario_id, titulo, descripcion, contenido, tipo_contenido, categoria_id, created_at)
SELECT u.id, 'Investigación: hábitos de estudio en la universidad',
       'Resumen de una encuesta sobre organización del tiempo y técnicas de estudio.',
       E'La investigación recogió respuestas de 120 estudiantes de tres programas académicos.\n\nHallazgos principales:\n- El 68% estudia en bloques de 30 a 60 minutos.\n- La técnica más usada es resumir, seguida de resolver ejercicios.\n- La principal dificultad reportada es la procrastinación.\n\nRecomendaciones: planificar sesiones cortas con objetivos claros, alternar lectura y práctica, y usar repaso espaciado. La muestra es pequeña, por lo que los resultados son exploratorios y no generalizables.',
       'INVESTIGACION', c.id, NOW() - INTERVAL '7 days'
FROM usuarios u, categorias c
WHERE u.correo = 'carlos@talentolocal.co' AND c.nombre = 'Ciencias'
  AND NOT EXISTS (SELECT 1 FROM publicaciones WHERE titulo = 'Investigación: hábitos de estudio en la universidad');

INSERT INTO etiquetas (nombre) VALUES
    ('java'), ('recursividad'), ('algoritmos'), ('cálculo'), ('estudio'),
    ('diseño'), ('sql'), ('bases de datos'), ('investigación')
ON CONFLICT (nombre) DO NOTHING;

INSERT INTO publicacion_etiquetas (publicacion_id, etiqueta_id)
SELECT p.id, e.id
FROM publicaciones p, etiquetas e
WHERE (p.titulo = 'Guía práctica de recursividad en Java' AND e.nombre IN ('java', 'recursividad', 'algoritmos'))
   OR (p.titulo = 'Resumen de derivadas: reglas esenciales' AND e.nombre IN ('cálculo', 'estudio'))
   OR (p.titulo = 'Proyecto: identidad visual para una biblioteca comunitaria' AND e.nombre = 'diseño')
   OR (p.titulo = 'Taller de bases de datos: consultas con JOIN' AND e.nombre IN ('sql', 'bases de datos'))
   OR (p.titulo = 'Investigación: hábitos de estudio en la universidad' AND e.nombre IN ('estudio', 'investigación'))
ON CONFLICT DO NOTHING;

INSERT INTO comentarios (publicacion_id, usuario_id, contenido, created_at)
SELECT p.id, u.id, 'Muy clara la explicación. El ejemplo del árbol de llamadas me ayudó a entenderlo.', NOW() - INTERVAL '1 day'
FROM publicaciones p, usuarios u
WHERE p.titulo = 'Guía práctica de recursividad en Java' AND u.correo = 'carlos@talentolocal.co'
  AND NOT EXISTS (SELECT 1 FROM comentarios WHERE contenido = 'Muy clara la explicación. El ejemplo del árbol de llamadas me ayudó a entenderlo.');

INSERT INTO comentarios (publicacion_id, usuario_id, contenido, created_at)
SELECT p.id, u.id, 'Gracias por compartir este resumen. ¿Tienes ejercicios resueltos para practicar?', NOW() - INTERVAL '12 hours'
FROM publicaciones p, usuarios u
WHERE p.titulo = 'Resumen de derivadas: reglas esenciales' AND u.correo = 'ana@talentolocal.co'
  AND NOT EXISTS (SELECT 1 FROM comentarios WHERE contenido = 'Gracias por compartir este resumen. ¿Tienes ejercicios resueltos para practicar?');

INSERT INTO me_gusta (publicacion_id, usuario_id)
SELECT p.id, u.id FROM publicaciones p, usuarios u
WHERE p.titulo = 'Guía práctica de recursividad en Java' AND u.correo = 'carlos@talentolocal.co'
ON CONFLICT DO NOTHING;

INSERT INTO me_gusta (publicacion_id, usuario_id)
SELECT p.id, u.id FROM publicaciones p, usuarios u
WHERE p.titulo = 'Resumen de derivadas: reglas esenciales' AND u.correo = 'ana@talentolocal.co'
ON CONFLICT DO NOTHING;

INSERT INTO me_gusta (publicacion_id, usuario_id)
SELECT p.id, u.id FROM publicaciones p, usuarios u
WHERE p.titulo = 'Proyecto: identidad visual para una biblioteca comunitaria' AND u.correo = 'ana@talentolocal.co'
ON CONFLICT DO NOTHING;

INSERT INTO publicaciones_guardadas (publicacion_id, usuario_id)
SELECT p.id, u.id FROM publicaciones p, usuarios u
WHERE p.titulo = 'Taller de bases de datos: consultas con JOIN' AND u.correo = 'carlos@talentolocal.co'
ON CONFLICT DO NOTHING;
