package controlador;

import excepciones.CrediManagerException;
import excepciones.PersistenciaException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import modelo.Cliente;
import modelo.Cuota;
import modelo.Prestamo;
import modelo.TipoPrestamo;
import modelo.enums.EstadoCuota;
import modelo.enums.EstadoPrestamo;
import modelo.enums.Rol;
import servicio.ClienteService;
import servicio.PagoService;
import servicio.PrestamoService;
import servicio.TipoPrestamoService;
import util.Formato;
import util.Sesion;
import util.Web;

/**
 * Préstamos: solicitud, edición (solo SOLICITADO), aprobación, desembolso,
 * rechazo, detalle y plan de pagos. Las reglas del negocio las valida
 * PrestamoService (y los procedimientos almacenados); sus mensajes se muestran en pantalla.
 */
@WebServlet(name = "PrestamoServlet", urlPatterns = {"/prestamos"})
public class PrestamoServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final String FORM = "/views/prestamos/formulario.jsp";
    private static final int TAMANO_PAGINA = 10;

    private final PrestamoService prestamoService = new PrestamoService();
    private final ClienteService clienteService = new ClienteService();
    private final TipoPrestamoService tipoService = new TipoPrestamoService();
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
                case "crear":
                    mostrarFormulario(request, response, null, null);
                    break;
                case "editar": {
                    Prestamo p = prestamoService.obtenerPorId(Formato.aEntero(request.getParameter("id")));
                    if (p.getEstado() != EstadoPrestamo.SOLICITADO) {
                        mensaje(request, "Solo se puede editar un préstamo en estado Solicitado.", true);
                        response.sendRedirect(request.getContextPath() + "/prestamos?accion=detalle&id=" + p.getId());
                        return;
                    }
                    mostrarFormulario(request, response, p, null);
                    break;
                }
                case "detalle":
                    detalle(request, response);
                    break;
                case "plan-pagos":
                    planPagos(request, response);
                    break;
                default:
                    response.sendError(HttpServletResponse.SC_NOT_FOUND, "La acción solicitada no existe: " + accion);
            }
        } catch (PersistenciaException e) {
            throw new ServletException("No se pudo consultar la información de préstamos: " + e.getMessage(), e);
        } catch (CrediManagerException e) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, e.getMessage());
        }
    }

    private void listar(HttpServletRequest request, HttpServletResponse response)
            throws PersistenciaException, ServletException, IOException {
        String estado = Web.param(request, "estado");
        String filtro = Web.param(request, "filtro");
        List<Prestamo> prestamos;
        if (!filtro.isEmpty()) {
            prestamos = prestamoService.buscar(filtro);
        } else if (!estado.isEmpty() && esEstado(estado)) {
            prestamos = prestamoService.listarPorEstado(EstadoPrestamo.valueOf(estado));
        } else {
            prestamos = prestamoService.listar();
        }
        int totalPaginas = Math.max(1, (int) Math.ceil(prestamos.size() / (double) TAMANO_PAGINA));
        int pagina = Math.min(Math.max(1, Formato.aEntero(request.getParameter("pagina"))), totalPaginas);
        int inicio = (pagina - 1) * TAMANO_PAGINA;
        request.setAttribute("prestamos", prestamos.subList(inicio, Math.min(inicio + TAMANO_PAGINA, prestamos.size())));
        request.setAttribute("estado", estado);
        request.setAttribute("filtro", filtro);
        request.setAttribute("paginaActual", pagina);
        request.setAttribute("totalPaginas", totalPaginas);
        request.getRequestDispatcher("/views/prestamos/listar.jsp").forward(request, response);
    }

    private void mostrarFormulario(HttpServletRequest request, HttpServletResponse response, Prestamo p, String error)
            throws PersistenciaException, ServletException, IOException {
        request.setAttribute("prestamo", p);
        request.setAttribute("error", error);
        request.setAttribute("clientes", clienteService.listarActivos());
        request.setAttribute("tipos", tipoService.listarActivos());
        request.getRequestDispatcher(FORM).forward(request, response);
    }

    private void detalle(HttpServletRequest request, HttpServletResponse response)
            throws CrediManagerException, ServletException, IOException {
        Prestamo p = prestamoService.obtenerPorId(Formato.aEntero(request.getParameter("id")));
        request.setAttribute("prestamo", p);
        request.setAttribute("cuotas", planGuardado(p));
        request.setAttribute("pagos", pagoService.listarPorPrestamo(p.getId()));
        request.getRequestDispatcher("/views/prestamos/detalle.jsp").forward(request, response);
    }

    private void planPagos(HttpServletRequest request, HttpServletResponse response)
            throws CrediManagerException, ServletException, IOException {
        int id = Formato.aEntero(request.getParameter("prestamoId"));
        if (id <= 0) id = Formato.aEntero(request.getParameter("id"));
        if (id > 0) {
            Optional<Prestamo> p = prestamoService.buscarPorId(id);
            if (p.isPresent()) {
                request.setAttribute("prestamo", p.get());
                List<Cuota> cuotas = planGuardado(p.get());
                // Días de atraso y mora al día de las cuotas vencidas, para mostrarlos en el plan
                LocalDate hoy = LocalDate.now();
                for (Cuota c : cuotas) {
                    if (c.getEstado() != EstadoCuota.PAGADA && c.getFechaVencimiento() != null
                            && c.getFechaVencimiento().isBefore(hoy)) {
                        int dias = pagoService.calcularDiasAtraso(c.getFechaVencimiento(), hoy);
                        c.setDiasAtraso(dias);
                        c.setMoraAlDia(pagoService.calcularMora(c.getMontoCuota(), p.get().getPorcentajeMora(), dias));
                    }
                }
                request.setAttribute("cuotas", cuotas);
            } else {
                request.setAttribute("error", "No existe un préstamo con el id " + id + ".");
            }
        }
        request.setAttribute("prestamos", prestamoService.listar());
        request.getRequestDispatcher("/views/prestamos/plan-pagos.jsp").forward(request, response);
    }

    /** Las cuotas existen solo desde el desembolso; antes la lista va vacía. */
    private List<Cuota> planGuardado(Prestamo p) throws CrediManagerException {
        return p.getFechaDesembolso() == null ? Collections.emptyList() : prestamoService.obtenerPlanPagos(p.getId());
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String accion = Web.param(request, "accion");
        int id = Formato.aEntero(request.getParameter("id"));
        String volverDetalle = request.getContextPath() + "/prestamos?accion=detalle&id=" + id;

        try {
            switch (accion) {
                case "guardar":
                    guardar(request, response);
                    return;
                case "aprobar": {
                    BigDecimal cuota = prestamoService.aprobar(id, vacio(Web.param(request, "observaciones")));
                    mensaje(request, "Préstamo aprobado. Cuota mensual: " + Formato.moneda(cuota) + ".", false);
                    break;
                }
                case "desembolsar":
                    prestamoService.desembolsar(id, Formato.aFecha(request.getParameter("fecha")));
                    mensaje(request, "Préstamo desembolsado. Se generó el plan de pagos.", false);
                    break;
                case "rechazar":
                    prestamoService.rechazar(id, Web.param(request, "observaciones"));
                    mensaje(request, "Préstamo rechazado.", false);
                    break;
                case "simular-atraso":
                case "quitar-atraso": {
                    // Solo para demostraciones: lo usa únicamente el administrador
                    if (Sesion.actual(request) == null || Sesion.actual(request).getRol() != Rol.ADMIN) {
                        response.sendError(HttpServletResponse.SC_FORBIDDEN, "Solo el administrador puede simular atrasos.");
                        return;
                    }
                    int cuotaId = Formato.aEntero(request.getParameter("cuotaId"));
                    try {
                        Cuota c;
                        if ("simular-atraso".equals(accion)) {
                            int dias = Formato.aEntero(request.getParameter("dias"));
                            c = prestamoService.simularAtraso(cuotaId, dias);
                            mensaje(request, "Cuota #" + c.getNumeroCuota() + " puesta en mora con " + dias
                                    + " día(s) de atraso (demostración).", false);
                        } else {
                            c = prestamoService.quitarAtraso(cuotaId);
                            mensaje(request, "Cuota #" + c.getNumeroCuota() + " restablecida a su fecha de vencimiento original.", false);
                        }
                    } catch (CrediManagerException e) {
                        mensaje(request, e.getMessage(), true);
                    }
                    response.sendRedirect(request.getContextPath() + "/prestamos?accion=plan-pagos&prestamoId=" + id);
                    return;
                }
                case "eliminar": {
                    String numero = prestamoService.obtenerPorId(id).getNumeroPrestamo();
                    prestamoService.eliminarSolicitud(id);
                    mensaje(request, "Solicitud " + numero + " eliminada.", false);
                    response.sendRedirect(request.getContextPath() + "/prestamos?accion=listar");
                    return;
                }
                case "desactivar":
                    prestamoService.desactivar(id);
                    mensaje(request, "Préstamo eliminado.", false);
                    response.sendRedirect(request.getContextPath() + "/prestamos?accion=listar");
                    return;
                default:
                    response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Acción POST no válida: " + accion);
                    return;
            }
        } catch (CrediManagerException e) {
            // Regla del negocio (servicio o SQL Server THROW 5xxxx) o validación
            mensaje(request, e.getMessage(), true);
        }
        response.sendRedirect(volverDetalle);
    }

    private void guardar(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Prestamo p = new Prestamo();
        try {
            p.setId(Formato.aEntero(request.getParameter("prestamo_id")));
            Cliente c = new Cliente();
            c.setId(Formato.aEntero(request.getParameter("cliente_id")));
            p.setCliente(c);
            p.setTipoPrestamo(new TipoPrestamo(Formato.aEntero(request.getParameter("tipo_prestamo_id")), null));
            p.setMonto(Formato.aDecimal(request.getParameter("monto")));
            p.setPlazoMeses(Formato.aEntero(request.getParameter("plazo_meses")));
            p.setDestino(Web.param(request, "destino"));

            if (p.getId() > 0) {
                prestamoService.actualizarSolicitud(p);
                mensaje(request, "Solicitud actualizada correctamente.", false);
            } else {
                p.setUsuarioId(Web.usuarioOperador(request));
                prestamoService.registrarSolicitud(p);
                mensaje(request, "Solicitud " + numero(p.getId()) + " registrada correctamente.", false);
            }
            response.sendRedirect(request.getContextPath() + "/prestamos?accion=detalle&id=" + p.getId());
        } catch (CrediManagerException | IllegalArgumentException e) {
            try {
                mostrarFormulario(request, response, p, e.getMessage());
            } catch (PersistenciaException ex) {
                throw new ServletException("No se pudo cargar el formulario de préstamos.", ex);
            }
        }
    }

    private static boolean esEstado(String texto) {
        for (EstadoPrestamo e : EstadoPrestamo.values()) {
            if (e.name().equals(texto)) return true;
        }
        return false;
    }

    private static String numero(int id) {
        return String.format("PRE-%06d", id);
    }

    private static String vacio(String s) {
        return s == null || s.isBlank() ? null : s;
    }

    private static void mensaje(HttpServletRequest request, String texto, boolean esError) {
        request.getSession().setAttribute(esError ? "errorPrestamos" : "mensajePrestamos", texto);
    }
}
