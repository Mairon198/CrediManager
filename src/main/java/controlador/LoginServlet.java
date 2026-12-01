package controlador;

import excepciones.CrediManagerException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.io.PrintWriter;
import servicio.AutenticacionService;
import util.Sesion;

/**
 * Muestra login.jsp (GET), inicia sesión con AutenticacionService (POST) y cierra sesión (?accion=salir).
 * <p>
 * Ruta: {@code /login}.
 */
@WebServlet(name = "LoginServlet", urlPatterns = {"/login"})
public class LoginServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final String[] VISTAS_LOGIN = {
        "/login.jsp",
        "/views/login.jsp"
    };

    private final AutenticacionService autenticacionService = new AutenticacionService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");

        String accion = request.getParameter("accion");
        if ("salir".equalsIgnoreCase(accion) || "logout".equalsIgnoreCase(accion)) {
            autenticacionService.cerrarSesion(request);
            response.sendRedirect(request.getContextPath() + "/login?salir=1");
            return;
        }

        if (Sesion.activa(request)) {
            response.sendRedirect(request.getContextPath() + "/tablero");
            return;
        }

        trasladarMensajesSesion(request);
        if ("1".equals(request.getParameter("salir"))) {
            request.setAttribute(Sesion.MENSAJE, "Ha cerrado sesión correctamente.");
        }

        mostrarVistaLogin(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");

        String accion = request.getParameter("accion");
        if ("salir".equalsIgnoreCase(accion) || "logout".equalsIgnoreCase(accion)) {
            autenticacionService.cerrarSesion(request);
            response.sendRedirect(request.getContextPath() + "/login?salir=1");
            return;
        }

        String usuario = primeroNoVacio(
                request.getParameter("usuario"),
                request.getParameter("nombreUsuario"),
                request.getParameter("username")
        );
        String contrasena = primeroNoVacio(
                request.getParameter("contrasena"),
                request.getParameter("clave"),
                request.getParameter("password")
        );

        try {
            char[] caracteres = contrasena == null ? null : contrasena.toCharArray();
            autenticacionService.iniciarSesion(request, usuario, caracteres);
            response.sendRedirect(request.getContextPath() + "/tablero");
        } catch (CrediManagerException e) {
            request.setAttribute(Sesion.ERROR, e.getMessage());
            request.setAttribute("usuario", usuario);
            mostrarVistaLogin(request, response);
        }
    }

    private void mostrarVistaLogin(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        for (String vista : VISTAS_LOGIN) {
            if (getServletContext().getResource(vista) != null) {
                request.getRequestDispatcher(vista).forward(request, response);
                return;
            }
        }
        // Respaldo funcional mientras el Integrante 3 incorpora login.jsp
        renderizarLoginRespaldo(request, response);
    }

    private void renderizarLoginRespaldo(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        response.setContentType("text/html;charset=UTF-8");
        String ctx = request.getContextPath();
        String error = (String) request.getAttribute(Sesion.ERROR);
        String mensaje = (String) request.getAttribute(Sesion.MENSAJE);
        String usuarioPrevio = escapar((String) request.getAttribute("usuario"));

        try (PrintWriter out = response.getWriter()) {
            out.println("<!DOCTYPE html><html lang='es'><head><meta charset='UTF-8'>");
            out.println("<meta name='viewport' content='width=device-width, initial-scale=1'>");
            out.println("<title>Iniciar sesión | CrediManager</title>");
            out.println("<link href='https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css' rel='stylesheet'>");
            out.println("</head><body class='bg-light d-flex align-items-center min-vh-100'>");
            out.println("<div class='container'><div class='row justify-content-center'><div class='col-md-5 col-lg-4'>");
            out.println("<div class='card shadow-sm border-0 rounded-4 p-4'>");
            out.println("<h4 class='fw-bold text-center mb-1'>CrediManager</h4>");
            out.println("<p class='text-muted text-center small mb-4'>Ingrese sus credenciales para continuar</p>");
            if (mensaje != null) {
                out.println("<div class='alert alert-success py-2 small'>" + escapar(mensaje) + "</div>");
            }
            if (error != null) {
                out.println("<div class='alert alert-danger py-2 small'>" + escapar(error) + "</div>");
            }
            out.println("<form method='post' action='" + ctx + "/login'>");
            out.println("<div class='mb-3'><label class='form-label'>Usuario</label>");
            out.println("<input class='form-control' name='usuario' value='" + usuarioPrevio + "' required autofocus></div>");
            out.println("<div class='mb-3'><label class='form-label'>Contraseña</label>");
            out.println("<input class='form-control' type='password' name='contrasena' required></div>");
            out.println("<button class='btn btn-primary w-100' type='submit'>Iniciar sesión</button>");
            out.println("</form></div></div></div></div></body></html>");
        }
    }

    private static String escapar(String texto) {
        if (texto == null) {
            return "";
        }
        return texto.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }

    private static void trasladarMensajesSesion(HttpServletRequest request) {
        HttpSession sesion = request.getSession(false);
        if (sesion == null) {
            return;
        }
        Object mensaje = sesion.getAttribute(Sesion.MENSAJE);
        if (mensaje != null) {
            request.setAttribute(Sesion.MENSAJE, mensaje);
            sesion.removeAttribute(Sesion.MENSAJE);
        }
        Object error = sesion.getAttribute(Sesion.ERROR);
        if (error != null) {
            request.setAttribute(Sesion.ERROR, error);
            sesion.removeAttribute(Sesion.ERROR);
        }
    }

    private static String primeroNoVacio(String... valores) {
        for (String v : valores) {
            if (v != null && !v.isBlank()) {
                return v;
            }
        }
        return valores.length > 0 ? valores[0] : null;
    }
}
