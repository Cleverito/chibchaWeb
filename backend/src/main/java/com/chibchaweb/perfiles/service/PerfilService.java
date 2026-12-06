package com.chibchaweb.perfiles.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.chibchaweb.comun.excepcion.ErrorNegocio;
import com.chibchaweb.comun.excepcion.RecursoNoEncontrado;
import com.chibchaweb.hosting.domain.NombrePlan;
import com.chibchaweb.hosting.domain.Periodicidad;
import com.chibchaweb.hosting.domain.SitioWeb;
import com.chibchaweb.hosting.dto.SitioWebResponse;
import com.chibchaweb.hosting.service.PlanHostingService;
import com.chibchaweb.hosting.service.SitioWebService;
import com.chibchaweb.pagos.service.MedioPagoService;
import com.chibchaweb.perfiles.domain.CategoriaDistribuidor;
import com.chibchaweb.perfiles.domain.DatosPerfil;
import com.chibchaweb.perfiles.domain.Direccion;
import com.chibchaweb.perfiles.domain.EstadoPerfil;
import com.chibchaweb.perfiles.domain.FabricaPerfil;
import com.chibchaweb.perfiles.domain.NivelSoporte;
import com.chibchaweb.perfiles.domain.Perfil;
import com.chibchaweb.perfiles.domain.PerfilCliente;
import com.chibchaweb.perfiles.domain.PerfilDistribuidor;
import com.chibchaweb.perfiles.domain.PerfilEmpleado;
import com.chibchaweb.perfiles.domain.TipoPerfil;
import com.chibchaweb.perfiles.dto.DatosPerfilRequest;
import com.chibchaweb.perfiles.dto.InhabilitarPerfilRequest;
import com.chibchaweb.perfiles.dto.PerfilAsociadoResponse;
import com.chibchaweb.perfiles.dto.PerfilClienteRequest;
import com.chibchaweb.perfiles.dto.PerfilDetalleResponse;
import com.chibchaweb.perfiles.dto.PerfilDistribuidorRequest;
import com.chibchaweb.perfiles.dto.PerfilEmpleadoRequest;
import com.chibchaweb.perfiles.dto.PerfilInhabilitadoResponse;
import com.chibchaweb.perfiles.dto.PerfilResumenResponse;
import com.chibchaweb.perfiles.dto.ResumenPerfilesResponse;
import com.chibchaweb.perfiles.repository.PerfilRepository;
import com.chibchaweb.seguridad.domain.GeneradorToken;
import com.chibchaweb.seguridad.domain.RegistroAuditoria;
import com.chibchaweb.seguridad.domain.Usuario;
import com.chibchaweb.seguridad.service.AuditoriaService;

/**
 * Casos de uso del módulo de Perfiles: crear el perfil vacío (GDU-01) y la
 * gestión de perfiles de negocio del gestor (GDP-00 a GDP-12).
 *
 * <p>Este servicio no depende de UsuarioService: para suspender la cuenta al
 * inhabilitar el perfil usa directamente el objeto Usuario del perfil. Así
 * los servicios de los dos módulos no se llaman entre sí en círculo. La
 * tarjeta, el sitio web y el plan los registran los servicios de Pagos y
 * Hosting; aquí solo se coordinan, todo en una misma transacción.
 */
@Service
public class PerfilService {

    static final String COMPLETAR = "COMPLETAR_PERFIL";
    static final String MODIFICAR = "MODIFICAR_PERFIL";
    static final String INHABILITAR = "INHABILITAR_PERFIL";

    private final PerfilRepository perfilRepository;
    private final AuditoriaService auditoriaService;
    private final MedioPagoService medioPagoService;
    private final SitioWebService sitioWebService;
    private final PlanHostingService planHostingService;
    private final GeneradorToken generadorToken;
    private final FabricaPerfil fabricaPerfil = new FabricaPerfil();

    public PerfilService(PerfilRepository perfilRepository, AuditoriaService auditoriaService,
                         MedioPagoService medioPagoService, SitioWebService sitioWebService,
                         PlanHostingService planHostingService, GeneradorToken generadorToken) {
        this.perfilRepository = perfilRepository;
        this.auditoriaService = auditoriaService;
        this.medioPagoService = medioPagoService;
        this.sitioWebService = sitioWebService;
        this.planHostingService = planHostingService;
        this.generadorToken = generadorToken;
    }

    // ------------------------------------------------------------ GDU (paso 1)

