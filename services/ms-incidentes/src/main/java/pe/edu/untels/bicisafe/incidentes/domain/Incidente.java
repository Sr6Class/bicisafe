package pe.edu.untels.bicisafe.incidentes.domain;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

import org.hibernate.annotations.UuidGenerator;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "incidente")
@Getter
@Setter
@NoArgsConstructor
public class Incidente {

    @Id
    @UuidGenerator
    private UUID id;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private CategoriaIncidente categoria;

    @Column(nullable = false, length = 120)
    private String titulo;

    @Column(nullable = false, length = 120)
    private String descripcion;

    @Column(name = "ubicacion_texto", nullable = false, length = 200)
    private String ubicacionTexto;

    @Column(length = 80)
    private String distrito;

    @Column(nullable = false)
    private Double latitud;

    @Column(nullable = false)
    private Double longitud;

    @Column(name = "foto_url", length = 500)
    private String fotoUrl;

    @Column(name = "usuario_id")
    private UUID usuarioId;

    @Column(name = "autor_nombre", nullable = false, length = 120)
    private String autorNombre;

    @Column(name = "autor_reputacion", nullable = false)
    private int autorReputacion = 15;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private EstadoIncidente estado = EstadoIncidente.PENDIENTE;

    @Column(name = "votos_confirmar", nullable = false)
    private int votosConfirmar = 1;

    @Column(name = "votos_rechazar", nullable = false)
    private int votosRechazar = 0;

    @Column(name = "votos_requeridos", nullable = false)
    private int votosRequeridos = 3;

    @Column(name = "denuncias_falso", nullable = false)
    private int denunciasFalso = 0;

    @Column(name = "denuncias_duplicado", nullable = false)
    private int denunciasDuplicado = 0;

    @Column(name = "fecha_creacion", nullable = false)
    private Instant fechaCreacion;

    @Column(name = "fecha_expiracion", nullable = false)
    private Instant fechaExpiracion;

    @Column(name = "fecha_ultima_confirmacion")
    private Instant fechaUltimaConfirmacion;

    @PrePersist
    void prePersist() {
        if (fechaCreacion == null) fechaCreacion = Instant.now();
        if (fechaExpiracion == null) fechaExpiracion = fechaCreacion.plus(2, ChronoUnit.HOURS);
        if (fechaUltimaConfirmacion == null) fechaUltimaConfirmacion = fechaCreacion;
    }

    public void registrarConfirmacion() { registrarConfirmacion(1, 6); }

    public void registrarConfirmacion(int peso) { registrarConfirmacion(peso, 6); }

    public void registrarConfirmacion(int peso, int horasTrasConfirmacion) {
        this.votosConfirmar += Math.max(1, peso);
        this.fechaUltimaConfirmacion = Instant.now();
        actualizarEstadoConsenso();
        if (this.estado == EstadoIncidente.CONFIRMADO) {
            this.fechaExpiracion = Instant.now().plus(Math.max(1, horasTrasConfirmacion), ChronoUnit.HOURS);
        }
    }

    public void marcarComoResuelto() {
        this.votosRechazar++;
        actualizarEstadoConsenso();
    }

    public void marcarComoExpirado() {
        this.estado = EstadoIncidente.EXPIRADO;
    }

    public void registrarDenuncia(String motivo) {
        if ("DUPLICADO".equalsIgnoreCase(motivo)) {
            this.denunciasDuplicado++;
        } else {
            this.denunciasFalso++;
        }
        actualizarEstadoConsenso();
    }

    public void actualizarEstadoConsenso() {
        this.estado = ReglasComunitarias.calcularEstado(
                this.votosConfirmar, this.votosRechazar,
                this.denunciasFalso, this.denunciasDuplicado,
                this.votosRequeridos, this.estado);
    }

    public boolean estaActivo() {
        return this.estado != EstadoIncidente.RESUELTO
                && this.estado != EstadoIncidente.INVALIDO
                && this.estado != EstadoIncidente.EXPIRADO
                && (this.fechaExpiracion == null || Instant.now().isBefore(this.fechaExpiracion));
    }
}