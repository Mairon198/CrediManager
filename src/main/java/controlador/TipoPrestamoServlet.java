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
import modelo.TipoPrestamo;
import servicio.TipoPrestamoService;
import util.Formato;
import util.Web;

/**
 * Catálogo de tipos de préstamo: listar, registrar, editar y desactivar.
 * Las reglas (tasas, montos, plazos, nombre único) las valida TipoPrestamoService.
 */
@WebServlet(name = "TipoPrestamoServlet", urlPatterns = {"/tipos"})
public class TipoPrestamoServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final String FORM = "/views/tipos/formulario.jsp";

    private final TipoPrestamoService tipoService = new TipoPrestamoService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String accion = Web.param(request, "accion");
        if (accion.isEmpty()) accion = "listar";

        try {
            switch (accion) {
                case "listar":
                    request.setAttribute("tipos", tipoService.listar());
                    request.getRequestDispatcher("/views/tipos/listar.jsp").forward(request, response);
                    break;
                case "nuevo":
                    request.getRequestDispatcher(FORM).forward(request, response);
                    break;
                case "editar":
                    request.setAttribute("tipo", tipoService.obtenerPorId(Formato.aEntero(request.getParameter("id"))));
                    request.getRequestDispatcher(FORM).forward(request, response);
                    break;
                default:
                    response.sendError(HttpServletResponse.SC_NOT_FOUND, "La acción solicitada no existe: " + accion);
            }
        } catch (PersistenciaException e) {
            throw new ServletException("No se pudo consultar los tipos de préstamo.", e);
        } catch (CrediManagerException e) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, e.getMessage());
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String accion = Web.param(request, "accion");
        TipoPrestamo t = null;
        try {
            if ("desactivar".equals(accion)) {
                tipoService.desactivar(Formato.aEntero(request.getParameter("id")));
                request.getSession().setAttribute("mensajeTipos", "Tipo de préstamo desactivado.");
                response.sendRedirect(request.getContextPath() + "/tipos?accion=listar");
                return;
            }

            t = leerFormulario(request);
            if (t.getId() > 0) {
                tipoService.actualizar(t);
                request.getSession().setAttribute("mensajeTipos", "Tipo de préstamo actualizado correctamente.");
            } else {
                tipoService.registrar(t);
                request.getSession().setAttribute("mensajeTipos", "Tipo de préstamo registrado correctamente.");
            }
            response.sendRedirect(request.getContextPath() + "/tipos?accion=listar");
        } catch (IllegalArgumentException | CrediManagerException e) {
            request.setAttribute("error", e.getMessage());
            request.setAttribute("tipo", t);
            request.getRequestDispatcher(FORM).forward(request, response);
        }
    }

    /** Lee el formulario. Solo convierte tipos; las reglas las valida TipoPrestamoService. */
    private TipoPrestamo leerFormulario(HttpServletRequest request) {
        TipoPrestamo t = new TipoPrestamo();
        t.setId(Formato.aEntero(request.getParameter("tipo_prestamo_id")));
        t.setNombre(Web.param(request, "nombre"));
        t.setDescripcion(Web.param(request, "descripcion"));
        t.setTasaInteresAnual(decimal(request, "tasa_interes", null));
        t.setMontoMinimo(decimal(request, "monto_minimo", null));
        t.setMontoMaximo(decimal(request, "monto_maximo", null));
        t.setPlazoMinimoMeses(Formato.aEntero(request.getParameter("plazo_minimo")));
        t.setPlazoMaximoMeses(Formato.aEntero(request.getParameter("plazo_maximo")));
        t.setPorcentajeMora(decimal(request, "porcentaje_mora", null));
        t.setRequiereGarantia("true".equals(request.getParameter("requiere_garantia")));
        t.setActivo(!"false".equals(request.getParameter("activo")));
        return t;
    }

    private static BigDecimal decimal(HttpServletRequest request, String nombre, BigDecimal defecto) {
        String texto = request.getParameter(nombre);
        if (texto == null || texto.isBlank()) return defecto;
        BigDecimal v = Formato.aDecimal(texto);
        if (v == null) throw new IllegalArgumentException("El valor de '" + nombre.replace('_', ' ') + "' no es un número válido.");
        return v;
    }
}