    /** GDU-01: perfil vacío del tipo que corresponde al rol, pendiente de completar. */
    @Transactional
    public Long crearPerfilVacio(Usuario usuario) {
        Perfil perfil = fabricaPerfil.crearVacio(usuario);
        return perfilRepository.save(perfil).getIdPerfil();
    }

    @Transactional(readOnly = true)
    public Optional<PerfilAsociadoResponse> perfilDeUsuario(Long idUsuario) {
        return perfilRepository.buscarPorUsuario(idUsuario).map(PerfilService::aResumen);
    }

    /** Perfiles de varias cuentas a la vez (idUsuario → perfil), para los listados. */
    @Transactional(readOnly = true)
    public Map<Long, PerfilAsociadoResponse> perfilesDeUsuarios(Collection<Long> idsUsuario) {
        if (idsUsuario.isEmpty()) {
            return Map.of();
        }
        List<Perfil> perfiles = perfilRepository.buscarPorUsuarios(idsUsuario);
        return perfiles.stream().collect(Collectors.toMap(p -> p.getUsuario().getIdUsuario(),
                PerfilService::aResumen, (a, b) -> a));
    }

    /** "Nivel 2" para un empleado de soporte técnico; null en los demás casos. */
    @Transactional(readOnly = true)
    public String detalleRol(Long idUsuario) {
        return perfilRepository.buscarPorUsuario(idUsuario)
                .filter(PerfilEmpleado.class::isInstance)
                .map(PerfilEmpleado.class::cast)
                .map(PerfilEmpleado::descripcionNivel)
                .orElse(null);
    }

    /**
     * Inhabilita el perfil y suspende la cuenta asociada (decisión 13).
     * GDU-04 lo usa antes de eliminar la cuenta; el historial lo registra UsuarioService.
     */
    @Transactional
    public void inhabilitarPerfil(Long idPerfil) {
        Perfil perfil = buscar(idPerfil);
        perfil.desactivar();
        perfil.getUsuario().suspender();
    }

    // ------------------------------------------------------- GDP-00 y listas

    /** Panel principal del gestor: cifras y cuentas pendientes por completar. */
    @Transactional(readOnly = true)
    public ResumenPerfilesResponse resumenGestor() {
        List<Perfil> perfiles = perfilRepository.listarVisibles();
        List<PerfilResumenResponse> pendientes = perfiles.stream()
                .filter(Perfil::estaPendiente)
                .sorted(Comparator.comparing(Perfil::getFechaCreacion))
                .map(PerfilService::aFila)
                .toList();
        long empleados = contarActivos(perfiles, TipoPerfil.EMPLEADO);
        long distribuidores = contarActivos(perfiles, TipoPerfil.DISTRIBUIDOR);
        long clientes = contarActivos(perfiles, TipoPerfil.CLIENTE);
        LocalDateTime inicioMes = LocalDate.now().withDayOfMonth(1).atStartOfDay();
        long modificaciones = auditoriaService.contarAcciones(List.of(COMPLETAR, MODIFICAR, INHABILITAR), inicioMes);
        return new ResumenPerfilesResponse(pendientes.size(), empleados + distribuidores + clientes, empleados,
                distribuidores, clientes, modificaciones, pendientes);
    }

    /**
     * Perfiles de un tipo, filtrados por nombre, documento, cargo o correo de
     * la cuenta. Primero los pendientes, luego por nombre.
     */
    @Transactional(readOnly = true)
    public List<PerfilResumenResponse> listarPerfiles(TipoPerfil tipo, String texto) {
        String buscado = texto == null ? "" : texto.trim().toLowerCase(Locale.ROOT);
        return perfilRepository.listarVisibles().stream()
                .filter(p -> tipo == null || p.tipo() == tipo)
                .map(PerfilService::aFila)
                .filter(fila -> buscado.isEmpty() || coincide(fila, buscado))
                .sorted(Comparator.comparing((PerfilResumenResponse f) -> f.estado() != EstadoPerfil.PENDIENTE_COMPLETAR)
                        .thenComparing(f -> f.nombre() == null ? "" : f.nombre().toLowerCase(Locale.ROOT)))
                .toList();
    }

