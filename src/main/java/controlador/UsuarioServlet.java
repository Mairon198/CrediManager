package controlador;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Enrutamiento GET de las vistas de usuario.
 * La carga y persistencia de datos debe conectarse posteriormente con Service/DAO.
 */
@WebServlet(name = "UsuarioServlet", urlPatterns = {"/usuarios"})
public class UsuarioServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String accion = request.getParameter("accion");
        if (accion == null || accion.isBlank()) {
            accion = "listar";
        }

        String destino;
        switch (accion) {
            case "listar": destino = "/views/usuarios/listar.jsp"; break;
            case "nuevo": destino = "/views/usuarios/formulario.jsp"; break;
            case "editar": destino = "/views/usuarios/formulario.jsp"; break;
            default:
                response.sendError(HttpServletResponse.SC_NOT_FOUND,
                        "La acción solicitada no existe: " + accion);
                return;
        }

        request.getRequestDispatcher(destino).forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        // Todavía no se guarda: falta implementar la lógica con Service/DAO.
        response.sendError(HttpServletResponse.SC_NOT_IMPLEMENTED,
                "La operación POST todavía no está conectada con la base de datos.");
    }
}
