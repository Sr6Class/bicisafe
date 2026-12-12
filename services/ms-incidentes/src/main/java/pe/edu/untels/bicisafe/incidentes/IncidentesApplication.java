package pe.edu.untels.bicisafe.incidentes;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

/**
 * Punto de entrada del servicio ms-incidentes. Comparte el núcleo modular (misma BD) y
 * expone únicamente los controladores de su dominio mediante app.modulo.
 */
@SpringBootApplication(scanBasePackages = "pe.edu.untels.bicisafe")
@ConfigurationPropertiesScan("pe.edu.untels.bicisafe")
public class IncidentesApplication {

    public static void main(String[] args) {
        SpringApplication.run(IncidentesApplication.class, args);
    }
}
