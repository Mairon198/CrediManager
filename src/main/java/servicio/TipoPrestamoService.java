package servicio;

import dao.TipoPrestamoDAO;
import dao.impl.TipoPrestamoDAOImpl;
import excepciones.CrediManagerException;
import excepciones.DuplicadoException;
import excepciones.PersistenciaException;
import excepciones.ReglaNegocioException;
import excepciones.ValidacionException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import modelo.TipoPrestamo;
import util.Formato;
import util.Validador;

/**
 * Catálogo de tipos de préstamo (solo ADMIN): validación de montos, plazos,
 * tasas de interés y porcentaje de mora.
 */
public class TipoPrestamoService {

    public static final BigDecimal MORA_DEFECTO = new BigDecimal("5.00");
    private static final BigDecimal CIEN = new BigDecimal("100");

    private final TipoPrestamoDAO tipoPrestamoDAO;

    public TipoPrestamoService() {
        this(new TipoPrestamoDAOImpl());
    }

    public TipoPrestamoService(TipoPrestamoDAO tipoPrestamoDAO) {
        this.tipoPrestamoDAO = tipoPrestamoDAO;
    }

    public int registrar(TipoPrestamo tipo) throws CrediManagerException {
        validarYNormalizar(tipo, null);
        tipo.setActivo(true);
        return tipoPrestamoDAO.insertar(tipo);
    }

    public boolean actualizar(TipoPrestamo tipo) throws CrediManagerException {
        if (tipo == null || tipo.getId() <= 0) {
            throw new ValidacionException("El identificador del tipo de préstamo no es válido.");
        }
        obtenerPorId(tipo.getId());
        validarYNormalizar(tipo, tipo.getId());
        return tipoPrestamoDAO.actualizar(tipo);
    }

    public boolean desactivar(int id) throws CrediManagerException {
        Validador.positivo(id, "ID del tipo de préstamo");
        obtenerPorId(id);
        return tipoPrestamoDAO.desactivar(id);
    }

    public TipoPrestamo obtenerPorId(int id) throws CrediManagerException {
        Validador.positivo(id, "ID del tipo de préstamo");
        return tipoPrestamoDAO.buscarPorId(id)
                .orElseThrow(() -> new ReglaNegocioException("El tipo de préstamo solicitado no existe."));
    }

    public Optional<TipoPrestamo> buscarPorId(int id) throws PersistenciaException {
        return tipoPrestamoDAO.buscarPorId(id);
    }

    public List<TipoPrestamo> listar() throws PersistenciaException {
        return tipoPrestamoDAO.listar();
    }

    public List<TipoPrestamo> listarActivos() throws PersistenciaException {
        return tipoPrestamoDAO.listarActivos();
    }

    private void validarYNormalizar(TipoPrestamo t, Integer excluirId) throws CrediManagerException {
        if (t == null) {
            throw new ValidacionException("Los datos del tipo de préstamo son obligatorios.");
        }

        Validador.requerido(t.getNombre(), "Nombre");
        t.setNombre(t.getNombre().trim());
        if (t.getDescripcion() != null) {
            String desc = t.getDescripcion().trim();
            t.setDescripcion(desc.isEmpty() ? null : desc);
        }

        validarPorcentaje(t.getTasaInteresAnual(), "Tasa de interés anual");
        t.setTasaInteresAnual(Formato.redondear(t.getTasaInteresAnual()));

        if (t.getPorcentajeMora() == null) {
            t.setPorcentajeMora(MORA_DEFECTO);
        }
        validarPorcentaje(t.getPorcentajeMora(), "Porcentaje de mora mensual");
        t.setPorcentajeMora(Formato.redondear(t.getPorcentajeMora()));

        Validador.positivo(t.getMontoMinimo(), "Monto mínimo");
        Validador.positivo(t.getMontoMaximo(), "Monto máximo");
        if (t.getMontoMaximo().compareTo(t.getMontoMinimo()) < 0) {
            throw new ValidacionException("El monto máximo no puede ser menor que el monto mínimo.");
        }
        t.setMontoMinimo(Formato.redondear(t.getMontoMinimo()));
        t.setMontoMaximo(Formato.redondear(t.getMontoMaximo()));

        Validador.positivo(t.getPlazoMinimoMeses(), "Plazo mínimo en meses");
        Validador.positivo(t.getPlazoMaximoMeses(), "Plazo máximo en meses");
        if (t.getPlazoMaximoMeses() < t.getPlazoMinimoMeses()) {
            throw new ValidacionException("El plazo máximo en meses no puede ser menor que el plazo mínimo.");
        }

        if (tipoPrestamoDAO.existeNombre(t.getNombre(), excluirId)) {
            throw new DuplicadoException("Ya existe un tipo de préstamo con el nombre '" + t.getNombre() + "'.");
        }
    }

    private static void validarPorcentaje(BigDecimal valor, String campo) throws ValidacionException {
        if (valor == null || valor.signum() < 0 || valor.compareTo(CIEN) > 0) {
            throw new ValidacionException("El campo '" + campo + "' debe estar entre 0 % y 100 %.");
        }
    }
}
