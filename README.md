# ChibchaWeb

Sistema de gestión de hosting y dominios web. Proyecto de Fundamentos de Ingeniería de Software, Universidad Distrital Francisco José de Caldas.

- **Backend:** Java con Spring Boot (`backend/`).
- **Frontend:** Angular (`frontend/`).
- **Base de datos:** PostgreSQL.

## Estructura

```
chibchaweb/
├── backend/                         Proyecto Spring Boot (Maven)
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
│       ├── core/                    Guards, interceptores y servicios globales (sesión)
│       ├── shared/                  Componentes reutilizables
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

## Ejecutar el backend

```
cd backend
./mvnw spring-boot:run
```

## Crear el proyecto Angular

La carpeta `frontend/src/app` ya tiene la estructura de módulos. Para generar el resto del proyecto sin borrarla:

```
cd frontend
ng new chibchaweb --directory . --skip-git
```

El comando crea los archivos de Angular junto a las carpetas `core`, `shared` y `features`, sin borrarlas.

## Autores

- Carlos Enrique Sangronis Ricardo — 20241020040
- Leonardo Rodríguez Salas — 20231020150
