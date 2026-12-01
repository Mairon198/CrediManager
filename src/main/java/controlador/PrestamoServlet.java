package controlador;

import dao.ClienteDAO;
import dao.CuotaDAO;
import dao.FiadorDAO;
import dao.GarantiaDAO;
import dao.PagoDAO;
import dao.TipoPrestamoDAO;
import dao.impl.ClienteDAOImpl;
import dao.impl.CuotaDAOImpl;
import dao.impl.FiadorDAOImpl;
import dao.impl.GarantiaDAOImpl;
import dao.impl.PagoDAOImpl;
import dao.impl.TipoPrestamoDAOImpl;
import excepciones.CrediManagerException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import modelo.Cliente;
import modelo.Cuota;
import modelo.Prestamo;
import modelo.TipoPrestamo;
import modelo.Usuario;
import modelo.enums.EstadoPrestamo;
import servicio.AmortizacionService;
import servicio.PrestamoService;
import servicio.PrestamoService.EvaluacionPrestamo;
import util.Formato;
import util.Sesion;

/**
 * Controlador de préstamos conectado con {@link PrestamoService} y {@link AmortizacionService}:
 * solicitud, evaluación crediticia, aprobación, rechazo, desembolso, detalle y plan de pagos.
 * <p>
 * Ruta: {@code /prestamos}.
 */
