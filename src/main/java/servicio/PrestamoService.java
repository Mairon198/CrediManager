package servicio;

import dao.ClienteDAO;
import dao.CuotaDAO;
import dao.FiadorDAO;
import dao.GarantiaDAO;
import dao.PrestamoDAO;
import dao.TipoPrestamoDAO;
import dao.impl.ClienteDAOImpl;
import dao.impl.CuotaDAOImpl;
import dao.impl.FiadorDAOImpl;
import dao.impl.GarantiaDAOImpl;
import dao.impl.PrestamoDAOImpl;
import dao.impl.TipoPrestamoDAOImpl;
import excepciones.CrediManagerException;
import excepciones.PersistenciaException;
import excepciones.ReglaNegocioException;
import excepciones.ValidacionException;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import modelo.Cliente;
import modelo.Cuota;
import modelo.enums.EstadoCuota;
import modelo.Prestamo;
import modelo.TipoPrestamo;
import modelo.enums.EstadoPrestamo;
import util.Formato;
import util.Validador;

/**
 * Lógica de negocio para préstamos: solicitud, edición en estado SOLICITADO,
 * evaluación crediticia (monto máximo según ingreso y límites del tipo),
 * aprobación, rechazo, desembolso y plan de pagos.
 */
public class PrestamoService {

    private final PrestamoDAO prestamoDAO;
    private final ClienteDAO clienteDAO;
    private final TipoPrestamoDAO tipoPrestamoDAO;
    private final CuotaDAO cuotaDAO;
    private final GarantiaDAO garantiaDAO;
    private final FiadorDAO fiadorDAO;
    private final AmortizacionService amortizacionService;

    public PrestamoService() {
        this(
                new PrestamoDAOImpl(),
                new ClienteDAOImpl(),
                new TipoPrestamoDAOImpl(),
                new CuotaDAOImpl(),
                new GarantiaDAOImpl(),
                new FiadorDAOImpl(),
                new AmortizacionService()
        );
    }

    public PrestamoService(PrestamoDAO prestamoDAO, ClienteDAO clienteDAO, TipoPrestamoDAO tipoPrestamoDAO,
                           CuotaDAO cuotaDAO, GarantiaDAO garantiaDAO, FiadorDAO fiadorDAO,
                           AmortizacionService amortizacionService) {
        this.prestamoDAO = prestamoDAO;
        this.clienteDAO = clienteDAO;
        this.tipoPrestamoDAO = tipoPrestamoDAO;
        this.cuotaDAO = cuotaDAO;
        this.garantiaDAO = garantiaDAO;
        this.fiadorDAO = fiadorDAO;
        this.amortizacionService = amortizacionService;
    }

    /** Resultado detallado de la evaluación crediticia de una solicitud. */
    public static class EvaluacionPrestamo implements Serializable {

        private static final long serialVersionUID = 1L;

        private boolean aprobable;
        private BigDecimal cuotaEstimada = BigDecimal.ZERO;
        private BigDecimal cuotaMaximaCliente = BigDecimal.ZERO;
        private BigDecimal montoMaximoPorIngreso = BigDecimal.ZERO;
        private BigDecimal montoMaximoPermitido = BigDecimal.ZERO;
        private boolean cumpleCapacidadPago;
        private boolean cumpleLimitesTipo;
        private boolean requiereGarantia;
        private boolean tieneGarantiaOFiador;
        private final List<String> observaciones = new ArrayList<>();

        public boolean isAprobable() { return aprobable; }
        public void setAprobable(boolean aprobable) { this.aprobable = aprobable; }
        public BigDecimal getCuotaEstimada() { return cuotaEstimada; }
        public void setCuotaEstimada(BigDecimal cuotaEstimada) { this.cuotaEstimada = cuotaEstimada; }
        public BigDecimal getCuotaMaximaCliente() { return cuotaMaximaCliente; }
        public void setCuotaMaximaCliente(BigDecimal cuotaMaximaCliente) { this.cuotaMaximaCliente = cuotaMaximaCliente; }
        public BigDecimal getMontoMaximoPorIngreso() { return montoMaximoPorIngreso; }
        public void setMontoMaximoPorIngreso(BigDecimal montoMaximoPorIngreso) { this.montoMaximoPorIngreso = montoMaximoPorIngreso; }
        public BigDecimal getMontoMaximoPermitido() { return montoMaximoPermitido; }
        public void setMontoMaximoPermitido(BigDecimal montoMaximoPermitido) { this.montoMaximoPermitido = montoMaximoPermitido; }
        public boolean isCumpleCapacidadPago() { return cumpleCapacidadPago; }
        public void setCumpleCapacidadPago(boolean cumpleCapacidadPago) { this.cumpleCapacidadPago = cumpleCapacidadPago; }
        public boolean isCumpleLimitesTipo() { return cumpleLimitesTipo; }
        public void setCumpleLimitesTipo(boolean cumpleLimitesTipo) { this.cumpleLimitesTipo = cumpleLimitesTipo; }
        public boolean isRequiereGarantia() { return requiereGarantia; }
        public void setRequiereGarantia(boolean requiereGarantia) { this.requiereGarantia = requiereGarantia; }
        public boolean isTieneGarantiaOFiador() { return tieneGarantiaOFiador; }
        public void setTieneGarantiaOFiador(boolean tieneGarantiaOFiador) { this.tieneGarantiaOFiador = tieneGarantiaOFiador; }
        public List<String> getObservaciones() { return observaciones; }

