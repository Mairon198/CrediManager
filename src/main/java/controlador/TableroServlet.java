package controlador;

import dao.impl.ReporteDAOImpl;
import excepciones.PersistenciaException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import modelo.ResumenCartera;

/**
 * Carga los indicadores reales de cartera para el panel principal.
 * Ruta: /tablero
 */
@WebServlet(name = "TableroServlet", urlPatterns = {"/tablero"})
public class TableroServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private final ReporteDAOImpl reporteDAO = new ReporteDAOImpl();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setCharacterEncoding("UTF-8");
        try {
            List<ResumenCartera> cartera = reporteDAO.carteraPorEstado();
            int clientesActivos = reporteDAO.contarClientesActivos();

            int totalPrestamos = 0;
            int prestamosVigentes = 0;
            int prestamosEnMora = 0;
            BigDecimal montoColocado = BigDecimal.ZERO;
            BigDecimal saldoPendiente = BigDecimal.ZERO;

            for (ResumenCartera fila : cartera) {
                totalPrestamos += fila.getCantidad();
                montoColocado = montoColocado.add(valor(fila.getMontoPrestado()));
                saldoPendiente = saldoPendiente.add(valor(fila.getSaldoPendiente()));

                String estado = fila.getEstado().name();
                if ("ACTIVO".equals(estado) || "EN_MORA".equals(estado)) {
                    prestamosVigentes += fila.getCantidad();
                }
                if ("EN_MORA".equals(estado)) {
                    prestamosEnMora += fila.getCantidad();
                }
            }

            request.setAttribute("cartera", cartera);
            request.setAttribute("clientesActivos", clientesActivos);
            request.setAttribute("totalPrestamos", totalPrestamos);
            request.setAttribute("prestamosVigentes", prestamosVigentes);
            request.setAttribute("prestamosEnMora", prestamosEnMora);
            request.setAttribute("montoColocado", montoColocado);
            request.setAttribute("saldoPendiente", saldoPendiente);
            request.getRequestDispatcher("/views/dashboard.jsp").forward(request, response);
        } catch (PersistenciaException ex) {
            request.setAttribute("errorDashboard",
                    "No fue posible cargar los indicadores. Verifique la conexión con SQL Server y que exista la vista vw_CarteraPorEstado. Detalle: "
                    + ex.getMessage());
            request.getRequestDispatcher("/views/dashboard.jsp").forward(request, response);
        }
    }

    private BigDecimal valor(BigDecimal numero) {
        return numero == null ? BigDecimal.ZERO : numero;
    }
}
