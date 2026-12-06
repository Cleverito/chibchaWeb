# ChibchaWeb

Sistema de gestión de hosting y dominios web. Proyecto de Fundamentos de Ingeniería de Software, Universidad Distrital Francisco José de Caldas.

- **Backend:** Java con Spring Boot (`backend/`).
- **Frontend:** Angular (`frontend/`).
- **Base de datos:** PostgreSQL.

## Estructura

```
chibchaweb/
├── backend/                         Proyecto Spring Boot (Maven)
│   ├── src/main/resources/db/schema.sql   DDL de la base de datos
│   └── src/main/java/com/chibchaweb/
│       ├── ChibchaWebApplication.java
│       ├── comun/                   Configuración y excepciones compartidas
│       ├── seguridad/               Usuarios, sesión, recuperación de contraseña, auditoría
│       ├── perfiles/                Perfiles de cliente, distribuidor y empleado
│       ├── hosting/                 Planes, tarifas y sitios web
│       ├── pagos/                   Medios de pago, cifrado de tarjetas y pagos
│       ├── dominios/                Solicitudes de dominio y envío al registrador
│       ├── comisiones/              Comisiones y cheques de distribuidores
│       └── soporte/                 Tickets de soporte técnico
├── frontend/                        Proyecto Angular
│   └── src/app/
│       ├── core/                    Sesión, guard de rutas, interceptor del token, menú por rol
│       ├── shared/                  Barra superior, marcos de página, modal
│       └── features/<módulo>/       components/ y services/ de cada módulo
└── docs/
    └── casos-de-uso.md              Dónde queda cada caso de uso en el código
```

Cada módulo del backend sigue la arquitectura por capas del modelo de clases:

| Capa | Contenido |
|---|---|
| `controller` | Controladores REST que reciben las peticiones de Angular. |
| `dto` | Objetos `Request` y `Response` de la API. |
| `service` | Servicios que coordinan los casos de uso. |
| `repository` | Interfaces de persistencia. |
| `domain` | Clases con las reglas de negocio; no depende de ninguna tecnología. |
| `infraestructura` | Adaptadores de los puertos del dominio (solo en `seguridad`, `pagos`, `dominios` y `comisiones`). |

Reglas para mantener el diseño:

- Un servicio solo usa los repositorios de su propio módulo. Si necesita datos de otro módulo, llama al servicio de ese módulo.
- `domain` no importa nada de Spring, JPA ni librerías externas; la tecnología va en `infraestructura`.
- Los paquetes van en minúscula, sin espacios ni tildes.

Para saber en qué paquete y método queda cada caso de uso, ver [docs/casos-de-uso.md](docs/casos-de-uso.md).

## Requisitos

| Herramienta | Versión | Para qué |
|---|---|---|
| JDK | 25 | Backend (Spring Boot 4.2) |
| Node.js | 22 o superior | Frontend |
| Angular CLI | 22 (`npm install -g @angular/cli`) | Frontend |
| PostgreSQL | 16 o superior | Base de datos |

Maven no hace falta instalarlo: el proyecto trae `mvnw`.

## 1. Crear la base de datos

Abrir **SQL Shell (psql)**, entrar con el usuario `postgres` y ejecutar (cambiar la ruta por la del repositorio en tu equipo):

```
DROP DATABASE IF EXISTS chibchaweb;
CREATE DATABASE chibchaweb WITH ENCODING = 'UTF8' OWNER = postgres;
\c chibchaweb
\encoding UTF8
\i C:/ruta/al/repo/chibchaWeb/backend/src/main/resources/db/schema.sql
\! chcp 1252
\encoding WIN1252
```

El script `db/schema.sql` crea las 20 tablas del sistema. Para ver el diagrama relacional: en pgAdmin, clic derecho sobre la base `chibchaweb` → **ERD for Database**.

Cada vez que cambie `schema.sql` hay que volver a ejecutar estos comandos (se borran los datos).

## 2. Ejecutar el backend

La contraseña de PostgreSQL no se guarda en el repositorio: se lee de la variable de entorno `DB_PASSWORD`. En PowerShell:

```
cd backend
$env:DB_PASSWORD = "tu-contraseña"
./mvnw spring-boot:run
```

El backend queda en http://localhost:8080. Para comprobar que arrancó: http://localhost:8080/actuator/health debe responder `{"status":"UP"}`.

Hibernate está en modo `validate`: si una clase del dominio no coincide con las tablas de `schema.sql`, la aplicación no arranca y el error dice qué tabla o columna falta.

## 3. Ejecutar el frontend

```
cd frontend
npm install
ng serve
```

El frontend queda en http://localhost:4200.

## Plan de implementación

Se implementa por pasos; cada paso es un commit en `main`.

| Paso | Contenido | Estado |
|---|---|---|
| 0 | Base: DDL, configuración del backend, estilos y estructura del frontend | Hecho |
| 1 | Seguridad: AUTH-01 a 03 y GDU | Pendiente |
| 2 | Perfiles y Hosting: GDC, GDP, CONS | Pendiente |
| 3 | Pagos: PAG y GDC-04 | Pendiente |
| 4 | Dominios: DOM | Pendiente |
| 5 | Comisiones: COM | Pendiente |
| 6 | Soporte: TICK | Pendiente |

Las pantallas del frontend deben verse igual que los mockups de la guía de diseño de interfaz. Los estilos comunes (colores, tipografía, botones, campos, tablas, modales) están en `frontend/src/styles.css`; las pantallas los reutilizan en lugar de definir estilos propios.

## Autores

- Carlos Enrique Sangronis Ricardo — 20241020040
- Leonardo Rodríguez Salas — 20231020150
