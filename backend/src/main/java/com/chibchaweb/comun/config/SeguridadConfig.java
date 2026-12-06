package com.chibchaweb.comun.config;

import java.nio.charset.StandardCharsets;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import com.chibchaweb.seguridad.domain.GeneradorToken;
import com.chibchaweb.seguridad.infraestructura.FiltroJwt;
import com.chibchaweb.seguridad.repository.UsuarioRepository;

import jakarta.servlet.http.HttpServletResponse;

/**
 * Configuración de seguridad web (RBAC).
 *
 * <p>La API no guarda sesión en el servidor: cada petición trae su token JWT,
 * que valida {@link FiltroJwt}. Las reglas de acceso por rol están en
 * {@link #filtroSeguridad}; cada paso del plan agrega las rutas de su módulo.
 */
@Configuration
public class SeguridadConfig {

    @Value("${chibchaweb.cors.origenes}")
    private List<String> origenesPermitidos;

    @Bean
    public SecurityFilterChain filtroSeguridad(HttpSecurity http, GeneradorToken generadorToken,
                                               UsuarioRepository usuarioRepository) throws Exception {
        http
            // La fuente de CORS se pasa explícita: si no, Spring Security usa la
            // configuración CORS de Spring MVC (vacía) y rechaza el preflight.
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .csrf(AbstractHttpConfigurer::disable)
            .httpBasic(AbstractHttpConfigurer::disable)
            .formLogin(AbstractHttpConfigurer::disable)
            .logout(AbstractHttpConfigurer::disable)
            .sessionManagement(sesion -> sesion.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .addFilterBefore(new FiltroJwt(generadorToken, usuarioRepository),
                    UsernamePasswordAuthenticationFilter.class)
            .exceptionHandling(errores -> errores
                .authenticationEntryPoint((peticion, respuesta, e) -> escribirError(respuesta,
                        HttpServletResponse.SC_UNAUTHORIZED, "SESION_REQUERIDA",
                        "Tu sesión no está activa. Inicia sesión de nuevo."))
                .accessDeniedHandler((peticion, respuesta, e) -> escribirError(respuesta,
                        HttpServletResponse.SC_FORBIDDEN, "SIN_PERMISO",
                        "No tienes permiso para realizar esta acción.")))
            .authorizeHttpRequests(rutas -> rutas
                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                .requestMatchers("/actuator/health", "/error").permitAll()
                // Módulo 0 — Control de acceso
                .requestMatchers("/api/auth/**").permitAll()
                // Módulo 1 — Gestión de clientes (el cliente sobre su propio perfil)
                .requestMatchers("/api/mi-perfil/**").hasRole("CLIENTE")
                // Módulo 2 — Gestión de usuarios
                .requestMatchers("/api/usuarios/**").hasRole("ADMIN_SISTEMA")
                // Módulo 3 — Consultas y búsquedas
                .requestMatchers("/api/busquedas/**").hasRole("EMPLEADO")
                // Módulo 4 — Gestión de perfiles de negocio
                .requestMatchers("/api/perfiles/**").hasRole("GESTOR_PERFILES")
                // Módulo 5 — Pagos
                .requestMatchers("/api/pagos/hosting/**").hasRole("CLIENTE")
                .requestMatchers("/api/pagos/dominios/**").hasRole("DISTRIBUIDOR")
                // Módulo 6 — Gestión de dominios (el cliente solicita, el empleado atiende)
                .requestMatchers("/api/mis-dominios/**").hasRole("CLIENTE")
                .requestMatchers("/api/solicitudes-dominio/**").hasRole("EMPLEADO")
                // Módulo 7 — Comisiones
                .requestMatchers("/api/comisiones/**").hasRole("EMPLEADO")
                // Módulo 9 — Soporte técnico (el cliente registra, el técnico atiende)
                .requestMatchers("/api/mis-tickets/**").hasRole("CLIENTE")
                .requestMatchers("/api/tickets/**").hasRole("SOPORTE_TECNICO")
                // El resto de la API exige sesión
                .requestMatchers("/api/**").authenticated()
                // Fuera de /api solo están los archivos del frontend (despliegue en un solo servicio)
                .anyRequest().permitAll());
        return http.build();
    }

    /** Orígenes del frontend que pueden llamar a la API (chibchaweb.cors.origenes). */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration cors = new CorsConfiguration();
        cors.setAllowedOrigins(origenesPermitidos);
        cors.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        cors.setAllowedHeaders(List.of("Authorization", "Content-Type"));
        cors.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource fuente = new UrlBasedCorsConfigurationSource();
        fuente.registerCorsConfiguration("/api/**", cors);
        return fuente;
    }

    /** Respuesta de error con el mismo formato que ErrorRespuesta. */
    private static void escribirError(HttpServletResponse respuesta, int estado, String codigo, String mensaje)
            throws java.io.IOException {
        respuesta.setStatus(estado);
        respuesta.setContentType(MediaType.APPLICATION_JSON_VALUE);
        respuesta.setCharacterEncoding(StandardCharsets.UTF_8.name());
        respuesta.getWriter().write("{\"estado\":" + estado + ",\"codigo\":\"" + codigo
                + "\",\"mensaje\":\"" + mensaje + "\",\"errores\":{},\"datos\":{}}");
    }
}