        public String getMotivoResumen() {
            return observaciones.isEmpty()
                    ? "La solicitud cumple todas las condiciones para ser aprobada."
                    : String.join(" ", observaciones);
        }
    }

    public int registrarSolicitud(Prestamo prestamo) throws CrediManagerException {
        if (prestamo == null) {
            throw new ValidacionException("Los datos de la solicitud son obligatorios.");
        }
        if (prestamo.getCliente() == null || prestamo.getCliente().getId() <= 0) {
            throw new ValidacionException("Debe seleccionar un cliente válido.");
        }
        if (prestamo.getTipoPrestamo() == null || prestamo.getTipoPrestamo().getId() <= 0) {
            throw new ValidacionException("Debe seleccionar un tipo de préstamo válido.");
        }
        Validador.positivo(prestamo.getUsuarioId(), "Usuario que registra");

        Cliente cliente = obtenerClienteActivo(prestamo.getCliente().getId());
        TipoPrestamo tipo = obtenerTipoActivo(prestamo.getTipoPrestamo().getId());
        validarCondicionesConTipo(prestamo.getMonto(), prestamo.getPlazoMeses(), tipo);

        if (prestamo.getFechaSolicitud() != null && prestamo.getFechaSolicitud().isAfter(LocalDate.now())) {
            throw new ValidacionException("La fecha de solicitud no puede ser futura.");
        }

        prestamo.setCliente(cliente);
        prestamo.setTipoPrestamo(tipo);
        prestamo.setMonto(Formato.redondear(prestamo.getMonto()));
        prestamo.setTasaInteresAnual(tipo.getTasaInteresAnual());
        prestamo.setPorcentajeMora(tipo.getPorcentajeMora());
        prestamo.setEstado(EstadoPrestamo.SOLICITADO);
        return prestamoDAO.registrarSolicitud(prestamo);
    }

    public boolean actualizarSolicitud(Prestamo prestamo) throws CrediManagerException {
        if (prestamo == null || prestamo.getId() <= 0) {
            throw new ValidacionException("El identificador del préstamo no es válido.");
        }
        Prestamo actual = obtenerPorId(prestamo.getId());
        if (actual.getEstado() != EstadoPrestamo.SOLICITADO) {
            throw new ReglaNegocioException("Solo se pueden editar solicitudes en estado SOLICITADO.");
        }
        if (prestamo.getCliente() == null || prestamo.getCliente().getId() <= 0) {
            throw new ValidacionException("Debe seleccionar un cliente válido.");
        }
        if (prestamo.getTipoPrestamo() == null || prestamo.getTipoPrestamo().getId() <= 0) {
            throw new ValidacionException("Debe seleccionar un tipo de préstamo válido.");
        }

        obtenerClienteActivo(prestamo.getCliente().getId());
        TipoPrestamo tipo = obtenerTipoActivo(prestamo.getTipoPrestamo().getId());
        validarCondicionesConTipo(prestamo.getMonto(), prestamo.getPlazoMeses(), tipo);

        prestamo.setMonto(Formato.redondear(prestamo.getMonto()));
        return prestamoDAO.actualizarSolicitud(prestamo);
    }

