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

## Puesta en marcha

1. **Crear la base de datos.** En MySQL Workbench, conéctese a su servidor local y ejecute
   `CREATE DATABASE la_esquina CHARACTER SET utf8mb4;` (o abra y ejecute `database/crear_bd.sql`).
2. **Configurar la conexión.** Abra `src/main/resources/application.properties` y ponga su
   usuario y clave de MySQL en `spring.datasource.username` y `spring.datasource.password`,
   o defina las variables de entorno `DB_USUARIO` y `DB_CLAVE`
   (y `DB_URL` si no usa `localhost:3306`).
3. **Ejecutar.** Desde la carpeta del proyecto:

   ```
   mvn spring-boot:run
   ```

   Al iniciar, la aplicación ejecuta `database/schema.sql` (crea las tablas) y
   `database/data.sql` (carga productos, proveedores y usuarios de ejemplo).
   Ambos scripts son idempotentes: se pueden ejecutar varias veces sin duplicar datos.
   También puede correrlos a mano desde MySQL Workbench (*File → Open SQL Script*, luego el rayo ⚡ para ejecutar).
4. **Abrir** <http://localhost:8080> en el navegador (pantalla de ingreso: <http://localhost:8080/login>).

### Modificar el front-end (Angular)

El código fuente está en `frontend/`. Spring Boot entrega la versión ya compilada que está en
`src/main/resources/static`, por eso `mvn spring-boot:run` basta para usar la aplicación.

- **Desarrollo con recarga automática** (dos terminales):

  ```
  mvn spring-boot:run              # API en http://localhost:8080
  cd frontend
  npm install                      # solo la primera vez
  npm start                        # front en http://localhost:4200 (redirige /api a 8080)
  ```

- **Compilar para entregar** (deja los archivos en `src/main/resources/static`):

  ```
  cd frontend
  npm run build
  ```

Para generar un `.jar` ejecutable: `mvn clean package` y luego `java -jar target/la-esquina-1.0.0.jar`.

## Usuarios de ejemplo

| Usuario | Clave | Rol | Puede |
|---|---|---|---|
| `propietario` | `Propietario2026` | Propietario | todo: productos y precios, ventas, entradas, ajustes, movimientos, alertas y reportes |
| `vendedor1` / `vendedor2` | `Vendedor2026` | Vendedor | registrar ventas, consultar stock, ver alertas y el reporte diario |

Las claves se guardan con hash BCrypt, nunca en texto plano. Cámbielas antes de usar el sistema fuera del curso.

## Guion de demostración (sección 8 del documento)

1. Iniciar sesión como `vendedor1`: el menú no muestra entradas, ajustes ni movimientos.
2. En *Productos*, consultar **Aceite vegetal 1 L**: stock 20.
3. En *Nueva venta*, agregar 8 botellas y **Confirmar venta**: el total se calcula, el stock pasa a 12 y se crea una salida.
4. Intentar agregar 15 botellas: el sistema avisa que solo hay 12 y no agrega la línea.
5. Cerrar sesión e ingresar como `propietario`. En *Entradas*, registrar una reposición con proveedor: el stock aumenta.
6. Como `vendedor1`, abrir `/ajustes` devuelve «Acceso denegado». Como `propietario`, registrar un ajuste con motivo y revisarlo en *Movimientos*.
7. Vender hasta que un producto quede igual o por debajo del mínimo: aparece en *Alertas* (y en el aviso tras confirmar la venta).
8. Abrir *Reporte diario*: ventas, ingresos y productos vendidos del día.

## Arquitectura por capas

```
la-esquina/
├── pom.xml
├── database/
│   ├── crear_bd.sql          # CREATE DATABASE
│   ├── schema.sql            # modelo físico (tablas, claves, restricciones)
│   └── data.sql              # datos iniciales
├── frontend/                 # código fuente de Angular
│   └── src/app/
│       ├── nucleo/           # API, sesión, carrito, guardas de rutas e interceptor HTTP
│       ├── compartido/       # componentes reutilizables (avisos)
│       └── paginas/          # una carpeta por pantalla (login, nueva-venta, productos…)
└── src/
    ├── main/java/com/laesquina/
    │   ├── LaEsquinaApplication.java        # punto de entrada
    │   ├── api/                             # controladores REST (JSON), DTO y manejo de errores
    │   ├── config/                          # seguridad (sesión, roles, BCrypt, CSRF)
    │   ├── dominio/                         # clases del modelo lógico (POO) y reglas RN1–RN7
    │   │   └── movimientos/                 # MovimientoInventario (abstracta) y sus 3 hijas
    │   ├── repositorio/                     # Spring Data JPA (acceso a MySQL)
    │   └── servicio/                        # casos de uso: Venta, Inventario, Catálogo, Reporte
    ├── main/resources/
    │   ├── application.properties
    │   └── static/                          # Angular ya compilado (lo entrega Spring Boot)
    └── test/java/                           # pruebas unitarias del dominio (JUnit 5)
```

| Capa | Responsabilidad |
|---|---|
| Presentación (Angular) | Pantallas, formularios y carrito de la venta en el navegador |
| Controladores (API REST, Spring MVC) | Reciben solicitudes JSON, llaman a los servicios y devuelven JSON |
| Servicios (`@Service`) | Coordinan los casos de uso y las transacciones (`@Transactional`) |
| Dominio (entidades JPA) | Contienen las reglas del negocio |
| Datos (Spring Data JPA) | Leen y escriben en MySQL con consultas parametrizadas |

## API REST

Todas las rutas empiezan con `/api` y exigen sesión (cookie de sesión del servidor).
Las reglas de negocio incumplidas responden `400` con `{ "mensaje": "..." }`; sin sesión `401`; sin permiso `403`.

| Método y ruta | Rol | Función |
|---|---|---|
| `POST /api/auth/login`, `POST /api/auth/logout`, `GET /api/sesion` | todos | iniciar y cerrar sesión, consultar el usuario |
| `GET /api/productos`, `/api/productos/disponibles`, `/api/productos/{id}` | todos | consultar productos y stock |
| `POST /api/productos`, `PUT /api/productos/{id}`, `POST /api/productos/{id}/estado` | propietario | crear, editar y activar/desactivar |
| `POST /api/ventas/validar-linea`, `POST /api/ventas`, `GET /api/ventas/{id}` | todos | validar stock, confirmar y consultar ventas |
| `GET /api/alertas`, `GET /api/reportes/diario?fecha=` | todos | alertas de stock y reporte diario |
| `POST /api/entradas`, `POST /api/ajustes`, `GET /api/movimientos` | propietario | reposición, ajustes y trazabilidad |
| `GET/POST /api/categorias`, `GET/POST /api/proveedores` | propietario | catálogos |

La protección CSRF usa la cookie `XSRF-TOKEN`, que Angular devuelve en la cabecera `X-XSRF-TOKEN`.

## Herencia de movimientos

`MovimientoInventario` es una clase abstracta con tres hijas (`SalidaPorVenta`,
`EntradaPorReposicion`, `AjusteInventario`). Se guarda en **una sola tabla**
(`movimiento_inventario`) con la columna discriminadora `tipo`
(`@Inheritance(SINGLE_TABLE)`), tal como en el modelo físico. Cada hija implementa
`aplicar(producto)` a su manera (polimorfismo).

## Pruebas

```
mvn test
```

Las pruebas verifican las reglas del dominio: stock nunca negativo (RN1), líneas con cantidad > 0 (RN2),
precio copiado al vender (RN3), entradas con proveedor y ajustes con motivo y propietario (RN5), y alertas (RN7).
