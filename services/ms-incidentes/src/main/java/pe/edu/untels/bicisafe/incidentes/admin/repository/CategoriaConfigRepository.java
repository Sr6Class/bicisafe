package pe.edu.untels.bicisafe.incidentes.admin.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.untels.bicisafe.incidentes.admin.domain.CategoriaConfig;

public interface CategoriaConfigRepository extends JpaRepository<CategoriaConfig, String> {
}
