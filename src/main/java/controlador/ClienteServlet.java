package controlador;

import excepciones.CrediManagerException;
import excepciones.PersistenciaException;
import excepciones.ValidacionException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import modelo.Cliente;
import servicio.ClienteService;
import util.Formato;
import util.Sesion;

/**
 * CRUD de clientes conectado con {@link ClienteService}: listar, buscar,
 * paginar, crear, editar y desactivar validando DNI duplicado.
 * <p>
 * Ruta: {@code /clientes}.
 */
@WebServlet(name = "ClienteServlet", urlPatterns = {"/clientes"})
public class ClienteServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final String VISTA_LISTAR = "/views/clientes/listar.jsp";
    private static final String VISTA_FORMULARIO = "/views/clientes/formulario.jsp";

    private final ClienteService clienteService = new ClienteService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        trasladarMensajesSesion(request);
        String accion = valor(request.getParameter("accion"), "listar").trim().toLowerCase();

        try {
            switch (accion) {
                case "listar": {
                    String filtro = primeroNoVacio(
                            request.getParameter("filtro"),
                            request.getParameter("q")
                    );
                    filtro = filtro == null ? "" : filtro.trim();

                    String paramPagina = request.getParameter("pagina");
                    int tamano = Formato.aEntero(request.getParameter("tamano"));
                    if (tamano <= 0) {
                        tamano = ClienteService.TAMANO_PAGINA_DEFECTO;
                    }
                    int totalRegistros = clienteService.contar(filtro);
                    int totalPaginas = clienteService.calcularTotalPaginas(totalRegistros, tamano);
                    int pagina = Math.min(Math.max(Formato.aEntero(paramPagina), 1), totalPaginas);

                    List<Cliente> clientes = (paramPagina != null && !paramPagina.isBlank())
                            ? clienteService.buscarPaginado(filtro, pagina, tamano)
                            : clienteService.buscar(filtro);

                    request.setAttribute("clientes", clientes);
                    request.setAttribute("filtro", filtro);
                    request.setAttribute("paginaActual", pagina);
                    request.setAttribute("totalPaginas", totalPaginas);
                    request.setAttribute("totalRegistros", totalRegistros);
                    request.setAttribute("tamanoPagina", tamano);
                    request.getRequestDispatcher(VISTA_LISTAR).forward(request, response);
                    break;
                }

                case "nuevo":
                    request.setAttribute("cliente", new Cliente());
                    request.setAttribute("tituloPagina", "Registrar cliente");
                    request.setAttribute("modoEdicion", false);
                    request.getRequestDispatcher(VISTA_FORMULARIO).forward(request, response);
                    break;

                case "editar": {
                    int id = Formato.aEntero(request.getParameter("id"));
                    Cliente encontrado = clienteService.obtenerPorId(id);
                    request.setAttribute("cliente", encontrado);
                    request.setAttribute("modoEdicion", true);
                    request.setAttribute("tituloPagina", "Editar cliente");
                    request.getRequestDispatcher(VISTA_FORMULARIO).forward(request, response);
                    break;
                }

                case "desactivar":
                    ejecutarDesactivar(request, response);
                    break;

                default:
                    response.sendError(HttpServletResponse.SC_NOT_FOUND, "Acción no válida: " + accion);
            }
        } catch (PersistenciaException e) {
            throw new ServletException("No se pudo consultar la información de clientes.", e);
        } catch (CrediManagerException e) {
            guardarFlashCliente(request, false, e.getMessage());
            response.sendRedirect(request.getContextPath() + "/clientes?accion=listar");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String accion = valor(request.getParameter("accion"), "guardar").trim().toLowerCase();

        if ("desactivar".equals(accion) || "eliminar".equals(accion)) {
            ejecutarDesactivar(request, response);
            return;
        }

        Cliente cliente = new Cliente();
        boolean edicion = "actualizar".equals(accion);

        try {
            cliente = leerFormulario(request);
            edicion = edicion || cliente.getId() > 0;

            if (edicion) {
                clienteService.actualizar(cliente);
                guardarFlashCliente(request, true, "Cliente actualizado correctamente.");
            } else {
                clienteService.registrar(cliente);
                guardarFlashCliente(request, true, "Cliente registrado correctamente.");
            }
            response.sendRedirect(request.getContextPath() + "/clientes?accion=listar");
        } catch (PersistenciaException e) {
            throw new ServletException("No se pudo guardar el cliente en SQL Server.", e);
        } catch (CrediManagerException e) {
            request.setAttribute("error", e.getMessage());
            request.setAttribute("cliente", cliente);
            request.setAttribute("modoEdicion", edicion);
            request.setAttribute("tituloPagina", edicion ? "Editar cliente" : "Registrar cliente");
            request.getRequestDispatcher(VISTA_FORMULARIO).forward(request, response);
        }
    }

    private void ejecutarDesactivar(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int id = Formato.aEntero(primeroNoVacio(
                request.getParameter("id"),
                request.getParameter("cliente_id")
        ));
        try {
            clienteService.desactivar(id);
            guardarFlashCliente(request, true, "Cliente desactivado correctamente.");
        } catch (PersistenciaException e) {
            throw new ServletException("Error al desactivar el cliente en SQL Server.", e);
        } catch (CrediManagerException e) {
            guardarFlashCliente(request, false, e.getMessage());
        }
        response.sendRedirect(request.getContextPath() + "/clientes?accion=listar");
    }

    private static Cliente leerFormulario(HttpServletRequest request) throws ValidacionException {
        Cliente c = new Cliente();
        String id = primeroNoVacio(request.getParameter("cliente_id"), request.getParameter("id"));
        if (id != null && !id.isBlank()) {
            c.setId(Formato.aEntero(id));
        }

        c.setIdentidad(valor(primeroNoVacio(
                request.getParameter("identificacion"),
                request.getParameter("identidad"),
                request.getParameter("dni")
        ), "").trim());
        c.setNombre(valor(request.getParameter("nombre"), "").trim());
        c.setApellido(valor(request.getParameter("apellido"), "").trim());
        c.setTelefono(request.getParameter("telefono"));
        c.setCorreo(request.getParameter("correo"));
        c.setDireccion(request.getParameter("direccion"));
        c.setOcupacion(request.getParameter("ocupacion"));

        String ingresoTexto = valor(primeroNoVacio(
                request.getParameter("ingreso_mensual"),
                request.getParameter("ingresoMensual")
        ), "0").trim().replace(",", "");

        try {
            BigDecimal monto = ingresoTexto.isEmpty() ? BigDecimal.ZERO : new BigDecimal(ingresoTexto);
            c.setIngresoMensual(monto);
        } catch (NumberFormatException e) {
            throw new ValidacionException("El ingreso mensual debe ser un número válido (ejemplo: 15000.00).");
        }

        String paramActivo = request.getParameter("activo");
        c.setActivo(paramActivo == null
                || "true".equalsIgnoreCase(paramActivo)
                || "1".equals(paramActivo)
                || "on".equalsIgnoreCase(paramActivo));
        return c;
    }

    private static void guardarFlashCliente(HttpServletRequest request, boolean exito, String texto) {
        HttpSession sesion = request.getSession(true);
        if (exito) {
            sesion.setAttribute("mensajeClientes", texto);
            sesion.setAttribute(Sesion.MENSAJE, texto);
        } else {
            sesion.setAttribute(Sesion.ERROR, texto);
            sesion.setAttribute("mensajeClientes", texto);
        }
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
            request.setAttribute(Sesion.ERROR, error);
            sesion.removeAttribute(Sesion.ERROR);
        }
    }

    private static String valor(String texto, String defecto) {
        return texto == null ? defecto : texto;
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
