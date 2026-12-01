package servicio;

import dao.FiadorDAO;
import dao.PrestamoDAO;
import dao.impl.FiadorDAOImpl;
import dao.impl.PrestamoDAOImpl;
import excepciones.PersistenciaException;
import excepciones.ValidacionException;
import modelo.Fiador;
import util.Validador;
import java.math.BigDecimal;
import java.util.List;

/** Reglas de negocio para fiadores de un préstamo. */
public class FiadorService {
    private final FiadorDAO fiadorDAO;
    private final PrestamoDAO prestamoDAO;
    public FiadorService() { this(new FiadorDAOImpl(), new PrestamoDAOImpl()); }
    public FiadorService(FiadorDAO fiadorDAO, PrestamoDAO prestamoDAO) { this.fiadorDAO=fiadorDAO; this.prestamoDAO=prestamoDAO; }
    public List<Fiador> listarPorPrestamo(int prestamoId) throws PersistenciaException { validarPrestamo(prestamoId); return fiadorDAO.listarPorPrestamo(prestamoId); }
    public Fiador buscar(int id) throws PersistenciaException {
        if (id <= 0) throw new IllegalArgumentException("Seleccione un fiador válido.");
        return fiadorDAO.buscarPorId(id).orElseThrow(() -> new IllegalArgumentException("No se encontró el fiador."));
    }
    public void guardar(Fiador f) throws PersistenciaException {
        validarPrestamo(f.getPrestamoId());
        try { Validador.identidad(f.getIdentidad()); Validador.telefono(f.getTelefono()); }
        catch (ValidacionException ex) { throw new IllegalArgumentException(ex.getMessage()); }
        f.setIdentidad(Validador.normalizarIdentidad(f.getIdentidad()));
        if (f.getNombre()==null || f.getNombre().isBlank() || f.getApellido()==null || f.getApellido().isBlank()) throw new IllegalArgumentException("Nombre y apellido son obligatorios.");
        if (f.getNombre().trim().length()>60 || f.getApellido().trim().length()>60) throw new IllegalArgumentException("Nombre y apellido no pueden superar 60 caracteres.");
        if (f.getDireccion()!=null && f.getDireccion().length()>200) throw new IllegalArgumentException("La dirección no puede superar 200 caracteres.");
        if (f.getParentesco()!=null && f.getParentesco().length()>40) throw new IllegalArgumentException("El parentesco no puede superar 40 caracteres.");
        BigDecimal ingreso=f.getIngresoMensual()==null?BigDecimal.ZERO:f.getIngresoMensual();
        if (ingreso.signum()<0) throw new IllegalArgumentException("El ingreso mensual no puede ser negativo.");
        if (fiadorDAO.existeEnPrestamo(f.getPrestamoId(),f.getIdentidad(),f.getId()>0?f.getId():null)) throw new IllegalArgumentException("Ese fiador ya está registrado para este préstamo.");
        f.setIngresoMensual(ingreso); f.setTelefono(Validador.normalizarTelefono(f.getTelefono())); f.setNombre(f.getNombre().trim()); f.setApellido(f.getApellido().trim()); f.setActivo(true);
        if (f.getId()>0) { if (!fiadorDAO.actualizar(f)) throw new IllegalArgumentException("No se encontró el fiador para actualizar."); }
        else fiadorDAO.insertar(f);
    }
    public void desactivar(int id) throws PersistenciaException { if(id<=0 || !fiadorDAO.desactivar(id)) throw new IllegalArgumentException("No se encontró el fiador."); }
    private void validarPrestamo(int id) throws PersistenciaException { if(id<=0 || prestamoDAO.buscarPorId(id).isEmpty()) throw new IllegalArgumentException("El préstamo seleccionado no existe."); }
}
