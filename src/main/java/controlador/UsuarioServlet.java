package controlador;

import excepciones.CrediManagerException;
import excepciones.PersistenciaException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import modelo.Usuario;
import modelo.enums.Rol;
import servicio.UsuarioService;
import util.Formato;
import util.Sesion;
import util.Web;

/**
 * Usuarios del sistema (solo ADMIN): listar, registrar, editar, cambiar contraseña,
 * desbloquear y desactivar. Las reglas las valida UsuarioService.
 */
@WebServlet(name = "UsuarioServlet", urlPatterns = {"/usuarios"})
public class UsuarioServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final String FORM = "/views/usuarios/formulario.jsp";

    private final UsuarioService usuarioService = new UsuarioService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String accion = Web.param(request, "accion");
        if (accion.isEmpty()) accion = "listar";

        try {
            switch (accion) {
                case "listar":
                    request.setAttribute("usuarios", usuarioService.listar());
                    request.getRequestDispatcher("/views/usuarios/listar.jsp").forward(request, response);
                    break;
                case "nuevo":
                    request.getRequestDispatcher(FORM).forward(request, response);
                    break;
                case "editar":
                    request.setAttribute("usuario", usuarioService.obtenerPorId(Formato.aEntero(request.getParameter("id"))));
                    request.getRequestDispatcher(FORM).forward(request, response);
                    break;
                default:
                    response.sendError(HttpServletResponse.SC_NOT_FOUND, "La acción solicitada no existe: " + accion);
            }
        } catch (PersistenciaException e) {
            throw new ServletException("No se pudo consultar los usuarios: " + e.getMessage(), e);
        } catch (CrediManagerException e) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, e.getMessage());
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String accion = Web.param(request, "accion");
        int id = Formato.aEntero(request.getParameter("id"));
        Usuario u = null;
        try {
            switch (accion) {
                case "desactivar":
                    usuarioService.desactivar(id, idAdminActual(request));
                    mensaje(request, "Usuario desactivado.");
                    break;
                case "desbloquear":
                    usuarioService.desbloquear(id);
                    mensaje(request, "Usuario desbloqueado (intentos fallidos en cero).");
                    break;
                case "guardar":
                    u = leerFormulario(request);
                    guardar(request, u);
                    break;
                default:
                    response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Acción POST no válida: " + accion);
                    return;
            }
            response.sendRedirect(request.getContextPath() + "/usuarios?accion=listar");
        } catch (IllegalArgumentException | CrediManagerException e) {
            request.setAttribute("error", e.getMessage());
            request.setAttribute("usuario", u);
            request.getRequestDispatcher(FORM).forward(request, response);
        }
    }

    private void guardar(HttpServletRequest request, Usuario u) throws CrediManagerException {
        String clave = request.getParameter("password");
        boolean cambiaClave = clave != null && !clave.isEmpty();
        if (cambiaClave && !clave.equals(request.getParameter("password2"))) {
            throw new IllegalArgumentException("Las contraseñas no coinciden.");
        }

        if (u.getId() > 0) {
            usuarioService.actualizar(u, idAdminActual(request));
            if (cambiaClave) {
                usuarioService.cambiarContrasena(u.getId(), clave.toCharArray());
            }
            mensaje(request, "Usuario actualizado correctamente.");
        } else {
            if (!cambiaClave) {
                throw new IllegalArgumentException("La contraseña inicial es obligatoria.");
            }
            usuarioService.crear(u, clave.toCharArray());
            mensaje(request, "Usuario " + u.getNombreUsuario() + " registrado correctamente.");
        }
    }

    /** Lee el formulario. Solo convierte tipos; las reglas las valida UsuarioService. */
    private Usuario leerFormulario(HttpServletRequest request) {
        Usuario u = new Usuario();
        u.setId(Formato.aEntero(request.getParameter("usuario_id")));
        u.setNombreUsuario(Web.param(request, "username").toLowerCase());
        u.setNombreCompleto(Web.param(request, "nombre"));
        u.setActivo(!"false".equals(request.getParameter("activo")));
        try {
            u.setRol(Rol.valueOf(Web.param(request, "rol")));
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Seleccione un rol.");
        }
        return u;
    }

    /** Id del administrador con sesión (para no desactivarse ni quitarse el rol a sí mismo). */
    private static Integer idAdminActual(HttpServletRequest request) {
        Usuario actual = Sesion.actual(request);
        return actual == null ? null : actual.getId();
    }

    private static void mensaje(HttpServletRequest request, String texto) {
        request.getSession().setAttribute("mensajeUsuarios", texto);
    }
}
