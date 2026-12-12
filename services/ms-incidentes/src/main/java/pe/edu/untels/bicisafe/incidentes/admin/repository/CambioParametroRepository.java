package pe.edu.untels.bicisafe.incidentes.admin.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.untels.bicisafe.incidentes.admin.domain.CambioParametro;
import java.util.List;

public interface CambioParametroRepository extends JpaRepository<CambioParametro, String> {
    List<CambioParametro> findAllByOrderByFechaCambioDesc();
}
