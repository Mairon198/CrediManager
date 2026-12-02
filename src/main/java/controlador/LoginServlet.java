package controlador;

import excepciones.CrediManagerException;
import excepciones.PersistenciaException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import servicio.AutenticacionService;
import util.Sesion;

/**
 * Inicio y cierre de sesión. La validación (contraseña, bloqueo por intentos,
 * auditoría) la hace AutenticacionService.
 */
@WebServlet(name = "LoginServlet", urlPatterns = {"/login"})
public class LoginServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final String VISTA = "/login.jsp";

    private final AutenticacionService autenticacionService = new AutenticacionService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if ("salir".equals(req.getParameter("accion"))) {
            autenticacionService.cerrarSesion(req);
            resp.sendRedirect(req.getContextPath() + "/login?salida=1");
            return;
        }
        if (Sesion.activa(req)) {
            resp.sendRedirect(req.getContextPath() + "/tablero");
            return;
        }
        req.getRequestDispatcher(VISTA).forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String usuario = req.getParameter("usuario");
        String clave = req.getParameter("contrasena");
        try {
            autenticacionService.iniciarSesion(req, usuario, clave == null ? new char[0] : clave.toCharArray());
            resp.sendRedirect(req.getContextPath() + "/tablero");
        } catch (PersistenciaException e) {
            throw new ServletException("No se pudo validar el acceso. Revise la conexión con SQL Server.", e);
        } catch (CrediManagerException e) {
            req.setAttribute("error", e.getMessage());
            req.getRequestDispatcher(VISTA).forward(req, resp);
        }
    }
}
