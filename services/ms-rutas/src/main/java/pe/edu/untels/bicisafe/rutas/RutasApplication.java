package pe.edu.untels.bicisafe.rutas;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

/**
 * Punto de entrada del servicio ms-rutas. Comparte el núcleo modular (misma BD) y
 * expone únicamente los controladores de su dominio mediante app.modulo.
 */
@SpringBootApplication(scanBasePackages = "pe.edu.untels.bicisafe")
@ConfigurationPropertiesScan("pe.edu.untels.bicisafe")
public class RutasApplication {

    public static void main(String[] args) {
        SpringApplication.run(RutasApplication.class, args);
    }
}