@WebServlet(name = "PrestamoServlet", urlPatterns = {"/prestamos"})
public class PrestamoServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final String VISTA_LISTAR = "/views/prestamos/listar.jsp";
    private static final String VISTA_FORMULARIO = "/views/prestamos/formulario.jsp";
    private static final String VISTA_DETALLE = "/views/prestamos/detalle.jsp";
    private static final String VISTA_PLAN_PAGOS = "/views/prestamos/plan-pagos.jsp";

    private final PrestamoService prestamoService = new PrestamoService();
    private final AmortizacionService amortizacionService = new AmortizacionService();
    private final ClienteDAO clienteDAO = new ClienteDAOImpl();
    private final TipoPrestamoDAO tipoPrestamoDAO = new TipoPrestamoDAOImpl();
    private final CuotaDAO cuotaDAO = new CuotaDAOImpl();
    private final PagoDAO pagoDAO = new PagoDAOImpl();
    private final GarantiaDAO garantiaDAO = new GarantiaDAOImpl();
    private final FiadorDAO fiadorDAO = new FiadorDAOImpl();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        trasladarMensajesSesion(request);
        String accion = obtenerAccion(request, "listar");

        try {
            switch (accion) {
                case "listar":
                    mostrarLista(request, response);
                    break;

                case "nuevo":
                case "crear":
                    prepararFormularioNuevo(request);
                    request.getRequestDispatcher(VISTA_FORMULARIO).forward(request, response);
                    break;

                case "editar": {
                    int id = Formato.aEntero(primeroNoVacio(request.getParameter("id"), request.getParameter("prestamoId")));
                    Prestamo prestamo = prestamoService.obtenerPorId(id);
                    if (prestamo.getEstado() != EstadoPrestamo.SOLICITADO) {
                        guardarMensajeSesion(request, Sesion.ERROR,
                                "Solo se pueden editar préstamos en estado SOLICITADO.");
                        response.sendRedirect(request.getContextPath() + "/prestamos?accion=detalle&id=" + id);
                        return;
                    }
                    cargarCatalogosFormulario(request);
                    request.setAttribute("prestamo", prestamo);
                    request.setAttribute("modoEdicion", true);
                    request.getRequestDispatcher(VISTA_FORMULARIO).forward(request, response);
                    break;
                }

                case "detalle":
                case "ver":
                case "evaluar":
                    mostrarDetalle(request, response);
                    break;

                case "plan-pagos":
                case "plan_pagos":
                case "plan":
                case "cuotas":
                    mostrarPlanPagos(request, response);
                    break;

                default:
                    response.sendError(HttpServletResponse.SC_NOT_FOUND,
                            "La acción solicitada no existe: " + accion);
            }
        } catch (CrediManagerException e) {
            guardarMensajeSesion(request, Sesion.ERROR, e.getMessage());
            response.sendRedirect(request.getContextPath() + "/prestamos?accion=listar");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String accion = obtenerAccion(request, "guardar");

        switch (accion) {
            case "aprobar":
                ejecutarAprobar(request, response);
                break;

            case "rechazar":
                ejecutarRechazar(request, response);
                break;

            case "desembolsar":
                ejecutarDesembolsar(request, response);
                break;

            case "guardar":
            case "solicitar":
            case "actualizar":
            default:
                ejecutarGuardarSolicitud(request, response);
                break;
        }
    }

    private void mostrarLista(HttpServletRequest request, HttpServletResponse response)
            throws CrediManagerException, ServletException, IOException {
        String estadoParam = request.getParameter("estado");
        String filtro = primeroNoVacio(
                request.getParameter("filtro"),
                request.getParameter("q")
        );
        int clienteId = Formato.aEntero(request.getParameter("clienteId"));

        EstadoPrestamo estadoFiltro = parsearEstado(estadoParam);
        List<Prestamo> prestamos;

        if (clienteId > 0) {
            prestamos = prestamoService.listarPorCliente(clienteId);
        } else if (filtro != null && !filtro.isBlank()) {
            prestamos = prestamoService.buscar(filtro);
            if (estadoFiltro != null) {
                prestamos = prestamos.stream()
                        .filter(p -> p.getEstado() == estadoFiltro)
                        .collect(Collectors.toList());
            }
        } else if (estadoFiltro != null) {
            prestamos = prestamoService.listarPorEstado(estadoFiltro);
        } else {
            prestamos = prestamoService.listar();
        }

        request.setAttribute("prestamos", prestamos);
        request.setAttribute("estados", EstadoPrestamo.values());
        request.setAttribute("estadoFiltro", estadoFiltro != null ? estadoFiltro.name() : "");
        request.setAttribute("filtro", filtro == null ? "" : filtro.trim());
        request.getRequestDispatcher(VISTA_LISTAR).forward(request, response);
    }

    private void prepararFormularioNuevo(HttpServletRequest request) throws CrediManagerException {
        cargarCatalogosFormulario(request);
        Prestamo p = new Prestamo();
        int clienteId = Formato.aEntero(primeroNoVacio(
                request.getParameter("cliente_id"),
                request.getParameter("clienteId")
        ));
        if (clienteId > 0) {
            clienteDAO.buscarPorId(clienteId).ifPresent(p::setCliente);
        }
        int tipoId = Formato.aEntero(primeroNoVacio(
                request.getParameter("tipo_prestamo_id"),
                request.getParameter("tipoPrestamoId")
        ));
        if (tipoId > 0) {
            tipoPrestamoDAO.buscarPorId(tipoId).ifPresent(p::setTipoPrestamo);
        }
        BigDecimal monto = Formato.aDecimal(request.getParameter("monto"));
        if (monto != null) {
            p.setMonto(monto);
        }
        int plazo = Formato.aEntero(primeroNoVacio(
                request.getParameter("plazo_meses"),
                request.getParameter("plazoMeses")
        ));
        if (plazo > 0) {
            p.setPlazoMeses(plazo);
        }
        p.setFechaSolicitud(LocalDate.now());

        request.setAttribute("prestamo", p);
        request.setAttribute("modoEdicion", false);
    }

    private void mostrarDetalle(HttpServletRequest request, HttpServletResponse response)
            throws CrediManagerException, ServletException, IOException {
        int id = Formato.aEntero(primeroNoVacio(
                request.getParameter("id"),
                request.getParameter("prestamoId"),
                request.getParameter("prestamo_id")
        ));

        if (id > 0) {
            Prestamo prestamo = prestamoService.obtenerPorId(id);
            Cliente clienteCompleto = clienteDAO.buscarPorId(prestamo.getCliente().getId()).orElse(prestamo.getCliente());
            TipoPrestamo tipoCompleto = tipoPrestamoDAO.buscarPorId(prestamo.getTipoPrestamo().getId()).orElse(prestamo.getTipoPrestamo());
            prestamo.setCliente(clienteCompleto);
            prestamo.setTipoPrestamo(tipoCompleto);

            EvaluacionPrestamo evaluacion = prestamoService.evaluarPrestamo(id);
            List<Cuota> cuotasGuardadas = cuotaDAO.listarPorPrestamo(id);
            boolean planSimulado = cuotasGuardadas.isEmpty();
            List<Cuota> cuotas = planSimulado ? amortizacionService.generarCuotas(prestamo) : cuotasGuardadas;

            request.setAttribute("prestamo", prestamo);
            request.setAttribute("evaluacion", evaluacion);
            request.setAttribute("cuotas", cuotas);
            request.setAttribute("esPlanSimulado", planSimulado);
            request.setAttribute("totalIntereses", amortizacionService.calcularTotalIntereses(cuotas));
            request.setAttribute("pagos", pagoDAO.listarPorPrestamo(id));
            request.setAttribute("garantias", garantiaDAO.listarPorPrestamo(id));
            request.setAttribute("fiadores", fiadorDAO.listarPorPrestamo(id));
        } else {
            request.setAttribute("prestamos", prestamoService.listar());
        }

        request.getRequestDispatcher(VISTA_DETALLE).forward(request, response);
    }

    private void mostrarPlanPagos(HttpServletRequest request, HttpServletResponse response)
            throws CrediManagerException, ServletException, IOException {
        int id = Formato.aEntero(primeroNoVacio(
                request.getParameter("prestamoId"),
                request.getParameter("id"),
                request.getParameter("prestamo_id")
        ));
        String numero = request.getParameter("numeroPrestamo");
        if (id <= 0 && numero != null && !numero.isBlank()) {
            Optional<Prestamo> encontrado = prestamoService.buscarPorNumero(numero);
            if (encontrado.isPresent()) {
                id = encontrado.get().getId();
            }
        }

        if (id > 0) {
            Prestamo prestamo = prestamoService.obtenerPorId(id);
            List<Cuota> cuotasGuardadas = cuotaDAO.listarPorPrestamo(id);
            boolean simulado = cuotasGuardadas.isEmpty();
            List<Cuota> cuotas = simulado ? amortizacionService.generarCuotas(prestamo) : cuotasGuardadas;

            request.setAttribute("prestamo", prestamo);
            request.setAttribute("prestamoId", id);
            request.setAttribute("cuotas", cuotas);
            request.setAttribute("esPlanSimulado", simulado);
            request.setAttribute("totalAPagar", amortizacionService.calcularTotalAPagar(cuotas));
            request.setAttribute("totalIntereses", amortizacionService.calcularTotalIntereses(cuotas));
        } else {
            request.setAttribute("cuotas", Collections.emptyList());
            request.setAttribute("prestamos", prestamoService.listar());
        }

        request.getRequestDispatcher(VISTA_PLAN_PAGOS).forward(request, response);
    }

    private void ejecutarGuardarSolicitud(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Prestamo prestamo = leerSolicitudDeFormulario(request);
        boolean edicion = prestamo.getId() > 0;

        try {
            int id;
            if (edicion) {
                prestamoService.actualizarSolicitud(prestamo);
                id = prestamo.getId();
                guardarMensajeSesion(request, Sesion.MENSAJE, "Solicitud actualizada correctamente.");
            } else {
                id = prestamoService.registrarSolicitud(prestamo);
                guardarMensajeSesion(request, Sesion.MENSAJE, "Solicitud de préstamo registrada correctamente.");
            }
            response.sendRedirect(request.getContextPath() + "/prestamos?accion=detalle&id=" + id);
        } catch (CrediManagerException e) {
            try {
                cargarCatalogosFormulario(request);
            } catch (CrediManagerException ignored) {
                // Conservar el mensaje de validación principal
            }
            request.setAttribute("error", e.getMessage());
            request.setAttribute(Sesion.ERROR, e.getMessage());
            request.setAttribute("prestamo", prestamo);
            request.setAttribute("modoEdicion", edicion);
            request.getRequestDispatcher(VISTA_FORMULARIO).forward(request, response);
        }
    }

    private void ejecutarAprobar(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        int id = Formato.aEntero(primeroNoVacio(request.getParameter("id"), request.getParameter("prestamo_id")));
        String observaciones = request.getParameter("observaciones");
        try {
            BigDecimal cuota = prestamoService.aprobar(id, observaciones);
            guardarMensajeSesion(request, Sesion.MENSAJE,
                    "Préstamo aprobado exitosamente. Cuota mensual pactada: " + Formato.moneda(cuota) + ".");
        } catch (CrediManagerException e) {
            guardarMensajeSesion(request, Sesion.ERROR, e.getMessage());
        }
        response.sendRedirect(request.getContextPath() + "/prestamos?accion=detalle&id=" + id);
    }

    private void ejecutarRechazar(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        int id = Formato.aEntero(primeroNoVacio(request.getParameter("id"), request.getParameter("prestamo_id")));
        String motivo = primeroNoVacio(
                request.getParameter("motivo"),
                request.getParameter("observaciones")
        );
        try {
            prestamoService.rechazar(id, motivo);
            guardarMensajeSesion(request, Sesion.MENSAJE, "El préstamo fue rechazado.");
        } catch (CrediManagerException e) {
            guardarMensajeSesion(request, Sesion.ERROR, e.getMessage());
        }
        response.sendRedirect(request.getContextPath() + "/prestamos?accion=detalle&id=" + id);
    }

    private void ejecutarDesembolsar(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        int id = Formato.aEntero(primeroNoVacio(request.getParameter("id"), request.getParameter("prestamo_id")));
        LocalDate fechaDesembolso = Formato.aFecha(primeroNoVacio(
                request.getParameter("fecha_desembolso"),
                request.getParameter("fechaDesembolso")
        ));
        try {
            prestamoService.desembolsar(id, fechaDesembolso);
            guardarMensajeSesion(request, Sesion.MENSAJE,
                    "Préstamo desembolsado y plan de pagos generado correctamente.");
        } catch (CrediManagerException e) {
            guardarMensajeSesion(request, Sesion.ERROR, e.getMessage());
        }
        response.sendRedirect(request.getContextPath() + "/prestamos?accion=detalle&id=" + id);
    }

    private void cargarCatalogosFormulario(HttpServletRequest request) throws CrediManagerException {
        List<Cliente> clientes = clienteDAO.listarActivos();
        List<TipoPrestamo> tipos = tipoPrestamoDAO.listarActivos();
        request.setAttribute("clientes", clientes);
        request.setAttribute("tipos", tipos);
        request.setAttribute("tiposPrestamo", tipos);
    }

    private static Prestamo leerSolicitudDeFormulario(HttpServletRequest request) {
        Prestamo p = new Prestamo();
        p.setId(Formato.aEntero(primeroNoVacio(request.getParameter("prestamo_id"), request.getParameter("id"))));

        Cliente c = new Cliente();
        c.setId(Formato.aEntero(primeroNoVacio(
                request.getParameter("cliente_id"),
                request.getParameter("clienteId")
        )));
        p.setCliente(c);

        TipoPrestamo t = new TipoPrestamo();
        t.setId(Formato.aEntero(primeroNoVacio(
                request.getParameter("tipo_prestamo_id"),
                request.getParameter("tipoPrestamoId")
        )));
        p.setTipoPrestamo(t);

        Usuario actual = Sesion.actual(request);
        if (actual != null) {
            p.setUsuarioId(actual.getId());
        }

        p.setMonto(Formato.aDecimal(request.getParameter("monto")));
        p.setPlazoMeses(Formato.aEntero(primeroNoVacio(
                request.getParameter("plazo_meses"),
                request.getParameter("plazoMeses")
        )));
        p.setDestino(request.getParameter("destino"));
        p.setFechaSolicitud(Formato.aFecha(primeroNoVacio(
                request.getParameter("fecha_solicitud"),
                request.getParameter("fechaSolicitud")
        )));
        return p;
    }

    private static EstadoPrestamo parsearEstado(String texto) {
        if (texto == null || texto.isBlank()) {
            return null;
        }
        try {
            return EstadoPrestamo.valueOf(texto.trim().toUpperCase());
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
