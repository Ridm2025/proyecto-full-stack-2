# Sting Tech Solutions — Evaluación Final Transversal

DSY1104 · Desarrollo Fullstack II · Duoc UC

Tienda online académica de componentes computacionales y servicios técnicos, desarrollada durante las tres evaluaciones parciales. El checkout registra compras simuladas: no se realizan cobros ni despachos reales.

## Arquitectura

- Frontend: Next.js, React, TypeScript, Bootstrap y CSS; Jasmine/Karma para pruebas.
- Backend: Java 21, Spring Boot 3.5.0, Spring Data JPA, Hibernate, Spring Security, JWT y Swagger/OpenAPI.
- Base de datos: MySQL compatible (MariaDB de XAMPP en el entorno local).
- Comunicación: REST JSON, prefijo `/api/v1`, `fetch` con `credentials: include`.

La aplicación incluye catálogo, filtros, ofertas, carrito persistente, checkout, administración de productos, categorías y usuarios, y gestión de órdenes. El administrador tiene acceso administrativo completo; el vendedor consulta productos y órdenes; el cliente usa la tienda. Las restricciones se aplican tanto en la interfaz como en el servidor. Las contraseñas se guardan como hashes BCrypt y los JWT en cookies HttpOnly.

## Estructura

La carpeta raíz contiene el proyecto frontend (originalmente `proyecto-full-stack-2`) y el backend (`stingtech-backend`). Ejecutar los comandos desde la carpeta que contiene `package.json` o `pom.xml`, respectivamente. La documentación EFT se entrega por separado.

## Ejecutar en Windows

Instalar Java 21, Maven 3.9.x, Node.js/npm y XAMPP. Comprobar `java -version`, `mvn -v` y `node -v`. Si Maven se instaló de forma portátil, configurar su carpeta `bin` en PATH. Los siguientes puertos corresponden a la configuración local utilizada para evitar puertos reservados: MariaDB 4306, backend 8080, frontend 4000.

### Terminal 1: base de datos

Si no está ya funcionando, iniciar MariaDB:

```powershell
cd C:\xampp\mysql\bin
.\mysqld.exe --defaults-file="C:\xampp\mysql\bin\my.ini" --port=4306 --bind-address=127.0.0.1 --console
```

Mantener abierta esa terminal. Desde otra terminal, crear la base si no existe (agregar `-p` si root requiere contraseña):

```powershell
& "C:\xampp\mysql\bin\mysql.exe" -h 127.0.0.1 -P 4306 -u root -e "CREATE DATABASE IF NOT EXISTS stingtech CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"
```

### Terminal 2: backend

Desde `stingtech-backend`, ajustar las variables del entorno. Si Java y Maven ya están configurados globalmente, no es necesario cambiar el PATH.

```powershell
$env:DB_URL="jdbc:mysql://127.0.0.1:4306/stingtech?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
$env:FRONTEND_ORIGIN="http://localhost:4000"
$env:JWT_SECRET=[Environment]::GetEnvironmentVariable("JWT_SECRET", "User")
if (-not $env:JWT_SECRET) {
    $bytes=New-Object byte[] 48
    $rng=[System.Security.Cryptography.RandomNumberGenerator]::Create()
    $rng.GetBytes($bytes)
    $rng.Dispose()
    $env:JWT_SECRET=[Convert]::ToBase64String($bytes)
    [Environment]::SetEnvironmentVariable("JWT_SECRET", $env:JWT_SECRET, "User")
}
$env:DEMO_DATA="true"
mvn spring-boot:run
```

Ajustar `DB_USER` y `DB_PASSWORD` si corresponde. Hibernate crea/actualiza tablas según el esquema de las entidades. No subir secretos a GitHub ni compartir valores JWT. Mantener la misma clave local entre arranques; regenerarla invalida tokens anteriores. `DEMO_DATA` se utiliza exclusivamente en desarrollo local; definir `DEMO_PASSWORD` si se desea cambiar la contraseña de las cuentas iniciales. No habilitar cuentas de demostración en producción.

### Terminal 3: frontend

Desde la carpeta frontend:

```powershell
npm.cmd ci
$env:NEXT_PUBLIC_API_URL="http://localhost:8080/api/v1"
npm.cmd run dev -- --port 4000 --hostname 127.0.0.1
```

Abrir **http://localhost:4000**; no alternar localhost y 127.0.0.1 en el navegador. Mantener las tres terminales abiertas.

## API y seguridad

Swagger: http://localhost:8080/swagger-ui/index.html

OpenAPI JSON: http://localhost:8080/v3/api-docs

Catálogo: http://localhost:8080/api/v1/productos

La API expone recursos de autenticación (`/auth`), productos, categorías, usuarios y órdenes. Las compras verifican stock y total en servidor; la anulación devuelve stock. El frontend recupera el perfil con `/auth/me` y solicita renovación con `/auth/refresh` cuando corresponde. En producción se debe utilizar HTTPS, cookies Secure y credenciales privadas.

## Pruebas

Backend: `mvn test` desde la carpeta de `pom.xml` (3 casos JUnit/MockMvc/H2).

Frontend: `npm.cmd test` desde la carpeta de `package.json` (10 casos Jasmine/Karma). Las pruebas de lógica del catálogo local no sustituyen las pruebas de integración REST.

Criterios de cierre: 3/3 y 10/10 sin errores, recarga F5 manteniendo sesión, restricciones de los tres roles y compra/anulación verificada con MariaDB. Los resultados definitivos deben comprobarse en el código local actualizado.

## Documentación de entrega

- ERS final.
- Manual de usuario.
- Cobertura del testing.
- Documentación de API (24 endpoints).
- APIs e integración.

Publicar los enlaces efectivos de los repositorios públicos de frontend y backend según la pauta del EFT. Si se utiliza un solo repositorio, confirmar que el docente acepta enlaces a las carpetas respectivas.
