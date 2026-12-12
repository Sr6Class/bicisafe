package pe.edu.untels.bicisafe.usuarios.service;

import pe.edu.untels.bicisafe.usuarios.dto.RespuestaAutenticacion;
import pe.edu.untels.bicisafe.usuarios.dto.SolicitudLogin;
import pe.edu.untels.bicisafe.usuarios.dto.SolicitudRecuperarPassword;
import pe.edu.untels.bicisafe.usuarios.dto.SolicitudRestablecerPassword;

/**
 * Auth module internal API for credential login (E1). Issues the JWT exposed by
 * {@code config.security}.
 */
public interface ServicioAutenticacion {

    /**
     * Verifies the credentials and returns a signed JWT active for
     * {@code app.jwt.expiration-minutes}.
     *
     * @param solicitud validated login input
     * @return token + cyclist data
     * @throws pe.edu.untels.bicisafe.compartido.excepcion.CredencialesInvalidasExcepcion
     *         when the email or password do not match
     * @throws pe.edu.untels.bicisafe.compartido.excepcion.CuentaNoVerificadaExcepcion
     *         when the account is still pending email verification
     */
    RespuestaAutenticacion iniciarSesion(SolicitudLogin solicitud);

    /**
     * Invalidates the given JWT in the blacklist.
     *
     * @param token JWT token to invalidate
     */
    void cerrarSesion(String token);

    /**
     * Generates a 15-minute recovery token and emails it to the cyclist (HU-03).
     *
     * @param solicitud contains the cyclist email
     */
    void solicitarRecuperacionPassword(SolicitudRecuperarPassword solicitud);

    /**
     * Resets the cyclist's password using the time-limited token (HU-03).
     *
     * @param solicitud contains the recovery token and new password
     */
    void restablecerPassword(SolicitudRestablecerPassword solicitud);
}

