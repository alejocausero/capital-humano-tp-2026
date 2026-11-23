package ar.edu.utn.frsf.capitalhumano;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Test de integracion: levanta toda la aplicacion y necesita PostgreSQL encendido.
 * No corre con mvnw test; se ejecuta con mvnw test -Dgroups=integracion -Dtests.excluidos=ninguno
 */
@Tag("integracion")
@SpringBootTest
class CapitalHumanoApplicationTests {

	@Test
	void contextLoads() {
	}

}
