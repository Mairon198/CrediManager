package controlador;

import dao.ClienteDAO;
import dao.impl.ClienteDAOImpl;
import excepciones.PersistenciaException;
import excepciones.ValidacionException;
import util.Validador;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import modelo.Cliente;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@WebServlet(name = "ClienteServlet", urlPatterns = {"/clientes"})
public class ClienteServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private final ClienteDAO clienteDAO = new ClienteDAOImpl();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String accion = valor(request.getParameter("accion"), "listar");

        try {
            switch (accion) {
                case "listar": {
                    String filtro = valor(request.getParameter("filtro"), "").trim();
                    List<Cliente> todos = filtro.isEmpty() ? clienteDAO.listar() : clienteDAO.buscarPorCriterio(filtro);
                    int tamano = 10;
                    int totalPaginas = Math.max(1, (int)Math.ceil(todos.size() / (double)tamano));
                    int pagina = 1;
                    try { pagina = Math.max(1, Integer.parseInt(valor(request.getParameter("pagina"), "1"))); } catch (NumberFormatException ignored) { pagina = 1; }
                    pagina = Math.min(pagina, totalPaginas);
                    int inicio = (pagina - 1) * tamano;
                    List<Cliente> clientes = todos.subList(inicio, Math.min(inicio + tamano, todos.size()));
                    request.setAttribute("clientes", clientes);
                    request.setAttribute("filtro", filtro);
                    request.setAttribute("paginaActual", pagina);
                    request.setAttribute("totalPaginas", totalPaginas);
                    request.getRequestDispatcher("/views/clientes/listar.jsp").forward(request, response);
                    break;
                }
                case "nuevo":
                    request.setAttribute("tituloPagina", "Registrar cliente");
                    request.setAttribute("modoEdicion", false);
                    request.getRequestDispatcher("/views/clientes/formulario.jsp").forward(request, response);
                    break;
                case "editar": {
                    int id = Integer.parseInt(request.getParameter("id"));
                    Optional<Cliente> encontrado = clienteDAO.buscarPorId(id);
                    if (encontrado.isEmpty()) {
                        response.sendError(HttpServletResponse.SC_NOT_FOUND, "No se encontró el cliente.");
                        return;
                    }
                    request.setAttribute("cliente", encontrado.get());
                    request.setAttribute("modoEdicion", true);
                    request.setAttribute("tituloPagina", "Editar cliente");
                    request.getRequestDispatcher("/views/clientes/formulario.jsp").forward(request, response);
                    break;
                }
                case "desactivar":
                    int id = Integer.parseInt(request.getParameter("id"));
                    clienteDAO.desactivar(id);
                    request.getSession().setAttribute("mensajeClientes", "Cliente desactivado correctamente.");
                    response.sendRedirect(request.getContextPath() + "/clientes?accion=listar");
                    break;
                default:
                    response.sendError(HttpServletResponse.SC_NOT_FOUND, "Acción no válida: " + accion);
            }
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "El identificador del cliente no es válido.");
        } catch (PersistenciaException e) {
            throw new ServletException("No se pudo consultar la información de clientes.", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String accion = valor(request.getParameter("accion"), "");

        try {
            if ("desactivar".equals(accion)) {
                int id = Integer.parseInt(request.getParameter("id"));
                if (!clienteDAO.desactivar(id)) {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND, "No se encontró el cliente.");
                    return;
                }
                request.getSession().setAttribute("mensajeClientes", "Cliente desactivado correctamente.");
                response.sendRedirect(request.getContextPath() + "/clientes?accion=listar");
                return;
            }

            Cliente cliente = leerFormulario(request);
            if (clienteDAO.existeIdentidad(cliente.getIdentidad(), cliente.getId() > 0 ? cliente.getId() : null)) {
                request.setAttribute("error", "Ya existe un cliente registrado con esa identidad.");
                request.setAttribute("cliente", cliente);
                request.setAttribute("modoEdicion", cliente.getId() > 0);
                request.setAttribute("tituloPagina", cliente.getId() > 0 ? "Editar cliente" : "Registrar cliente");
                request.getRequestDispatcher("/views/clientes/formulario.jsp").forward(request, response);
                return;
            }

            if ("guardar".equals(accion)) {
                clienteDAO.insertar(cliente);
                request.getSession().setAttribute("mensajeClientes", "Cliente registrado correctamente.");
            } else if ("actualizar".equals(accion)) {
                if (cliente.getId() <= 0 || !clienteDAO.actualizar(cliente)) {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND, "No se encontró el cliente para actualizar.");
                    return;
                }
                request.getSession().setAttribute("mensajeClientes", "Cliente actualizado correctamente.");
            } else {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Acción POST no válida.");
                return;
            }
            response.sendRedirect(request.getContextPath() + "/clientes?accion=listar");
        } catch (IllegalArgumentException e) {
            request.setAttribute("error", e.getMessage() == null ? "Revisa los datos ingresados." : e.getMessage());
            request.setAttribute("modoEdicion", "actualizar".equals(accion));
            request.setAttribute("tituloPagina", "Revisar datos del cliente");
            request.getRequestDispatcher("/views/clientes/formulario.jsp").forward(request, response);
        } catch (PersistenciaException e) {
            throw new ServletException("No se pudo guardar el cliente en SQL Server.", e);
        }
    }

    private Cliente leerFormulario(HttpServletRequest request) {
        Cliente c = new Cliente();
        String id = request.getParameter("cliente_id");
        if (id != null && !id.isBlank()) c.setId(Integer.parseInt(id));

        String identidad = valor(request.getParameter("identificacion"), "").trim();
        String telefono = request.getParameter("telefono");
        String correo = request.getParameter("correo");
        try {
            // La BD exige identidad 0000-0000-00000, teléfono 9999-9999 y correo válido.
            Validador.identidad(identidad);
            Validador.telefono(telefono);
            Validador.correo(correo);
        } catch (ValidacionException e) {
            throw new IllegalArgumentException(e.getMessage());
        }
        c.setIdentidad(Validador.normalizarIdentidad(identidad));
        c.setNombre(valor(request.getParameter("nombre"), "").trim());
        c.setApellido(valor(request.getParameter("apellido"), "").trim());
        c.setTelefono(Validador.normalizarTelefono(telefono));
        c.setCorreo(correo == null ? null : correo.trim());
        c.setDireccion(request.getParameter("direccion"));
        c.setOcupacion(request.getParameter("ocupacion"));

        String ingreso = valor(request.getParameter("ingreso_mensual"), "0").trim().replace(",", "");
        BigDecimal monto;
        try {
            monto = ingreso.isEmpty() ? BigDecimal.ZERO : new BigDecimal(ingreso);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("El ingreso mensual debe ser un número (ejemplo: 15000.00).");
        }
        if (monto.signum() < 0) throw new IllegalArgumentException("El ingreso mensual no puede ser negativo.");
        c.setIngresoMensual(monto);
        c.setActivo(true);

        if (c.getIdentidad().isBlank() || c.getNombre().isBlank() || c.getApellido().isBlank()) {
            throw new IllegalArgumentException("Identidad, nombre y apellido son obligatorios.");
        }
        return c;
    }

    private static String valor(String texto, String defecto) {
        return texto == null ? defecto : texto;
    }
}