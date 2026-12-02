package servicio;

import dao.CuotaDAO;
import dao.PagoDAO;
import dao.PrestamoDAO;
import dao.ReporteDAO;
import dao.impl.CuotaDAOImpl;
import dao.impl.PagoDAOImpl;
import dao.impl.PrestamoDAOImpl;
import dao.impl.ReporteDAOImpl;
import excepciones.PersistenciaException;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import modelo.Cuota;
import modelo.ResumenCartera;
import modelo.enums.EstadoPrestamo;
import util.Formato;

/**
 * Datos del tablero principal (dashboard): ejecuta {@code PrestamoDAO.actualizarMora},
 * consulta {@code ReporteDAO.carteraPorEstado}, {@code CuotaDAO.listarVencidas}
 * y {@code PagoDAO.totalCobradoEntre}, calculando los totales de cartera,
 * préstamos activos y préstamos en mora.
 */
public class TableroService {

    private final PrestamoDAO prestamoDAO;
    private final ReporteDAO reporteDAO;
    private final CuotaDAO cuotaDAO;
    private final PagoDAO pagoDAO;

    public TableroService() {
        this(
                new PrestamoDAOImpl(),
                new ReporteDAOImpl(),
                new CuotaDAOImpl(),
                new PagoDAOImpl()
        );
    }

    public TableroService(PrestamoDAO prestamoDAO, ReporteDAO reporteDAO, CuotaDAO cuotaDAO, PagoDAO pagoDAO) {
        this.prestamoDAO = prestamoDAO;
        this.reporteDAO = reporteDAO;
        this.cuotaDAO = cuotaDAO;
        this.pagoDAO = pagoDAO;
    }

    /** Totales e indicadores agregados para el dashboard. */
    public static class DatosTablero implements Serializable {

        private static final long serialVersionUID = 1L;

        private int clientesActivos;
        private int totalPrestamos;
        private int prestamosActivos;
        private int prestamosEnMora;
        private int solicitudesPendientes;
        private int prestamosAprobados;
        private int prestamosCancelados;
        private int prestamosRechazados;

        private BigDecimal montoColocado = BigDecimal.ZERO;
        private BigDecimal saldoPendiente = BigDecimal.ZERO;
        private BigDecimal saldoAlDia = BigDecimal.ZERO;
        private BigDecimal saldoEnMora = BigDecimal.ZERO;
        private BigDecimal moraAcumulada = BigDecimal.ZERO;
        private BigDecimal cobradoHoy = BigDecimal.ZERO;
        private BigDecimal cobradoMes = BigDecimal.ZERO;

        private List<ResumenCartera> carteraPorEstado = Collections.emptyList();
        private List<Cuota> cuotasVencidas = Collections.emptyList();

        public int getClientesActivos() { return clientesActivos; }
        public void setClientesActivos(int clientesActivos) { this.clientesActivos = clientesActivos; }
        public int getTotalPrestamos() { return totalPrestamos; }
        public void setTotalPrestamos(int totalPrestamos) { this.totalPrestamos = totalPrestamos; }
        public int getPrestamosActivos() { return prestamosActivos; }
        public void setPrestamosActivos(int prestamosActivos) { this.prestamosActivos = prestamosActivos; }
        public int getPrestamosEnMora() { return prestamosEnMora; }
        public void setPrestamosEnMora(int prestamosEnMora) { this.prestamosEnMora = prestamosEnMora; }
        public int getPrestamosVigentes() { return prestamosActivos + prestamosEnMora; }
        public int getSolicitudesPendientes() { return solicitudesPendientes; }
        public void setSolicitudesPendientes(int solicitudesPendientes) { this.solicitudesPendientes = solicitudesPendientes; }
        public int getPrestamosAprobados() { return prestamosAprobados; }
        public void setPrestamosAprobados(int prestamosAprobados) { this.prestamosAprobados = prestamosAprobados; }
        public int getPrestamosCancelados() { return prestamosCancelados; }
        public void setPrestamosCancelados(int prestamosCancelados) { this.prestamosCancelados = prestamosCancelados; }
        public int getPrestamosRechazados() { return prestamosRechazados; }
        public void setPrestamosRechazados(int prestamosRechazados) { this.prestamosRechazados = prestamosRechazados; }

