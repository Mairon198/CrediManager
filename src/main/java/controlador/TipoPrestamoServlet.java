package controlador;

import excepciones.CrediManagerException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.math.BigDecimal;
import modelo.TipoPrestamo;
import modelo.enums.Rol;
import servicio.TipoPrestamoService;
import util.Formato;
import util.Sesion;

/**
 * Catálogo de tipos de préstamo (exclusivo para el rol ADMIN).
 * <p>
 * Rutas: {@code /tipos} y {@code /tipos-prestamo}.
 */
@WebServlet(name = "TipoPrestamoServlet", urlPatterns = {"/tipos", "/tipos-prestamo"})
public class TipoPrestamoServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final String VISTA_LISTAR = "/views/tipos/listar.jsp";
    private static final String VISTA_FORMULARIO = "/views/tipos/formulario.jsp";

    private final TipoPrestamoService tipoPrestamoService = new TipoPrestamoService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        if (!verificarAdmin(request, response)) {
            return;
        }
        trasladarMensajesSesion(request);
        String accion = obtenerAccion(request, "listar");

        try {
            switch (accion) {
                case "listar":
                    request.setAttribute("tipos", tipoPrestamoService.listar());
                    request.getRequestDispatcher(VISTA_LISTAR).forward(request, response);
                    break;

                case "nuevo":
                    request.setAttribute("tipo", new TipoPrestamo());
                    request.setAttribute("modoEdicion", false);
                    request.getRequestDispatcher(VISTA_FORMULARIO).forward(request, response);
                    break;

                case "editar": {
                    int id = Formato.aEntero(primeroNoVacio(
                            request.getParameter("id"),
                            request.getParameter("tipo_prestamo_id")
                    ));
                    TipoPrestamo tipo = tipoPrestamoService.obtenerPorId(id);
                    request.setAttribute("tipo", tipo);
                    request.setAttribute("modoEdicion", true);
                    request.getRequestDispatcher(VISTA_FORMULARIO).forward(request, response);
                    break;
                }

                case "desactivar":
                case "eliminar":
                    ejecutarDesactivar(request, response);
                    break;

                default:
                    response.sendError(HttpServletResponse.SC_NOT_FOUND,
                            "La acción solicitada no existe: " + accion);
            }
        } catch (CrediManagerException e) {
            guardarMensajeSesion(request, Sesion.ERROR, e.getMessage());
            response.sendRedirect(request.getContextPath() + "/tipos?accion=listar");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        if (!verificarAdmin(request, response)) {
            return;
        }
        String accion = obtenerAccion(request, "guardar");

        switch (accion) {
            case "desactivar":
            case "eliminar":
                ejecutarDesactivar(request, response);
                break;

            case "guardar":
            case "insertar":
            case "actualizar":
            default:
                ejecutarGuardar(request, response);
                break;
        }
    }

    private void ejecutarGuardar(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        TipoPrestamo tipo = leerTipoDeFormulario(request);
        boolean edicion = tipo.getId() > 0 || "actualizar".equalsIgnoreCase(request.getParameter("accion"));

        try {
            if (edicion) {
                tipoPrestamoService.actualizar(tipo);
                guardarMensajeSesion(request, Sesion.MENSAJE, "Tipo de préstamo actualizado correctamente.");
            } else {
                tipoPrestamoService.registrar(tipo);
                guardarMensajeSesion(request, Sesion.MENSAJE, "Tipo de préstamo registrado correctamente.");
            }
            response.sendRedirect(request.getContextPath() + "/tipos?accion=listar");
        } catch (CrediManagerException e) {
            request.setAttribute("error", e.getMessage());
            request.setAttribute(Sesion.ERROR, e.getMessage());
            request.setAttribute("tipo", tipo);
            request.setAttribute("modoEdicion", edicion);
            request.getRequestDispatcher(VISTA_FORMULARIO).forward(request, response);
        }
    }

    private void ejecutarDesactivar(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        int id = Formato.aEntero(primeroNoVacio(
                request.getParameter("id"),
                request.getParameter("tipo_prestamo_id")
        ));
        try {
            tipoPrestamoService.desactivar(id);
            guardarMensajeSesion(request, Sesion.MENSAJE, "Tipo de préstamo desactivado correctamente.");
        } catch (CrediManagerException e) {
            guardarMensajeSesion(request, Sesion.ERROR, e.getMessage());
        }
        response.sendRedirect(request.getContextPath() + "/tipos?accion=listar");
    }

    private static TipoPrestamo leerTipoDeFormulario(HttpServletRequest request) {
        TipoPrestamo t = new TipoPrestamo();
        t.setId(Formato.aEntero(primeroNoVacio(
                request.getParameter("tipo_prestamo_id"),
                request.getParameter("id")
        )));
        t.setNombre(request.getParameter("nombre"));
        t.setDescripcion(request.getParameter("descripcion"));

        t.setTasaInteresAnual(Formato.aDecimal(primeroNoVacio(
                request.getParameter("tasa_interes"),
                request.getParameter("tasa_interes_anual"),
                request.getParameter("tasaInteresAnual"),
                request.getParameter("tasa")
        )));
        t.setMontoMinimo(Formato.aDecimal(primeroNoVacio(
                request.getParameter("monto_minimo"),
                request.getParameter("montoMinimo")
        )));
        t.setMontoMaximo(Formato.aDecimal(primeroNoVacio(
                request.getParameter("monto_maximo"),
                request.getParameter("montoMaximo")
        )));
        t.setPlazoMinimoMeses(Formato.aEntero(primeroNoVacio(
                request.getParameter("plazo_minimo"),
                request.getParameter("plazo_minimo_meses"),
                request.getParameter("plazoMinimoMeses")
        )));
        t.setPlazoMaximoMeses(Formato.aEntero(primeroNoVacio(
                request.getParameter("plazo_maximo"),
                request.getParameter("plazo_maximo_meses"),
                request.getParameter("plazoMaximoMeses")
        )));

        BigDecimal mora = Formato.aDecimal(primeroNoVacio(
                request.getParameter("porcentaje_mora"),
                request.getParameter("porcentajeMora"),
                request.getParameter("mora")
        ));
        t.setPorcentajeMora(mora != null ? mora : TipoPrestamoService.MORA_DEFECTO);

        String reqGarantia = primeroNoVacio(
                request.getParameter("requiere_garantia"),
                request.getParameter("requiereGarantia")
        );
        t.setRequiereGarantia("true".equalsIgnoreCase(reqGarantia)
                || "1".equals(reqGarantia)
                || "on".equalsIgnoreCase(reqGarantia));

        String paramActivo = request.getParameter("activo");
        t.setActivo(paramActivo == null
                || "true".equalsIgnoreCase(paramActivo)
                || "1".equals(paramActivo)
                || "on".equalsIgnoreCase(paramActivo));
        return t;
    }

    private static boolean verificarAdmin(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        if (!Sesion.tieneRol(request, Rol.ADMIN)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Solo el Administrador puede gestionar tipos de préstamo.");
            return false;
        }
        return true;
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
