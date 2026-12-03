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
import java.util.List;
import modelo.Cliente;
import servicio.ClienteService;
import util.Formato;
import util.Web;

/**
 * Clientes: listar con búsqueda y paginación, registrar, editar y desactivar.
 * Las validaciones (identidad, teléfono, correo, duplicados, préstamos vigentes)
 * las hace ClienteService.
 */
@WebServlet(name = "ClienteServlet", urlPatterns = {"/clientes"})
public class ClienteServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final String LISTA = "/views/clientes/listar.jsp";
    private static final String FORM = "/views/clientes/formulario.jsp";
    private static final int TAMANO_PAGINA = 10;

    private final ClienteService clienteService = new ClienteService();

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
                    mostrarFormulario(request, response, null, false, null);
                    break;
                case "editar": {
                    Cliente cliente = clienteService.obtenerPorId(Formato.aEntero(request.getParameter("id")));
                    mostrarFormulario(request, response, cliente, true, null);
                    break;
                }
                case "desactivar":
                    cambiarEstado(request, response, "desactivar");
                    break;
                default:
                    response.sendError(HttpServletResponse.SC_NOT_FOUND, "Acción no válida: " + accion);
            }
        } catch (PersistenciaException e) {
            throw new ServletException("No se pudo consultar la información de clientes.", e);
        } catch (CrediManagerException e) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, e.getMessage());
        }
    }

    private void listar(HttpServletRequest request, HttpServletResponse response)
            throws PersistenciaException, ServletException, IOException {
        String filtro = Web.param(request, "filtro");
        int total = clienteService.contar(filtro);
        int totalPaginas = Math.max(1, clienteService.calcularTotalPaginas(total, TAMANO_PAGINA));
        int pagina = Math.min(Math.max(1, Formato.aEntero(request.getParameter("pagina"))), totalPaginas);

        List<Cliente> clientes = clienteService.buscarPaginado(filtro, pagina, TAMANO_PAGINA);
        request.setAttribute("clientes", clientes);
        request.setAttribute("prestamosPorCliente", clienteService.contarPrestamosPorCliente());
        request.setAttribute("filtro", filtro);
        request.setAttribute("paginaActual", pagina);
        request.setAttribute("totalPaginas", totalPaginas);
        request.getRequestDispatcher(LISTA).forward(request, response);
    }

    private void mostrarFormulario(HttpServletRequest request, HttpServletResponse response, Cliente cliente,
                                   boolean edicion, String error) throws ServletException, IOException {
        request.setAttribute("cliente", cliente);
        request.setAttribute("modoEdicion", edicion);
        request.setAttribute("tituloPagina", edicion ? "Editar cliente" : "Registrar cliente");
        request.setAttribute("error", error);
        request.getRequestDispatcher(FORM).forward(request, response);
    }

    /** Desactivar, reactivar o eliminar un cliente desde la lista. */
    private void cambiarEstado(HttpServletRequest request, HttpServletResponse response, String accion)
            throws IOException, PersistenciaException {
        int id = Formato.aEntero(request.getParameter("id"));
        try {
            String mensaje;
            switch (accion) {
                case "activar":
                    clienteService.activar(id);
                    mensaje = "Cliente activado nuevamente.";
                    break;
                case "eliminar":
                    clienteService.eliminar(id);
                    mensaje = "Cliente eliminado correctamente.";
                    break;
                default:
                    clienteService.desactivar(id);
                    mensaje = "Cliente desactivado correctamente.";
            }
            request.getSession().setAttribute("mensajeClientes", mensaje);
        } catch (PersistenciaException e) {
            throw e;
        } catch (CrediManagerException e) {
            // Por ejemplo: tiene préstamos vigentes o registrados
            request.getSession().setAttribute("errorClientes", e.getMessage());
        }
        response.sendRedirect(request.getContextPath() + "/clientes?accion=listar");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String accion = Web.param(request, "accion");

        try {
            if ("desactivar".equals(accion) || "activar".equals(accion) || "eliminar".equals(accion)) {
                cambiarEstado(request, response, accion);
                return;
            }

            Cliente cliente = leerFormulario(request);
            try {
                if ("guardar".equals(accion) && cliente.getId() <= 0) {
                    clienteService.registrar(cliente);
                    request.getSession().setAttribute("mensajeClientes", "Cliente registrado correctamente.");
                } else if ("actualizar".equals(accion) || cliente.getId() > 0) {
                    clienteService.actualizar(cliente);
                    request.getSession().setAttribute("mensajeClientes", "Cliente actualizado correctamente.");
                } else {
                    response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Acción POST no válida.");
                    return;
                }
                response.sendRedirect(request.getContextPath() + "/clientes?accion=listar");
            } catch (PersistenciaException e) {
                throw e;
            } catch (CrediManagerException e) {
                // Validación, identidad duplicada u otra regla del negocio
                mostrarFormulario(request, response, cliente, cliente.getId() > 0, e.getMessage());
            }
        } catch (IllegalArgumentException e) {
            mostrarFormulario(request, response, null, "actualizar".equals(accion), e.getMessage());
        } catch (PersistenciaException e) {
            throw new ServletException("No se pudo guardar el cliente en SQL Server.", e);
        }
    }

    /** Lee el formulario. Solo convierte tipos; las reglas las valida ClienteService. */
    private Cliente leerFormulario(HttpServletRequest request) {
        Cliente c = new Cliente();
        c.setId(Formato.aEntero(request.getParameter("cliente_id")));
        c.setIdentidad(Web.param(request, "identificacion"));
        c.setNombre(Web.param(request, "nombre"));
        c.setApellido(Web.param(request, "apellido"));
        c.setTelefono(Web.param(request, "telefono"));
        c.setCorreo(Web.param(request, "correo"));
        c.setDireccion(Web.param(request, "direccion"));
        c.setOcupacion(Web.param(request, "ocupacion"));
        c.setActivo(true);

        String ingreso = Web.param(request, "ingreso_mensual");
        BigDecimal monto = ingreso.isEmpty() ? BigDecimal.ZERO : Formato.aDecimal(ingreso);
        if (monto == null) {
            throw new IllegalArgumentException("El ingreso mensual debe ser un número (ejemplo: 15000.00).");
        }
        c.setIngresoMensual(monto);
        return c;
    }
}
