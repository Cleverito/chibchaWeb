package com.chibchaweb.seguridad.domain;

/** Estado de una cuenta. ELIMINADO es el borrado lógico de GDU-04 (decisión 9). */
public enum EstadoUsuario {
    ACTIVO,
    SUSPENDIDO,
    ELIMINADO
}
