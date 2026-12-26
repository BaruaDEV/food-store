# Food Store

Food Store es un sistema de pedidos para un local de comidas. Tiene una tienda web donde los clientes eligen productos y hacen pedidos, y un backend en Java que gestiona productos, stock y pedidos.

Trabajo final de Programación III de la Tecnicatura Universitaria en Programación (UTN), hecho de forma individual.

## Tecnologías

- **Backend:** Java 21, JPA/Hibernate, H2, Gradle
- **Frontend:** TypeScript, Vite, HTML, CSS

## Qué hace

**Backend (consola)**

- Alta de pedidos en una única transacción: valida usuario, productos y stock, descuenta el stock y calcula el total. Si algo falla, hace rollback.
- ABM de categorías, productos, usuarios y pedidos, con baja lógica.
- Repositorio genérico `BaseRepository<T>` y consultas JPQL.
- Reportes: productos por categoría, pedidos por usuario, pedidos por estado y total facturado.

**Frontend (tienda web)**

- Login y registro con roles de cliente y administrador.
- Catálogo con búsqueda y filtro por categoría, y carrito persistente.
- Panel de administración de categorías, productos y pedidos.

## Video

[Ver el video de demostración](https://youtu.be/Tp1PWEzSz7I)

## Cómo correrlo

Cada parte tiene su propio README con las instrucciones:

- [Backend](Backend/README.md)
- [Frontend](Frontend/README.MD)

> El frontend lee los datos de archivos JSON locales: todavía no está conectado al backend.