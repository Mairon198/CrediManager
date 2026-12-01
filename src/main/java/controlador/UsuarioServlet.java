package controlador;

import excepciones.CrediManagerException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import modelo.Usuario;
import modelo.enums.Rol;
import servicio.AutenticacionService;
import servicio.UsuarioService;
import util.Formato;
import util.Sesion;

/**
 * Gestión de usuarios del sistema (exclusivo para el rol ADMIN).
 * <p>
 * Ruta: {@code /usuarios}.
 */
@WebServlet(name = "UsuarioServlet", urlPatterns = {"/usuarios"})
public class UsuarioServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final String VISTA_LISTAR = "/views/usuarios/listar.jsp";
    private static final String VISTA_FORMULARIO = "/views/usuarios/formulario.jsp";

    private final UsuarioService usuarioService = new UsuarioService();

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
                    request.setAttribute("usuarios", usuarioService.listar());
                    request.setAttribute("roles", Rol.values());
                    request.setAttribute("maximoIntentos", AutenticacionService.MAXIMO_INTENTOS);
                    request.getRequestDispatcher(VISTA_LISTAR).forward(request, response);
                    break;

                case "nuevo":
                    request.setAttribute("usuarioForm", new Usuario());
                    request.setAttribute("roles", Rol.values());
                    request.setAttribute("modoEdicion", false);
                    request.getRequestDispatcher(VISTA_FORMULARIO).forward(request, response);
                    break;

                case "editar": {
                    int id = Formato.aEntero(primeroNoVacio(
                            request.getParameter("id"),
                            request.getParameter("usuario_id")
                    ));
                    Usuario usuario = usuarioService.obtenerPorId(id);
                    request.setAttribute("usuarioForm", usuario);
                    request.setAttribute("usuarioEditar", usuario);
                    request.setAttribute("roles", Rol.values());
                    request.setAttribute("modoEdicion", true);
                    request.getRequestDispatcher(VISTA_FORMULARIO).forward(request, response);
                    break;
                }

                case "desactivar":
                    ejecutarDesactivar(request, response);
                    break;

                case "desbloquear":
                    ejecutarDesbloquear(request, response);
                    break;

                default:
                    response.sendError(HttpServletResponse.SC_NOT_FOUND,
                            "La acción solicitada no existe: " + accion);
            }
        } catch (CrediManagerException e) {
            guardarMensajeSesion(request, Sesion.ERROR, e.getMessage());
            response.sendRedirect(request.getContextPath() + "/usuarios?accion=listar");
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

            case "desbloquear":
                ejecutarDesbloquear(request, response);
                break;

            case "cambiarclave":
            case "restablecerclave":
            case "contrasena":
                ejecutarCambiarClave(request, response);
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
        Usuario u = leerUsuarioDeFormulario(request);
        boolean edicion = u.getId() > 0 || "actualizar".equalsIgnoreCase(request.getParameter("accion"));
        String clave = primeroNoVacio(
                request.getParameter("password"),
                request.getParameter("contrasena"),
                request.getParameter("clave")
        );
        Usuario actual = Sesion.actual(request);
        Integer adminId = actual == null ? null : actual.getId();

        try {
            if (edicion) {
                usuarioService.actualizar(u, adminId);
                if (clave != null && !clave.isBlank()) {
                    usuarioService.cambiarContrasena(u.getId(), clave.toCharArray());
                }
                guardarMensajeSesion(request, Sesion.MENSAJE, "Usuario actualizado correctamente.");
            } else {
                char[] chars = clave == null ? null : clave.toCharArray();
                usuarioService.crear(u, chars);
                guardarMensajeSesion(request, Sesion.MENSAJE, "Usuario creado correctamente.");
            }
            response.sendRedirect(request.getContextPath() + "/usuarios?accion=listar");
        } catch (CrediManagerException e) {
            request.setAttribute("error", e.getMessage());
            request.setAttribute(Sesion.ERROR, e.getMessage());
            request.setAttribute("usuarioForm", u);
            request.setAttribute("usuarioEditar", u);
            request.setAttribute("roles", Rol.values());
            request.setAttribute("modoEdicion", edicion);
            request.getRequestDispatcher(VISTA_FORMULARIO).forward(request, response);
        }
    }

    private void ejecutarDesactivar(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        int id = Formato.aEntero(primeroNoVacio(request.getParameter("id"), request.getParameter("usuario_id")));
        Usuario actual = Sesion.actual(request);
        Integer adminId = actual == null ? null : actual.getId();
        try {
            usuarioService.desactivar(id, adminId);
            guardarMensajeSesion(request, Sesion.MENSAJE, "Usuario desactivado correctamente.");
        } catch (CrediManagerException e) {
            guardarMensajeSesion(request, Sesion.ERROR, e.getMessage());
        }
        response.sendRedirect(request.getContextPath() + "/usuarios?accion=listar");
    }

    private void ejecutarDesbloquear(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        int id = Formato.aEntero(primeroNoVacio(request.getParameter("id"), request.getParameter("usuario_id")));
        try {
            usuarioService.desbloquear(id);
            guardarMensajeSesion(request, Sesion.MENSAJE, "Cuenta de usuario desbloqueada correctamente.");
        } catch (CrediManagerException e) {
            guardarMensajeSesion(request, Sesion.ERROR, e.getMessage());
        }
        response.sendRedirect(request.getContextPath() + "/usuarios?accion=listar");
    }

    private void ejecutarCambiarClave(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        int id = Formato.aEntero(primeroNoVacio(request.getParameter("id"), request.getParameter("usuario_id")));
        String nueva = primeroNoVacio(
                request.getParameter("nuevaContrasena"),
                request.getParameter("password"),
                request.getParameter("contrasena"),
                request.getParameter("clave")
        );
        try {
            usuarioService.cambiarContrasena(id, nueva == null ? null : nueva.toCharArray());
            guardarMensajeSesion(request, Sesion.MENSAJE, "Contraseña actualizada correctamente.");
        } catch (CrediManagerException e) {
            guardarMensajeSesion(request, Sesion.ERROR, e.getMessage());
        }
        response.sendRedirect(request.getContextPath() + "/usuarios?accion=listar");
    }

    private static Usuario leerUsuarioDeFormulario(HttpServletRequest request) {
        Usuario u = new Usuario();
        u.setId(Formato.aEntero(primeroNoVacio(
                request.getParameter("usuario_id"),
                request.getParameter("id")
        )));
        u.setNombreUsuario(primeroNoVacio(
                request.getParameter("username"),
                request.getParameter("nombre_usuario"),
                request.getParameter("nombreUsuario"),
                request.getParameter("usuario")
        ));
        u.setNombreCompleto(primeroNoVacio(
                request.getParameter("nombre"),
                request.getParameter("nombre_completo"),
                request.getParameter("nombreCompleto")
        ));

        String rolTexto = request.getParameter("rol");
        if (rolTexto != null && !rolTexto.isBlank()) {
            try {
                u.setRol(Rol.valueOf(rolTexto.trim().toUpperCase()));
            } catch (IllegalArgumentException ignored) {
                u.setRol(null);
            }
        }

        String paramActivo = request.getParameter("activo");
        u.setActivo(paramActivo == null
                || "true".equalsIgnoreCase(paramActivo)
                || "1".equals(paramActivo)
                || "on".equalsIgnoreCase(paramActivo));
        return u;
    }

    private static boolean verificarAdmin(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        if (!Sesion.tieneRol(request, Rol.ADMIN)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Solo el Administrador puede gestionar usuarios.");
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
