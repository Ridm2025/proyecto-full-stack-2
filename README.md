# Sting Tech Solutions — Frontend EP3

Continuación del proyecto Sting Tech V2 (DSY1104). Conserva Next.js, React, Bootstrap, catálogo, carrito, servicios, contacto y compra académica simulada. Integra el backend Spring Boot mediante `fetch` en `lib/api.ts`.

## Ejecutar
1. Iniciar el backend Sting Tech en `http://localhost:8080` (ver README de backend).
2. Instalar Node.js 22 y abrir esta carpeta en VS Code.
3. Ejecutar `npm.cmd ci` y `npm.cmd run dev` desde PowerShell; abrir `http://localhost:3000`.
4. Si cambias el puerto, definir `NEXT_PUBLIC_API_URL` (incluyendo `/api/v1`) y configurar el origen permitido en backend. Usar localhost consistentemente.

## Usuarios demo
- ADMIN: admin@stingtech.cl — inventario CRUD, órdenes, usuarios, categorías y tienda.
- VENDEDOR: vendedor@stingtech.cl — solo inventario y órdenes en modo lectura.
- CLIENTE: cliente@stingtech.cl — tienda, carrito y compra.
- Contraseña de prueba común: `StingDemo2026!` (si el backend usa datos demo por defecto).

## Cambios respecto a EP2
- El catálogo se obtiene de MySQL a través de REST; ya no se guarda en localStorage. Solo el carrito usa localStorage.
- Checkout registra boleta y detalle, calcula total y descuenta stock en el backend. La confirmación local solo muestra la última respuesta.
- Sesión persistente con cookies HttpOnly, /auth/me y renovación automática al recibir HTTP 401; no se guardan JWT en localStorage.
- Protección de vistas en `components/Acceso.tsx`, menú según rol en `components/Menu.tsx`. El backend aplica autorización real.
- Nuevas pantallas: login, registro, órdenes, usuarios y categorías; inventario con detalle y acciones según rol.
- Los formularios de servicio y contacto siguen siendo demostrativos; no hay pagos reales.

## Pruebas
`npm.cmd test` ejecuta pruebas Jasmine/Karma (el test de componente ahora simula la API con fetch). `npm.cmd run build` comprueba el frontend. No se han ejecutado en este entorno por falta de dependencias; verificar localmente. Conservamos las versiones y lockfile del proyecto entregado por el usuario.
