package com.chibchaweb.seguridad.domain;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Objects;

import com.chibchaweb.comun.excepcion.ErrorNegocio;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Cuenta de acceso al sistema. Guarda las credenciales, el rol (RBAC), el
 * estado y el control de intentos fallidos.
 *
 * <p>Regla de bloqueo (decisiones 2, 3 y 6): al quinto intento fallido de
 * contraseña, código de recuperación o tarjeta, la cuenta queda bloqueada
 * {@value #MINUTOS_BLOQUEO} minutos.
 */
@Entity
@Table(name = "usuario")
public class Usuario {

    public static final int MAX_INTENTOS = 5;
    public static final int MINUTOS_BLOQUEO = 5;
    public static final int LONGITUD_MINIMA_CONTRASENA = 8;

    private static final SecureRandom AZAR = new SecureRandom();

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_usuario")
    private Long idUsuario;

    @Column(name = "correo", nullable = false, length = 150)
    private String correo;

    @Column(name = "nombre_mostrado", nullable = false, length = 100)
    private String nombreMostrado;

    @Column(name = "contrasena_hash", nullable = false)
    private String contrasenaHash;

    @Enumerated(EnumType.STRING)
    @Column(name = "rol", nullable = false, length = 20)
    private RolUsuario rol;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false, length = 15)
    private EstadoUsuario estado;

    @Column(name = "intentos_fallidos", nullable = false)
    private Integer intentosFallidos;

    @Column(name = "bloqueado_hasta")
    private LocalDateTime bloqueadoHasta;

    @Column(name = "fecha_creacion", nullable = false)
    private LocalDateTime fechaCreacion;

    @Column(name = "ultimo_acceso")
    private LocalDateTime ultimoAcceso;

    @Column(name = "fecha_cambio_contrasena")
    private LocalDateTime fechaCambioContrasena;

    /** Para JPA. */
    protected Usuario() {
    }

    /** Crea una cuenta activa con la contraseña ya codificada. */
    public Usuario(String correo, String nombreMostrado, RolUsuario rol, String contrasenaHash) {
        this.correo = normalizarCorreo(correo);
        this.nombreMostrado = Objects.requireNonNull(nombreMostrado).trim();
        this.rol = Objects.requireNonNull(rol);
        this.contrasenaHash = Objects.requireNonNull(contrasenaHash);
        this.estado = EstadoUsuario.ACTIVO;
        this.intentosFallidos = 0;
        this.fechaCreacion = LocalDateTime.now();
    }

    // ------------------------------------------------------------------ contraseña

    public boolean verificarContrasena(String contrasenaPlana, CodificadorContrasena codificador) {
        return contrasenaPlana != null && codificador.coincide(contrasenaPlana, contrasenaHash);
    }

    /**
     * Cambia la contraseña si cumple los requisitos.
     *
     * @throws ErrorNegocio CONTRASENA_NO_CUMPLE si no tiene 8 caracteres, una mayúscula y un número
     */
    public void cambiarContrasena(String nuevaContrasena, CodificadorContrasena codificador) {
        if (!cumpleRequisitosContrasena(nuevaContrasena)) {
            throw new ErrorNegocio("CONTRASENA_NO_CUMPLE", describirFaltantes(nuevaContrasena));
        }
        this.contrasenaHash = codificador.codificar(nuevaContrasena);
        this.fechaCambioContrasena = LocalDateTime.now();
    }

    /** Al menos 8 caracteres, una letra mayúscula y un número. */
    public static boolean cumpleRequisitosContrasena(String contrasena) {
        return contrasena != null
                && contrasena.length() >= LONGITUD_MINIMA_CONTRASENA
                && contrasena.chars().anyMatch(Character::isUpperCase)
                && contrasena.chars().anyMatch(Character::isDigit);
    }

    /** Contraseña aleatoria de 10 caracteres que cumple los requisitos (GDU-01). */
    public static String generarContrasenaTemporal() {
        final String mayusculas = "ABCDEFGHJKLMNPQRSTUVWXYZ";
        final String minusculas = "abcdefghijkmnpqrstuvwxyz";
        final String digitos = "23456789";
        final String todos = mayusculas + minusculas + digitos;
        StringBuilder sb = new StringBuilder();
        sb.append(mayusculas.charAt(AZAR.nextInt(mayusculas.length())));
        sb.append(digitos.charAt(AZAR.nextInt(digitos.length())));
        for (int i = 2; i < 10; i++) {
            sb.append(todos.charAt(AZAR.nextInt(todos.length())));
        }
        // mezcla para que la mayúscula y el número no queden siempre al inicio
        char[] letras = sb.toString().toCharArray();
        for (int i = letras.length - 1; i > 0; i--) {
            int j = AZAR.nextInt(i + 1);
            char tmp = letras[i];
            letras[i] = letras[j];
            letras[j] = tmp;
        }
        return new String(letras);
    }

    private static String describirFaltantes(String contrasena) {
        String texto = contrasena == null ? "" : contrasena;
        StringBuilder faltan = new StringBuilder();
        if (texto.length() < LONGITUD_MINIMA_CONTRASENA) faltan.append("al menos 8 caracteres, ");
        if (texto.chars().noneMatch(Character::isUpperCase)) faltan.append("una letra mayúscula, ");
        if (texto.chars().noneMatch(Character::isDigit)) faltan.append("un número, ");
        String lista = faltan.length() > 0 ? faltan.substring(0, faltan.length() - 2) : "";
        return "La nueva contraseña debe tener al menos 8 caracteres, una letra mayúscula y un número."
                + (lista.isEmpty() ? "" : " A la contraseña ingresada le falta: " + lista + ".");
    }

    // ------------------------------------------------------------------ intentos y bloqueo

    public void registrarIntentoFallido() {
        registrarIntentoFallido(LocalDateTime.now());
    }

    /** Suma un intento; al llegar a {@value #MAX_INTENTOS} bloquea la cuenta. */
    public void registrarIntentoFallido(LocalDateTime ahora) {
        if (bloqueadoHasta != null && !ahora.isBefore(bloqueadoHasta)) {
            // el bloqueo anterior ya venció: se empieza a contar de nuevo
            reiniciarIntentos();
        }
        intentosFallidos = Math.min(intentosFallidos + 1, MAX_INTENTOS);
        if (intentosFallidos >= MAX_INTENTOS) {
            bloqueadoHasta = ahora.plusMinutes(MINUTOS_BLOQUEO);
        }
    }

    public void reiniciarIntentos() {
        intentosFallidos = 0;
        bloqueadoHasta = null;
    }

    public boolean estaBloqueadoTemporalmente() {
        return estaBloqueadoTemporalmente(LocalDateTime.now());
    }

    public boolean estaBloqueadoTemporalmente(LocalDateTime ahora) {
        return bloqueadoHasta != null && ahora.isBefore(bloqueadoHasta);
    }

    /** Intentos que quedan antes del bloqueo. */
    public int intentosRestantes() {
        return Math.max(0, MAX_INTENTOS - intentosFallidos);
    }

    /** Segundos que faltan para que termine el bloqueo (0 si no está bloqueado). */
    public long segundosDeBloqueo(LocalDateTime ahora) {
        return estaBloqueadoTemporalmente(ahora) ? Duration.between(ahora, bloqueadoHasta).toSeconds() : 0;
    }

    // ------------------------------------------------------------------ estado

    public boolean estaActivo() {
        return estado == EstadoUsuario.ACTIVO;
    }

    public boolean estaEliminado() {
        return estado == EstadoUsuario.ELIMINADO;
    }

    public void suspender() {
        if (estado == EstadoUsuario.ACTIVO) {
            estado = EstadoUsuario.SUSPENDIDO;
        }
    }

    public void reactivar() {
        if (estado == EstadoUsuario.SUSPENDIDO) {
            estado = EstadoUsuario.ACTIVO;
            reiniciarIntentos();
        }
    }

    /** Borrado lógico (decisión 9): la cuenta deja de aparecer y no puede iniciar sesión. */
    public void eliminar() {
        estado = EstadoUsuario.ELIMINADO;
    }

    public void registrarAcceso() {
        ultimoAcceso = LocalDateTime.now();
    }

    /** Hay una sesión vigente si el último acceso fue dentro de la duración del token. */
    public int sesionesAbiertas(int horasVigencia) {
        boolean vigente = estaActivo() && ultimoAcceso != null
                && ultimoAcceso.plusHours(horasVigencia).isAfter(LocalDateTime.now());
        return vigente ? 1 : 0;
    }

    // ------------------------------------------------------------------ datos de la cuenta

    public boolean tieneRol(RolUsuario rolBuscado) {
        return rol.incluyeRol(rolBuscado);
    }

    public void cambiarCorreo(String nuevoCorreo) {
        this.correo = normalizarCorreo(nuevoCorreo);
    }

    public void cambiarNombreMostrado(String nombre) {
        this.nombreMostrado = Objects.requireNonNull(nombre).trim();
    }

    /**
     * Decisión 8: solo se permite un rol que use el mismo tipo de perfil.
     *
     * @throws ErrorNegocio ROL_INCOMPATIBLE si el rol nuevo usa otro tipo de perfil
     */
    public void asignarRol(RolUsuario nuevoRol) {
        if (!rol.mismoTipoDePerfil(nuevoRol)) {
            throw new ErrorNegocio("ROL_INCOMPATIBLE", "No se puede cambiar de " + rol.getNombre()
                    + " a " + nuevoRol.getNombre() + " porque usan perfiles de negocio distintos.");
        }
        this.rol = nuevoRol;
    }

    public static String normalizarCorreo(String correo) {
        return Objects.requireNonNull(correo).trim().toLowerCase();
    }

    // ------------------------------------------------------------------ getters

    public Long getIdUsuario() {
        return idUsuario;
    }

    public String getCorreo() {
        return correo;
    }

    public String getNombreMostrado() {
        return nombreMostrado;
    }

    public RolUsuario getRol() {
        return rol;
    }

    public EstadoUsuario getEstado() {
        return estado;
    }

    public Integer getIntentosFallidos() {
        return intentosFallidos;
    }

    public LocalDateTime getBloqueadoHasta() {
        return bloqueadoHasta;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public LocalDateTime getUltimoAcceso() {
        return ultimoAcceso;
    }

    public LocalDateTime getFechaCambioContrasena() {
        return fechaCambioContrasena;
    }
}
