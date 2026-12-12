package pe.edu.untels.bicisafe.usuarios.controller;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import pe.edu.untels.bicisafe.compartido.excepcion.RecursoNoEncontradoExcepcion;
import pe.edu.untels.bicisafe.usuarios.dto.PerfilUsuarioResponse;
import pe.edu.untels.bicisafe.usuarios.dto.RespuestaMensaje;
import pe.edu.untels.bicisafe.usuarios.dto.RespuestaUsuario;
import pe.edu.untels.bicisafe.usuarios.seguridad.UsuarioAutenticado;
import pe.edu.untels.bicisafe.usuarios.service.ServicioRegistro;

/**
 * Cyclist account management: session refresh, profile &amp; reputation (HU-04), and account deletion (RNF-10).
 */
@RestController
@RequestMapping("/api/usuarios")
public class UsuarioControlador {

    private final ServicioRegistro servicioRegistro;

    public UsuarioControlador(ServicioRegistro servicioRegistro) {
        this.servicioRegistro = servicioRegistro;
    }

    @GetMapping("/me")
    public RespuestaUsuario me(@AuthenticationPrincipal UsuarioAutenticado usuario) {
        validarUsuario(usuario);
        return servicioRegistro.obtenerPorId(usuario.id());
    }

    @GetMapping("/perfil")
    public PerfilUsuarioResponse perfil(@AuthenticationPrincipal UsuarioAutenticado usuario) {
        validarUsuario(usuario);
        RespuestaUsuario datos = servicioRegistro.obtenerPorId(usuario.id());
        return new PerfilUsuarioResponse(
                datos.id(), datos.correo(), datos.nombre(), datos.rol(),
                datos.reputacion(), 0, datos.fechaRegistro(), List.of()
        );
    }

    @DeleteMapping("/me")
    public RespuestaMensaje eliminarCuenta(@AuthenticationPrincipal UsuarioAutenticado usuario) {
        validarUsuario(usuario);
        // RNF-10: actualmente la eliminación en cascada borra el usuario (las rutas
        // guardadas y alertas se gestionan desde los otros servicios en fase 2).
        servicioRegistro.eliminarCuenta(usuario.id());
        return new RespuestaMensaje("Cuenta eliminada exitosamente.");
    }

    private void validarUsuario(UsuarioAutenticado usuario) {
        if (usuario == null) {
            throw new AccessDeniedException("Debes iniciar sesión para acceder a este recurso.");
        }
    }
}