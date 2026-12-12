package pe.edu.untels.bicisafe.incidentes.admin.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

/** Audit trail for every parameter change made through the ADMIN panel. */
@Entity
@Table(name = "cambio_parametro")
public class CambioParametro {

    @Id
    private UUID id;
    private String clave;
    private String valorAnterior;
    private String valorNuevo;
    private UUID usuarioId;
    private String usuarioNombre;
    private Instant fechaCambio;

    public CambioParametro() {
        this.id = UUID.randomUUID();
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public String getClave() { return clave; }
    public void setClave(String clave) { this.clave = clave; }
    public String getValorAnterior() { return valorAnterior; }
    public void setValorAnterior(String valorAnterior) { this.valorAnterior = valorAnterior; }
    public String getValorNuevo() { return valorNuevo; }
    public void setValorNuevo(String valorNuevo) { this.valorNuevo = valorNuevo; }
    public UUID getUsuarioId() { return usuarioId; }
    public void setUsuarioId(UUID usuarioId) { this.usuarioId = usuarioId; }
    public String getUsuarioNombre() { return usuarioNombre; }
    public void setUsuarioNombre(String usuarioNombre) { this.usuarioNombre = usuarioNombre; }
    public Instant getFechaCambio() { return fechaCambio; }
    public void setFechaCambio(Instant fechaCambio) { this.fechaCambio = fechaCambio; }
}
