package com.chibchaweb.seguridad.service;

import com.chibchaweb.seguridad.dto.LoginRequest;
import com.chibchaweb.seguridad.dto.SesionResponse;

/** AUTH-02 Iniciar sesión. */
public interface AutenticacionService {

    /**
     * Orden: buscar por correo → revisar estado y bloqueo → verificar la
     * contraseña → contar el fallo o reiniciar intentos → generar el token.
     *
     * <p>noRollbackFor: cuando la contraseña es incorrecta se lanza un error,
     * pero el intento fallido sí debe quedar guardado.
     */
    SesionResponse iniciarSesion(LoginRequest solicitud);
}
