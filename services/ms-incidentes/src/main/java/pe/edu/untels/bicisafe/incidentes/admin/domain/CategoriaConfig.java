package pe.edu.untels.bicisafe.incidentes.admin.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Category catalogue entry. Disabling a category keeps existing incidents untouched. */
@Entity
@Table(name = "categoria_incidente")
public class CategoriaConfig {

    @Id
    private String codigo;
    private String nombre;
    private String icono;
    @Column(name = "vigencia_minutos")
    private int vigenciaMinutos;
    private boolean activa;

    public CategoriaConfig() {
    }

    public CategoriaConfig(String codigo, String nombre, String icono, int vigenciaMinutos, boolean activa) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.icono = icono;
        this.vigenciaMinutos = vigenciaMinutos;
        this.activa = activa;
    }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getIcono() { return icono; }
    public void setIcono(String icono) { this.icono = icono; }
    public int getVigenciaMinutos() { return vigenciaMinutos; }
    public void setVigenciaMinutos(int vigenciaMinutos) { this.vigenciaMinutos = vigenciaMinutos; }
    public boolean isActiva() { return activa; }
    public void setActiva(boolean activa) { this.activa = activa; }
}
