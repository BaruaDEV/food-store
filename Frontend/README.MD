# TPI Programación III - Food Store (Frontend)

Tienda online en TypeScript + Vite. Los datos se leen con `fetch` desde archivos JSON
locales en `public/data/` (categorías, productos, usuarios y pedidos).

## Cómo ejecutarlo

    npm install
    npm run dev

Abrir `http://localhost:5173/src/pages/auth/login/login.html`.

## Credenciales de prueba

| Rol     | Mail                | Contraseña  |
|---------|---------------------|-------------|
| ADMIN   | admin@foodstore.com | admin123    |
| USUARIO | maurobarua@mail.com | cliente123  |

## Funcionalidades

- Registro y login contra `usuarios.json` (más los usuarios registrados en el navegador).
  La sesión se guarda en localStorage **sin la contraseña**.
- Roles USUARIO y ADMIN, con guard de rol en las páginas de admin.
- Cliente: catálogo con búsqueda y filtro por categoría, detalle de producto,
  carrito persistente, checkout (teléfono y forma de pago) y "Mis pedidos".
- Admin: CRUD de categorías y productos, y gestión de pedidos (filtro y cambio de estado).

## Decisiones

- **Costo de envío:** constante `COSTO_ENVIO` (500) en `src/utils/cart.ts`.
- **Capa de datos:** todo el acceso pasa por `src/utils/api.ts`. Para reemplazar los JSON
  por una API real, solo se modifica ese archivo.
- **Persistencia:** el navegador no puede escribir en los JSON, así que los cambios del
  admin, los usuarios registrados y los pedidos nuevos se guardan en localStorage y
  `api.ts` los une con los datos del JSON.