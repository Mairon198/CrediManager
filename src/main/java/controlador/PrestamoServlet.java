package controlador;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Enrutamiento GET de las vistas de prestamo.
 * La carga y persistencia de datos debe conectarse posteriormente con Service/DAO.
 */
@WebServlet(name = "PrestamoServlet", urlPatterns = {"/prestamos"})
public class PrestamoServlet extends HttpServlet {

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
            case "listar": destino = "/views/prestamos/listar.jsp"; break;
            case "nuevo": destino = "/views/prestamos/formulario.jsp"; break;
            case "crear": destino = "/views/prestamos/formulario.jsp"; break;
            case "detalle": destino = "/views/prestamos/detalle.jsp"; break;
            case "plan-pagos": destino = "/views/prestamos/plan-pagos.jsp"; break;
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
