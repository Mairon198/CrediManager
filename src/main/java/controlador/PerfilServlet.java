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
import servicio.UsuarioService;
import util.Sesion;

/** Perfil del usuario con sesión y cambio de su propia contraseña (UsuarioService). */
@WebServlet(name = "PerfilServlet", urlPatterns = {"/perfil"})
public class PerfilServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private final UsuarioService usuarioService = new UsuarioService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Usuario actual = Sesion.actual(req);
        if (actual == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }
        try {
            req.setAttribute("perfil", usuarioService.obtenerPorId(actual.getId()));
            req.getRequestDispatcher("/views/perfil.jsp").forward(req, resp);
        } catch (CrediManagerException e) {
            throw new ServletException("No se pudo cargar el perfil.", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        Usuario actual = Sesion.actual(req);
        if (actual == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }
        try {
            usuarioService.cambiarContrasenaPropia(actual.getId(),
                    caracteres(req.getParameter("contrasenaActual")),
                    caracteres(req.getParameter("nuevaContrasena")),
                    caracteres(req.getParameter("confirmarContrasena")));
            req.getSession().setAttribute("mensajePerfil", "Contraseña actualizada correctamente.");
            resp.sendRedirect(req.getContextPath() + "/perfil");
        } catch (PersistenciaException e) {
            throw new ServletException("No se pudo actualizar la contraseña.", e);
        } catch (CrediManagerException e) {
            req.setAttribute("error", e.getMessage());
            doGet(req, resp);
        }
    }

    private static char[] caracteres(String texto) {
        return texto == null ? new char[0] : texto.toCharArray();
    }
}