    /**
     * CONS-01, CONS-02 y CONS-03: un solo método con el tipo como parámetro.
     * El criterio es obligatorio y los perfiles sin completar no aparecen,
     * porque todavía no tienen datos que consultar.
     */
    @Transactional(readOnly = true)
    public List<PerfilResumenResponse> buscarPerfiles(TipoPerfil tipo, String criterio) {
        if (tipo == null) {
            throw new ErrorNegocio("CRITERIO_VACIO", "Elige el tipo de perfil que quieres consultar.");
        }
        if (criterio == null || criterio.isBlank()) {
            throw new ErrorNegocio("CRITERIO_VACIO", "Ingresa un criterio de búsqueda.");
        }
        return listarPerfiles(tipo, criterio).stream()
                .filter(fila -> fila.estado() != EstadoPerfil.PENDIENTE_COMPLETAR)
                .toList();
    }

    /** CONS-04: detalle de solo lectura; no incluye el historial de modificaciones. */
    @Transactional(readOnly = true)
    public PerfilDetalleResponse consultarDetalleBusqueda(Long idPerfil) {
        Perfil perfil = buscar(idPerfil);
        if (perfil.estaPendiente()) {
            throw new RecursoNoEncontrado("El perfil aún no se ha completado.");
        }
        PerfilDetalleResponse d = aDetalle(perfil);
        return new PerfilDetalleResponse(d.idPerfil(), d.tipo(), d.estado(), d.titular(), d.cuenta(), d.datos(),
                d.empleado(), d.distribuidor(), d.cliente(), List.of());
    }

    /** GDP-03, GDP-07 y GDP-11. */
    @Transactional(readOnly = true)
    public PerfilDetalleResponse consultarPerfil(Long idPerfil) {
        return aDetalle(buscar(idPerfil));
    }

    // ------------------------------------------------------------- Empleado

    /** GDP-01 Completar perfil de empleado. */
    @Transactional
    public PerfilDetalleResponse completarPerfilEmpleado(Long idPerfil, PerfilEmpleadoRequest solicitud,
                                                         Long idGestor) {
        PerfilEmpleado perfil = buscar(idPerfil, PerfilEmpleado.class);
        DatosPerfil datos = aDatos(solicitud.datos());
        exigirDocumentoLibre(datos, idPerfil);
        perfil.completar(datos, solicitud.cargo(), solicitud.nivelSoporte(), solicitud.fechaIngreso());
        return guardarCompletado(perfil, idGestor);
    }

    /** GDP-02 Modificar perfil de empleado. */
    @Transactional
    public PerfilDetalleResponse modificarPerfilEmpleado(Long idPerfil, PerfilEmpleadoRequest solicitud,
                                                         Long idGestor) {
        PerfilEmpleado perfil = buscar(idPerfil, PerfilEmpleado.class);
        Map<String, String> antes = describir(perfil);
        perfil.modificar(aDatos(solicitud.datos()), solicitud.cargo(), solicitud.nivelSoporte());
        return guardarModificado(perfil, antes, idGestor);
    }

    // ---------------------------------------------------------- Distribuidor

    /** GDP-05 Completar perfil de distribuidor, con la tarjeta para el pago de dominios. */
    @Transactional
    public PerfilDetalleResponse completarPerfilDistribuidor(Long idPerfil, PerfilDistribuidorRequest solicitud,
                                                             Long idGestor) {
        PerfilDistribuidor perfil = buscar(idPerfil, PerfilDistribuidor.class);
        Map<String, String> faltantes = new LinkedHashMap<>();
        if (solicitud.tarjeta() == null) {
            faltantes.put("Tarjeta asociada", "Obligatorio");
        }
        DatosPerfil datos = aDatos(solicitud.datos());
        exigirDocumentoLibre(datos, idPerfil);
        validarJuntos(() -> perfil.completar(datos, solicitud.razonSocial(), solicitud.representanteLegal()),
                faltantes);
        medioPagoService.registrarTarjeta(idPerfil, solicitud.tarjeta());
        return guardarCompletado(perfil, idGestor);
    }

    /** GDP-06 Modificar perfil de distribuidor; recalcula la categoría con los dominios tramitados. */
    @Transactional
    public PerfilDetalleResponse modificarPerfilDistribuidor(Long idPerfil, PerfilDistribuidorRequest solicitud,
                                                             Long idGestor) {
        PerfilDistribuidor perfil = buscar(idPerfil, PerfilDistribuidor.class);
        Map<String, String> antes = describir(perfil);
        perfil.modificar(aDatos(solicitud.datos()), solicitud.razonSocial(), solicitud.representanteLegal(),
                solicitud.totalDominios());
        if (solicitud.tarjeta() != null) {
            medioPagoService.registrarTarjeta(idPerfil, solicitud.tarjeta());
        }
        return guardarModificado(perfil, antes, idGestor);
    }

