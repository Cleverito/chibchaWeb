# Plan de pruebas final

Pruebas manuales para hacer cuando el sistema esté completo, sobre el último commit y con los datos de demostración cargados. Cada paso del plan de implementación agrega aquí sus pruebas.

Para cada prueba se anota el resultado: ✅ funciona, ❌ falla (con la captura y el número de la prueba).

## Antes de empezar

1. `git pull` con el backend, `ng serve` y los editores cerrados.
2. Recrear la base de datos (ver README) y cargar `datos-demo.sql`. Todas las cuentas de demostración tienen la contraseña `Chibcha2026`; el README tiene la tabla de cuentas.
3. Arrancar el backend y el frontend.
4. Tener a la vista la consola del backend: ahí salen la contraseña del administrador, los correos simulados (contraseñas temporales y códigos de recuperación) y las respuestas de la entidad financiera simulada.

Datos útiles:

| Dato | Valor |
|---|---|
| Tarjeta que la entidad simulada **aprueba** | Cualquier número con los dígitos de su franquicia, por ejemplo `4716 3302 8812 5503` (Visa) |
| Tarjeta que la entidad simulada **rechaza al registrarla** | Cualquier número terminado en `0000`, por ejemplo `4716 3302 8812 0000` |
| Tarjeta que se registra pero **rechaza el cobro** | Cualquier número terminado en `9999` ("Fondos insuficientes") |
| Tarifa por dominio (distribuidores) | $35.000 desde el 1 de julio de 2026 |
| Vencimiento válido | Un mes futuro, por ejemplo `11/29` |
| Precios de los planes (mensual) | Plata $40.000 · Oro $80.000 · Platino $150.000 |

---

## Paso 1 — Seguridad (AUTH y GDU)

### AUTH-01 / AUTH-02 Iniciar sesión

| N.º | Prueba | Resultado esperado | Fig. |
|---|---|---|---|
| 1.1 | Iniciar sesión con los campos vacíos | Los dos campos marcados con su mensaje | 91 |
| 1.2 | Correo existente y contraseña incorrecta | "Usuario o contraseña incorrectos" con "Te quedan 4 intentos" | 92 |
| 1.3 | Correo que no existe | "Usuario o contraseña incorrectos" sin contar intentos | 92 |
| 1.4 | Cinco contraseñas incorrectas seguidas | "Cuenta suspendida temporalmente" con cuenta regresiva de 5 minutos | 93 |
| 1.5 | Contraseña correcta durante el bloqueo | Sigue bloqueada hasta que pasen los 5 minutos | 93 |
| 1.6 | Contraseña correcta | Ventana "Hola, …" con el rol y entrada al panel del rol | 94 |
| 1.7 | Entrar con una cuenta suspendida por el administrador | "Cuenta suspendida" | — |
| 1.8 | Con una sesión de empleado, escribir `localhost:4200/admin/usuarios` | Regresa al inicio de su rol | — |
| 1.9 | Cerrar sesión y usar "atrás" en el navegador | Pide iniciar sesión de nuevo | — |

### AUTH-03 Recuperar contraseña

| N.º | Prueba | Resultado esperado | Fig. |
|---|---|---|---|
| 1.10 | Pedir el código con un correo registrado | Pasa a "Revisa tu correo"; el código sale en la consola (CORREO SIMULADO) | 95, 96 |
| 1.11 | Pedir el código con un correo no registrado | Pasa igual a "Revisa tu correo" (no revela si existe) y no sale correo en la consola | 96 |
| 1.12 | Código incorrecto | "Código no válido" | 97 |
| 1.13 | "Reenviar código" y usar el código anterior | El código anterior ya no sirve | 97 |
| 1.14 | Código correcto | Pasa a "Crea una nueva contraseña" | 98 |
| 1.15 | Contraseña sin mayúscula ni número | "La contraseña no cumple los requisitos" indicando lo que falta | 99 |
| 1.16 | Contraseñas que no coinciden | El requisito "Ambas contraseñas coinciden" sin marcar y error en el campo | 98 |
| 1.17 | Contraseña válida | "Contraseña restablecida"; se puede entrar con la nueva | 100 |

### GDU Gestión de usuarios (administrador)

