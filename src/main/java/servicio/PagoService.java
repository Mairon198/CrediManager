package servicio;

import dao.CuotaDAO;
import dao.PagoDAO;
import dao.PrestamoDAO;
import dao.impl.CuotaDAOImpl;
import dao.impl.PagoDAOImpl;
import dao.impl.PrestamoDAOImpl;
import excepciones.CrediManagerException;
import excepciones.PersistenciaException;
import excepciones.ReglaNegocioException;
import excepciones.ValidacionException;
import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import modelo.Cuota;
import modelo.Pago;
import modelo.Prestamo;
import modelo.enums.EstadoPrestamo;
import modelo.enums.MetodoPago;
import util.Formato;
import util.Validador;

/**
 * Gestión de pagos de cuotas, cálculo de mora por días de atraso y consultas
 * del historial de recaudación.
 * <p>
 * Fórmula de mora diaria (idéntica a {@code dbo.fn_CalcularMora}):
 * {@code mora = montoCuota * (porcentajeMora / 100) * (diasAtraso / 30)}.
 */
public class PagoService {

    private static final BigDecimal DIVISOR_MORA_DIARIA = new BigDecimal("3000");

    private final PagoDAO pagoDAO;
    private final CuotaDAO cuotaDAO;
    private final PrestamoDAO prestamoDAO;

    public PagoService() {
        this(new PagoDAOImpl(), new CuotaDAOImpl(), new PrestamoDAOImpl());
    }

    public PagoService(PagoDAO pagoDAO, CuotaDAO cuotaDAO, PrestamoDAO prestamoDAO) {
        this.pagoDAO = pagoDAO;
        this.cuotaDAO = cuotaDAO;
        this.prestamoDAO = prestamoDAO;
    }

    /** Resumen previo al cobro de la siguiente cuota pendiente de un préstamo. */
    public static class LiquidacionCuota implements Serializable {

        private static final long serialVersionUID = 1L;

        private Prestamo prestamo;
        private Cuota cuota;
        private int diasAtraso;
        private BigDecimal montoCuota = BigDecimal.ZERO;
        private BigDecimal mora = BigDecimal.ZERO;
        private BigDecimal totalAPagar = BigDecimal.ZERO;

        public Prestamo getPrestamo() { return prestamo; }
        public void setPrestamo(Prestamo prestamo) { this.prestamo = prestamo; }
        public Cuota getCuota() { return cuota; }
        public void setCuota(Cuota cuota) { this.cuota = cuota; }
        public int getDiasAtraso() { return diasAtraso; }
        public void setDiasAtraso(int diasAtraso) { this.diasAtraso = diasAtraso; }
        public BigDecimal getMontoCuota() { return montoCuota; }
        public void setMontoCuota(BigDecimal montoCuota) { this.montoCuota = montoCuota; }
        public BigDecimal getMora() { return mora; }
        public void setMora(BigDecimal mora) { this.mora = mora; }
        public BigDecimal getTotalAPagar() { return totalAPagar; }
        public void setTotalAPagar(BigDecimal totalAPagar) { this.totalAPagar = totalAPagar; }
    }

    /** Calcula los días calendario de atraso; devuelve 0 si el pago es puntual o anticipado. */
    public int calcularDiasAtraso(LocalDate fechaVencimiento, LocalDate fechaPago) {
        if (fechaVencimiento == null || fechaPago == null || !fechaPago.isAfter(fechaVencimiento)) {
            return 0;
        }
        return (int) ChronoUnit.DAYS.between(fechaVencimiento, fechaPago);
    }

