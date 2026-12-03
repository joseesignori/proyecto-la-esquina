# La Esquina — Ventas e inventario (Spring Boot)

Aplicación web que automatiza el registro de ventas y el control de inventario de la
tienda de abarrotes **La Esquina**.

- **Paradigma:** programación orientada a objetos (clases, encapsulamiento, herencia, polimorfismo, composición).
- **Lenguaje y framework:** Java 17 + Spring Boot 3.4 (API REST con Spring MVC, Spring Data JPA, Spring Security).
- **Front-end:** Angular (aplicación de una sola página) que consume la API REST de Spring Boot.
- **Base de datos:** MySQL 8 (instalación local, administrada con MySQL Workbench).

## Requisitos

| Herramienta | Versión | Para qué |
|---|---|---|
| JDK | 17 o superior | compilar y ejecutar |
| Maven | 3.9+ (o el que trae IntelliJ / Eclipse / VS Code) | descargar dependencias y compilar |
| MySQL Server | 8.0.16 o superior (por las restricciones CHECK) | base de datos |
| MySQL Workbench | cualquier versión reciente | administrar la base de datos |
| Node.js + npm | 20 o superior (**solo si modifica el front**) | compilar Angular; el front ya viene compilado en `src/main/resources/static` |