| N.º | Prueba | Resultado esperado | Fig. |
|---|---|---|---|
| 1.18 | Panel del administrador | Cifras de cuentas, perfiles por completar, suspendidas y las 3 cuentas más recientes | 78 |
| 1.19 | Crear un empleado con rol Soporte técnico | "Usuario creado"; contraseña temporal en la consola | 80, 81, 83 |
| 1.20 | Crear un cliente y un distribuidor | El rol queda fijo según el tipo de perfil | 81 |
| 1.21 | Crear un usuario con un correo existente (con mayúsculas distintas) | "El usuario ya existe" | 82 |
| 1.22 | Buscar por parte del correo y filtrar por rol | Solo las cuentas que coinciden; "Mostrando N de M" | 79 |
| 1.23 | Consultar un usuario | Credenciales, rol y estado, perfil de negocio asociado | 84 |
| 1.24 | Modificar rol entre roles de empleado | "Cambios guardados"; "Valor anterior" mientras se edita | 85 |
| 1.25 | Modificar el correo por uno de otra cuenta | "Datos de acceso en uso" | 86 |
| 1.26 | Suspender una cuenta | Insignia "Suspendida"; esa cuenta no puede entrar | 79 |
| 1.27 | Eliminar una cuenta | Confirmación y "Usuario eliminado" con la hora; ya no aparece en la lista | 87, 88 |
| 1.28 | El administrador intenta modificar o eliminar su propia cuenta | No aparecen las opciones | 79 |

## Paso 2a — Gestión de perfiles de negocio (gestor de perfiles, GDP)

Preparación: crear con el administrador un gestor de perfiles, un empleado de soporte técnico, un distribuidor y un cliente; entrar con el gestor.

| N.º | Prueba | Resultado esperado | Fig. |
|---|---|---|---|
| 2.1 | Panel del gestor | Perfiles por completar, activos por tipo, modificaciones del mes y lista de pendientes | 50 |
| 2.2 | Pestañas Empleados / Distribuidores / Clientes y búsqueda | Columnas de cada tipo; pendientes primero; pie "N perfiles · M por completar" | 51 |
| 2.3 | Completar empleado con letras en el documento y teléfono corto | "Hay datos con formato incorrecto" con los campos y sus reglas; campos marcados | 53 |
| 2.4 | Completar empleado de soporte sin nivel | Error "Obligatorio para soporte técnico" | 52 |
| 2.5 | Completar empleado con datos correctos | "Perfil de empleado creado" con cargo, nivel y estado Activo | 54 |
| 2.6 | Completar otro perfil con un documento ya usado | "El perfil ya existe" | — |
| 2.7 | Entrar con el empleado de soporte | La barra superior muestra "Soporte técnico · Nivel N" | — |
| 2.8 | Modificar empleado: teléfono y nivel | "Valor anterior" bajo los campos; documento y fecha de ingreso bloqueados | 55 |
| 2.9 | Consultar el empleado | Datos, datos laborales e historial ("Teléfono actualizado, Nivel 1 → Nivel 2 · L. Méndez") | 56 |
| 2.10 | Completar distribuidor con tarjeta terminada en 0000 | "No pudimos validar la tarjeta"; el perfil sigue pendiente | — |
| 2.11 | Completar distribuidor con tarjeta válida | "Perfil de distribuidor creado" con categoría Básico, 10 % y la tarjeta | 59 |
| 2.12 | Modificar distribuidor: dominios tramitados a 101 | Aviso del umbral; al guardar "Básico → Premium" y "10 % → 15 %" | 60, 61 |
| 2.13 | Consultar distribuidor | Categoría vigente, "Premium desde", tarjeta asociada | 62 |
| 2.14 | Completar cliente: datos, sitio web, plan y periodicidad | "Perfil de cliente creado" con plan y sitio | 64 |
| 2.15 | Completar cliente con un dominio ya registrado | "El dominio ya está registrado" | — |
| 2.16 | Modificar cliente: cambiar plan y periodicidad | "Valor anterior" y "Perfil de cliente actualizado" | 65 |
| 2.17 | Guardar con el backend apagado | "No fue posible guardar los cambios" | 66 |
| 2.18 | Consultar cliente | Plan, próximo vencimiento, medio de pago, sitio y dominios | 67 |
| 2.19 | Eliminar empleado | Confirmación con documento, cargo y cuenta; resultado con perfil Inactivo, cuenta Suspendida y sesiones cerradas | 57, 58 |
| 2.20 | Eliminar distribuidor | Confirmación con NIT y categoría | 63 |
| 2.21 | Eliminar cliente con origen "Solicitud del cliente" y referencia | Confirmación con plan y sitio; el historial guarda el origen | 68 |
| 2.22 | Entrar con una cuenta cuyo perfil fue eliminado | "Cuenta suspendida" | — |
| 2.23 | Con la sesión del gestor, escribir `localhost:4200/admin/usuarios` | Regresa al inicio del gestor | — |

