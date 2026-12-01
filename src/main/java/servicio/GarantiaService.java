package servicio;

import dao.GarantiaDAO;
import dao.PrestamoDAO;
import dao.impl.GarantiaDAOImpl;
import dao.impl.PrestamoDAOImpl;
import excepciones.PersistenciaException;
import modelo.Garantia;
import modelo.enums.TipoGarantia;
import java.math.BigDecimal;
import java.util.List;

/** Reglas de negocio para garantías asociadas a un préstamo. */
public class GarantiaService {
    private final GarantiaDAO garantiaDAO;
    private final PrestamoDAO prestamoDAO;

    public GarantiaService() { this(new GarantiaDAOImpl(), new PrestamoDAOImpl()); }
    public GarantiaService(GarantiaDAO garantiaDAO, PrestamoDAO prestamoDAO) {
        this.garantiaDAO = garantiaDAO; this.prestamoDAO = prestamoDAO;
    }
    public List<Garantia> listarPorPrestamo(int prestamoId) throws PersistenciaException {
        validarPrestamo(prestamoId); return garantiaDAO.listarPorPrestamo(prestamoId);
    }
    public Garantia buscar(int id) throws PersistenciaException {
        if (id <= 0) throw new IllegalArgumentException("Seleccione una garantía válida.");
        return garantiaDAO.buscarPorId(id).orElseThrow(() -> new IllegalArgumentException("No se encontró la garantía."));
    }
    public void guardar(Garantia g) throws PersistenciaException {
        validar(g);
        validarPrestamo(g.getPrestamoId());
        if (g.getId() > 0) {
            if (!garantiaDAO.actualizar(g)) throw new IllegalArgumentException("No se encontró la garantía para actualizar.");
        } else garantiaDAO.insertar(g);
    }
    public void desactivar(int id) throws PersistenciaException {
        if (id <= 0 || !garantiaDAO.desactivar(id)) throw new IllegalArgumentException("No se encontró la garantía.");
    }
    private void validarPrestamo(int id) throws PersistenciaException {
        if (id <= 0 || prestamoDAO.buscarPorId(id).isEmpty()) throw new IllegalArgumentException("El préstamo seleccionado no existe.");
    }
    private void validar(Garantia g) {
        if (g == null || g.getTipo() == null) throw new IllegalArgumentException("Seleccione el tipo de garantía.");
        if (g.getDescripcion() == null || g.getDescripcion().isBlank()) throw new IllegalArgumentException("La descripción es obligatoria.");
        if (g.getDescripcion().trim().length() > 300) throw new IllegalArgumentException("La descripción no puede superar 300 caracteres.");
        BigDecimal valor = g.getValorEstimado();
        if (valor == null || valor.signum() <= 0) throw new IllegalArgumentException("El valor estimado debe ser mayor que cero.");
        if (valor.scale() > 2 || valor.precision() > 12) throw new IllegalArgumentException("El valor estimado no es válido.");
        g.setDescripcion(g.getDescripcion().trim());
        g.setActivo(true);
    }
}
