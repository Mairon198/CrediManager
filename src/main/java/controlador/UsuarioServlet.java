package controlador;

import dao.UsuarioDAO;
import dao.impl.UsuarioDAOImpl;
import excepciones.PersistenciaException;
import excepciones.ValidacionException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Optional;
import modelo.Usuario;
import modelo.enums.Rol;
import util.Formato;
import util.Seguridad;
import util.Validador;
import util.Web;

/** Usuarios del sistema: listar, registrar, editar, cambiar contraseña, desbloquear y desactivar. */
@WebServlet(name = "UsuarioServlet", urlPatterns = {"/usuarios"})
public class UsuarioServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final String FORM = "/views/usuarios/formulario.jsp";
    private final UsuarioDAO dao = new UsuarioDAOImpl();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String accion = Web.param(request, "accion");
        if (accion.isEmpty()) accion = "listar";

        try {
            switch (accion) {
                case "listar":
                    request.setAttribute("usuarios", dao.listar());
                    request.getRequestDispatcher("/views/usuarios/listar.jsp").forward(request, response);
                    break;
                case "nuevo":
                    request.getRequestDispatcher(FORM).forward(request, response);
                    break;
                case "editar": {
                    Optional<Usuario> u = dao.buscarPorId(Formato.aEntero(request.getParameter("id")));
                    if (u.isEmpty()) {
                        response.sendError(HttpServletResponse.SC_NOT_FOUND, "No se encontró el usuario.");
                        return;
                    }
                    request.setAttribute("usuario", u.get());
                    request.getRequestDispatcher(FORM).forward(request, response);
                    break;
                }
                default:
                    response.sendError(HttpServletResponse.SC_NOT_FOUND, "La acción solicitada no existe: " + accion);
            }
        } catch (PersistenciaException e) {
            throw new ServletException("No se pudo consultar los usuarios: " + e.getMessage(), e);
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
                    dao.desactivar(id);
                    mensaje(request, "Usuario desactivado.");
                    break;
                case "desbloquear":
                    dao.desbloquear(id);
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
        } catch (IllegalArgumentException | PersistenciaException e) {
            request.setAttribute("error", e.getMessage());
            request.setAttribute("usuario", u);
            request.getRequestDispatcher(FORM).forward(request, response);
        }
    }

    private void guardar(HttpServletRequest request, Usuario u) throws PersistenciaException {
        String clave = request.getParameter("password");
        boolean cambiaClave = clave != null && !clave.isEmpty();

        if (dao.existeNombreUsuario(u.getNombreUsuario(), u.getId() > 0 ? u.getId() : null)) {
            throw new IllegalArgumentException("El nombre de usuario '" + u.getNombreUsuario() + "' ya existe.");
        }
        if (u.getId() <= 0 && !cambiaClave) {
            throw new IllegalArgumentException("La contraseña inicial es obligatoria.");
        }
        if (cambiaClave) {
            try {
                Validador.contrasena(clave.toCharArray());
            } catch (ValidacionException e) {
                throw new IllegalArgumentException(e.getMessage());
            }
            if (!clave.equals(request.getParameter("password2"))) {
                throw new IllegalArgumentException("Las contraseñas no coinciden.");
            }
        }

        if (u.getId() > 0) {
            dao.actualizar(u);
            if (cambiaClave) {
                String sal = Seguridad.nuevaSal();
                dao.cambiarContrasena(u.getId(), sal, Seguridad.huella(clave.toCharArray(), sal, Seguridad.ITERACIONES),
                        Seguridad.ITERACIONES);
            }
            mensaje(request, "Usuario actualizado correctamente.");
        } else {
            String sal = Seguridad.nuevaSal();
            u.setSal(sal);
            u.setHuella(Seguridad.huella(clave.toCharArray(), sal, Seguridad.ITERACIONES));
            u.setIteraciones(Seguridad.ITERACIONES);
            dao.insertar(u);
            mensaje(request, "Usuario " + u.getNombreUsuario() + " registrado correctamente.");
        }
    }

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
        try {
            Validador.nombreUsuario(u.getNombreUsuario());
        } catch (ValidacionException e) {
            throw new IllegalArgumentException(e.getMessage());
        }
        if (u.getNombreCompleto().isEmpty()) throw new IllegalArgumentException("El nombre completo es obligatorio.");
        return u;
    }

    private static void mensaje(HttpServletRequest request, String texto) {
        request.getSession().setAttribute("mensajeUsuarios", texto);
    }
}