    // --------------------------------------------------------------- Cliente

    /** GDP-09: el gestor completa el perfil de un cliente con su plan de hosting. */
    @Transactional
    public PerfilDetalleResponse completarPerfilCliente(Long idPerfil, PerfilClienteRequest solicitud,
                                                        Long idGestor) {
        return completarCliente(idPerfil, solicitud, idGestor, false);
    }

    /**
     * GDC-01: el cliente completa su propio perfil con su sitio web y su
     * tarjeta (GDC-04). El plan lo asigna el gestor de perfiles.
     */
    @Transactional
    public PerfilDetalleResponse completarPerfilPropio(Long idUsuario, PerfilClienteRequest solicitud) {
        PerfilClienteRequest sinPlan = new PerfilClienteRequest(solicitud.datos(), solicitud.sitioWeb(),
                solicitud.tarjeta(), null, null);
        return completarCliente(obtenerIdPerfil(idUsuario), sinPlan, idUsuario, true);
    }

    /** GDC-02: el cliente modifica su propio perfil; no puede cambiar su plan. */
    @Transactional
    public PerfilDetalleResponse modificarPerfilPropio(Long idUsuario, PerfilClienteRequest solicitud) {
        PerfilClienteRequest sinPlan = new PerfilClienteRequest(solicitud.datos(), solicitud.sitioWeb(),
                solicitud.tarjeta(), null, null);
        return modificarPerfilCliente(obtenerIdPerfil(idUsuario), sinPlan, idUsuario);
    }

    /** GDC-03: el perfil del cliente que tiene la sesión. */
    @Transactional(readOnly = true)
    public PerfilDetalleResponse consultarPerfilPropio(Long idUsuario) {
        return aDetalle(buscar(obtenerIdPerfil(idUsuario)));
    }

    /**
     * El perfil de una cuenta como objeto de dominio, para los módulos que
     * necesitan calcular o aplicar efectos sobre él (Pagos). Exige que esté activo.
     */
    @Transactional(readOnly = true)
    public <T extends Perfil> T obtenerPerfilActivo(Long idUsuario, Class<T> tipo) {
        T perfil = buscar(obtenerIdPerfil(idUsuario), tipo);
        if (!perfil.estaActivo()) {
            throw new ErrorNegocio("PERFIL_NO_ACTIVO", perfil.estaPendiente()
                    ? "Tu perfil de negocio aún no está completo."
                    : "Tu perfil está inhabilitado.");
        }
        return perfil;
    }

    /** Guarda los cambios que otro módulo hizo sobre el perfil (por ejemplo, un pago aprobado). */
    @Transactional
    public void actualizarPerfil(Perfil perfil) {
        perfilRepository.save(perfil);
    }

    /**
     * Los casos de uso del cliente toman el idUsuario del token y con él
     * obtienen su perfil; el cliente nunca envía un idPerfil.
     */
    @Transactional(readOnly = true)
    public Long obtenerIdPerfil(Long idUsuario) {
        return perfilRepository.buscarPorUsuario(idUsuario)
                .map(Perfil::getIdPerfil)
                .orElseThrow(() -> new RecursoNoEncontrado("Tu cuenta no tiene perfil de negocio."));
    }

    /**
     * Datos personales, sitio web y plan (gestor) o tarjeta (cliente). Si algo
     * falla, incluida la verificación de la tarjeta, no se guarda nada.
     */
    private PerfilDetalleResponse completarCliente(Long idPerfil, PerfilClienteRequest solicitud, Long idActor,
                                                   boolean porElCliente) {
        PerfilCliente perfil = buscar(idPerfil, PerfilCliente.class);
        Map<String, String> faltantes = new LinkedHashMap<>();
        if (porElCliente) {
            if (solicitud.tarjeta() == null) {
                faltantes.put("Tarjeta de crédito", "Obligatorio");
            }
        } else {
            validarPlan(solicitud, faltantes);
        }
        validarSitio(solicitud, faltantes, true);
        DatosPerfil datos = aDatos(solicitud.datos());
        exigirDocumentoLibre(datos, idPerfil);
        validarJuntos(() -> perfil.completar(datos), faltantes);
        if (solicitud.plan() != null && solicitud.periodicidad() != null) {
            perfil.contratarPlan(planHostingService.obtenerPlan(solicitud.plan()), solicitud.periodicidad());
        }
        sitioWebService.registrarSitio(idPerfil, solicitud.sitioWeb());
        if (solicitud.tarjeta() != null) {
            medioPagoService.registrarTarjeta(idPerfil, solicitud.tarjeta());
        }
        return guardarCompletado(perfil, idActor);
    }

