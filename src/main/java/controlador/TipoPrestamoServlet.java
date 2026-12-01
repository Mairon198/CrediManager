package controlador;

import dao.TipoPrestamoDAO;
import dao.impl.TipoPrestamoDAOImpl;
import excepciones.PersistenciaException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.Optional;
import modelo.TipoPrestamo;
import util.Formato;
import util.Web;

/** Catálogo de tipos de préstamo: listar, registrar, editar y desactivar. */
@WebServlet(name = "TipoPrestamoServlet", urlPatterns = {"/tipos"})
public class TipoPrestamoServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final String FORM = "/views/tipos/formulario.jsp";
    private final TipoPrestamoDAO dao = new TipoPrestamoDAOImpl();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String accion = Web.param(request, "accion");
        if (accion.isEmpty()) accion = "listar";

        try {
            switch (accion) {
                case "listar":
                    request.setAttribute("tipos", dao.listar());
                    request.getRequestDispatcher("/views/tipos/listar.jsp").forward(request, response);
                    break;
                case "nuevo":
                    request.getRequestDispatcher(FORM).forward(request, response);
                    break;
                case "editar": {
                    Optional<TipoPrestamo> t = dao.buscarPorId(Formato.aEntero(request.getParameter("id")));
                    if (t.isEmpty()) {
                        response.sendError(HttpServletResponse.SC_NOT_FOUND, "No se encontró el tipo de préstamo.");
                        return;
                    }
                    request.setAttribute("tipo", t.get());
                    request.getRequestDispatcher(FORM).forward(request, response);
                    break;
                }
                default:
                    response.sendError(HttpServletResponse.SC_NOT_FOUND, "La acción solicitada no existe: " + accion);
            }
        } catch (PersistenciaException e) {
            throw new ServletException("No se pudo consultar los tipos de préstamo.", e);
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
                dao.desactivar(Formato.aEntero(request.getParameter("id")));
                request.getSession().setAttribute("mensajeTipos", "Tipo de préstamo desactivado.");
                response.sendRedirect(request.getContextPath() + "/tipos?accion=listar");
                return;
            }

            t = leerFormulario(request);
            if (dao.existeNombre(t.getNombre(), t.getId())) {
                throw new IllegalArgumentException("Ya existe un tipo de préstamo con ese nombre.");
            }
            if (t.getId() > 0) {
                dao.actualizar(t);
                request.getSession().setAttribute("mensajeTipos", "Tipo de préstamo actualizado correctamente.");
            } else {
                dao.insertar(t);
                request.getSession().setAttribute("mensajeTipos", "Tipo de préstamo registrado correctamente.");
            }
            response.sendRedirect(request.getContextPath() + "/tipos?accion=listar");
        } catch (IllegalArgumentException | PersistenciaException e) {
            request.setAttribute("error", e.getMessage());
            request.setAttribute("tipo", t);
            request.getRequestDispatcher(FORM).forward(request, response);
        }
    }

    private TipoPrestamo leerFormulario(HttpServletRequest request) {
        TipoPrestamo t = new TipoPrestamo();
        t.setId(Formato.aEntero(request.getParameter("tipo_prestamo_id")));
        t.setNombre(Web.param(request, "nombre"));
        t.setDescripcion(Web.param(request, "descripcion"));
        t.setTasaInteresAnual(decimal(request, "tasa_interes", BigDecimal.ZERO));
        t.setMontoMinimo(decimal(request, "monto_minimo", BigDecimal.ZERO));
        t.setMontoMaximo(decimal(request, "monto_maximo", BigDecimal.ZERO));
        t.setPlazoMinimoMeses(Formato.aEntero(request.getParameter("plazo_minimo")));
        t.setPlazoMaximoMeses(Formato.aEntero(request.getParameter("plazo_maximo")));
        t.setPorcentajeMora(decimal(request, "porcentaje_mora", new BigDecimal("5")));
        t.setRequiereGarantia("true".equals(request.getParameter("requiere_garantia")));
        t.setActivo(!"false".equals(request.getParameter("activo")));

        // Mismas reglas que los CHECK de dbo.TiposPrestamo, con mensajes claros
        if (t.getNombre().isEmpty()) throw new IllegalArgumentException("El nombre es obligatorio.");
        if (t.getTasaInteresAnual().compareTo(BigDecimal.ZERO) < 0 || t.getTasaInteresAnual().compareTo(new BigDecimal("100")) > 0)
            throw new IllegalArgumentException("La tasa de interés debe estar entre 0 y 100.");
        if (t.getMontoMinimo().signum() <= 0) throw new IllegalArgumentException("El monto mínimo debe ser mayor que 0.");
        if (t.getMontoMaximo().compareTo(t.getMontoMinimo()) < 0)
            throw new IllegalArgumentException("El monto máximo no puede ser menor que el mínimo.");
        if (t.getPlazoMinimoMeses() <= 0) throw new IllegalArgumentException("El plazo mínimo debe ser de al menos 1 mes.");
        if (t.getPlazoMaximoMeses() < t.getPlazoMinimoMeses())
            throw new IllegalArgumentException("El plazo máximo no puede ser menor que el mínimo.");
        if (t.getPorcentajeMora().signum() < 0 || t.getPorcentajeMora().compareTo(new BigDecimal("100")) > 0)
            throw new IllegalArgumentException("El porcentaje de mora debe estar entre 0 y 100.");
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