    /**
     * Calcula el recargo por mora prorrateando por día el porcentaje mensual:
     * {@code ROUND(montoCuota * porcentajeMora / 100 * diasAtraso / 30, 2)}.
     */
    public BigDecimal calcularMora(BigDecimal montoCuota, BigDecimal porcentajeMoraMensual, int diasAtraso) {
        if (montoCuota == null || porcentajeMoraMensual == null || diasAtraso <= 0
                || montoCuota.signum() <= 0 || porcentajeMoraMensual.signum() <= 0) {
            return BigDecimal.ZERO.setScale(2);
        }
        return montoCuota
                .multiply(porcentajeMoraMensual)
                .multiply(BigDecimal.valueOf(diasAtraso))
                .divide(DIVISOR_MORA_DIARIA, 2, RoundingMode.HALF_UP);
    }

    /** Calcula la mora de una cuota específica en una fecha de pago dada. */
    public BigDecimal calcularMoraCuota(Cuota cuota, BigDecimal porcentajeMoraMensual, LocalDate fechaPago) {
        if (cuota == null) {
            return BigDecimal.ZERO.setScale(2);
        }
        LocalDate diaPago = fechaPago == null ? LocalDate.now() : fechaPago;
        int dias = calcularDiasAtraso(cuota.getFechaVencimiento(), diaPago);
        return calcularMora(cuota.getMontoCuota(), porcentajeMoraMensual, dias);
    }

    /** Obtiene la siguiente cuota pendiente con días de atraso, mora y total al día de hoy. */
    public LiquidacionCuota prepararCobro(int prestamoId) throws CrediManagerException {
        return prepararCobro(prestamoId, null);
    }

    /**
     * Obtiene la siguiente cuota pendiente con días de atraso, mora y total calculados
     * para la fecha de pago indicada (null = hoy).
     */
    public LiquidacionCuota prepararCobro(int prestamoId, LocalDate fechaPago) throws CrediManagerException {
        Validador.positivo(prestamoId, "ID del préstamo");
        Prestamo prestamo = prestamoDAO.buscarPorId(prestamoId)
                .orElseThrow(() -> new ReglaNegocioException("El préstamo indicado no existe."));

        if (!prestamo.getEstado().estaVigente()) {
            throw new ReglaNegocioException("Solo se pueden cobrar cuotas de préstamos ACTIVOS o EN MORA (estado actual: "
                    + prestamo.getEstado().getDescripcion() + ").");
        }

        Cuota siguiente = cuotaDAO.siguientePendiente(prestamoId)
                .orElseThrow(() -> new ReglaNegocioException("El préstamo no tiene cuotas pendientes por cobrar."));

        LocalDate hoy = fechaPago == null ? LocalDate.now() : fechaPago;
        validarFechaPago(prestamo, hoy);
        int dias = calcularDiasAtraso(siguiente.getFechaVencimiento(), hoy);
        BigDecimal mora = pagoDAO.calcularMora(prestamoId, hoy);
        if (mora == null) {
            mora = calcularMora(siguiente.getMontoCuota(), prestamo.getPorcentajeMora(), dias);
        }
        mora = Formato.redondear(mora);
        BigDecimal total = Formato.redondear(siguiente.getMontoCuota().add(mora));

        siguiente.setDiasAtraso(dias);
        siguiente.setMoraAlDia(mora);
        siguiente.setTotalAPagar(total);

        LiquidacionCuota liq = new LiquidacionCuota();
        liq.setPrestamo(prestamo);
        liq.setCuota(siguiente);
        liq.setDiasAtraso(dias);
        liq.setMontoCuota(siguiente.getMontoCuota());
        liq.setMora(mora);
        liq.setTotalAPagar(total);
        return liq;
    }

    /**
     * Registra el pago de la siguiente cuota pendiente con {@code sp_RegistrarPago},
     * actualizando el estado de la cuota (PAGADA) y del préstamo (CANCELADO o ACTIVO).
     */
    public Pago registrarPago(int prestamoId, int usuarioId, MetodoPago metodo, String referencia)
            throws CrediManagerException {
        return registrarPago(prestamoId, usuarioId, metodo, referencia, null);
    }

