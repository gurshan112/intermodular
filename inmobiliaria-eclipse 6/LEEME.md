# Inmobiliaria Eclipse — Guía de inicio rápido

## Cambios aplicados

1. **Puerto cambiado** → `9090` en lugar de `8080` (para no chocar con XAMPP/Tomcat)
2. **Java 21** configurado en `pom.xml` y `.classpath`
3. **`.classpath` corregido** → las carpetas ahora aparecen como paquetes en Eclipse

---

## Pasos para ejecutar

### 1. Importar en Eclipse
- `File → Import → Existing Maven Projects`
- Selecciona la carpeta `inmobiliaria-eclipse`
- Haz clic en `Finish`
- Haz clic derecho sobre el proyecto → `Maven → Update Project (Alt+F5)` → `OK`
- Tras esto las carpetas se mostrarán como **paquetes** (icono azul)

### 2. Crear la base de datos en XAMPP
1. Arranca XAMPP → enciende **Apache** y **MySQL**
2. Abre `http://localhost/phpmyadmin`
3. Ve a la pestaña **SQL**
4. Pega y ejecuta el contenido de `database/schema.sql`
5. Después pega y ejecuta `database/data.sql`

### 3. Arrancar la aplicación
- En Eclipse: clic derecho sobre `InmobiliariaApplication.java` → `Run As → Spring Boot App`
- O desde terminal: `mvn spring-boot:run`

### 4. Abrir en el navegador
```
http://localhost:9090
```

---

## Solución de problemas comunes

| Error | Solución |
|---|---|
| Port 8080 already in use | ✅ Ya arreglado — el proyecto usa el puerto **9090** |
| Access denied for user 'root' | En phpMyAdmin comprueba que la contraseña de root está vacía |
| Table doesn't exist | Ejecuta primero `schema.sql` y luego `data.sql` en phpMyAdmin |
| Carpetas en vez de paquetes | Haz `Maven → Update Project` en Eclipse |
| Communications link failure | MySQL de XAMPP no está arrancado |
