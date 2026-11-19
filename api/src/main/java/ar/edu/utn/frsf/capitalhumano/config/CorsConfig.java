package ar.edu.utn.frsf.capitalhumano.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Configuracion global de CORS para permitir la comunicacion entre el cliente web
 * desarrollado en Next.js y la API REST de Capit@l Humano.
 *
 * @author Caraballo, Lucas
 * @author Causero, Alejo
 * @author Diaz, Daniela
 * @author Faccioli, Dafne
 * @version 1.0
 * @see WebMvcConfigurer
 */
@Configuration
public class CorsConfig implements WebMvcConfigurer {

    /**
     * Habilita los origenes, metodos HTTP y cabeceras expuestas (incluyendo Content-Disposition
     * para la descarga del archivo Excel en el CU025).
     *
     * @param registry registro de configuracion CORS de Spring MVC
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOriginPatterns("http://localhost:*", "http://127.0.0.1:*")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .exposedHeaders("Content-Disposition")
                .allowCredentials(true);
    }
}