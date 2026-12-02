package servicio;

import dao.UsuarioDAO;
import dao.impl.UsuarioDAOImpl;
import excepciones.CrediManagerException;
import excepciones.PersistenciaException;
import excepciones.ReglaNegocioException;
import excepciones.ValidacionException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Optional;
import modelo.Usuario;
import util.Seguridad;
import util.Sesion;

/**
 * Inicio y cierre de sesión, verificación de huella PBKDF2-HMAC-SHA256 y
 * bloqueo automático tras 5 intentos fallidos consecutivos.
 */
public class AutenticacionService {

    public static final int MAXIMO_INTENTOS = 5;

    private final UsuarioDAO usuarioDAO;

    public AutenticacionService() {
        this(new UsuarioDAOImpl());
    }

    public AutenticacionService(UsuarioDAO usuarioDAO) {
        this.usuarioDAO = usuarioDAO;
    }

    /**
     * Valida las credenciales de un usuario, controla el bloqueo por intentos
     * fallidos y registra el acceso en la bitácora de auditoría.
     */
    public Usuario autenticar(String nombreUsuario, char[] contrasena) throws CrediManagerException {
        try {
            if (nombreUsuario == null || nombreUsuario.isBlank() || contrasena == null || contrasena.length == 0) {
                throw new ValidacionException("Debe ingresar el usuario y la contraseña.");
            }

            String usuarioLimpio = nombreUsuario.trim().toLowerCase();
            Optional<Usuario> encontrado = usuarioDAO.buscarPorNombre(usuarioLimpio);
            if (encontrado.isEmpty()) {
                throw new ReglaNegocioException("Usuario o contraseña incorrectos.");
            }

            Usuario usuario = encontrado.get();
            if (!usuario.isActivo()) {
                throw new ReglaNegocioException("La cuenta de usuario está inactiva. Contacte al administrador.");
            }
            if (usuario.estaBloqueado(MAXIMO_INTENTOS)) {
                throw new ReglaNegocioException("La cuenta está bloqueada por superar los " + MAXIMO_INTENTOS
                        + " intentos fallidos. Solicite el desbloqueo al administrador.");
            }

            boolean coincide = Seguridad.verificar(
                    contrasena,
                    usuario.getSal(),
                    usuario.getIteraciones(),
                    usuario.getHuella()
            );

            if (!coincide) {
                int fallos = usuarioDAO.registrarFallo(usuario.getId());
                if (fallos >= MAXIMO_INTENTOS) {
                    throw new ReglaNegocioException("Contraseña incorrecta. La cuenta ha sido bloqueada tras "
                            + MAXIMO_INTENTOS + " intentos fallidos.");
                }
                int restantes = MAXIMO_INTENTOS - fallos;
                throw new ReglaNegocioException("Usuario o contraseña incorrectos. Intentos restantes: " + restantes + ".");
            }

            usuarioDAO.registrarAcceso(usuario.getId(), usuario.getNombreUsuario());
            usuario.setIntentosFallidos(0);
            usuario.setUltimoAcceso(LocalDateTime.now());
            return usuario;
        } finally {
            if (contrasena != null) {
                Arrays.fill(contrasena, '\0');
            }
        }
    }

    /**
     * Autentica al usuario y crea la sesión HTTP sincronizando los atributos
     * usados por {@link Sesion} ({@code usuarioSesion}) y por las plantillas JSP ({@code usuario}).
     */
    public Usuario iniciarSesion(HttpServletRequest request, String nombreUsuario, char[] contrasena)
            throws CrediManagerException {
        Usuario usuario = autenticar(nombreUsuario, contrasena);
        Sesion.iniciar(request, usuario);
        HttpSession sesion = request.getSession(false);
        if (sesion != null) {
            sesion.setAttribute("usuario", usuario);
            sesion.setAttribute("rolUsuario", usuario.getRol().name());
        }
        return usuario;
    }

    /**
     * Registra el cierre de sesión en auditoría e invalida la sesión HTTP.
     */
    public void cerrarSesion(HttpServletRequest request) {
        Usuario actual = Sesion.actual(request);
        if (actual != null) {
            try {
                usuarioDAO.registrarSalida(actual.getId(), actual.getNombreUsuario());
            } catch (PersistenciaException ignored) {
                // Aunque falle la auditoría, siempre se invalida la sesión web.
            }
        }
        Sesion.cerrar(request);
    }
}
