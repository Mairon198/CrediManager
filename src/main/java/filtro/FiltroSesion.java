package filtro;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import modelo.Usuario;
import modelo.enums.Rol;
import util.Sesion;

/**
 * Protege todas las rutas de la aplicación:
 * <ul>
 *   <li>Si no hay sesión activa ({@link Sesion#activa}), redirige a {@code /login}.</li>
 *   <li>Si el rol del usuario no tiene permiso para la ruta ({@link Sesion#tieneRol}),
 *       muestra la página de acceso denegado (HTTP 403).</li>
 * </ul>
 */
@WebFilter(filterName = "FiltroSesion", urlPatterns = {"/*"})
public class FiltroSesion implements Filter {

    private static final String[] VISTAS_DENEGADO = {
        "/views/errores/403.jsp",
        "/views/errores/acceso-denegado.jsp",
        "/views/errores/acceso_denegado.jsp",
        "/views/errores/accesoDenegado.jsp",
        "/views/errores/denegado.jsp"
    };

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        req.setCharacterEncoding("UTF-8");
        resp.setCharacterEncoding("UTF-8");

        String ruta = obtenerRutaRelativa(req);

        // Raíz del sitio: envía al tablero si hay sesión o a /login si no la hay
        if (ruta.isEmpty() || "/".equals(ruta) || "/index.html".equals(ruta) || "/index.jsp".equals(ruta)) {
            String destino = Sesion.activa(req) ? "/tablero" : "/login";
            resp.sendRedirect(req.getContextPath() + destino);
            return;
        }

        // Rutas públicas: login, recursos estáticos y páginas de error
        if (esRutaPublica(ruta)) {
            chain.doFilter(request, response);
            return;
        }

        // Bloquear acceso directo por URL a fragmentos de plantilla
        if (ruta.startsWith("/includes/")) {
            denegarAcceso(req, resp, "No se permite el acceso directo a fragmentos internos.");
            return;
        }

        // Si no hay sesión iniciada, redirigir a /login
        if (!Sesion.activa(req)) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        // Evitar páginas en caché del navegador tras cerrar sesión
        resp.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        resp.setHeader("Pragma", "no-cache");
        resp.setDateHeader("Expires", 0);

        // Validar permisos según el rol del usuario autenticado
        if (!tienePermisoParaRuta(req, ruta)) {
            Usuario actual = Sesion.actual(req);
            String rolDesc = (actual != null && actual.getRol() != null) ? actual.getRol().getDescripcion() : "actual";
            denegarAcceso(req, resp,
                    "Acceso denegado: el rol '" + rolDesc + "' no tiene permisos para acceder a esta ruta.");
            return;
        }

