package pe.edu.untels.bicisafe.incidentes.admin.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Hot-reloadable community parameter stored in {@code parametro_comunitario}. */
@Entity
@Table(name = "parametro_comunitario")
public class ParametroComunitario {

    @Id
    private String clave;
    private String valor;
    private String descripcion;

    public ParametroComunitario() {
    }

    public ParametroComunitario(String clave, String valor, String descripcion) {
        this.clave = clave;
        this.valor = valor;
        this.descripcion = descripcion;
    }

    public String getClave() { return clave; }
    public void setClave(String clave) { this.clave = clave; }
    public String getValor() { return valor; }
    public void setValor(String valor) { this.valor = valor; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
}