## Paso 2b — Perfil del cliente (GDC)

Preparación: crear con el administrador un cliente nuevo y entrar con él (contraseña temporal en la consola).

| N.º | Prueba | Resultado esperado | Fig. |
|---|---|---|---|
| 2b.1 | Primer ingreso del cliente | Lleva a "Completa tu perfil", con la barra sin menú | 11 |
| 2b.2 | Escribir `localhost:4200/cliente/perfil` con el perfil sin completar | Regresa a "Completa tu perfil" | 11 |
| 2b.3 | Enviar con el teléfono corto y sin código postal | Mensajes bajo cada campo ("Ingresa un número de 10 dígitos…"), sin ventana | 16 |
| 2b.4 | Enviar con datos válidos | Ventana "Validando tus datos" mientras responde la entidad | 12 |
| 2b.5 | Tarjeta terminada en 0000 | "No pudimos validar tu tarjeta" con los últimos 4 dígitos y "Te quedan 4 intentos"; el perfil no se guarda | 13 |
| 2b.6 | Cinco tarjetas rechazadas seguidas | "Cuenta suspendida temporalmente"; durante 5 minutos tampoco puede iniciar sesión | 13 |
| 2b.7 | Tarjeta válida | "¡Tu perfil quedó registrado!" y entra al panel con el menú completo | 14 |
| 2b.8 | Panel del cliente sin plan asignado | "Próximo pago" y "Plan de hosting" indican que el plan lo asigna el gestor | 10 |
| 2b.9 | El gestor asigna un plan (GDP-10) y el cliente vuelve a su panel | Próximo pago con el monto y la fecha; plan y periodicidad | 10 |
| 2b.10 | Mi perfil | Datos personales, dirección, sitio web, tarjeta enmascarada y plan | 15 |
| 2b.11 | Modificar perfil: teléfono y dirección | "Cambios guardados"; el documento no se puede cambiar | 16 |
| 2b.12 | Modificar perfil: "Reemplazar tarjeta" con una tarjeta válida | La tarjeta nueva aparece en Mi perfil; la anterior queda inactiva | 16 |
| 2b.13 | "Reemplazar tarjeta" y luego "Conservar tarjeta actual" | Se guarda sin pedir los datos de la tarjeta | 16 |
| 2b.14 | El cliente intenta abrir `localhost:4200/gestor/perfiles` | Regresa a su inicio | — |

## Paso 2c — Consultas y búsquedas (empleado, CONS)

Preparación: tener perfiles completos de los tres tipos (pasos 2a y 2b) y entrar con una cuenta de rol Empleado.

| N.º | Prueba | Resultado esperado | Fig. |
|---|---|---|---|
| 2c.1 | Panel del empleado | Tres cifras (se llenan en los pasos de Dominios y Comisiones) y accesos rápidos | 33 |
| 2c.2 | Búsquedas sin elegir tipo | Tres opciones: Buscar cliente, empleado y distribuidor | 34 |
| 2c.3 | Buscar con el campo vacío | "Ingresa un criterio de búsqueda." bajo el campo; no busca | 35 |
| 2c.4 | Buscar clientes por parte del apellido | Tabla con nombre, documento, correo de contacto, plan y estado; "N clientes encontrados" | 35 |
| 2c.5 | Buscar empleados por cargo ("soporte") | Tabla con cargo y nivel de soporte | 36 |
| 2c.6 | Buscar distribuidores por NIT sin puntos | Encuentra el distribuidor; tabla con categoría y dominios | 37 |
| 2c.7 | Buscar un nombre que no existe | "No se encontraron clientes" con el criterio entre comillas | 38 |
| 2c.8 | Un perfil inactivo aparece con insignia gris "Inactivo"; uno sin completar no aparece | — | 35 |
| 2c.9 | "Ver detalles" de un cliente | Datos, servicio de hosting, sitio web y pago; insignia "Solo lectura"; sin botones de modificar | 39 |
| 2c.10 | "Resultados de búsqueda" desde el detalle | Vuelve a la misma pestaña y criterio | 39 |
| 2c.11 | Con la sesión del empleado, abrir `localhost:4200/gestor/perfiles` | Regresa a su inicio | — |

