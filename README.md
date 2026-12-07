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
| `service` | Capa de servicios: una interfaz por servicio (`PagoService`) y su implementación (`PagoServiceImpl`), que coordina los casos de uso. Los controladores y los demás servicios dependen solo de la interfaz. |
| `repository` | Interfaces de persistencia. |
| `domain` | Clases con las reglas de negocio; no depende de ninguna tecnología. |
| `infraestructura` | Adaptadores de los puertos del dominio (solo en `seguridad`, `pagos`, `dominios` y `comisiones`). |

Reglas para mantener el diseño:

- Un servicio solo usa los repositorios de su propio módulo. Si necesita datos de otro módulo, llama al servicio de ese módulo.
- `domain` no importa nada de Spring, JPA ni librerías externas; la tecnología va en `infraestructura`.
- Los paquetes van en minúscula, sin espacios ni tildes.

Para saber en qué paquete y método queda cada caso de uso, ver [docs/casos-de-uso.md](docs/casos-de-uso.md). Las pruebas manuales para el final están en [docs/plan-de-pruebas.md](docs/plan-de-pruebas.md).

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

### Datos de demostración

Para la sustentación, después de `schema.sql` se carga `datos-demo.sql` en la misma sesión de psql:

```
\i C:/ruta/al/repo/chibchaWeb/backend/src/main/resources/db/datos-demo.sql
```

Todas las cuentas de demostración tienen la contraseña **Chibcha2026**. El administrador no está en el script: lo crea el backend al arrancar (ver *Primer ingreso*). Las fechas son relativas al día en que se carga el script, así que los datos se ven coherentes en cualquier fecha.

| Rol | Cuenta | Qué tiene |
|---|---|---|
| Gestor de perfiles | `laura.mendez@chibchaweb.co` | 3 perfiles por completar (Mateo Vargas, Valentina Ortiz, Conecta Digital) e historial de modificaciones |
| Empleado | `andres.gomez@chibchaweb.co` | 3 solicitudes de dominio pendientes, 2 enviadas y 1 rechazada; 4 distribuidores con comisión pendiente del mes pasado |
| Empleado | `paola.rincon@chibchaweb.co` | Emitió los cheques de hace dos meses (CHQ-…-0139 y 0140) |
| Soporte Nivel 1 | `sofia.castro@chibchaweb.co`, `ana.torres@chibchaweb.co` | Tickets abiertos y uno en atención |
| Soporte Nivel 2 | `julian.pardo@chibchaweb.co` | 2 tickets escalados a su nivel |
| Soporte Nivel 3 | `ricardo.salazar@chibchaweb.co` | 1 ticket escalado al último nivel |
| Cliente | `camila.herrera@correo.com` | Plan Oro trimestral que vence en 10 días (puede pagar), tickets y una solicitud de dominio |
| Cliente | `maria.ruiz@correo.com` | Plan al día (el botón de pago aparece desactivado) |
| Cliente | `laura.pineda@correo.com` | Tarjeta terminada en 9999: su pago falla con "Fondos insuficientes" |
| Cliente | `daniel.ruiz@correo.com`, `jorge.diaz@correo.com` | Planes Platino y Oro, tickets escalados y dominios tramitados |
| Cliente inhabilitado | `felipe.rojas@correo.com` | Cuenta suspendida: no puede iniciar sesión |
| Distribuidor | `contacto@redesandinas.co` | Básico, 12 dominios pendientes de facturar ($420.000) |
| Distribuidor | `pagos@distnorte.co` | Premium, 214 dominios |
| Distribuidores | `admin@webpartners.co`, `gerencia@hostingpro.co` | Premium y Básico, sin dominios pendientes |
| Por completar | `mateo.vargas@chibchaweb.co`, `valentina.ortiz@correo.com`, `contacto@conectadigital.co` | Perfiles que debe completar el gestor (o el cliente, en el caso de Valentina) |

## 2. Ejecutar el backend

Las contraseñas no se guardan en el repositorio: se leen de variables de entorno.

| Variable | Obligatoria | Para qué |
|---|---|---|
| `DB_PASSWORD` | Sí | Contraseña del usuario `postgres` |
| `ADMIN_PASSWORD` | No | Contraseña de la cuenta de administrador que se crea al primer arranque. Si no se define, el backend genera una y la muestra en la consola |
| `JWT_SECRETO` | No | Clave para firmar los tokens de sesión (32 caracteres o más). Si no se define, se genera una al arrancar y las sesiones se cierran cada vez que se reinicia el backend |

