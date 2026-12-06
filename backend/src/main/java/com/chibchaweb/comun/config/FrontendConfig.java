package com.chibchaweb.comun.config;

import java.io.IOException;

import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.resource.PathResourceResolver;

/**
 * En el despliegue (Railway), la imagen copia la compilación de Angular en
 * classpath:/static y el backend la sirve en el mismo dominio que la API.
 * Las rutas del frontend (/cliente/inicio, /empleado/dominios/12, ...) no son
 * archivos: se responde index.html y Angular dibuja la pantalla. Lo que
 * empieza por /api nunca llega aquí como página. En desarrollo no hay
 * carpeta static y el frontend lo sirve ng serve.
 */
@Configuration
public class FrontendConfig implements WebMvcConfigurer {

    private static final Resource INDEX = new ClassPathResource("static/index.html");

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/**")
                .addResourceLocations("classpath:/static/")
                .resourceChain(true)
                .addResolver(new PathResourceResolver() {
                    @Override
                    protected Resource getResource(String ruta, Resource carpeta) throws IOException {
                        Resource archivo = carpeta.createRelative(ruta);
                        if (archivo.exists() && archivo.isReadable()) {
                            return archivo;
                        }
                        if (ruta.startsWith("api/") || ruta.contains(".") || !INDEX.exists()) {
                            return null;
                        }
                        return INDEX;
                    }
                });
    }
}
