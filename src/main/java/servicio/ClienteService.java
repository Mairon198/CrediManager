package servicio;

import dao.ClienteDAO;
import dao.PrestamoDAO;
import dao.impl.ClienteDAOImpl;
import dao.impl.PrestamoDAOImpl;
import excepciones.CrediManagerException;
import excepciones.DuplicadoException;
import excepciones.PersistenciaException;
import excepciones.ReglaNegocioException;
import excepciones.ValidacionException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import modelo.Cliente;
import modelo.Prestamo;
import util.Formato;
import util.Validador;

/**
 * Reglas de negocio de clientes: validación y normalización de identidad (DNI)
 * y teléfono, control de identidad duplicada, CRUD y búsqueda paginada.
 */
public class ClienteService {

    public static final int TAMANO_PAGINA_DEFECTO = 10;

    private final ClienteDAO clienteDAO;
    private final PrestamoDAO prestamoDAO;

    public ClienteService() {
        this(new ClienteDAOImpl(), new PrestamoDAOImpl());
    }

    public ClienteService(ClienteDAO clienteDAO, PrestamoDAO prestamoDAO) {
        this.clienteDAO = clienteDAO;
        this.prestamoDAO = prestamoDAO;
    }

    public int registrar(Cliente cliente) throws CrediManagerException {
        validarYNormalizar(cliente, null);
        cliente.setActivo(true);
        return clienteDAO.insertar(cliente);
    }

    public boolean actualizar(Cliente cliente) throws CrediManagerException {
        if (cliente == null || cliente.getId() <= 0) {
            throw new ValidacionException("El identificador del cliente no es válido.");
        }
        obtenerPorId(cliente.getId());
        validarYNormalizar(cliente, cliente.getId());
        if (!cliente.isActivo()) {
            verificarSinPrestamosVigentes(cliente.getId());
        }
        return clienteDAO.actualizar(cliente);
    }

    public boolean desactivar(int clienteId) throws CrediManagerException {
        Validador.positivo(clienteId, "ID del cliente");
        obtenerPorId(clienteId);
        verificarSinPrestamosVigentes(clienteId);
        return clienteDAO.desactivar(clienteId);
    }

    /** Reactiva un cliente que fue desactivado. */
    public boolean activar(int clienteId) throws CrediManagerException {
        Cliente c = obtenerPorId(clienteId);
        if (c.isActivo()) {
            throw new ReglaNegocioException("El cliente " + c.getNombreCompleto() + " ya está activo.");
        }
        return clienteDAO.activar(clienteId);
    }

    /**
     * Elimina definitivamente un cliente. Solo se permite si no tiene ningún préstamo registrado
     * (en cualquier estado), para no perder el historial crediticio.
     */
    public void eliminar(int clienteId) throws CrediManagerException {
        Cliente c = obtenerPorId(clienteId);
        int prestamos = clienteDAO.contarPrestamos(clienteId);
        if (prestamos > 0 || !clienteDAO.eliminar(clienteId)) {
            throw new ReglaNegocioException("No se puede eliminar a " + c.getNombreCompleto() + " porque tiene "
                    + Math.max(prestamos, 1) + " préstamo(s) registrado(s). Puede desactivarlo en su lugar.");
        }
    }

    /** Cantidad de préstamos por cliente, para saber a quién se le puede ofrecer la opción de eliminar. */
    public Map<Integer, Integer> contarPrestamosPorCliente() throws PersistenciaException {
        return clienteDAO.contarPrestamosPorCliente();
    }

    public Cliente obtenerPorId(int clienteId) throws CrediManagerException {
        Validador.positivo(clienteId, "ID del cliente");
        return clienteDAO.buscarPorId(clienteId)
                .orElseThrow(() -> new ReglaNegocioException("El cliente solicitado no existe."));
    }

    public Optional<Cliente> buscarPorId(int clienteId) throws PersistenciaException {
        return clienteDAO.buscarPorId(clienteId);
    }