En **cmd** (Windows):

```
cd backend
set DB_PASSWORD=tu-contraseña
mvnw spring-boot:run
```

En PowerShell: `$env:DB_PASSWORD = "tu-contraseña"` y luego `./mvnw spring-boot:run`.

El backend queda en http://localhost:8080. Para comprobar que arrancó: http://localhost:8080/actuator/health debe responder `{"status":"UP"}`.

### Primer ingreso

Al arrancar con la base vacía, el backend crea la cuenta del administrador del sistema, `admin@chibchaweb.co`. Si no se definió `ADMIN_PASSWORD`, la contraseña aparece en la consola del backend en un bloque como este:

```
============ ADMINISTRADOR INICIAL CREADO ============
Correo:     admin@chibchaweb.co
Contraseña: ...
=====================================================
```

Esa contraseña solo se muestra una vez; si se pierde, se puede usar **¿Olvidaste tu contraseña?** (el código llega a la consola) o volver a crear la base de datos.

Con esa cuenta se entra a **Gestión de usuarios** y se crean las demás cuentas.

### Entidad financiera simulada

La entidad financiera es simulada; sus respuestas se ven en la consola del backend como `ENTIDAD FINANCIERA SIMULADA`.

| Operación | Rechaza | Aprueba |
|---|---|---|
| Verificar una tarjeta (GDC-04) | Números terminados en **0000** | Los demás, si tienen los dígitos de su franquicia y no están vencidos |
| Cobrar un pago (PAG-02 y PAG-04) | Números terminados en **9999** ("Fondos insuficientes") y tarjetas vencidas | Los demás |

El cliente puede pagar el periodo siguiente desde 30 días antes de su fecha de vencimiento; cada pago aprobado mueve el vencimiento un periodo. El distribuidor paga los dominios pendientes por facturar a la tarifa vigente (`tarifa_dominio`, $35.000 desde el 1 de julio de 2026).

Los planes de hosting y sus tarifas se cargan con `schema.sql`: Plata $40.000, Oro $80.000 y Platino $150.000 al mes; las demás periodicidades multiplican el valor mensual.

### Registrador de dominios simulado

Cuando el empleado acepta una solicitud de dominio, el backend genera el XML (DOM-07) y lo "envía" al registrador externo (DOM-06), que es simulado: el XML se escribe en la consola dentro de una línea `REGISTRADOR DE DOMINIOS SIMULADO` y siempre se acepta. El dominio queda en `dominio_tramitado`; un dominio que ya está ahí no se puede volver a solicitar.

### Comisiones

El empleado cierra un mes ya terminado: cada distribuidor con pagos de dominios aprobados en ese mes recibe un cheque por el 10 % (Básico) o el 15 % (Premium) de lo que pagó. Los folios (`CHQ-2026-0001`, …) salen de la secuencia `folio_cheque_seq`. Un periodo ya pagado no se vuelve a pagar, y el mes en curso no se puede cerrar.

### Soporte técnico

Los tickets empiezan en el Nivel 1. Solo el técnico del nivel actual del ticket puede atenderlo, resolverlo o escalarlo; en el Nivel 3 (el último) escalar muestra un error. El cliente ve el historial con el nivel que hizo cada acción ("Soporte Nivel 1"), sin el nombre del técnico.

### Correos simulados

El MVP no envía correos reales. Los correos (contraseña temporal de una cuenta nueva, código de recuperación de contraseña) se escriben en la consola del backend dentro de un bloque `CORREO SIMULADO`.

Hibernate está en modo `validate`: si una clase del dominio no coincide con las tablas de `schema.sql`, la aplicación no arranca y el error dice qué tabla o columna falta.

## 3. Ejecutar el frontend

```
cd frontend
npm install
ng serve
```

El frontend queda en http://localhost:4200.

## Despliegue en Railway

En Railway, ChibchaWeb es **un solo servicio**: el `Dockerfile` de la raíz compila el frontend de Angular, lo mete dentro del `.jar` de Spring Boot y el backend sirve la API (`/api`) y las pantallas en el mismo dominio. La base de datos es el PostgreSQL de Railway. `railway.json` le dice a Railway que use ese Dockerfile y revise `/actuator/health`.

Ninguna contraseña va en el repositorio: se escriben como variables en el panel de Railway.

