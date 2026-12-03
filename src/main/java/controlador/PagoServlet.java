package controlador;

import excepciones.CrediManagerException;
import excepciones.PersistenciaException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import modelo.Pago;
import modelo.enums.MetodoPago;
import servicio.PagoService;
import servicio.PagoService.LiquidacionCuota;
import util.Formato;
import util.Web;

/**
 * Pagos: historial por fechas y cobro de la siguiente cuota de un préstamo.
 * PagoService prepara el cobro (cuota, días de atraso y mora) y lo registra
 * con sp_RegistrarPago.
 */
@WebServlet(name = "PagoServlet", urlPatterns = {"/pagos"})
public class PagoServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final int TAMANO_PAGINA = 10;

    private final PagoService pagoService = new PagoService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String accion = Web.param(request, "accion");
        if (accion.isEmpty()) accion = "listar";

        try {
            switch (accion) {
                case "listar":
                    listar(request, response);
                    break;
                case "nuevo":
                case "registrar":
                    mostrarRegistro(request, response, Formato.aEntero(request.getParameter("prestamoId")),
                            Formato.aFecha(request.getParameter("fecha")), null);
                    break;
                default:
                    response.sendError(HttpServletResponse.SC_NOT_FOUND, "La acción solicitada no existe: " + accion);
            }
        } catch (CrediManagerException e) {
            throw new ServletException("No se pudo consultar la información de pagos: " + e.getMessage(), e);
        }
    }

    private void listar(HttpServletRequest request, HttpServletResponse response)
            throws CrediManagerException, ServletException, IOException {
        LocalDate hasta = Formato.aFecha(request.getParameter("hasta"));
        LocalDate desde = Formato.aFecha(request.getParameter("desde"));
        if (hasta == null) hasta = LocalDate.now();
        if (desde == null) desde = hasta.minusDays(30);
        if (desde.isAfter(hasta)) {
            LocalDate t = desde;
            desde = hasta;
            hasta = t;
        }
        List<Pago> todos = pagoService.listarEntre(desde, hasta);
        int totalPaginas = Math.max(1, (int) Math.ceil(todos.size() / (double) TAMANO_PAGINA));
        int pagina = Math.min(Math.max(1, Formato.aEntero(request.getParameter("pagina"))), totalPaginas);
        int inicio = (pagina - 1) * TAMANO_PAGINA;
        request.setAttribute("pagos", todos.subList(inicio, Math.min(inicio + TAMANO_PAGINA, todos.size())));
        request.setAttribute("paginaActual", pagina);
        request.setAttribute("totalPaginas", totalPaginas);
        request.setAttribute("total", pagoService.totalCobradoEntre(desde, hasta));
        request.setAttribute("desde", desde);
        request.setAttribute("hasta", hasta);
        request.getRequestDispatcher("/views/pagos/listar.jsp").forward(request, response);
    }

    /** Muestra los préstamos con cuotas por cobrar y, si se eligió uno, la cuota que toca pagar. */
    private void mostrarRegistro(HttpServletRequest request, HttpServletResponse response, int prestamoId,
                                 LocalDate fechaPago, String error)
            throws PersistenciaException, ServletException, IOException {
        request.setAttribute("prestamos", pagoService.listarPrestamosVigentes());
        // Fecha con la que se calcula la mora y se registra el pago (por defecto, hoy)
        request.setAttribute("fechaPago", fechaPago == null ? LocalDate.now() : fechaPago);

        if (prestamoId > 0) {
            try {
                LiquidacionCuota liq = pagoService.prepararCobro(prestamoId, fechaPago);
                request.setAttribute("prestamo", liq.getPrestamo());
                request.setAttribute("cuota", liq.getCuota());
                request.setAttribute("mora", liq.getMora());
            } catch (PersistenciaException e) {
                throw e;
            } catch (CrediManagerException e) {
                // Préstamo inexistente, no vigente o sin cuotas pendientes
                if (error == null) error = e.getMessage();
            }
        }
        request.setAttribute("error", error);
        request.getRequestDispatcher("/views/pagos/registrar.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        int prestamoId = Formato.aEntero(request.getParameter("prestamo_id"));
        LocalDate fechaPago = Formato.aFecha(request.getParameter("fecha_pago"));
        try {
            if (prestamoId <= 0) throw new IllegalArgumentException("Seleccione un préstamo.");
            MetodoPago metodo;
            try {
                metodo = MetodoPago.valueOf(Web.param(request, "metodo"));
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("Seleccione el método de pago.");
            }
            String referencia = Web.param(request, "referencia");
            if (metodo != MetodoPago.EFECTIVO && referencia.isEmpty()) {
                throw new IllegalArgumentException("Para tarjeta o transferencia escriba el número de referencia.");
            }
            Pago pago = pagoService.registrarPago(prestamoId, Web.usuarioOperador(request), metodo, referencia, fechaPago);
            request.getSession().setAttribute("mensajePagos", "Pago registrado. Recibo " + pago.getNumeroRecibo()
                    + " por " + Formato.moneda(pago.getTotal()) + " (cuota #" + pago.getNumeroCuota() + ").");
            response.sendRedirect(request.getContextPath() + "/pagos?accion=listar");
        } catch (IllegalArgumentException | CrediManagerException e) {
            try {
                mostrarRegistro(request, response, prestamoId, fechaPago, e.getMessage());
            } catch (PersistenciaException ex) {
                throw new ServletException("No se pudo cargar el formulario de pagos.", ex);
            }
        }
    }
}
