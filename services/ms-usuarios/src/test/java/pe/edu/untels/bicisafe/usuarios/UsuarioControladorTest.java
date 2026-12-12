package pe.edu.untels.bicisafe.usuarios;

import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pe.edu.untels.bicisafe.usuarios.controller.UsuarioControlador;
import pe.edu.untels.bicisafe.usuarios.domain.RolUsuario;
import pe.edu.untels.bicisafe.usuarios.dto.RespuestaMensaje;
import pe.edu.untels.bicisafe.usuarios.dto.RespuestaUsuario;
import pe.edu.untels.bicisafe.usuarios.service.ServicioRegistro;
import pe.edu.untels.bicisafe.usuarios.seguridad.UsuarioAutenticado;

import org.springframework.security.access.AccessDeniedException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class UsuarioControladorTest {

    private final ServicioRegistro servicioRegistro = mock(ServicioRegistro.class);
    private final UsuarioControlador controlador = new UsuarioControlador(servicioRegistro);

    @Test
    @DisplayName("consultar perfil del ciclista con reputación sin reportes (HU-04)")
    void shouldReturnCyclistProfileWithReputation() {
        UUID usuarioId = UUID.randomUUID();
        UsuarioAutenticado usuarioAutenticado = new UsuarioAutenticado(usuarioId, "carlos@correo.com", RolUsuario.CICLISTA);

        when(servicioRegistro.obtenerPorId(usuarioId)).thenReturn(
                new RespuestaUsuario(usuarioId, "carlos@correo.com", "Carlos", "CICLISTA", "ACTIVO", 24)
        );

        var perfil = controlador.perfil(usuarioAutenticado);

        assertThat(perfil.id()).isEqualTo(usuarioId);
        assertThat(perfil.reputacion()).isEqualTo(24);
    }

    @Test
    @DisplayName("eliminar la cuenta del ciclista autenticado (RNF-10)")
    void shouldDeleteAccountSuccessfully() {
        UUID usuarioId = UUID.randomUUID();
        UsuarioAutenticado usuarioAutenticado = new UsuarioAutenticado(usuarioId, "carlos@correo.com", RolUsuario.CICLISTA);

        RespuestaMensaje respuesta = controlador.eliminarCuenta(usuarioAutenticado);

        assertThat(respuesta.mensaje()).contains("eliminada");
        verify(servicioRegistro).eliminarCuenta(usuarioId);
    }

    @Test
    @DisplayName("rechazar acceso sin autenticación en endpoints de usuario")
    void shouldRejectAccessWhenUserIsNull() {
        assertThatThrownBy(() -> controlador.me(null))
                .isInstanceOf(AccessDeniedException.class);
        assertThatThrownBy(() -> controlador.perfil(null))
                .isInstanceOf(AccessDeniedException.class);
        assertThatThrownBy(() -> controlador.eliminarCuenta(null))
                .isInstanceOf(AccessDeniedException.class);
    }
}