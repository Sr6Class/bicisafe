package pe.edu.untels.bicisafe.incidentes;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pe.edu.untels.bicisafe.incidentes.domain.EstadoIncidente;
import pe.edu.untels.bicisafe.incidentes.domain.ReglasComunitarias;

import static org.assertj.core.api.Assertions.assertThat;

/** Exhaustive coverage of the community-rule engine (HU-11/HU-12/HU-14). */
class ReglasComunitariasTest {

    private static EstadoIncidente estado(int confirmar, int rechazar, int falsos, int duplicados, int requeridos) {
        return ReglasComunitarias.calcularEstado(
                confirmar, rechazar, falsos, duplicados, requeridos, EstadoIncidente.PENDIENTE);
    }

    @Test
    @DisplayName("EXPIRADO es terminal")
    void expiredIsTerminal() {
        assertThat(ReglasComunitarias.calcularEstado(
                10, 0, 0, 0, 3, EstadoIncidente.EXPIRADO)).isEqualTo(EstadoIncidente.EXPIRADO);
    }

    @Test
    @DisplayName("tres votos de resuelto ganan de inmediato")
    void resolvedWinsImmediately() {
        assertThat(estado(5, 3, 5, 0, 3)).isEqualTo(EstadoIncidente.RESUELTO);
    }

    @Test
    @DisplayName("solo confirmaciones alcanzan el umbral")
    void onlyConfirmationsReachThreshold() {
        assertThat(estado(3, 1, 1, 0, 3)).isEqualTo(EstadoIncidente.CONFIRMADO);
    }

    @Test
    @DisplayName("solo acusaciones alcanzan el umbral")
    void onlyAccusationsReachThreshold() {
        assertThat(estado(1, 0, 2, 1, 3)).isEqualTo(EstadoIncidente.INVALIDO);
    }

    @Test
    @DisplayName("ambos umbrales: gana la mayoría de confirmaciones")
    void confirmationsMajorityWins() {
        assertThat(estado(5, 0, 2, 1, 3)).isEqualTo(EstadoIncidente.CONFIRMADO);
    }

    @Test
    @DisplayName("ambos umbrales: gana la mayoría de acusaciones")
    void accusationsMajorityWins() {
        assertThat(estado(2, 0, 3, 2, 3)).isEqualTo(EstadoIncidente.INVALIDO);
    }

    @Test
    @DisplayName("ambos umbrales en empate: EN_DISPUTA")
    void tieGoesToDispute() {
        assertThat(estado(3, 1, 2, 1, 3)).isEqualTo(EstadoIncidente.EN_DISPUTA);
    }

    @Test
    @DisplayName("sin umbrales alcanzados: PENDIENTE")
    void belowThresholdStaysPending() {
        assertThat(estado(2, 0, 1, 0, 3)).isEqualTo(EstadoIncidente.PENDIENTE);
    }

    @Test
    @DisplayName("el umbral es configurable desde ADMIN")
    void configurableThreshold() {
        assertThat(estado(4, 0, 0, 0, 5)).isEqualTo(EstadoIncidente.PENDIENTE);
        assertThat(estado(5, 0, 0, 0, 5)).isEqualTo(EstadoIncidente.CONFIRMADO);
        assertThat(estado(1, 0, 0, 0, 0)).isEqualTo(EstadoIncidente.CONFIRMADO);
    }

    @Test
    @DisplayName("voto doble solo con reputación >= umbral")
    void doubleVoteWeight() {
        assertThat(ReglasComunitarias.pesoVoto(20, 20)).isEqualTo(2);
        assertThat(ReglasComunitarias.pesoVoto(19, 20)).isEqualTo(1);
        assertThat(ReglasComunitarias.pesoVoto(5, 0)).isEqualTo(2);
    }

    @Test
    @DisplayName("duplicados por distancia y ventana horaria")
    void duplicateDetection() {
        assertThat(ReglasComunitarias.esDuplicado(-12.1050, -77.0315, -12.1052, -77.0315, 50)).isTrue();
        assertThat(ReglasComunitarias.esDuplicado(-12.1050, -77.0315, -12.1150, -77.0315, 50)).isFalse();
        assertThat(ReglasComunitarias.distanciaMetros(-12.1050, -77.0315, -12.1050, -77.0315)).isZero();
    }

    @Test
    @DisplayName("límite diario configurable")
    void dailyLimit() {
        assertThat(ReglasComunitarias.excedeLimiteDiario(10, 10)).isTrue();
        assertThat(ReglasComunitarias.excedeLimiteDiario(9, 10)).isFalse();
        assertThat(ReglasComunitarias.excedeLimiteDiario(0, -1)).isTrue();
    }
}