    /** GDP-10 (y GDC-02): datos personales y, si llegan, plan, sitio web y tarjeta nueva. */
    @Transactional
    public PerfilDetalleResponse modificarPerfilCliente(Long idPerfil, PerfilClienteRequest solicitud,
                                                        Long idGestor) {
        PerfilCliente perfil = buscar(idPerfil, PerfilCliente.class);
        Map<String, String> antes = describir(perfil);
        Map<String, String> faltantes = new LinkedHashMap<>();
        if (solicitud.plan() != null || solicitud.periodicidad() != null) {
            validarPlan(solicitud, faltantes);
        }
        validarSitio(solicitud, faltantes, false);
        validarJuntos(() -> perfil.modificar(aDatos(solicitud.datos())), faltantes);
        if (solicitud.plan() != null) {
            perfil.contratarPlan(planHostingService.obtenerPlan(solicitud.plan()), solicitud.periodicidad());
        }
        if (solicitud.sitioWeb() != null) {
            List<SitioWebResponse> sitios = sitioWebService.listarSitios(idPerfil);
            if (sitios.isEmpty()) {
                sitioWebService.registrarSitio(idPerfil, solicitud.sitioWeb());
            } else {
                sitioWebService.modificarSitio(sitios.get(0).idSitio(), solicitud.sitioWeb());
            }
        }
        if (solicitud.tarjeta() != null) {
            medioPagoService.registrarTarjeta(idPerfil, solicitud.tarjeta());
        }
        return guardarModificado(perfil, antes, idGestor);
    }

    // --------------------------------------------------------- Eliminar (GDP)

    /**
     * GDP-04, GDP-08 y GDP-12 "Eliminar perfil": el perfil queda inactivo y la
     * cuenta suspendida, con lo que sus sesiones dejan de servir (decisión 13).
     */
    @Transactional
    public PerfilInhabilitadoResponse inhabilitarPerfil(Long idPerfil, InhabilitarPerfilRequest solicitud,
                                                        Long idGestor) {
        Perfil perfil = buscar(idPerfil);
        if (perfil.estaPendiente()) {
            throw new ErrorNegocio("PERFIL_PENDIENTE", "El perfil aún no se ha completado, así que no se puede eliminar.");
        }
        if (perfil.getEstado() == EstadoPerfil.INACTIVO) {
            throw new ErrorNegocio("PERFIL_INACTIVO", "El perfil ya está inhabilitado.");
        }
        Usuario usuario = perfil.getUsuario();
        int sesiones = usuario.sesionesAbiertas(generadorToken.horasVigencia());
        perfil.desactivar();
        usuario.suspender();
        perfilRepository.save(perfil);

        StringBuilder detalle = new StringBuilder("Perfil inhabilitado y cuenta suspendida");
        if (solicitud != null && solicitud.origen() != null) {
            detalle.append(" · Origen: ").append(solicitud.origen().getNombre());
        }
        if (solicitud != null && solicitud.referencia() != null && !solicitud.referencia().isBlank()) {
            detalle.append(" · Referencia: ").append(solicitud.referencia().trim());
        }
        RegistroAuditoria registro = auditoriaService.registrarAccion(idGestor, INHABILITAR, entidad(perfil),
                detalle.toString());
        return new PerfilInhabilitadoResponse(titularOCuenta(perfil), perfil.getEstado(), usuario.getEstado(),
                sesiones, registro.getFechaHora());
    }

    // ------------------------------------------------------------- Apoyo

    private Perfil buscar(Long idPerfil) {
        return perfilRepository.findById(idPerfil)
                .orElseThrow(() -> new RecursoNoEncontrado("El perfil no existe."));
    }

    private <T extends Perfil> T buscar(Long idPerfil, Class<T> tipo) {
        Perfil perfil = buscar(idPerfil);
        if (!tipo.isInstance(perfil)) {
            throw new ErrorNegocio("TIPO_PERFIL_INCORRECTO", "El perfil seleccionado es de tipo "
                    + perfil.tipo().getNombre().toLowerCase(Locale.ROOT) + ".");
        }
        return tipo.cast(perfil);
    }

    private static DatosPerfil aDatos(DatosPerfilRequest d) {
        return new DatosPerfil(d.nombres(), d.apellidos(), d.tipoDocumento(), d.numeroDocumento(), d.telefono(),
                d.correoContacto(), new Direccion(d.pais(), d.departamento(), d.ciudad(), d.codigoPostal(),
                        d.direccion()));
    }