        public BigDecimal getMontoColocado() { return montoColocado; }
        public void setMontoColocado(BigDecimal montoColocado) { this.montoColocado = montoColocado; }
        public BigDecimal getSaldoPendiente() { return saldoPendiente; }
        public void setSaldoPendiente(BigDecimal saldoPendiente) { this.saldoPendiente = saldoPendiente; }
        public BigDecimal getTotalCarteraActiva() { return saldoAlDia.add(saldoEnMora); }
        public BigDecimal getSaldoAlDia() { return saldoAlDia; }
        public void setSaldoAlDia(BigDecimal saldoAlDia) { this.saldoAlDia = saldoAlDia; }
        public BigDecimal getSaldoEnMora() { return saldoEnMora; }
        public void setSaldoEnMora(BigDecimal saldoEnMora) { this.saldoEnMora = saldoEnMora; }
        public BigDecimal getMoraAcumulada() { return moraAcumulada; }
        public void setMoraAcumulada(BigDecimal moraAcumulada) { this.moraAcumulada = moraAcumulada; }
        public BigDecimal getCobradoHoy() { return cobradoHoy; }
        public void setCobradoHoy(BigDecimal cobradoHoy) { this.cobradoHoy = cobradoHoy; }
        public BigDecimal getCobradoMes() { return cobradoMes; }
        public void setCobradoMes(BigDecimal cobradoMes) { this.cobradoMes = cobradoMes; }

        public List<ResumenCartera> getCarteraPorEstado() { return carteraPorEstado; }
        public void setCarteraPorEstado(List<ResumenCartera> carteraPorEstado) { this.carteraPorEstado = carteraPorEstado; }
        public List<Cuota> getCuotasVencidas() { return cuotasVencidas; }
        public void setCuotasVencidas(List<Cuota> cuotasVencidas) { this.cuotasVencidas = cuotasVencidas; }
    }

    /**
     * Actualiza la mora en la base de datos y obtiene el resumen consolidado de cartera.
     */
    public DatosTablero obtenerDatosTablero() throws PersistenciaException {
        prestamoDAO.actualizarMora();

        List<ResumenCartera> porEstado = reporteDAO.carteraPorEstado();
        List<Cuota> vencidas = cuotaDAO.listarVencidas();
        int clientesActivos = reporteDAO.contarClientesActivos();

        LocalDate hoy = LocalDate.now();
        LocalDate inicioMes = hoy.withDayOfMonth(1);
        BigDecimal cobradoHoy = pagoDAO.totalCobradoEntre(hoy, hoy);
        BigDecimal cobradoMes = pagoDAO.totalCobradoEntre(inicioMes, hoy);

        return construirResumen(porEstado, vencidas, clientesActivos, cobradoHoy, cobradoMes);
    }

    public DatosTablero construirResumen(List<ResumenCartera> porEstado, List<Cuota> vencidas,
                                         int clientesActivos, BigDecimal cobradoHoy, BigDecimal cobradoMes) {
        DatosTablero d = new DatosTablero();
        d.setCarteraPorEstado(porEstado == null ? Collections.emptyList() : porEstado);
        d.setCuotasVencidas(vencidas == null ? Collections.emptyList() : vencidas);
        d.setClientesActivos(clientesActivos);
        d.setCobradoHoy(Formato.redondear(cobradoHoy));
        d.setCobradoMes(Formato.redondear(cobradoMes));

        int totalPrestamos = 0;
        BigDecimal montoColocado = BigDecimal.ZERO;
        BigDecimal saldoTotal = BigDecimal.ZERO;

        for (ResumenCartera fila : d.getCarteraPorEstado()) {
            EstadoPrestamo est = fila.getEstado();
            int cant = fila.getCantidad();
            BigDecimal prestado = fila.getMontoPrestado() == null ? BigDecimal.ZERO : fila.getMontoPrestado();
            BigDecimal saldo = fila.getSaldoPendiente() == null ? BigDecimal.ZERO : fila.getSaldoPendiente();

            totalPrestamos += cant;
            montoColocado = montoColocado.add(prestado);
            saldoTotal = saldoTotal.add(saldo);

            if (est == null) {
                continue;
            }
            switch (est) {
                case SOLICITADO:
                    d.setSolicitudesPendientes(cant);
                    break;
                case APROBADO:
                    d.setPrestamosAprobados(cant);
                    break;
                case ACTIVO:
                    d.setPrestamosActivos(cant);
                    d.setSaldoAlDia(Formato.redondear(saldo));
                    break;
                case EN_MORA:
                    d.setPrestamosEnMora(cant);
                    d.setSaldoEnMora(Formato.redondear(saldo));
                    break;
                case CANCELADO:
                    d.setPrestamosCancelados(cant);
                    break;
                case RECHAZADO:
                    d.setPrestamosRechazados(cant);
                    break;
            }
        }

        BigDecimal moraTotal = BigDecimal.ZERO;
        for (Cuota c : d.getCuotasVencidas()) {
            if (c.getMoraAlDia() != null) {
                moraTotal = moraTotal.add(c.getMoraAlDia());
            }
        }

        d.setTotalPrestamos(totalPrestamos);
        d.setMontoColocado(Formato.redondear(montoColocado));
        d.setSaldoPendiente(Formato.redondear(saldoTotal));
        d.setMoraAcumulada(Formato.redondear(moraTotal));
        return d;
    }
}
