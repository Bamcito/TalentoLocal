INSERT INTO categorias (nombre, descripcion) VALUES
    ('Programación', 'Desarrollo de software, algoritmos y tecnología'),
    ('Matemáticas', 'Álgebra, cálculo, estadística y matemáticas aplicadas'),
    ('Ciencias', 'Física, química, biología y ciencias naturales'),
    ('Ingeniería', 'Proyectos y apuntes de ingeniería'),
    ('Humanidades', 'Historia, filosofía, literatura y ciencias sociales'),
    ('Idiomas', 'Aprendizaje y recursos de lenguas'),
    ('Arte y Diseño', 'Artes visuales, música, diseño y creatividad'),
    ('Negocios', 'Administración, economía y emprendimiento'),
    ('Salud', 'Medicina, enfermería, psicología y bienestar'),
    ('Otros', 'Contenido educativo que no encaja en otra categoría')
ON CONFLICT (nombre) DO NOTHING;