    /**
     * Ejecuta la validación del perfil y junta sus errores de formato con los
     * de los otros datos del formulario, para mostrarlos todos de una vez.
     */
    private static void validarJuntos(Runnable accion, Map<String, String> otrosCampos) {
        try {
            accion.run();
        } catch (ErrorNegocio error) {
            if (!"FORMATO_INVALIDO".equals(error.getCodigo()) || otrosCampos.isEmpty()) {
                throw error;
            }
            Map<String, String> todos = new LinkedHashMap<>();
            if (error.getDatos().get("campos") instanceof Map<?, ?> campos) {
                campos.forEach((k, v) -> todos.put(String.valueOf(k), String.valueOf(v)));
            }
            todos.putAll(otrosCampos);
            throw new ErrorNegocio("FORMATO_INVALIDO", error.getMessage(), Map.of("campos", todos));
        }
        if (!otrosCampos.isEmpty()) {
            throw new ErrorNegocio("FORMATO_INVALIDO", "Revisa los campos marcados antes de enviar el formulario.",
                    Map.of("campos", otrosCampos));
        }
    }

    private static void validarPlan(PerfilClienteRequest solicitud, Map<String, String> campos) {
        if (solicitud.plan() == null) {
            campos.put("Plan de hosting", "Obligatorio");
        }
        if (solicitud.periodicidad() == null) {
            campos.put("Periodicidad de pago", "Obligatorio");
        }
    }

    private static void validarSitio(PerfilClienteRequest solicitud, Map<String, String> campos, boolean obligatorio) {
        if (solicitud.sitioWeb() == null) {
            if (obligatorio) {
                campos.put("Nombre de dominio", "Obligatorio");
            }
            return;
        }
        if (!SitioWeb.esDominioValido(SitioWeb.normalizarDominio(solicitud.sitioWeb().nombreDominio()))) {
            campos.put("Nombre de dominio", "Formato nombre.com");
        }
        if (solicitud.sitioWeb().plataforma() == null) {
            campos.put("Plataforma", "Obligatorio");
        }
    }

    /** Se revisa antes de cambiar el perfil, para no chocar con la restricción única de la tabla. */
    private void exigirDocumentoLibre(DatosPerfil datos, Long idPerfil) {
        if (datos.getTipoDocumento() == null || datos.getNumeroDocumento() == null) {
            return;
        }
        if (perfilRepository.existeOtroConDocumento(datos.getTipoDocumento(), datos.getNumeroDocumento(),
                idPerfil)) {
            throw new ErrorNegocio("DOCUMENTO_EN_USO", "Ya hay un perfil registrado con el documento "
                    + datos.getTipoDocumento().getAbreviatura() + " " + datos.getNumeroDocumento() + ".",
                    Map.of("documento", datos.getTipoDocumento().getAbreviatura() + " " + datos.getNumeroDocumento()));
        }
    }

    private PerfilDetalleResponse guardarCompletado(Perfil perfil, Long idGestor) {
        perfilRepository.save(perfil);
        auditoriaService.registrarAccion(idGestor, COMPLETAR, entidad(perfil), "Perfil completado");
        return aDetalle(perfil);
    }

    private PerfilDetalleResponse guardarModificado(Perfil perfil, Map<String, String> antes, Long idGestor) {
        perfilRepository.save(perfil);
        String cambios = describirCambios(antes, describir(perfil));
        if (!cambios.isEmpty()) {
            auditoriaService.registrarAccion(idGestor, MODIFICAR, entidad(perfil), cambios);
        }
        return aDetalle(perfil);
    }

    private static String entidad(Perfil perfil) {
        return "Perfil#" + perfil.getIdPerfil();
    }

    // ----------------------------------------- Historial de modificaciones

