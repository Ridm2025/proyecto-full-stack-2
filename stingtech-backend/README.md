# Sting Tech Solutions — Backend EP3

Java 21, Spring Boot 3.5.0, Spring Data JPA, MySQL, Spring Security, JWT HS256, BCrypt, Swagger/OpenAPI. Aplicación académica local; no procesa pagos reales.

## Ejecutar en Windows
1. Instalar JDK 21 y Apache Maven 3.9.x; comprobar `java -version` y `mvn -v`.
2. Iniciar MySQL desde XAMPP y ejecutar `crear_bd.sql` en phpMyAdmin o el cliente MySQL. Las tablas se crean con Hibernate.
3. Abrir PowerShell en esta carpeta. Si tu MySQL tiene contraseña: `$env:DB_PASSWORD='tu_clave'`. Para otro puerto/host, definir `DB_URL` y `DB_USER` según corresponda. Por defecto root sin clave, puerto 3306 (solo local).
4. Ejecutar `powershell -ExecutionPolicy Bypass -File .\iniciar.ps1` (genera clave JWT aleatoria por ejecución y habilita datos de demostración). Alternativa: definir manualmente `JWT_SECRET` (32 bytes mínimo) y `DEMO_DATA=true`, luego `mvn.cmd spring-boot:run`.
5. Abrir http://localhost:8080/swagger-ui/index.html y http://localhost:8080/api/v1/productos.
6. Frontend en http://localhost:3000, siempre usar localhost en ambas aplicaciones (no mezclar con 127.0.0.1). El backend permite ese origen por CORS.

Usuarios de prueba (solo si DEMO_DATA=true, primera ejecución): `admin@stingtech.cl`, `vendedor@stingtech.cl`, `cliente@stingtech.cl`; contraseña común `StingDemo2026!`. Se puede definir DEMO_PASSWORD antes de la primera ejecución. No habilitar demo en producción.

## Seguridad
JWT de acceso de 15 minutos y refresh de 7 días en cookies HttpOnly SameSite=Strict; Secure activable con `SECURE_COOKIE=true` detrás de HTTPS. El filtro valida firma, expiración, emisor, tipo y versión de sesión; consulta el rol persistido. Logout incrementa la versión de sesión, invalidando todos los tokens de esa cuenta. Refresh emite nuevos tokens; los anteriores no son de un solo uso mientras no expiren o se revoque la cuenta. CORS restringido a origen configurado, verificación de Origin en escrituras, sin tokens en localStorage. Swagger desde localhost:8080 puede usar las cookies de la sesión iniciada en el frontend; para probar login directo en Swagger, POST /auth/login.

## Rutas
Base `/api/v1`. GET productos y categorías son públicos; POST/PUT/DELETE son exclusivos de ADMIN. Usuarios: CRUD ADMIN. Órdenes: GET lista/detalle para ADMIN y VENDEDOR; POST para ADMIN y CLIENTE; PUT /ordenes/{id}/anular solo ADMIN. Auth: POST /registro, /login, /refresh, /logout y GET /me. El registro público asigna CLIENTE. El precio y total de la compra se calculan en el servidor y el stock se bloquea y descuenta en una transacción. La anulación repone stock. La eliminación de productos con historial se rechaza con 409.

## Pruebas
`mvn.cmd test`: tres pruebas de integración MockMvc + H2, con validación de permisos, renovación, CRUD, stock, anulación, registro y Swagger. Luego comprobar MySQL real y capturar evidencias. Este paquete fue revisado sintácticamente, pero no se compiló ni ejecutó aquí por falta de Maven y acceso a dependencias. No publicar resultados de pruebas sin ejecutarlas.

## Repositorio
Crear un repositorio público independiente para este backend. No subir contraseñas de MySQL, JWT_SECRET ni configuraciones privadas. El frontend conserva su repositorio anterior.
