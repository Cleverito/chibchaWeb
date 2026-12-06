package com.chibchaweb.seguridad.domain;

/**
 * Roles del sistema (RBAC). Cada rol usa un tipo de perfil de negocio:
 * CLIENTE → perfil de cliente, DISTRIBUIDOR → perfil de distribuidor y
 * los demás → perfil de empleado.
 */
public enum RolUsuario {
    CLIENTE("Cliente"),
    DISTRIBUIDOR("Distribuidor"),
    EMPLEADO("Empleado"),
    GESTOR_PERFILES("Gestor de perfiles"),
    SOPORTE_TECNICO("Soporte técnico"),
    ADMIN_SISTEMA("Administrador del sistema");

    private final String nombre;

    RolUsuario(String nombre) {
        this.nombre = nombre;
    }

    public String getNombre() {
        return nombre;
    }

    /** Indica si este rol es el pedido. Se deja como método para ampliar la jerarquía de roles si hace falta. */
    public boolean incluyeRol(RolUsuario rol) {
        return this == rol;
    }

    /** Roles que trabajan con un perfil de empleado. */
    public boolean esDeEmpleado() {
        return this == EMPLEADO || this == GESTOR_PERFILES || this == SOPORTE_TECNICO || this == ADMIN_SISTEMA;
    }

    /** Decisión 8: un usuario solo puede cambiar a un rol que use el mismo tipo de perfil. */
    public boolean mismoTipoDePerfil(RolUsuario otro) {
        return this == otro || (this.esDeEmpleado() && otro.esDeEmpleado());
    }
}