## Paso 3 — Pagos (PAG)

Preparación: un cliente con perfil completo, tarjeta y plan asignado por el gestor (el primer vencimiento es el día en que se asigna el plan), y un distribuidor con tarjeta al que el gestor le registró dominios tramitados (GDP-06).

| N.º | Prueba | Resultado esperado | Fig. |
|---|---|---|---|
| 3.1 | Cliente sin plan asignado entra a Pagos | Mensaje de que el gestor asigna el plan | — |
| 3.2 | Cliente con plan entra a Pagos | Monto, fecha límite, plan, periodicidad, periodo que cubre y tarjeta asociada | 17 |
| 3.3 | "Pagar ahora" | Pantalla "Confirmar pago" con el resumen y la tarjeta | 18 |
| 3.4 | "Confirmar pago" | Ventana "Validando tu transacción" | 19 |
| 3.5 | Pago con tarjeta válida | "Pago exitoso" con código de autorización y el próximo vencimiento un periodo después | 20 |
| 3.6 | Volver a Pagos después de pagar | "Tu plan está al día…" y el botón desactivado | 17 |
| 3.7 | Panel del cliente después de pagar | "Próximo pago" con la fecha nueva | 10 |
| 3.8 | Reemplazar la tarjeta por una terminada en 9999 (con el plan por vencer) y pagar | "Pago fallido · Fondos insuficientes"; el vencimiento no cambia | 21 |
| 3.9 | Consola del backend durante un pago | Línea `ENTIDAD FINANCIERA SIMULADA: cobro de …` | — |
| 3.10 | Panel del distribuidor | Monto pendiente, categoría con comisión, dominios tramitados | 26 |
| 3.11 | Pagos del distribuidor | Dominios pendientes × $35.000 y la tarjeta asociada | 27 |
| 3.12 | "Realizar pago" | "¿Confirmas el pago?" con monto, tarjeta y dominios | 28 |
| 3.13 | Confirmar | "Validando tu transacción" y luego "Pago exitoso" con los dominios facturados y saldo $0 | 29, 30 |
| 3.14 | Pagos del distribuidor sin dominios pendientes | "No tienes dominios tramitados pendientes de facturar" y el botón desactivado | 27 |
| 3.15 | Distribuidor con tarjeta terminada en 9999 | "Transacción fallida"; los dominios siguen pendientes | 31 |
| 3.16 | En psql: `SELECT tipo_pago, estado, monto, codigo_autorizacion, motivo_rechazo FROM pago;` | Un registro por intento, aprobados y fallidos | — |
| 3.17 | El cliente abre `localhost:4200/distribuidor/pagos` | Regresa a su inicio | — |

## Paso 4 — Gestión de dominios (DOM)

Preparación: un cliente con perfil completo y una cuenta de empleado con perfil completo (el gestor completa los dos).