    /**
     * Igual que {@link #registrarPago(int, int, MetodoPago, String)} pero en la fecha indicada (null = hoy).
     * La fecha es libre (sirve para registrar pagos atrasados o probar la mora); solo no puede ser
     * anterior a la solicitud del préstamo.
     */
    public Pago registrarPago(int prestamoId, int usuarioId, MetodoPago metodo, String referencia, LocalDate fechaPago)
            throws CrediManagerException {
        Validador.positivo(prestamoId, "ID del préstamo");
        Validador.positivo(usuarioId, "Cajero");
        if (metodo == null) {
            throw new ValidacionException("Debe seleccionar un método de pago válido.");
        }

        Prestamo prestamo = prestamoDAO.buscarPorId(prestamoId)
                .orElseThrow(() -> new ReglaNegocioException("El préstamo indicado no existe."));
        if (!prestamo.getEstado().estaVigente()) {
            throw new ReglaNegocioException("Solo se pueden registrar pagos en préstamos ACTIVOS o EN MORA.");
        }

        validarFechaPago(prestamo, fechaPago == null ? LocalDate.now() : fechaPago);
        String refLimpia = (referencia == null || referencia.isBlank()) ? null : referencia.trim();
        return pagoDAO.registrarPago(prestamoId, usuarioId, metodo, refLimpia, fechaPago);
    }

    private void validarFechaPago(Prestamo prestamo, LocalDate fechaPago) throws ValidacionException {
        if (prestamo.getFechaSolicitud() != null && fechaPago.isBefore(prestamo.getFechaSolicitud())) {
            throw new ValidacionException("La fecha de pago no puede ser anterior a la fecha de solicitud del préstamo ("
                    + Formato.fecha(prestamo.getFechaSolicitud()) + ").");
        }
    }

    public Pago obtenerPorId(int pagoId) throws CrediManagerException {
        Validador.positivo(pagoId, "ID del pago");
        return pagoDAO.buscarPorId(pagoId)
                .orElseThrow(() -> new ReglaNegocioException("El recibo de pago solicitado no existe."));
    }

    public Optional<Pago> buscarPorId(int pagoId) throws PersistenciaException {
        return pagoDAO.buscarPorId(pagoId);
    }

    public Optional<Pago> buscarPorRecibo(String numeroRecibo) throws PersistenciaException {
        return pagoDAO.buscarPorRecibo(numeroRecibo);
    }

    public List<Pago> listarPorPrestamo(int prestamoId) throws PersistenciaException {
        return pagoDAO.listarPorPrestamo(prestamoId);
    }

    public List<Pago> listarEntre(LocalDate desde, LocalDate hasta) throws CrediManagerException {
        LocalDate inicio = (desde == null) ? LocalDate.now().minusDays(30) : desde;
        LocalDate fin = (hasta == null) ? LocalDate.now() : hasta;
        if (inicio.isAfter(fin)) {
            throw new ValidacionException("La fecha inicial no puede ser posterior a la fecha final.");
        }
        return pagoDAO.listarEntre(inicio, fin);
    }

    public BigDecimal totalCobradoEntre(LocalDate desde, LocalDate hasta) throws CrediManagerException {
        LocalDate inicio = (desde == null) ? LocalDate.now().minusDays(30) : desde;
        LocalDate fin = (hasta == null) ? LocalDate.now() : hasta;
        if (inicio.isAfter(fin)) {
            throw new ValidacionException("La fecha inicial no puede ser posterior a la fecha final.");
        }
        return pagoDAO.totalCobradoEntre(inicio, fin);
    }

    public List<Prestamo> listarPrestamosVigentes() throws PersistenciaException {
        prestamoDAO.actualizarMora();
        List<Prestamo> vigentes = new ArrayList<>();
        vigentes.addAll(prestamoDAO.listarPorEstado(EstadoPrestamo.EN_MORA));
        vigentes.addAll(prestamoDAO.listarPorEstado(EstadoPrestamo.ACTIVO));
        return vigentes;
    }

    public List<Cuota> listarCuotasVencidas() throws PersistenciaException {
        prestamoDAO.actualizarMora();
        return cuotaDAO.listarVencidas();
    }
}
