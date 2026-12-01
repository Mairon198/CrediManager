package servicio;

import dao.UsuarioDAO;
import dao.impl.UsuarioDAOImpl;
import excepciones.CrediManagerException;
import excepciones.DuplicadoException;
import excepciones.PersistenciaException;
import excepciones.ReglaNegocioException;
import excepciones.ValidacionException;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import modelo.Usuario;
import modelo.enums.Rol;
import util.Seguridad;
import util.Validador;

/**
 * Gestión de usuarios del sistema: creación con huella PBKDF2-SHA256, edición,
 * desactivación, desbloqueo de cuentas y cambio de contraseña.
 */
public class UsuarioService {

    private final UsuarioDAO usuarioDAO;

    public UsuarioService() {
        this(new UsuarioDAOImpl());
    }

    public UsuarioService(UsuarioDAO usuarioDAO) {
        this.usuarioDAO = usuarioDAO;
    }

    public int crear(Usuario usuario, char[] contrasena) throws CrediManagerException {
        try {
            validarDatosUsuario(usuario, null);
            Validador.contrasena(contrasena);

            String sal = Seguridad.nuevaSal();
            String huella = Seguridad.huella(contrasena, sal, Seguridad.ITERACIONES);

            usuario.setSal(sal);
            usuario.setHuella(huella);
            usuario.setIteraciones(Seguridad.ITERACIONES);
            return usuarioDAO.insertar(usuario);
        } finally {
            limpiar(contrasena);
        }
    }

    public boolean actualizar(Usuario usuario, Integer adminActualId) throws CrediManagerException {
        if (usuario == null || usuario.getId() <= 0) {
            throw new ValidacionException("El identificador del usuario no es válido.");
        }
        obtenerPorId(usuario.getId());
        validarDatosUsuario(usuario, usuario.getId());

        if (adminActualId != null && adminActualId == usuario.getId()) {
            if (!usuario.isActivo()) {
                throw new ReglaNegocioException("No puede desactivar su propio usuario con sesión activa.");
            }
            if (usuario.getRol() != Rol.ADMIN) {
                throw new ReglaNegocioException("No puede quitarse a sí mismo el rol de Administrador.");
            }
        }
        return usuarioDAO.actualizar(usuario);
    }

    public boolean desactivar(int usuarioId, Integer adminActualId) throws CrediManagerException {
        Validador.positivo(usuarioId, "ID del usuario");
        obtenerPorId(usuarioId);
        if (adminActualId != null && adminActualId == usuarioId) {
            throw new ReglaNegocioException("No puede desactivar su propio usuario con sesión activa.");
        }
        return usuarioDAO.desactivar(usuarioId);
    }

    public boolean desbloquear(int usuarioId) throws CrediManagerException {
        Validador.positivo(usuarioId, "ID del usuario");
        obtenerPorId(usuarioId);
        return usuarioDAO.desbloquear(usuarioId);
    }

    public boolean cambiarContrasena(int usuarioId, char[] nuevaContrasena) throws CrediManagerException {
        try {
            Validador.positivo(usuarioId, "ID del usuario");
            obtenerPorId(usuarioId);
            Validador.contrasena(nuevaContrasena);

            String sal = Seguridad.nuevaSal();
            String huella = Seguridad.huella(nuevaContrasena, sal, Seguridad.ITERACIONES);
            return usuarioDAO.cambiarContrasena(usuarioId, sal, huella, Seguridad.ITERACIONES);
        } finally {
            limpiar(nuevaContrasena);
        }
    }

    /**
     * Cambio de contraseña propia verificando la clave actual y la confirmación
     * (listo para ser usado por {@code PerfilServlet}).
     */
    public boolean cambiarContrasenaPropia(int usuarioId, char[] contrasenaActual,
                                           char[] nuevaContrasena, char[] confirmacion)
            throws CrediManagerException {
        try {
            if (contrasenaActual == null || contrasenaActual.length == 0) {
                throw new ValidacionException("Debe ingresar su contraseña actual.");
            }
            Validador.contrasena(nuevaContrasena);
            if (confirmacion == null || !Arrays.equals(nuevaContrasena, confirmacion)) {
                throw new ValidacionException("La confirmación de la nueva contraseña no coincide.");
            }

            Usuario u = obtenerPorId(usuarioId);
            boolean actualCorrecta = Seguridad.verificar(
                    contrasenaActual, u.getSal(), u.getIteraciones(), u.getHuella());
            if (!actualCorrecta) {
                throw new ReglaNegocioException("La contraseña actual es incorrecta.");
            }

            String sal = Seguridad.nuevaSal();
            String huella = Seguridad.huella(nuevaContrasena, sal, Seguridad.ITERACIONES);
            return usuarioDAO.cambiarContrasena(usuarioId, sal, huella, Seguridad.ITERACIONES);
        } finally {
            limpiar(contrasenaActual);
            limpiar(nuevaContrasena);
            limpiar(confirmacion);
        }
    }

    public Usuario obtenerPorId(int usuarioId) throws CrediManagerException {
        Validador.positivo(usuarioId, "ID del usuario");
        return usuarioDAO.buscarPorId(usuarioId)
                .orElseThrow(() -> new ReglaNegocioException("El usuario solicitado no existe."));
    }

    public Optional<Usuario> buscarPorId(int usuarioId) throws PersistenciaException {
        return usuarioDAO.buscarPorId(usuarioId);
    }

    public List<Usuario> listar() throws PersistenciaException {
        return usuarioDAO.listar();
    }

    private void validarDatosUsuario(Usuario u, Integer excluirId) throws CrediManagerException {
        if (u == null) {
            throw new ValidacionException("Los datos del usuario son obligatorios.");
        }
        if (u.getNombreUsuario() != null) {
            u.setNombreUsuario(u.getNombreUsuario().trim().toLowerCase());
        }
        Validador.nombreUsuario(u.getNombreUsuario());

        Validador.requerido(u.getNombreCompleto(), "Nombre completo");
        u.setNombreCompleto(u.getNombreCompleto().trim());

        if (u.getRol() == null) {
            throw new ValidacionException("Debe seleccionar un rol para el usuario.");
        }

        if (usuarioDAO.existeNombreUsuario(u.getNombreUsuario(), excluirId)) {
            throw new DuplicadoException("El nombre de usuario '" + u.getNombreUsuario() + "' ya está en uso.");
        }
    }

    private static void limpiar(char[] arreglo) {
        if (arreglo != null) {
            Arrays.fill(arreglo, '\0');
        }
    }
}
