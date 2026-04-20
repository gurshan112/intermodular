-- =====================================================
-- INMOBILIARIA — data.sql
-- Ejecutar DESPUÉS de schema.sql
-- =====================================================

USE inmobiliaria;

INSERT INTO provincia (nombre) VALUES ('Madrid'),('Barcelona'),('Valencia'),('Alicante');

INSERT INTO municipio (nombre, codigo_postal, id_provincia) VALUES
('Madrid Capital','28001',1),('Alcalá de Henares','28801',1),
('Barcelona Ciudad','08001',2),('Badalona','08911',2),
('Valencia Ciudad','46001',3),('Alicante Ciudad','03001',4);

INSERT INTO tipo_inmueble (nombre) VALUES
('Piso'),('Casa'),('Local comercial'),('Garaje'),('Oficina');

INSERT INTO operacion (nombre) VALUES ('Venta'),('Alquiler');

-- Contraseñas BCrypt:
--   admin123 → $2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iYqiSfFkVl1oMoFLMYKR2c0SNhiK
--   1234     → $2a$10$8K1p/a0dR1xqM8K3TkGZ0OO7LBcKVqb4ACmZRuVQq0HTiUTVgimxm
INSERT INTO usuario (nombre, apellidos, correo, contrasena, telefono, rol) VALUES
('Carlos','García López',  'admin@hogar.com',  '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iYqiSfFkVl1oMoFLMYKR2c0SNhiK','912 345 678','ADMIN'),
('Laura', 'Martínez Ruiz', 'laura@email.com',  '$2a$10$8K1p/a0dR1xqM8K3TkGZ0OO7LBcKVqb4ACmZRuVQq0HTiUTVgimxm','634 111 222','COMPRADOR'),
('Carlos','López Fernández','carlos@email.com','$2a$10$8K1p/a0dR1xqM8K3TkGZ0OO7LBcKVqb4ACmZRuVQq0HTiUTVgimxm','612 345 678','ANUNCIANTE'),
('Pedro', 'Sánchez Gil',   'pedro@email.com',  '$2a$10$8K1p/a0dR1xqM8K3TkGZ0OO7LBcKVqb4ACmZRuVQq0HTiUTVgimxm','634 567 890','ANUNCIANTE'),
('Ana',   'Gómez Torres',  'ana@email.com',    '$2a$10$8K1p/a0dR1xqM8K3TkGZ0OO7LBcKVqb4ACmZRuVQq0HTiUTVgimxm','645 123 789','COMPRADOR');

INSERT INTO inmueble (titulo,descripcion,precio,superficie_m2,habitaciones,banos,garaje,piscina,ascensor,estado,id_usuario,id_municipio,id_tipo,id_operacion) VALUES
('Piso luminoso en el centro de Madrid','Luminoso piso reformado en 2023. Tres habitaciones, dos baños, salón de 30m² con balcón. Edificio con ascensor.',320000,85,3,2,0,0,1,'disponible',3,1,1,1),
('Casa con jardín y piscina privada','Casa con jardín de 300m² y piscina. Cuatro habitaciones, tres baños, garaje para dos coches.',450000,200,4,3,1,1,0,'disponible',4,2,2,1),
('Piso moderno con vistas al mar','Piso reformado con vistas al Mediterráneo. Dos habitaciones, baño moderno. A 5 min de la playa.',980,70,2,1,0,0,1,'disponible',3,3,1,2),
('Local comercial zona alta afluencia','Local de 120m² en Valencia. Planta diáfana, escaparate de 8m, trastienda y aseo.',1500,120,0,1,0,0,0,'disponible',3,5,3,2),
('Piso a 5 minutos de la playa','Piso a 5 min de la playa de San Juan. Tres habitaciones, garaje incluido.',210000,90,3,2,1,0,1,'disponible',4,6,1,1),
('Ático con terraza en el Eixample','Ático con terraza de 60m² y vistas panorámicas. Cuatro habitaciones, garaje.',580000,130,4,2,1,0,1,'disponible',4,3,1,1),
('Garaje céntrico en Valencia','Plaza de garaje individual en el centro. Acceso 24h, videovigilancia.',350,15,0,0,1,0,0,'disponible',3,5,4,2),
('Casa adosada con piscina comunitaria','Casa en urbanización con piscina y vigilancia 24h. Tres habitaciones, jardín privado.',295000,110,3,2,1,1,0,'disponible',4,4,2,1),
('Estudio céntrico Madrid','Estudio de 40m² totalmente amueblado. Cocina americana, ascensor.',750,40,1,1,0,0,1,'disponible',4,1,1,2),
('Oficina en parque empresarial Valencia','Oficina de 200m² diáfana con parking incluido. Suelo técnico y climatización.',2200,200,0,2,1,0,1,'disponible',3,5,5,2);

INSERT INTO imagen (url, es_principal, orden, id_inmueble) VALUES
('https://images.unsplash.com/photo-1502672260266-1c1ef2d93688?w=1000&q=80',1,1,1),
('https://images.unsplash.com/photo-1560185007-c5ca9d2c014d?w=1000&q=80',0,2,1),
('https://images.unsplash.com/photo-1484154218962-a197022b5858?w=1000&q=80',0,3,1),
('https://images.unsplash.com/photo-1600596542815-ffad4c1539a9?w=1000&q=80',1,1,2),
('https://images.unsplash.com/photo-1600585154340-be6161a56a0c?w=1000&q=80',0,2,2),
('https://images.unsplash.com/photo-1560448204-e02f11c3d0e2?w=1000&q=80',1,1,3),
('https://images.unsplash.com/photo-1493809842364-78817add7ffb?w=1000&q=80',0,2,3),
('https://images.unsplash.com/photo-1604328698692-f76ea9498e76?w=1000&q=80',1,1,4),
('https://images.unsplash.com/photo-1512917774080-9991f1c4c750?w=1000&q=80',1,1,5),
('https://images.unsplash.com/photo-1493809842364-78817add7ffb?w=1000&q=80',1,1,6),
('https://images.unsplash.com/photo-1558618666-fcd25c85cd64?w=1000&q=80',1,1,7),
('https://images.unsplash.com/photo-1570129477492-45c003edd2be?w=1000&q=80',1,1,8),
('https://images.unsplash.com/photo-1554995207-c18c203602cb?w=1000&q=80',1,1,9),
('https://images.unsplash.com/photo-1497366216548-37526070297c?w=1000&q=80',1,1,10);

INSERT INTO favorito (id_usuario, id_inmueble) VALUES (2,1),(2,3),(2,5),(5,2),(5,6);

INSERT INTO mensaje (contenido, id_usuario, id_inmueble) VALUES
('Buenos días, me interesa el piso. ¿Podría visitar el martes?',2,1),
('Hola, ¿el precio es negociable?',5,2),
('¿Admiten mascotas en el alquiler?',2,3);
