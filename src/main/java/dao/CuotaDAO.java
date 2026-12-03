package dao;

import excepciones.PersistenciaException;
import java.util.List;
import java.util.Optional;
import modelo.Cuota;

/** Contrato de persistencia del plan de pagos. Las cuotas las crea sp_DesembolsarPrestamo. */
public interface CuotaDAO {

    List<Cuota> listarPorPrestamo(int prestamoId) throws PersistenciaException;

    Optional<Cuota> buscarPorId(int cuotaId) throws PersistenciaException;

    /** La cuota que toca cobrar (la más antigua sin pagar). */
    Optional<Cuota> siguientePendiente(int prestamoId) throws PersistenciaException;

    /**
     * DEMOSTRACIÓN: mueve el vencimiento de una cuota no pagada a {@code nuevoVencimiento} (en el pasado),
     * la marca VENCIDA y pasa el préstamo de ACTIVO a EN_MORA, para que se genere mora real.
     */
    boolean simularAtraso(int cuotaId, java.time.LocalDate nuevoVencimiento) throws PersistenciaException;

    /**
     * Devuelve la cuota a su vencimiento original (desembolso + número de cuota en meses) y recalcula
     * su estado; si el préstamo ya no tiene cuotas vencidas, vuelve de EN_MORA a ACTIVO.
     */
    boolean quitarAtraso(int cuotaId, java.time.LocalDate hoy) throws PersistenciaException;

    /** Cuotas atrasadas con días de atraso y mora al día (vista vw_CuotasVencidas). */
    List<Cuota> listarVencidas() throws PersistenciaException;
}