    public EvaluacionPrestamo evaluarPrestamo(int prestamoId) throws CrediManagerException {
        Prestamo prestamo = obtenerPorId(prestamoId);
        Cliente cliente = clienteDAO.buscarPorId(prestamo.getCliente().getId())
                .orElseThrow(() -> new ReglaNegocioException("El cliente del préstamo no existe."));
        TipoPrestamo tipo = tipoPrestamoDAO.buscarPorId(prestamo.getTipoPrestamo().getId())
                .orElseThrow(() -> new ReglaNegocioException("El tipo de préstamo no existe."));

        boolean tieneRespaldo = !garantiaDAO.listarPorPrestamo(prestamoId).isEmpty()
                || !fiadorDAO.listarPorPrestamo(prestamoId).isEmpty();

        return evaluarCondiciones(
                cliente,
                tipo,
                prestamo.getMonto(),
                prestamo.getPlazoMeses(),
                prestamo.getTasaInteresAnual(),
                tieneRespaldo
        );
    }

    public EvaluacionPrestamo evaluarCondiciones(Cliente cliente, TipoPrestamo tipo, BigDecimal monto,
                                                 int plazoMeses, BigDecimal tasaPactada, boolean tieneRespaldo)
            throws CrediManagerException {
        if (cliente == null) {
            throw new ValidacionException("El cliente es obligatorio para evaluar el préstamo.");
        }
        if (tipo == null) {
            throw new ValidacionException("El tipo de préstamo es obligatorio para evaluar.");
        }

        BigDecimal tasa = (tasaPactada != null && tasaPactada.signum() > 0)
                ? tasaPactada
                : tipo.getTasaInteresAnual();

        EvaluacionPrestamo ev = new EvaluacionPrestamo();
        BigDecimal cuota = amortizacionService.calcularCuotaMensual(monto, tasa, plazoMeses);
        BigDecimal cuotaMax = amortizacionService.calcularCapacidadPagoMensual(cliente.getIngresoMensual());
        BigDecimal maxPorIngreso = amortizacionService.calcularMontoMaximoPorIngreso(
                cliente.getIngresoMensual(), tasa, plazoMeses);
        BigDecimal maxPermitido = maxPorIngreso.min(tipo.getMontoMaximo());

        ev.setCuotaEstimada(cuota);
        ev.setCuotaMaximaCliente(cuotaMax);
        ev.setMontoMaximoPorIngreso(maxPorIngreso);
        ev.setMontoMaximoPermitido(maxPermitido);
        ev.setRequiereGarantia(tipo.isRequiereGarantia());
        ev.setTieneGarantiaOFiador(tieneRespaldo);

        if (!cliente.isActivo()) {
            ev.getObservaciones().add("El cliente se encuentra inactivo.");
        }

        boolean montoEnRango = monto.compareTo(tipo.getMontoMinimo()) >= 0
                && monto.compareTo(tipo.getMontoMaximo()) <= 0;
        boolean plazoEnRango = plazoMeses >= tipo.getPlazoMinimoMeses()
                && plazoMeses <= tipo.getPlazoMaximoMeses();
        ev.setCumpleLimitesTipo(montoEnRango && plazoEnRango);

        if (!montoEnRango) {
            ev.getObservaciones().add("El monto solicitado (" + Formato.moneda(monto) + ") está fuera del rango del tipo ("
                    + Formato.moneda(tipo.getMontoMinimo()) + " a " + Formato.moneda(tipo.getMontoMaximo()) + ").");
        }
        if (!plazoEnRango) {
            ev.getObservaciones().add("El plazo (" + plazoMeses + " meses) debe estar entre "
                    + tipo.getPlazoMinimoMeses() + " y " + tipo.getPlazoMaximoMeses() + " meses.");
        }

        boolean cumpleCapacidad = cuota.compareTo(cuotaMax) <= 0;
        ev.setCumpleCapacidadPago(cumpleCapacidad);
        if (!cumpleCapacidad) {
            ev.getObservaciones().add("La cuota mensual (" + Formato.moneda(cuota)
                    + ") supera el 40 % del ingreso mensual del cliente (" + Formato.moneda(cuotaMax)
                    + "). Monto máximo recomendable a " + plazoMeses + " meses: " + Formato.moneda(maxPermitido) + ".");
        }

        if (tipo.isRequiereGarantia() && !tieneRespaldo) {
            ev.getObservaciones().add("Este tipo de préstamo exige registrar al menos una garantía o un fiador antes de aprobar.");
        }

        ev.setAprobable(cliente.isActivo()
                && ev.isCumpleLimitesTipo()
                && ev.isCumpleCapacidadPago()
                && (!tipo.isRequiereGarantia() || tieneRespaldo));
        return ev;
    }

