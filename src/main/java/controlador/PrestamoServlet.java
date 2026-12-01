package controlador;

import dao.ClienteDAO;
import dao.CuotaDAO;
import dao.PagoDAO;
import dao.PrestamoDAO;
import dao.TipoPrestamoDAO;
import dao.impl.ClienteDAOImpl;
import dao.impl.CuotaDAOImpl;
import dao.impl.PagoDAOImpl;
import dao.impl.PrestamoDAOImpl;
import dao.impl.TipoPrestamoDAOImpl;
import excepciones.PersistenciaException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import modelo.Cliente;
import modelo.Prestamo;
import modelo.TipoPrestamo;
import modelo.enums.EstadoPrestamo;
import util.Formato;
import util.Web;

/**
 * Préstamos: solicitud, edición (solo SOLICITADO), aprobación, desembolso,
 * rechazo, detalle y plan de pagos. Las reglas del negocio las validan los
 * procedimientos almacenados; sus mensajes se muestran en pantalla.
 */
@WebServlet(name = "PrestamoServlet", urlPatterns = {"/prestamos"})
public class PrestamoServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final String FORM = "/views/prestamos/formulario.jsp";

    private final PrestamoDAO prestamoDAO = new PrestamoDAOImpl();
    private final ClienteDAO clienteDAO = new ClienteDAOImpl();
    private final TipoPrestamoDAO tipoDAO = new TipoPrestamoDAOImpl();
    private final CuotaDAO cuotaDAO = new CuotaDAOImpl();
    private final PagoDAO pagoDAO = new PagoDAOImpl();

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
                    Optional<Prestamo> p = prestamoDAO.buscarPorId(Formato.aEntero(request.getParameter("id")));
                    if (p.isEmpty()) {
                        response.sendError(HttpServletResponse.SC_NOT_FOUND, "No se encontró el préstamo.");
                        return;
                    }
                    if (p.get().getEstado() != EstadoPrestamo.SOLICITADO) {
                        mensaje(request, "Solo se puede editar un préstamo en estado Solicitado.", true);
                        response.sendRedirect(request.getContextPath() + "/prestamos?accion=detalle&id=" + p.get().getId());
                        return;
                    }
                    mostrarFormulario(request, response, p.get(), null);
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
        }
    }

    private void listar(HttpServletRequest request, HttpServletResponse response)
            throws PersistenciaException, ServletException, IOException {
        String estado = Web.param(request, "estado");
        String filtro = Web.param(request, "filtro");
        List<Prestamo> prestamos;
        if (!filtro.isEmpty()) {
            prestamos = prestamoDAO.buscarPorCriterio(filtro);
        } else if (!estado.isEmpty() && esEstado(estado)) {
            prestamos = prestamoDAO.listarPorEstado(EstadoPrestamo.valueOf(estado));
        } else {
            prestamos = prestamoDAO.listar();
        }
        int tamano = 10;
        int totalPaginas = Math.max(1, (int)Math.ceil(prestamos.size() / (double)tamano));
        int pagina = 1;
        try { pagina = Math.max(1, Integer.parseInt(Web.param(request, "pagina"))); } catch (NumberFormatException ignored) { pagina = 1; }
        pagina = Math.min(pagina, totalPaginas);
        int inicio = (pagina - 1) * tamano;
        List<Prestamo> paginaPrestamos = prestamos.subList(inicio, Math.min(inicio + tamano, prestamos.size()));
        request.setAttribute("prestamos", paginaPrestamos);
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
        request.setAttribute("clientes", clienteDAO.listarActivos());
        request.setAttribute("tipos", tipoDAO.listarActivos());
        request.getRequestDispatcher(FORM).forward(request, response);
    }

    private void detalle(HttpServletRequest request, HttpServletResponse response)
            throws PersistenciaException, ServletException, IOException {
        Optional<Prestamo> p = prestamoDAO.buscarPorId(Formato.aEntero(request.getParameter("id")));
        if (p.isEmpty()) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "No se encontró el préstamo.");
            return;
        }
        request.setAttribute("prestamo", p.get());
        request.setAttribute("cuotas", cuotaDAO.listarPorPrestamo(p.get().getId()));
        request.setAttribute("pagos", pagoDAO.listarPorPrestamo(p.get().getId()));
        request.getRequestDispatcher("/views/prestamos/detalle.jsp").forward(request, response);
    }

    private void planPagos(HttpServletRequest request, HttpServletResponse response)
            throws PersistenciaException, ServletException, IOException {
        int id = Formato.aEntero(request.getParameter("prestamoId"));
        if (id <= 0) id = Formato.aEntero(request.getParameter("id"));
        if (id > 0) {
            Optional<Prestamo> p = prestamoDAO.buscarPorId(id);
            if (p.isPresent()) {
                request.setAttribute("prestamo", p.get());
                request.setAttribute("cuotas", cuotaDAO.listarPorPrestamo(id));
            } else {
                request.setAttribute("error", "No existe un préstamo con el id " + id + ".");
            }
        }
        request.setAttribute("prestamos", prestamoDAO.listar());
        request.getRequestDispatcher("/views/prestamos/plan-pagos.jsp").forward(request, response);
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
                    BigDecimal cuota = prestamoDAO.aprobar(id, vacio(Web.param(request, "observaciones")));
                    mensaje(request, "Préstamo aprobado. Cuota mensual: " + Formato.moneda(cuota) + ".", false);
                    break;
                }
                case "desembolsar":
                    prestamoDAO.desembolsar(id, Formato.aFecha(request.getParameter("fecha")));
                    mensaje(request, "Préstamo desembolsado. Se generó el plan de pagos.", false);
                    break;
                case "rechazar":
                    prestamoDAO.cambiarEstado(id, EstadoPrestamo.RECHAZADO, Web.param(request, "observaciones"));
                    mensaje(request, "Préstamo rechazado.", false);
                    break;
                case "desactivar":
                    prestamoDAO.desactivar(id);
                    mensaje(request, "Préstamo desactivado.", false);
                    response.sendRedirect(request.getContextPath() + "/prestamos?accion=listar");
                    return;
                default:
                    response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Acción POST no válida: " + accion);
                    return;
            }
        } catch (PersistenciaException | IllegalArgumentException e) {
            // Mensaje de la regla de negocio (SQL Server THROW 5xxxx) o de validación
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
            BigDecimal monto = Formato.aDecimal(request.getParameter("monto"));
            p.setMonto(monto);
            p.setPlazoMeses(Formato.aEntero(request.getParameter("plazo_meses")));
            p.setDestino(Web.param(request, "destino"));

            if (c.getId() <= 0) throw new IllegalArgumentException("Seleccione un cliente.");
            if (p.getTipoPrestamo().getId() <= 0) throw new IllegalArgumentException("Seleccione un tipo de préstamo.");
            if (monto == null || monto.signum() <= 0) throw new IllegalArgumentException("El monto debe ser mayor que 0.");
            if (p.getPlazoMeses() <= 0) throw new IllegalArgumentException("El plazo debe ser de al menos 1 mes.");
            validarContraTipo(p);

            if (p.getId() > 0) {
                if (!prestamoDAO.actualizarSolicitud(p)) {
                    throw new IllegalArgumentException("Solo se puede editar un préstamo en estado Solicitado.");
                }
                mensaje(request, "Solicitud actualizada correctamente.", false);
            } else {
                p.setUsuarioId(Web.usuarioOperador(request));
                prestamoDAO.registrarSolicitud(p);
                mensaje(request, "Solicitud " + numero(p.getId()) + " registrada correctamente.", false);
            }
            response.sendRedirect(request.getContextPath() + "/prestamos?accion=detalle&id=" + p.getId());
        } catch (IllegalArgumentException | PersistenciaException e) {
            try {
                mostrarFormulario(request, response, p, e.getMessage());
            } catch (PersistenciaException ex) {
                throw new ServletException("No se pudo cargar el formulario de préstamos.", ex);
            }
        }
    }

    /** Revisa monto y plazo contra los límites del tipo para dar un mensaje claro. */
    private void validarContraTipo(Prestamo p) throws PersistenciaException {
        Optional<TipoPrestamo> t = tipoDAO.buscarPorId(p.getTipoPrestamo().getId());
        if (t.isEmpty() || !t.get().isActivo()) {
            throw new IllegalArgumentException("El tipo de préstamo no existe o está inactivo.");
        }
        TipoPrestamo tipo = t.get();
        if (p.getMonto().compareTo(tipo.getMontoMinimo()) < 0 || p.getMonto().compareTo(tipo.getMontoMaximo()) > 0) {
            throw new IllegalArgumentException("Para " + tipo.getNombre() + " el monto debe estar entre "
                    + Formato.moneda(tipo.getMontoMinimo()) + " y " + Formato.moneda(tipo.getMontoMaximo()) + ".");
        }
        if (p.getPlazoMeses() < tipo.getPlazoMinimoMeses() || p.getPlazoMeses() > tipo.getPlazoMaximoMeses()) {
            throw new IllegalArgumentException("Para " + tipo.getNombre() + " el plazo debe estar entre "
                    + tipo.getPlazoMinimoMeses() + " y " + tipo.getPlazoMaximoMeses() + " meses.");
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