| N.º | Prueba | Resultado esperado | Fig. |
|---|---|---|---|
| 4.1 | Cliente: menú Dominios | Pestaña "Solicitar registro" con tres opciones, extensión, datos del titular tomados del perfil y aviso | 22 |
| 4.2 | Enviar sin escribir ninguna opción | "Escribe al menos una opción de dominio" bajo la opción 1; no se envía | 22 |
| 4.3 | Opción con espacio o punto (`tienda camila`) | "Usa solo letras, números y guiones…" bajo esa opción | 22 |
| 4.4 | Dos opciones iguales con la misma extensión | "Esta opción ya está en la lista" en la repetida | 22 |
| 4.5 | `tiendacamila` + .co y `camilaherrera` + .com → Enviar solicitud | "Solicitud registrada" con número SD-…, tipo Registro, las dos opciones, fecha y estado Pendiente | 24 |
| 4.6 | "Nueva solicitud" | Formulario vacío | 22 |
| 4.7 | Pestaña "Solicitar transferencia" | Nombre del dominio, código de autorización con ayuda (EPP) y datos del titular | 23 |
| 4.8 | Transferencia con `mariaruiz` y código vacío | "Ingresa un dominio válido…" y "Este campo es obligatorio." | 23 |
| 4.9 | Transferencia de `tiendacamila.net` con código `9Kx#p2Rt7Lm` | "Solicitud registrada" de tipo Transferencia | 24 |
| 4.10 | Accesos rápidos del panel del cliente | "Solicitar registro" abre la primera pestaña y "Solicitar transferencia" la segunda | 10 |
| 4.11 | Empleado: panel | "Solicitudes pendientes" con el total y cuántas son de registro y de transferencia | 33 |
| 4.12 | Gestión de dominios | Pestaña "Pendientes (n)" con solicitud, tipo, dominio (+n opciones), cliente, fecha y estado | 40 |
| 4.13 | "Ver solicitud" de un registro | Opciones "Por verificar", datos del solicitante y "Atender solicitud" | 41 |
| 4.14 | "Atender solicitud" | La opción 1 tiene "No disponible" y "Disponible"; "Aceptar solicitud" desactivado | 42 |
| 4.15 | Marcar la opción 1 "No disponible" y la 2 "Disponible" | 1 tachada "No disponible — descartada", 2 "Disponible — seleccionada" y el texto "Verificación completada…" | 42 |
| 4.16 | "Aceptar solicitud" | "Enviando al registrador" y luego "Solicitud enviada al registrador" con el XML generado | 45, 46 |
| 4.17 | Consola del backend | Línea `REGISTRADOR DE DOMINIOS SIMULADO` con el mismo XML | — |
| 4.18 | Pestaña "Enviadas" → ver la solicitud | Insignia Enviada, quién la atendió, dominio enviado y XML; sin botón de atender | 41 |
| 4.19 | Atender la transferencia | Dominio y código completos; "Aceptar" solo se activa con "Sí, es transferible" | 43 |
| 4.20 | Marcar "No es transferible" → "Rechazar solicitud" | Ventana con el motivo sugerido; al confirmar, "Solicitud rechazada" | 44 |
| 4.21 | Registro con todas las opciones descartadas → "Rechazar solicitud" | Motivo sugerido "Ninguna de las … opciones solicitadas está disponible." | 44 |
| 4.22 | Rechazar con el motivo vacío | "Escribe el motivo del rechazo." y la ventana sigue abierta | 44 |
| 4.23 | El cliente solicita otra vez un dominio ya enviado | "Este dominio ya está registrado en ChibchaWeb." en esa opción | 22 |
| 4.24 | Panel del empleado después de enviar | "Solicitudes enviadas" suma 1 (este mes) | 33 |
| 4.25 | En psql: `SELECT id_solicitud, tipo_tramite, estado, motivo_rechazo FROM solicitud_dominio;` y `SELECT * FROM dominio_tramitado;` | Estados PENDIENTE, ENVIADA y RECHAZADA; un dominio tramitado por solicitud enviada | — |
| 4.26 | El cliente abre `localhost:4200/empleado/dominios` | Regresa a su inicio | — |

## Paso 5 — Comisiones (COM)

Preparación: los datos de demostración traen pagos de dominios del mes pasado (4 distribuidores, total $332.500 de comisión) y comisiones de hace dos meses ya pagadas. Los pagos que se hagan durante las pruebas caen en el mes en curso, que todavía no se puede cerrar; para incluirlos, pásalos al mes anterior en psql:

```
UPDATE pago SET fecha = fecha - INTERVAL '1 month' WHERE tipo_pago = 'DOMINIOS' AND estado = 'APROBADO' AND fecha >= date_trunc('month', CURRENT_DATE);
```

| N.º | Prueba | Resultado esperado | Fig. |
|---|---|---|---|
| 5.1 | Panel del empleado | "Comisiones pendientes": distribuidores del mes anterior y "Periodo: …" | 33 |
| 5.2 | Comisiones | Selector con los últimos 12 meses cerrados (el mes anterior elegido) y la tabla de ese mes | 47 |
| 5.3 | Revisar una fila | Facturado por dominios = suma de sus pagos aprobados del mes; 10 % Básico o 15 % Premium; comisión = facturado × porcentaje | 47 |
| 5.4 | Pie de la tabla | "n distribuidores · Total a pagar: $… COP" | 47 |
| 5.5 | Elegir un mes sin pagos → "Consultar comisiones" | Ventana "No hay comisiones pendientes" con el nombre del periodo; la tabla desaparece | 49 |
| 5.6 | Volver al mes con pagos → "Generar cheques del periodo" | Ventana "Cheques generados" con un folio CHQ-año-número por distribuidor y el total | 48 |
| 5.7 | Aceptar | La tabla muestra las comisiones como "Pagada" y "Las comisiones de … ya se pagaron"; el botón queda desactivado | 47 |
| 5.8 | Panel del empleado | "Comisiones pendientes" en 0 para ese periodo | 33 |
| 5.9 | En psql: `SELECT folio, nombre_beneficiario, monto, fecha_emision FROM cheque;` y `SELECT estado FROM comision;` | Un cheque por distribuidor y las comisiones en PAGADA | — |
| 5.10 | Volver a generar el mismo periodo (por ejemplo con dos pestañas abiertas) | "No hay comisiones pendientes": no se paga dos veces | 49 |
| 5.11 | Un pago fallido (tarjeta 9999) en el periodo | No suma al facturado | 47 |
| 5.12 | El cliente abre `localhost:4200/empleado/comisiones` | Regresa a su inicio | — |