    public BigDecimal aprobar(int prestamoId, String observaciones) throws CrediManagerException {
        Prestamo prestamo = obtenerPorId(prestamoId);
        if (!prestamo.getEstado().puedeCambiarA(EstadoPrestamo.APROBADO)) {
            throw new ReglaNegocioException("Solo se puede aprobar un préstamo en estado SOLICITADO (estado actual: "
                    + prestamo.getEstado().getDescripcion() + ").");
        }

        EvaluacionPrestamo ev = evaluarPrestamo(prestamoId);
        if (!ev.isAprobable()) {
            throw new ReglaNegocioException(ev.getMotivoResumen());
        }
        return prestamoDAO.aprobar(prestamoId, observaciones);
    }

    public void rechazar(int prestamoId, String motivo) throws CrediManagerException {
        Validador.requerido(motivo, "Motivo del rechazo");
        Prestamo prestamo = obtenerPorId(prestamoId);
        if (!prestamo.getEstado().puedeCambiarA(EstadoPrestamo.RECHAZADO)) {
            throw new ReglaNegocioException("No se puede rechazar un préstamo en estado "
                    + prestamo.getEstado().getDescripcion() + ".");
        }
        prestamoDAO.cambiarEstado(prestamoId, EstadoPrestamo.RECHAZADO, motivo.trim());
    }

    public void desembolsar(int prestamoId, LocalDate fechaDesembolso) throws CrediManagerException {
        Prestamo prestamo = obtenerPorId(prestamoId);
        if (prestamo.getEstado() != EstadoPrestamo.APROBADO) {
            throw new ReglaNegocioException("Solo se puede desembolsar un préstamo en estado APROBADO (estado actual: "
                    + prestamo.getEstado().getDescripcion() + ").");
        }

        // La fecha de desembolso es libre (puede ser futura); solo no puede ser anterior a la solicitud.
        // Sin fecha se usa la de hoy. Las cuotas vencen cada mes contando desde esa fecha.
        LocalDate fecha = fechaDesembolso == null ? LocalDate.now() : fechaDesembolso;
        if (prestamo.getFechaSolicitud() != null && fecha.isBefore(prestamo.getFechaSolicitud())) {
            throw new ValidacionException("La fecha de desembolso no puede ser anterior a la fecha de solicitud ("
                    + Formato.fecha(prestamo.getFechaSolicitud()) + "). Puede ser el mismo día o posterior.");
        }
        prestamoDAO.desembolsar(prestamoId, fecha);
    }

    public Prestamo obtenerPorId(int prestamoId) throws CrediManagerException {
        Validador.positivo(prestamoId, "ID del préstamo");
        return prestamoDAO.buscarPorId(prestamoId)
                .orElseThrow(() -> new ReglaNegocioException("El préstamo solicitado no existe o está inactivo."));
    }

    public Optional<Prestamo> buscarPorId(int prestamoId) throws PersistenciaException {
        return prestamoDAO.buscarPorId(prestamoId);
    }

    public Optional<Prestamo> buscarPorNumero(String numeroPrestamo) throws PersistenciaException {
        return prestamoDAO.buscarPorNumero(numeroPrestamo);
    }

    public List<Prestamo> listar() throws PersistenciaException {
        return prestamoDAO.listar();
    }

    public List<Prestamo> listarPorEstado(EstadoPrestamo estado) throws PersistenciaException {
        return prestamoDAO.listarPorEstado(estado);
    }

    public List<Prestamo> listarPorCliente(int clienteId) throws PersistenciaException {
        return prestamoDAO.listarPorCliente(clienteId);
    }

    public List<Prestamo> buscar(String filtro) throws PersistenciaException {
        if (filtro == null || filtro.isBlank()) {
            return prestamoDAO.listar();
        }
        return prestamoDAO.buscarPorCriterio(filtro.trim());
    }

    public List<Cuota> obtenerPlanPagos(int prestamoId) throws CrediManagerException {
        Prestamo prestamo = obtenerPorId(prestamoId);
        List<Cuota> guardadas = cuotaDAO.listarPorPrestamo(prestamoId);
        if (!guardadas.isEmpty()) {
            return guardadas;
        }
        return amortizacionService.generarCuotas(prestamo);
    }

    public int[] actualizarMora() throws PersistenciaException {
        return prestamoDAO.actualizarMora();
    }

    private Cliente obtenerClienteActivo(int clienteId) throws CrediManagerException {
        Cliente cliente = clienteDAO.buscarPorId(clienteId)
                .orElseThrow(() -> new ReglaNegocioException("El cliente seleccionado no existe."));
        if (!cliente.isActivo()) {
            throw new ReglaNegocioException("El cliente seleccionado está inactivo.");
        }
        return cliente;
    }