### 1. Crear el proyecto

1. Entrar a <https://railway.com> con la cuenta de GitHub dueña del repositorio (o una a la que el dueño le dé acceso a Railway).
2. **New Project → Deploy from GitHub repo** y elegir `chibchaWeb`. Railway encuentra `railway.json` y construye con el Dockerfile. El primer despliegue falla porque aún no hay base de datos; es normal.
3. En el mismo proyecto: **+ Create → Database → PostgreSQL**.

### 2. Variables del servicio de la aplicación

En el servicio `chibchaWeb` → **Variables**, agregar (las de `${{Postgres...}}` se escriben tal cual; Railway las reemplaza por los datos de su PostgreSQL):

| Variable | Valor |
|---|---|
| `DB_URL` | `jdbc:postgresql://${{Postgres.PGHOST}}:${{Postgres.PGPORT}}/${{Postgres.PGDATABASE}}` |
| `DB_USER` | `${{Postgres.PGUSER}}` |
| `DB_PASSWORD` | `${{Postgres.PGPASSWORD}}` |
| `JWT_SECRETO` | Una frase larga cualquiera (32 caracteres o más); así las sesiones siguen abiertas cuando el servicio se reinicia |
| `ADMIN_PASSWORD` | La contraseña del administrador (8 caracteres o más, con una mayúscula y un número) |

### 3. Cargar el esquema y los datos de demostración

En el servicio **Postgres → Variables** están los datos de conexión pública: `RAILWAY_TCP_PROXY_DOMAIN` (servidor), `RAILWAY_TCP_PROXY_PORT` (puerto), `PGDATABASE`, `PGUSER` y `PGPASSWORD`. Abrir **SQL Shell (psql)** en el PC y responder sus preguntas con esos datos (servidor, base de datos, puerto, usuario y contraseña). Luego:

```
\encoding UTF8
\i C:/ruta/al/repo/chibchaWeb/backend/src/main/resources/db/schema.sql
\i C:/ruta/al/repo/chibchaWeb/backend/src/main/resources/db/datos-demo.sql
```

### 4. Publicar

1. En el servicio `chibchaWeb` → **Settings → Networking → Generate Domain**: queda una dirección `https://….up.railway.app`.
2. **Deployments → Redeploy** (o hacer un push a `main`). En los registros debe aparecer `Started ChibchaWebApplication`.
3. Entrar a la dirección con las cuentas de demostración (contraseña `Chibcha2026`) o con `admin@chibchaweb.co` y la contraseña de `ADMIN_PASSWORD`.

Cada push a `main` vuelve a desplegar. En el plan gratuito el servicio se duerme tras unos minutos sin uso y la primera visita después tarda unos segundos en despertarlo; la memoria de Java ya está ajustada para los 0,5 GB de ese plan. Si cambia `schema.sql`, hay que aplicar el cambio también en la base de Railway.

## Plan de implementación

Se implementa por pasos; cada paso es un commit en `main`.

| Paso | Contenido | Estado |
|---|---|---|
| 0 | Base: DDL, configuración del backend, estilos y estructura del frontend | Hecho |
| 1 | Seguridad: AUTH-01 a 03 y GDU | Hecho |
| 2a | Gestión de perfiles de negocio (gestor): GDP-00 a 12, con tarjeta (GDC-04) y planes de hosting | Hecho |
| 2b | Perfil del cliente: GDC-00 a 03 (con GDC-04 y el bloqueo por tarjetas rechazadas) | Hecho |
| 2c | Consultas y búsquedas del empleado: CONS-00 a 04 | Hecho |
| 3 | Pagos: PAG-01 a 04 (cliente y distribuidor) | Hecho |
| 4 | Dominios: DOM-00 a 07 (solicitudes del cliente y su atención por el empleado) | Hecho |
| 5 | Comisiones: COM-01 y 02 (cheques por periodo cerrado) | Hecho |
| 6 | Soporte: TICK-01 a 06 (tickets del cliente y su atención por niveles) | Hecho |

Las pantallas del frontend deben verse igual que los mockups de la guía de diseño de interfaz. Los estilos comunes (colores, tipografía, botones, campos, tablas, modales) están en `frontend/src/styles.css`; las pantallas los reutilizan en lugar de definir estilos propios.

## Autores

- Carlos Enrique Sangronis Ricardo — 20241020040
- Leonardo Rodríguez Salas — 20231020150
