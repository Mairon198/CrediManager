package util;

import dao.impl.UsuarioDAOImpl;
import excepciones.PersistenciaException;
import jakarta.servlet.http.HttpServletRequest;
import modelo.Usuario;

/** Utilidades compartidas por los Servlets y las vistas JSP. */
public final class Web {

    private Web() {
    }

    /** Escapa texto para mostrarlo en HTML sin romper la página. */
    public static String esc(Object valor) {
        if (valor == null) {
            return "";
        }
        String s = valor.toString();
        StringBuilder sb = new StringBuilder(s.length());
        for (char c : s.toCharArray()) {
            switch (c) {
                case '<': sb.append("&lt;"); break;
                case '>': sb.append("&gt;"); break;
                case '&': sb.append("&amp;"); break;
                case '"': sb.append("&quot;"); break;
                case '\'': sb.append("&#39;"); break;
                default: sb.append(c);
            }
        }
        return sb.toString();
    }

    /** Texto del parámetro sin espacios, o "" si no viene. */
    public static String param(HttpServletRequest request, String nombre) {
        String v = request.getParameter(nombre);
        return v == null ? "" : v.trim();
    }

    /**
     * Id del usuario que registra la operación (préstamos y pagos lo exigen).
     * Usa el usuario de la sesión; mientras no exista el login, toma el primer
     * usuario activo de dbo.Usuarios.
     */
    public static int usuarioOperador(HttpServletRequest request) throws PersistenciaException {
        Usuario enSesion = Sesion.actual(request);
        if (enSesion != null && enSesion.getId() > 0) {
            return enSesion.getId();
        }
        return new UsuarioDAOImpl().listar().stream()
                .filter(Usuario::isActivo)
                .map(Usuario::getId)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "No hay usuarios activos. Registre primero un usuario en el módulo Usuarios."));
    }
}