## Paso 6 — Soporte técnico (TICK)

Preparación: con los datos de demostración, `camila.herrera@correo.com` como cliente y `sofia.castro` (Nivel 1), `julian.pardo` (Nivel 2) y `ricardo.salazar` (Nivel 3) como soporte.

| N.º | Prueba | Resultado esperado | Fig. |
|---|---|---|---|
| 6.1 | Cliente: menú Soporte | Pestaña "Registrar ticket" con sus sitios web, asunto, descripción y el aviso del Nivel 1 | 25 |
| 6.2 | "Registrar ticket" con asunto y descripción vacíos | "Este campo es obligatorio." en los dos campos | 25 |
| 6.3 | Registrar un ticket completo | Ventana "Ticket registrado" con #TK-…; "Ver mis tickets" lo muestra elegido | 25 |
| 6.4 | Mis tickets | Tabla con ticket, asunto, sitio, fecha, nivel y estado "Abierto"; seguimiento con "Ticket registrado" | 25 |
| 6.5 | Panel del cliente | "Tickets de soporte: 1 abierto · #TK-… · Abierto · Nivel 1" | 10 |
| 6.6 | Técnico Nivel 1: panel | Por atender en tu nivel, sin resolver por nivel y resueltos del mes; tabla de los tickets de su nivel | 69 |
| 6.7 | Tickets | Todos con pestañas por nivel y filtro de estado; las filas de su nivel resaltadas | 70 |
| 6.8 | "Ver detalle" del ticket | Datos, mensaje del cliente e historial; botones activos | 71 |
| 6.9 | "Atender ticket" | Pantalla de atención; en el historial aparece "En atención · Soporte Nivel 1" | 73 |
| 6.10 | "No, escalar a Nivel 2" con el diagnóstico vacío | "Escribe el diagnóstico…"; no se guarda | 75 |
| 6.11 | Escalar con diagnóstico | Ventana "Ticket escalado" con Nivel 1 → Nivel 2 | 76 |
| 6.12 | El técnico Nivel 1 abre el ticket escalado | Aviso con candado "asignado al Nivel 2" y botones desactivados | 72 |
| 6.13 | Cliente: Mis tickets | Estado "Escalado", nivel 2 y "Escalado a Nivel 2 · Soporte Nivel 1" con el diagnóstico | 25 |
| 6.14 | Técnico Nivel 2: atender y resolver con la solución | Ventana "Ticket resuelto" con quién lo atendió y la fecha | 74 |
| 6.15 | Cliente: Mis tickets | Estado "Resuelto" y la solución en el seguimiento; el panel ya no lo cuenta como abierto | 25 |
| 6.16 | Escalar un ticket hasta el Nivel 3 y, como técnico Nivel 3, pulsar "Escalar a siguiente nivel" | "No es posible escalar el ticket": el Nivel 3 es el último (decisión 23) | — |
| 6.17 | Detener el backend con la pantalla de atención abierta y pulsar "Resolver ticket" | "No fue posible guardar el ticket"; el ticket conserva su estado | 77 |
| 6.18 | En psql: `SELECT id_ticket, estado, nivel_actual FROM ticket;` y `SELECT tipo_accion, nivel, comentario FROM seguimiento_ticket;` | Estados y seguimientos ATENCION, ESCALAMIENTO y RESOLUCION | — |
| 6.19 | El cliente abre `localhost:4200/soporte/tickets` | Regresa a su inicio | — |
