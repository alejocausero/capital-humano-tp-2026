package ar.edu.utn.frsf.capitalhumano;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;

/**
 * Clase principal de arranque de la aplicacion web Capit@l Humano.
 * Extiende {@link SpringBootServletInitializer} para permitir su empaquetado
 * como archivo WAR y despliegue sobre Apache Tomcat 10.1 con JVM 21.
 *
 * @author Caraballo, Lucas
 * @author Causero, Alejo
 * @author Diaz, Daniela
 * @author Faccioli, Dafne
 * @version 1.0
 * @see SpringBootServletInitializer
 */
@SpringBootApplication
public class CapitalHumanoApplication extends SpringBootServletInitializer {

	/**
	 * Configura la aplicacion cuando se despliega en un contenedor de servlets externo como Tomcat 10.1.
	 *
	 * @param application constructor de la aplicacion Spring Boot
	 * @return instancia configurada de {@link SpringApplicationBuilder}
	 */
	@Override
	protected SpringApplicationBuilder configure(SpringApplicationBuilder application) {
		return application.sources(CapitalHumanoApplication.class);
	}

	/**
	 * Punto de entrada principal para la ejecucion embebida en entorno de desarrollo.
	 *
	 * @param args argumentos de linea de comandos
	 */
	public static void main(String[] args) {
		SpringApplication.run(CapitalHumanoApplication.class, args);
	}
}