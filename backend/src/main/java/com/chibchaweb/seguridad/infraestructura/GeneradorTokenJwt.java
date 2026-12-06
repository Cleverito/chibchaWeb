package com.chibchaweb.seguridad.infraestructura;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.chibchaweb.seguridad.domain.GeneradorToken;
import com.chibchaweb.seguridad.domain.Usuario;

/**
 * Adaptador de GeneradorToken: JSON Web Token firmado con HMAC-SHA256 (HS256).
 * Se implementa con las clases de criptografía de Java, sin librerías externas.
 *
 * <p>El token lleva el idUsuario (sub), el rol, y las fechas de emisión (iat)
 * y vencimiento (exp).
 */
@Component
public class GeneradorTokenJwt implements GeneradorToken {

    private static final Logger log = LoggerFactory.getLogger(GeneradorTokenJwt.class);
    private static final String ENCABEZADO = codificar("{\"alg\":\"HS256\",\"typ\":\"JWT\"}"
            .getBytes(StandardCharsets.UTF_8));
    private static final Pattern SUB = Pattern.compile("\"sub\":\"(\\d+)\"");
    private static final Pattern EXP = Pattern.compile("\"exp\":(\\d+)");

    private final byte[] secreto;
    private final int horasVigencia;

    public GeneradorTokenJwt(@Value("${chibchaweb.jwt.secreto:}") String secreto,
                             @Value("${chibchaweb.jwt.horas-vigencia:8}") int horasVigencia) {
        if (secreto == null || secreto.isBlank()) {
            byte[] aleatorio = new byte[32];
            new SecureRandom().nextBytes(aleatorio);
            this.secreto = aleatorio;
            log.info("JWT_SECRETO no está definido: se generó una clave temporal. "
                    + "Las sesiones se cierran al reiniciar el backend.");
        } else {
            byte[] bytes = secreto.getBytes(StandardCharsets.UTF_8);
            if (bytes.length < 32) {
                throw new IllegalStateException("JWT_SECRETO debe tener al menos 32 caracteres.");
            }
            this.secreto = bytes;
        }
        this.horasVigencia = horasVigencia;
    }

    @Override
    public String generar(Usuario usuario) {
        long ahora = Instant.now().getEpochSecond();
        long vence = ahora + horasVigencia * 3600L;
        String cuerpo = "{\"sub\":\"" + usuario.getIdUsuario() + "\",\"rol\":\"" + usuario.getRol().name()
                + "\",\"iat\":" + ahora + ",\"exp\":" + vence + "}";
        String contenido = ENCABEZADO + "." + codificar(cuerpo.getBytes(StandardCharsets.UTF_8));
        return contenido + "." + codificar(firmar(contenido));
    }

    @Override
    public Long validar(String token) {
        if (token == null) {
            throw new TokenInvalido("No hay token.");
        }
        String[] partes = token.split("\\.");
        if (partes.length != 3 || !partes[0].equals(ENCABEZADO)) {
            throw new TokenInvalido("Formato de token inválido.");
        }
        byte[] firmaRecibida;
        String cuerpo;
        try {
            firmaRecibida = Base64.getUrlDecoder().decode(partes[2]);
            cuerpo = new String(Base64.getUrlDecoder().decode(partes[1]), StandardCharsets.UTF_8);
        } catch (IllegalArgumentException e) {
            throw new TokenInvalido("Formato de token inválido.");
        }
        if (!MessageDigest.isEqual(firmaRecibida, firmar(partes[0] + "." + partes[1]))) {
            throw new TokenInvalido("Firma inválida.");
        }
        Matcher sub = SUB.matcher(cuerpo);
        Matcher exp = EXP.matcher(cuerpo);
        if (!sub.find() || !exp.find()) {
            throw new TokenInvalido("Token incompleto.");
        }
        if (Instant.now().getEpochSecond() >= Long.parseLong(exp.group(1))) {
            throw new TokenInvalido("El token venció.");
        }
        return Long.valueOf(sub.group(1));
    }

    @Override
    public int horasVigencia() {
        return horasVigencia;
    }

    private byte[] firmar(String contenido) {
        try {
            Mac hmac = Mac.getInstance("HmacSHA256");
            hmac.init(new SecretKeySpec(secreto, "HmacSHA256"));
            return hmac.doFinal(contenido.getBytes(StandardCharsets.UTF_8));
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("No se pudo firmar el token.", e);
        }
    }

    private static String codificar(byte[] bytes) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}