    /** Campos que se comparan antes y después de modificar, con el valor que se muestra. */
    private Map<String, String> describir(Perfil perfil) {
        Map<String, String> v = new LinkedHashMap<>();
        DatosPerfil d = perfil.getDatosPerfil();
        if (d != null) {
            v.put("Nombres", d.getNombres());
            v.put("Apellidos", d.getApellidos());
            v.put("Correo de contacto", d.getCorreoContacto());
            v.put("Teléfono", d.getTelefono());
            v.put("País", d.getDireccion() == null ? null : d.getDireccion().getPais());
            v.put("Ciudad", d.getDireccion() == null ? null : d.getDireccion().getCiudad());
            v.put("Dirección", d.getDireccion() == null ? null : d.getDireccion().getLineaDireccion());
        }
        if (perfil instanceof PerfilEmpleado e) {
            v.put("~Cargo", e.getCargo());
            v.put("=Nivel", e.getNivelSoporte() == null ? "No aplica" : e.getNivelSoporte().getNombre());
        } else if (perfil instanceof PerfilDistribuidor ds) {
            v.put("Razón social", ds.getRazonSocial());
            v.put("Representante legal", ds.getRepresentanteLegal());
            v.put("~Dominios", String.valueOf(ds.getTotalDominios()));
            v.put("=Categoría", ds.getCategoria().getNombre());
        } else if (perfil instanceof PerfilCliente c) {
            v.put("~Plan", c.getPlan() == null ? "Sin plan" : c.getPlan().getNombre().getNombre());
            v.put("=Periodicidad", c.getPeriodicidad() == null ? "Sin periodicidad" : c.getPeriodicidad().getNombre());
            v.put("Sitio web", sitioWebService.listarSitios(perfil.getIdPerfil()).stream()
                    .map(s -> s.nombreDominio() + " " + s.plataforma()).collect(Collectors.joining(", ")));
            v.put("Tarjeta", medioPagoService.medioPagoActivo(perfil.getIdPerfil())
                    .map(t -> t.franquicia() + " " + t.ultimosDigitos()).orElse(""));
        }
        return v;
    }

    /**
     * "Teléfono actualizado, Nivel 1 → Nivel 2". Las claves con "~" muestran
     * "Etiqueta: antes → después"; con "=", solo "antes → después".
     */
    static String describirCambios(Map<String, String> antes, Map<String, String> despues) {
        List<String> cambios = new ArrayList<>();
        for (Map.Entry<String, String> campo : despues.entrySet()) {
            String anterior = antes.get(campo.getKey());
            String nuevo = campo.getValue();
            if (Objects.equals(anterior, nuevo)) {
                continue;
            }
            String clave = campo.getKey();
            if (clave.startsWith("~")) {
                cambios.add(clave.substring(1) + ": " + texto(anterior) + " → " + texto(nuevo));
            } else if (clave.startsWith("=")) {
                cambios.add(texto(anterior) + " → " + texto(nuevo));
            } else {
                cambios.add(clave + actualizado(clave));
            }
        }
        String unidos = String.join(", ", cambios);
        return unidos.isEmpty() ? unidos : unidos.substring(0, 1).toUpperCase(Locale.ROOT) + unidos.substring(1);
    }

    private static String actualizado(String campo) {
        return switch (campo) {
            case "Nombres", "Apellidos" -> " actualizados";
            case "Dirección", "Ciudad", "Razón social", "Tarjeta" -> " actualizada";
            default -> " actualizado";
        };
    }

    private static String texto(String valor) {
        return valor == null || valor.isBlank() ? "—" : valor;
    }

