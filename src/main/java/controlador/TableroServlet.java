package controlador;

import excepciones.PersistenciaException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import servicio.TableroService;
import servicio.TableroService.DatosTablero;
import util.Sesion;

/**
 * Carga los indicadores reales de cartera para el panel principal mediante {@link TableroService}.
 * <p>
 * Rutas: {@code /tablero} y {@code /dashboard}.
 */
@WebServlet(name = "TableroServlet", urlPatterns = {"/tablero", "/dashboard"})
public class TableroServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final String VISTA_DASHBOARD = "/views/dashboard.jsp";

    private final TableroService tableroService = new TableroService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setCharacterEncoding("UTF-8");
        trasladarMensajesSesion(request);

        try {
            DatosTablero datos = tableroService.obtenerDatosTablero();

            // Atributos exactos leídos por /views/dashboard.jsp
            request.setAttribute("cartera", datos.getCarteraPorEstado());
            request.setAttribute("clientesActivos", datos.getClientesActivos());
            request.setAttribute("totalPrestamos", datos.getTotalPrestamos());
            request.setAttribute("prestamosVigentes", datos.getPrestamosVigentes());
            request.setAttribute("prestamosEnMora", datos.getPrestamosEnMora());
            request.setAttribute("montoColocado", datos.getMontoColocado());
            request.setAttribute("saldoPendiente", datos.getSaldoPendiente());

            // Indicadores adicionales del servicio para tarjetas o alertas extendidas
            request.setAttribute("tablero", datos);
            request.setAttribute("prestamosActivos", datos.getPrestamosActivos());
            request.setAttribute("cuotasVencidas", datos.getCuotasVencidas());
            request.setAttribute("moraAcumulada", datos.getMoraAcumulada());
            request.setAttribute("cobradoHoy", datos.getCobradoHoy());
            request.setAttribute("cobradoMes", datos.getCobradoMes());
        } catch (PersistenciaException ex) {
            request.setAttribute("errorDashboard",
                    "No fue posible cargar los indicadores. Verifique la conexión con SQL Server y que exista la vista vw_CarteraPorEstado. Detalle: "
                    + ex.getMessage());
        }

        request.getRequestDispatcher(VISTA_DASHBOARD).forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doGet(request, response);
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
}
