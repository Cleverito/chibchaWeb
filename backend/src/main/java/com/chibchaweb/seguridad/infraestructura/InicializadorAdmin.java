package com.chibchaweb.seguridad.infraestructura;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.chibchaweb.seguridad.domain.CodificadorContrasena;
import com.chibchaweb.seguridad.domain.RolUsuario;
import com.chibchaweb.seguridad.domain.Usuario;
import com.chibchaweb.seguridad.repository.UsuarioRepository;

/**
 * Crea el primer administrador del sistema si todavía no hay ninguno; sin él
 * nadie podría crear cuentas (las cuentas las crea el administrador, decisión 5).
 *
 * <p>La contraseña se toma de la variable de entorno ADMIN_PASSWORD. Si no
 * está definida, se genera una y se muestra una sola vez en la consola.
 */
@Component
public class InicializadorAdmin implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(InicializadorAdmin.class);

    private final UsuarioRepository usuarioRepository;
    private final CodificadorContrasena codificador;
    private final String correo;
    private final String nombre;
    private final String contrasena;

    public InicializadorAdmin(UsuarioRepository usuarioRepository, CodificadorContrasena codificador,
                              @Value("${chibchaweb.admin.correo}") String correo,
                              @Value("${chibchaweb.admin.nombre}") String nombre,
                              @Value("${chibchaweb.admin.contrasena:}") String contrasena) {
        this.usuarioRepository = usuarioRepository;
        this.codificador = codificador;
        this.correo = correo;
        this.nombre = nombre;
        this.contrasena = contrasena;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments argumentos) {
        if (usuarioRepository.existsByRol(RolUsuario.ADMIN_SISTEMA)) {
            return;
        }
        boolean generada = contrasena == null || contrasena.isBlank();
        String clave = generada ? Usuario.generarContrasenaTemporal() : contrasena;
        if (!Usuario.cumpleRequisitosContrasena(clave)) {
            throw new IllegalStateException(
                    "ADMIN_PASSWORD debe tener al menos 8 caracteres, una letra mayúscula y un número.");
        }
        // el administrador no tiene perfil de negocio: no lo gestiona el gestor de perfiles
        usuarioRepository.save(new Usuario(correo, nombre, RolUsuario.ADMIN_SISTEMA, codificador.codificar(clave)));

        log.info("""

                ============ ADMINISTRADOR INICIAL CREADO ============
                Correo:     {}
                Contraseña: {}
                =====================================================""",
                correo, generada ? clave : "(la de ADMIN_PASSWORD)");
    }
}