    public Optional<Cliente> buscarPorIdentidad(String identidad) throws CrediManagerException {
        Validador.identidad(identidad);
        return clienteDAO.buscarPorIdentidad(Validador.normalizarIdentidad(identidad));
    }

    public List<Cliente> listar() throws PersistenciaException {
        return clienteDAO.listar();
    }

    public List<Cliente> listarActivos() throws PersistenciaException {
        return clienteDAO.listarActivos();
    }

    public List<Cliente> buscar(String filtro) throws PersistenciaException {
        if (filtro == null || filtro.isBlank()) {
            return clienteDAO.listar();
        }
        return clienteDAO.buscarPorCriterio(filtro.trim());
    }

    public List<Cliente> buscarPaginado(String filtro, int pagina, int tamano) throws PersistenciaException {
        int paginaSegura = Math.max(pagina, 1);
        int tamanoSeguro = tamano > 0 ? tamano : TAMANO_PAGINA_DEFECTO;
        return clienteDAO.buscarPaginado(filtro, paginaSegura, tamanoSeguro);
    }

    public int contar(String filtro) throws PersistenciaException {
        return clienteDAO.contar(filtro);
    }

    public int calcularTotalPaginas(int totalRegistros, int tamanoPagina) {
        int tamanoSeguro = tamanoPagina > 0 ? tamanoPagina : TAMANO_PAGINA_DEFECTO;
        return Math.max(1, (int) Math.ceil((double) totalRegistros / tamanoSeguro));
    }

    private void validarYNormalizar(Cliente c, Integer excluirId) throws CrediManagerException {
        if (c == null) {
            throw new ValidacionException("Los datos del cliente son obligatorios.");
        }

        Validador.identidad(c.getIdentidad());
        String identidadNormalizada = Validador.normalizarIdentidad(c.getIdentidad());
        c.setIdentidad(identidadNormalizada);

        Validador.requerido(c.getNombre(), "Nombre");
        Validador.requerido(c.getApellido(), "Apellido");
        c.setNombre(c.getNombre().trim());
        c.setApellido(c.getApellido().trim());

        Validador.telefono(c.getTelefono());
        c.setTelefono(Validador.normalizarTelefono(c.getTelefono()));

        Validador.correo(c.getCorreo());
        if (c.getCorreo() != null) {
            String correoLimpio = c.getCorreo().trim();
            c.setCorreo(correoLimpio.isEmpty() ? null : correoLimpio);
        }

        if (c.getDireccion() != null) {
            String dir = c.getDireccion().trim();
            c.setDireccion(dir.isEmpty() ? null : dir);
        }

        if (c.getOcupacion() != null) {
            String ocu = c.getOcupacion().trim();
            c.setOcupacion(ocu.isEmpty() ? null : ocu);
        }

        if (c.getIngresoMensual() == null) {
            c.setIngresoMensual(BigDecimal.ZERO);
        }
        Validador.noNegativo(c.getIngresoMensual(), "Ingreso mensual");
        c.setIngresoMensual(Formato.redondear(c.getIngresoMensual()));

        if (clienteDAO.existeIdentidad(identidadNormalizada, excluirId)) {
            throw new DuplicadoException("Ya existe un cliente registrado con la identidad " + identidadNormalizada + ".");
        }
    }

    private void verificarSinPrestamosVigentes(int clienteId) throws CrediManagerException {
        List<Prestamo> prestamos = prestamoDAO.listarPorCliente(clienteId);
        for (Prestamo p : prestamos) {
            if (p.getEstado() != null && p.getEstado().estaVigente()) {
                throw new ReglaNegocioException("No se puede desactivar el cliente porque mantiene el préstamo vigente "
                        + p.getNumeroPrestamo() + " (" + p.getEstado().getDescripcion() + ").");
            }
        }
    }
}
