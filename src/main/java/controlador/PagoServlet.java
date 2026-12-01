package controlador;

import dao.CuotaDAO;
import dao.PagoDAO;
import dao.PrestamoDAO;
import dao.impl.CuotaDAOImpl;
import dao.impl.PagoDAOImpl;
import dao.impl.PrestamoDAOImpl;
import excepciones.PersistenciaException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import modelo.Cuota;
import modelo.Pago;
import modelo.Prestamo;
import modelo.enums.EstadoPrestamo;
import modelo.enums.MetodoPago;
import util.Formato;
import util.Web;

/**
 * Pagos: historial por fechas y cobro de la siguiente cuota de un préstamo.
 * sp_RegistrarPago calcula la mora, marca la cuota y actualiza el préstamo.
 */
@WebServlet(name = "PagoServlet", urlPatterns = {"/pagos"})
public class PagoServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final PagoDAO pagoDAO = new PagoDAOImpl();
    private final PrestamoDAO prestamoDAO = new PrestamoDAOImpl();
    private final CuotaDAO cuotaDAO = new CuotaDAOImpl();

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
                    mostrarRegistro(request, response, Formato.aEntero(request.getParameter("prestamoId")), null);
                    break;
                default:
                    response.sendError(HttpServletResponse.SC_NOT_FOUND, "La acción solicitada no existe: " + accion);
            }
        } catch (PersistenciaException e) {
            throw new ServletException("No se pudo consultar la información de pagos: " + e.getMessage(), e);
        }
    }

    private void listar(HttpServletRequest request, HttpServletResponse response)
            throws PersistenciaException, ServletException, IOException {
        LocalDate hasta = Formato.aFecha(request.getParameter("hasta"));
        LocalDate desde = Formato.aFecha(request.getParameter("desde"));
        if (hasta == null) hasta = LocalDate.now();
        if (desde == null) desde = hasta.minusDays(30);
        if (desde.isAfter(hasta)) {
            LocalDate t = desde; desde = hasta; hasta = t;
        }
        List<Pago> todos = pagoDAO.listarEntre(desde, hasta);
        int tamano = 10;
        int totalPaginas = Math.max(1, (int)Math.ceil(todos.size() / (double)tamano));
        int pagina = Math.max(1, Formato.aEntero(request.getParameter("pagina")));
        pagina = Math.min(pagina, totalPaginas);
        int inicio = (pagina - 1) * tamano;
        request.setAttribute("pagos", todos.subList(inicio, Math.min(inicio + tamano, todos.size())));
        request.setAttribute("paginaActual", pagina);
        request.setAttribute("totalPaginas", totalPaginas);
        request.setAttribute("total", pagoDAO.totalCobradoEntre(desde, hasta));
        request.setAttribute("desde", desde);
        request.setAttribute("hasta", hasta);
        request.getRequestDispatcher("/views/pagos/listar.jsp").forward(request, response);
    }

    /** Muestra los préstamos con cuotas por cobrar y, si se eligió uno, la cuota que toca pagar. */
    private void mostrarRegistro(HttpServletRequest request, HttpServletResponse response, int prestamoId, String error)
            throws PersistenciaException, ServletException, IOException {
        List<Prestamo> vigentes = new ArrayList<>(prestamoDAO.listarPorEstado(EstadoPrestamo.ACTIVO));
        vigentes.addAll(prestamoDAO.listarPorEstado(EstadoPrestamo.EN_MORA));
        request.setAttribute("prestamos", vigentes);

        if (prestamoId > 0) {
            Optional<Prestamo> p = prestamoDAO.buscarPorId(prestamoId);
            if (p.isPresent()) {
                request.setAttribute("prestamo", p.get());
                Optional<Cuota> cuota = cuotaDAO.siguientePendiente(prestamoId);
                if (cuota.isPresent()) {
                    request.setAttribute("cuota", cuota.get());
                    request.setAttribute("mora", pagoDAO.calcularMora(prestamoId, null));
                }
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
            Pago pago = pagoDAO.registrarPago(prestamoId, Web.usuarioOperador(request), metodo, referencia);
            request.getSession().setAttribute("mensajePagos", "Pago registrado. Recibo " + pago.getNumeroRecibo()
                    + " por " + Formato.moneda(pago.getTotal()) + " (cuota #" + pago.getNumeroCuota() + ").");
            response.sendRedirect(request.getContextPath() + "/pagos?accion=listar");
        } catch (IllegalArgumentException | PersistenciaException e) {
            try {
                mostrarRegistro(request, response, prestamoId, e.getMessage());
            } catch (PersistenciaException ex) {
                throw new ServletException("No se pudo cargar el formulario de pagos.", ex);
            }
        }
    }
}