    private TipoPrestamo obtenerTipoActivo(int tipoId) throws CrediManagerException {
        TipoPrestamo tipo = tipoPrestamoDAO.buscarPorId(tipoId)
                .orElseThrow(() -> new ReglaNegocioException("El tipo de préstamo seleccionado no existe."));
        if (!tipo.isActivo()) {
            throw new ReglaNegocioException("El tipo de préstamo seleccionado está inactivo.");
        }
        return tipo;
    }

    private static void validarCondicionesConTipo(BigDecimal monto, int plazoMeses, TipoPrestamo tipo)
            throws ValidacionException {
        Validador.positivo(monto, "Monto");
        Validador.rango(monto, tipo.getMontoMinimo(), tipo.getMontoMaximo(), "Monto");
        Validador.positivo(plazoMeses, "Plazo en meses");
        Validador.rango(plazoMeses, tipo.getPlazoMinimoMeses(), tipo.getPlazoMaximoMeses(), "Plazo en meses");
    }

    /**
     * Borrado lógico de un préstamo. Solo se permite mientras no tiene dinero
     * entregado ni cuotas: estados SOLICITADO o RECHAZADO.
     */
    /**
     * DEMOSTRACIÓN: simula que una cuota tiene {@code diasAtraso} días de atraso (mueve su vencimiento
     * a hoy − días), para mostrar la mora, el préstamo en mora y los saldos pendientes.
     * @return la cuota, para volver al plan de pagos de su préstamo
     */
    public Cuota simularAtraso(int cuotaId, int diasAtraso) throws CrediManagerException {
        if (diasAtraso < 1 || diasAtraso > 365) {
            throw new ValidacionException("Los días de atraso deben estar entre 1 y 365.");
        }
        Cuota c = cuotaDAO.buscarPorId(cuotaId)
                .orElseThrow(() -> new ReglaNegocioException("La cuota indicada no existe."));
        if (c.getEstado() == EstadoCuota.PAGADA) {
            throw new ReglaNegocioException("La cuota #" + c.getNumeroCuota() + " ya está pagada; no se puede poner en mora.");
        }
        if (!obtenerPorId(c.getPrestamoId()).getEstado().estaVigente()) {
            throw new ReglaNegocioException("Solo se puede simular atraso en préstamos activos o en mora.");
        }
        cuotaDAO.simularAtraso(cuotaId, LocalDate.now().minusDays(diasAtraso));
        return c;
    }

    /** Devuelve una cuota con atraso simulado a su fecha de vencimiento original. */
    public Cuota quitarAtraso(int cuotaId) throws CrediManagerException {
        Cuota c = cuotaDAO.buscarPorId(cuotaId)
                .orElseThrow(() -> new ReglaNegocioException("La cuota indicada no existe."));
        if (c.getEstado() == EstadoCuota.PAGADA || !cuotaDAO.quitarAtraso(cuotaId, LocalDate.now())) {
            throw new ReglaNegocioException("No se pudo restablecer la cuota #" + c.getNumeroCuota() + " (ya está pagada).");
        }
        return c;
    }

    /**
     * Elimina definitivamente una solicitud de préstamo (estado SOLICITADO) con sus garantías y fiadores.
     * Los préstamos aprobados, desembolsados, cancelados o rechazados no se pueden eliminar.
     */
    public void eliminarSolicitud(int prestamoId) throws CrediManagerException {
        Prestamo prestamo = obtenerPorId(prestamoId);
        if (prestamo.getEstado() != EstadoPrestamo.SOLICITADO || !prestamoDAO.eliminarSolicitud(prestamoId)) {
            throw new ReglaNegocioException("Solo se pueden eliminar préstamos en estado Solicitado (estado actual de "
                    + prestamo.getNumeroPrestamo() + ": " + prestamo.getEstado().getDescripcion() + ").");
        }
    }

    public boolean desactivar(int prestamoId) throws CrediManagerException {
        Prestamo prestamo = obtenerPorId(prestamoId);
        if (prestamo.getEstado() != EstadoPrestamo.SOLICITADO && prestamo.getEstado() != EstadoPrestamo.RECHAZADO) {
            throw new ReglaNegocioException("Solo se puede eliminar un préstamo en estado Solicitado o Rechazado (estado actual: "
                    + prestamo.getEstado().getDescripcion() + ").");
        }
        return prestamoDAO.desactivar(prestamoId);
    }
}