    /** "Laura Méndez" → "L. Méndez". */
    static String abreviarNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            return "";
        }
        String[] partes = nombre.trim().split("\\s+");
        return partes.length == 1 ? partes[0] : partes[0].charAt(0) + ". " + partes[1];
    }

    // ------------------------------------------------------------ Respuestas

    private static String titularOCuenta(Perfil perfil) {
        String titular = perfil.getTitular();
        return titular != null ? titular : perfil.getUsuario().getNombreMostrado();
    }

    private static long contarActivos(List<Perfil> perfiles, TipoPerfil tipo) {
        return perfiles.stream().filter(p -> p.tipo() == tipo && p.estaActivo()).count();
    }

    private static boolean coincide(PerfilResumenResponse fila, String buscado) {
        return contiene(fila.nombre(), buscado) || contiene(fila.numeroDocumento(), buscado)
                || contiene(fila.cargo(), buscado) || contiene(fila.correoUsuario(), buscado)
                || (fila.numeroDocumento() != null
                    && fila.numeroDocumento().replaceAll("[.-]", "").contains(buscado.replaceAll("[.-]", "")));
    }

    private static boolean contiene(String valor, String buscado) {
        return valor != null && valor.toLowerCase(Locale.ROOT).contains(buscado);
    }

    private static PerfilResumenResponse aFila(Perfil p) {
        DatosPerfil d = p.getDatosPerfil();
        String cargo = null;
        NivelSoporte nivel = null;
        CategoriaDistribuidor categoria = null;
        Integer dominios = null;
        NombrePlan plan = null;
        Periodicidad periodicidad = null;
        if (p instanceof PerfilEmpleado e) {
            cargo = e.getCargo();
            nivel = e.getNivelSoporte();
        } else if (p instanceof PerfilDistribuidor ds) {
            categoria = ds.getCategoria();
            dominios = ds.getTotalDominios();
        } else if (p instanceof PerfilCliente c) {
            plan = c.getPlan() == null ? null : c.getPlan().getNombre();
            periodicidad = c.getPeriodicidad();
        }
        return new PerfilResumenResponse(p.getIdPerfil(), p.tipo(), p.getEstado(), titularOCuenta(p),
                d == null ? null : d.getTipoDocumento(), d == null ? null : d.getNumeroDocumento(),
                p.getUsuario().getCorreo(), d == null ? null : d.getCorreoContacto(), p.getFechaCreacion(), cargo, nivel, categoria, dominios, plan,
                periodicidad);
    }

    private PerfilDetalleResponse aDetalle(Perfil p) {
        Usuario u = p.getUsuario();
        var cuenta = new PerfilDetalleResponse.Cuenta(u.getIdUsuario(), u.getCorreo(), u.getNombreMostrado(),
                u.getRol(), u.getEstado(), u.getFechaCreacion());
        DatosPerfil d = p.getDatosPerfil();
        PerfilDetalleResponse.Datos datos = null;
        if (d != null) {
            Direccion dir = d.getDireccion();
            datos = new PerfilDetalleResponse.Datos(d.getNombres(), d.getApellidos(), d.getTipoDocumento(),
                    d.getNumeroDocumento(), d.getCorreoContacto(), d.getTelefono(),
                    dir == null ? null : dir.getPais(), dir == null ? null : dir.getDepartamento(),
                    dir == null ? null : dir.getCiudad(), dir == null ? null : dir.getCodigoPostal(),
                    dir == null ? null : dir.getLineaDireccion());
        }
        PerfilDetalleResponse.Empleado empleado = null;
        PerfilDetalleResponse.Distribuidor distribuidor = null;
        PerfilDetalleResponse.Cliente cliente = null;
        if (p instanceof PerfilEmpleado e) {
            empleado = new PerfilDetalleResponse.Empleado(e.getCargo(), e.getNivelSoporte(), e.getFechaIngreso());
        } else if (p instanceof PerfilDistribuidor ds) {
            distribuidor = new PerfilDetalleResponse.Distribuidor(ds.getRazonSocial(), ds.getRepresentanteLegal(),
                    ds.getCategoria(), ds.porcentajeComision(), ds.getTotalDominios(),
                    ds.getDominiosPendientesFacturar(), ds.getFechaCategoria(),
                    medioPagoService.medioPagoActivo(p.getIdPerfil()).orElse(null));
        } else if (p instanceof PerfilCliente c) {
            var precio = c.getPlan() != null && c.getPeriodicidad() != null
                    ? c.getPlan().precio(c.getPeriodicidad()) : null;
            cliente = new PerfilDetalleResponse.Cliente(c.getPlan() == null ? null : c.getPlan().getNombre(),
                    c.getPeriodicidad(), precio, c.getFechaProximoVencimiento(),
                    medioPagoService.medioPagoActivo(p.getIdPerfil()).orElse(null),
                    sitioWebService.listarSitios(p.getIdPerfil()));
        }
        List<PerfilDetalleResponse.Modificacion> historial = auditoriaService.historial(entidad(p)).stream()
                .map(r -> new PerfilDetalleResponse.Modificacion(r.getFechaHora(),
                        r.getDetalle() == null ? r.getAccion() : r.getDetalle(),
                        abreviarNombre(r.getUsuario().getNombreMostrado())))
                .toList();
        return new PerfilDetalleResponse(p.getIdPerfil(), p.tipo(), p.getEstado(), titularOCuenta(p), cuenta,
                datos, empleado, distribuidor, cliente, historial);
    }

    private static PerfilAsociadoResponse aResumen(Perfil perfil) {
        if (perfil instanceof PerfilEmpleado empleado) {
            return new PerfilAsociadoResponse(perfil.getIdPerfil(), perfil.tipo(), perfil.getEstado(),
                    perfil.getTitular(), empleado.getCargo(), empleado.getNivelSoporte());
        }
        return new PerfilAsociadoResponse(perfil.getIdPerfil(), perfil.tipo(), perfil.getEstado(),
                perfil.getTitular(), null, null);
    }
}
