package controlador;

import dao.PrestamoDAO;
import dao.impl.PrestamoDAOImpl;
import excepciones.CrediManagerException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.math.BigDecimal;
import java.text.Normalizer;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import modelo.Pago;
import modelo.Prestamo;
import modelo.Usuario;
import modelo.enums.MetodoPago;
import servicio.PagoService;
import servicio.PagoService.LiquidacionCuota;
import util.Formato;
import util.Sesion;

/**
 * Controlador de cobros e historial de pagos conectado con {@link PagoService}.
 * <p>
 * Ruta: {@code /pagos}.
 */
@WebServlet(name = "PagoServlet", urlPatterns = {"/pagos"})
public class PagoServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final String VISTA_LISTAR = "/views/pagos/listar.jsp";
    private static final String VISTA_REGISTRAR = "/views/pagos/registrar.jsp";

    private final PagoService pagoService = new PagoService();
    private final PrestamoDAO prestamoDAO = new PrestamoDAOImpl();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        trasladarMensajesSesion(request);
        String accion = obtenerAccion(request, "listar");

        try {
            switch (accion) {
                case "listar":
                case "historial":
                    mostrarHistorial(request, response);
                    break;

                case "nuevo":
                case "registrar":
                case "cobrar":
                    mostrarFormularioCobro(request, response);
                    break;

                case "vencidas":
                case "mora":
                    request.setAttribute("cuotasVencidas", pagoService.listarCuotasVencidas());
                    mostrarHistorial(request, response);
                    break;

                default:
                    response.sendError(HttpServletResponse.SC_NOT_FOUND,
                            "La acción solicitada no existe: " + accion);
            }
        } catch (CrediManagerException e) {
            guardarMensajeSesion(request, Sesion.ERROR, e.getMessage());
            response.sendRedirect(request.getContextPath() + "/pagos?accion=listar");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String accion = obtenerAccion(request, "registrar");

        switch (accion) {
            case "registrar":
            case "guardar":
            case "cobrar":
            default:
                ejecutarCobro(request, response);
                break;
        }
    }

    private void mostrarHistorial(HttpServletRequest request, HttpServletResponse response)
            throws CrediManagerException, ServletException, IOException {
        String recibo = request.getParameter("recibo");
        int prestamoId = Formato.aEntero(primeroNoVacio(
                request.getParameter("prestamo_id"),
                request.getParameter("prestamoId")
        ));
        LocalDate desde = Formato.aFecha(request.getParameter("desde"));
        LocalDate hasta = Formato.aFecha(request.getParameter("hasta"));

        if (desde == null) {
            desde = LocalDate.now().minusDays(30);
        }
        if (hasta == null) {
            hasta = LocalDate.now();
        }

        List<Pago> pagos;
        BigDecimal totalCobrado;

        if (recibo != null && !recibo.isBlank()) {
            Optional<Pago> encontrado = pagoService.buscarPorRecibo(recibo);
            pagos = encontrado.map(Collections::singletonList).orElse(Collections.emptyList());
            totalCobrado = encontrado.map(Pago::getTotal).orElse(BigDecimal.ZERO);
        } else if (prestamoId > 0) {
            pagos = pagoService.listarPorPrestamo(prestamoId);
            totalCobrado = pagos.stream()
                    .map(Pago::getTotal)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            prestamoDAO.buscarPorId(prestamoId).ifPresent(p -> request.setAttribute("prestamo", p));
        } else {
            pagos = pagoService.listarEntre(desde, hasta);
            totalCobrado = pagoService.totalCobradoEntre(desde, hasta);
        }

        request.setAttribute("pagos", pagos);
        request.setAttribute("totalCobrado", Formato.redondear(totalCobrado));
        request.setAttribute("desde", desde);
        request.setAttribute("hasta", hasta);
        request.setAttribute("recibo", recibo == null ? "" : recibo.trim());
        request.setAttribute("metodosPago", MetodoPago.values());
        request.getRequestDispatcher(VISTA_LISTAR).forward(request, response);
    }

    private void mostrarFormularioCobro(HttpServletRequest request, HttpServletResponse response)
            throws CrediManagerException, ServletException, IOException {
        request.setAttribute("prestamosVigentes", pagoService.listarPrestamosVigentes());
        request.setAttribute("metodosPago", MetodoPago.values());

        int prestamoId = Formato.aEntero(primeroNoVacio(
                request.getParameter("prestamo_id"),
                request.getParameter("prestamoId"),
                request.getParameter("id")
        ));
        String numeroPrestamo = request.getParameter("numeroPrestamo");

        if (prestamoId <= 0 && numeroPrestamo != null && !numeroPrestamo.isBlank()) {
            Optional<Prestamo> porNumero = prestamoDAO.buscarPorNumero(numeroPrestamo);
            if (porNumero.isPresent()) {
                prestamoId = porNumero.get().getId();
            }
        }

        if (prestamoId > 0) {
            try {
                LiquidacionCuota liquidacion = pagoService.prepararCobro(prestamoId);
                request.setAttribute("prestamo", liquidacion.getPrestamo());
                request.setAttribute("cuotaPendiente", liquidacion.getCuota());
                request.setAttribute("liquidacion", liquidacion);
                request.setAttribute("historialPrestamo", pagoService.listarPorPrestamo(prestamoId));
            } catch (CrediManagerException e) {
                request.setAttribute("error", e.getMessage());
                request.setAttribute(Sesion.ERROR, e.getMessage());
            }
        }

        request.getRequestDispatcher(VISTA_REGISTRAR).forward(request, response);
    }

    private void ejecutarCobro(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int prestamoId = Formato.aEntero(primeroNoVacio(
                request.getParameter("prestamo_id"),
                request.getParameter("prestamoId")
        ));
        MetodoPago metodo = parsearMetodoPago(primeroNoVacio(
                request.getParameter("metodo"),
                request.getParameter("metodoPago")
        ));
        String referencia = request.getParameter("referencia");

        Usuario cajero = Sesion.actual(request);
        int usuarioId = cajero == null ? 0 : cajero.getId();

        try {
            Pago pago = pagoService.registrarPago(prestamoId, usuarioId, metodo, referencia);
            guardarMensajeSesion(request, Sesion.MENSAJE,
                    "Pago registrado con éxito. Recibo " + pago.getNumeroRecibo()
                    + " (Cuota #" + pago.getNumeroCuota() + ") por " + Formato.moneda(pago.getTotal()) + ".");
            response.sendRedirect(request.getContextPath() + "/pagos?accion=listar");
        } catch (CrediManagerException e) {
            request.setAttribute("error", e.getMessage());
            request.setAttribute(Sesion.ERROR, e.getMessage());
            request.setAttribute("metodoSeleccionado", metodo != null ? metodo.name() : "");
            request.setAttribute("referencia", referencia);
            try {
                mostrarFormularioCobro(request, response);
            } catch (CrediManagerException ex) {
                guardarMensajeSesion(request, Sesion.ERROR, e.getMessage());
                response.sendRedirect(request.getContextPath() + "/pagos?accion=listar");
            }
        }
    }

    private static MetodoPago parsearMetodoPago(String texto) {
        if (texto == null || texto.isBlank()) {
            return null;
        }
        String normalizado = Normalizer.normalize(texto.trim(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toUpperCase();
        if ("DEPOSITO".equals(normalizado)) {
            return MetodoPago.TRANSFERENCIA;
        }
        try {
            return MetodoPago.valueOf(normalizado);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private static String obtenerAccion(HttpServletRequest request, String porDefecto) {
        String accion = request.getParameter("accion");
        return (accion == null || accion.isBlank()) ? porDefecto : accion.trim().toLowerCase();
    }

    private static void guardarMensajeSesion(HttpServletRequest request, String clave, String valor) {
        HttpSession sesion = request.getSession(true);
        sesion.setAttribute(clave, valor);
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
            request.setAttribute("error", error);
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