        chain.doFilter(request, response);
    }

    private static String obtenerRutaRelativa(HttpServletRequest req) {
        String uri = req.getRequestURI();
        String contexto = req.getContextPath();
        if (contexto != null && !contexto.isEmpty() && uri.startsWith(contexto)) {
            return uri.substring(contexto.length());
        }
        return uri;
    }

    private static boolean esRutaPublica(String ruta) {
        return "/login".equals(ruta)
                || "/login.jsp".equals(ruta)
                || "/views/login.jsp".equals(ruta)
                || "/favicon.ico".equals(ruta)
                || ruta.startsWith("/assets/")
                || ruta.startsWith("/views/errores/");
    }

    static boolean tienePermisoParaRuta(HttpServletRequest req, String ruta) {
        if (Sesion.tieneRol(req, Rol.ADMIN)) {
            return true;
        }

        // Exclusivo de Administrador: usuarios y catálogo de tipos de préstamo
        if (coincideModulo(ruta, "/usuarios", "/views/usuarios")
                || coincideModulo(ruta, "/tipos", "/views/tipos")
                || coincideModulo(ruta, "/tipos-prestamo", "/views/tipos")) {
            return false;
        }

        // Módulos de Asesor: clientes, préstamos, garantías y simulador
        if (coincideModulo(ruta, "/clientes", "/views/clientes")
                || coincideModulo(ruta, "/prestamos", "/views/prestamos")
                || coincideModulo(ruta, "/garantias", "/views/garantias")
                || coincideModulo(ruta, "/simulador", "/views/simulador")) {
            // Permitir al Cajero consultar detalle y plan de pagos (solo lectura GET) para apoyar cobros
            if ("GET".equalsIgnoreCase(req.getMethod())
                    && "/prestamos".equals(ruta)
                    && ("plan-pagos".equalsIgnoreCase(req.getParameter("accion"))
                        || "detalle".equalsIgnoreCase(req.getParameter("accion")))
                    && Sesion.tieneRol(req, Rol.CAJERO)) {
                return true;
            }
            return Sesion.tieneRol(req, Rol.ASESOR);
        }

        // Módulo de Cajero: cobros e historial de pagos
        if (coincideModulo(ruta, "/pagos", "/views/pagos")) {
            return Sesion.tieneRol(req, Rol.CAJERO);
        }

        // Rutas comunes a todos los roles autenticados: tablero, perfil y reportes
        if (coincideModulo(ruta, "/tablero", "/views/dashboard.jsp")
                || "/dashboard".equals(ruta)
                || "/dashboard.jsp".equals(ruta)
                || coincideModulo(ruta, "/perfil", "/views/perfil")
                || coincideModulo(ruta, "/reportes", "/views/reportes")) {
            return Sesion.tieneRol(req, Rol.ASESOR, Rol.CAJERO);
        }

        return false;
    }

    private static boolean coincideModulo(String ruta, String servletPath, String carpetaVistas) {
        return ruta.equals(servletPath)
                || ruta.startsWith(servletPath + "/")
                || ruta.equals(carpetaVistas)
                || ruta.startsWith(carpetaVistas + "/");
    }

    private void denegarAcceso(HttpServletRequest req, HttpServletResponse resp, String mensaje)
            throws ServletException, IOException {
        resp.setStatus(HttpServletResponse.SC_FORBIDDEN);
        req.setAttribute(Sesion.ERROR, mensaje);
        req.setAttribute("mensajeError", mensaje);

        for (String vista : VISTAS_DENEGADO) {
            if (req.getServletContext().getResource(vista) != null) {
                req.getRequestDispatcher(vista).forward(req, resp);
                return;
            }
        }

        // Respaldo HTML 403 mientras el Integrante 3 agrega la vista en /views/errores/
        resp.setContentType("text/html;charset=UTF-8");
        String ctx = req.getContextPath();
        try (PrintWriter out = resp.getWriter()) {
            out.println("<!DOCTYPE html><html lang='es'><head><meta charset='UTF-8'>");
            out.println("<meta name='viewport' content='width=device-width, initial-scale=1'>");
            out.println("<title>403 Acceso denegado | CrediManager</title>");
            out.println("<link href='https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css' rel='stylesheet'>");
            out.println("</head><body class='bg-light d-flex align-items-center min-vh-100'>");
            out.println("<div class='container text-center'><div class='card shadow-sm border-0 rounded-4 p-5 mx-auto' style='max-width:520px'>");
            out.println("<h1 class='display-5 fw-bold text-danger mb-2'>403</h1>");
            out.println("<h4 class='fw-semibold mb-3'>Acceso denegado</h4>");
            out.println("<p class='text-muted mb-4'>" + mensaje + "</p>");
            out.println("<div class='d-flex gap-2 justify-content-center'>");
            out.println("<a class='btn btn-primary' href='" + ctx + "/tablero'>Volver al Dashboard</a>");
            out.println("<a class='btn btn-outline-secondary' href='" + ctx + "/login?accion=salir'>Cambiar de usuario</a>");
            out.println("</div></div></div></body></html>");
        }
    }
}
