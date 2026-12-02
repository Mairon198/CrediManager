package servicio;

import excepciones.ValidacionException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import modelo.Cuota;
import modelo.Prestamo;
import modelo.enums.EstadoCuota;
import util.Formato;
import util.Validador;

/**
 * Cálculos financieros del sistema francés (cuota fija mensual), generación de
 * tabla de amortización y cálculo del monto máximo según el 40 % del ingreso.
 * <p>
 * Utiliza exactamente la misma fórmula y redondeo que {@code dbo.fn_CalcularCuota}
 * y {@code dbo.sp_DesembolsarPrestamo}.
 */
public class AmortizacionService {

    /** La cuota mensual no puede superar el 40 % del ingreso mensual del cliente. */
    public static final BigDecimal PORCENTAJE_CAPACIDAD_PAGO = new BigDecimal("0.40");
    private static final BigDecimal CIEN = new BigDecimal("100");
    private static final BigDecimal DOCE_CIENTOS = new BigDecimal("1200");
    private static final BigDecimal CENTAVO = new BigDecimal("0.01");

    /**
     * Calcula la cuota mensual fija mediante el sistema francés:
     * {@code C = P * i * (1 + i)^n / ((1 + i)^n - 1)}, donde {@code i = tasaAnual / 1200}.
     */
    public BigDecimal calcularCuotaMensual(BigDecimal monto, BigDecimal tasaInteresAnual, int plazoMeses)
            throws ValidacionException {
        validarParametros(monto, tasaInteresAnual, plazoMeses);

        double i = tasaInteresAnual.doubleValue() / 1200.0;
        if (i == 0.0) {
            return monto.divide(BigDecimal.valueOf(plazoMeses), 2, RoundingMode.HALF_UP);
        }

        double factor = Math.pow(1.0 + i, plazoMeses);
        double cuota = monto.doubleValue() * i * factor / (factor - 1.0);
        return BigDecimal.valueOf(cuota).setScale(2, RoundingMode.HALF_UP);
    }

    /** Alias conveniente para el simulador de préstamos. */
    public BigDecimal calcularCuota(BigDecimal monto, BigDecimal tasaInteresAnual, int plazoMeses)
            throws ValidacionException {
        return calcularCuotaMensual(monto, tasaInteresAnual, plazoMeses);
    }

    /** Tasa mensual efectiva en tanto por uno (escala 10, igual que SQL Server). */
    public BigDecimal calcularTasaMensual(BigDecimal tasaInteresAnual) throws ValidacionException {
        validarTasa(tasaInteresAnual);
        return tasaInteresAnual.divide(DOCE_CIENTOS, 10, RoundingMode.HALF_UP);
    }

    /** Calcula el interés mensual sobre el saldo insoluto actual. */
    public BigDecimal calcularInteresPeriodo(BigDecimal saldoCapital, BigDecimal tasaInteresAnual)
            throws ValidacionException {
        Validador.noNegativo(saldoCapital, "Saldo de capital");
        BigDecimal tasaMensual = calcularTasaMensual(tasaInteresAnual);
        return saldoCapital.multiply(tasaMensual).setScale(2, RoundingMode.HALF_UP);
    }

    /** Genera la tabla de amortización usando la fecha actual como base. */
    public List<Cuota> generarPlanPagos(BigDecimal monto, BigDecimal tasaInteresAnual, int plazoMeses)
            throws ValidacionException {
        return generarPlanPagos(monto, tasaInteresAnual, plazoMeses, LocalDate.now());
    }

    /**
     * Genera las cuotas mensuales con cuota fija (sistema francés), ajustando en
     * la última cuota cualquier diferencia de centavos por redondeo, idéntico a
     * {@code sp_DesembolsarPrestamo}.
     */
    public List<Cuota> generarPlanPagos(BigDecimal monto, BigDecimal tasaInteresAnual, int plazoMeses,
                                        LocalDate fechaBase) throws ValidacionException {
        validarParametros(monto, tasaInteresAnual, plazoMeses);
        LocalDate inicio = (fechaBase == null) ? LocalDate.now() : fechaBase;

        BigDecimal cuotaFija = calcularCuotaMensual(monto, tasaInteresAnual, plazoMeses);
        BigDecimal tasaMensual = calcularTasaMensual(tasaInteresAnual);
        BigDecimal saldo = Formato.redondear(monto);

        List<Cuota> cuotas = new ArrayList<>(plazoMeses);
        for (int n = 1; n <= plazoMeses; n++) {
            BigDecimal interes = saldo.multiply(tasaMensual).setScale(2, RoundingMode.HALF_UP);
            BigDecimal capital = (n == plazoMeses) ? saldo : cuotaFija.subtract(interes);

            if (capital.compareTo(saldo) > 0) {
                capital = saldo;
            }
            if (capital.signum() < 0) {
                capital = BigDecimal.ZERO.setScale(2);
            }

            saldo = saldo.subtract(capital);
            BigDecimal montoCuota = capital.add(interes);

            Cuota c = new Cuota();
            c.setNumeroCuota(n);
            c.setFechaVencimiento(inicio.plusMonths(n));
            c.setCapital(capital);
            c.setInteres(interes);
            c.setMontoCuota(montoCuota);
            c.setSaldoRestante(saldo);
            c.setEstado(EstadoCuota.PENDIENTE);
            cuotas.add(c);
        }
        return cuotas;
    }

    /** Genera las cuotas proyectadas para un objeto {@link Prestamo}. */
    public List<Cuota> generarCuotas(Prestamo prestamo) throws ValidacionException {
        if (prestamo == null) {
            throw new ValidacionException("El préstamo es obligatorio para generar el plan de pagos.");
        }
        LocalDate base = prestamo.getFechaDesembolso() != null
                ? prestamo.getFechaDesembolso()
                : LocalDate.now();
        List<Cuota> cuotas = generarPlanPagos(
                prestamo.getMonto(),
                prestamo.getTasaInteresAnual(),
                prestamo.getPlazoMeses(),
                base
        );
        for (Cuota c : cuotas) {
            c.setPrestamoId(prestamo.getId());
        }
        return cuotas;
    }

    public BigDecimal calcularTotalAPagar(List<Cuota> cuotas) {
        BigDecimal total = BigDecimal.ZERO.setScale(2);
        if (cuotas == null) {
            return total;
        }
        for (Cuota c : cuotas) {
            if (c.getMontoCuota() != null) {
                total = total.add(c.getMontoCuota());
            }
        }
        return Formato.redondear(total);
    }

    public BigDecimal calcularTotalIntereses(List<Cuota> cuotas) {
        BigDecimal total = BigDecimal.ZERO.setScale(2);
        if (cuotas == null) {
            return total;
        }
        for (Cuota c : cuotas) {
            if (c.getInteres() != null) {
                total = total.add(c.getInteres());
            }
        }
        return Formato.redondear(total);
    }

    /** Capacidad máxima mensual de cuota del cliente (40 % del ingreso mensual). */
    public BigDecimal calcularCapacidadPagoMensual(BigDecimal ingresoMensual) throws ValidacionException {
        Validador.noNegativo(ingresoMensual, "Ingreso mensual");
        return ingresoMensual.multiply(PORCENTAJE_CAPACIDAD_PAGO).setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Calcula el monto máximo de capital según el 40 % del ingreso mensual del
     * cliente, la tasa anual y el plazo en meses.
     */
    public BigDecimal calcularMontoMaximoPorIngreso(BigDecimal ingresoMensual, BigDecimal tasaInteresAnual,
                                                    int plazoMeses) throws ValidacionException {
        Validador.noNegativo(ingresoMensual, "Ingreso mensual");
        validarTasa(tasaInteresAnual);
        Validador.positivo(plazoMeses, "Plazo en meses");

        BigDecimal cuotaMaxima = calcularCapacidadPagoMensual(ingresoMensual);
        if (cuotaMaxima.signum() <= 0) {
            return BigDecimal.ZERO.setScale(2);
        }

        double i = tasaInteresAnual.doubleValue() / 1200.0;
        BigDecimal montoMax;
        if (i == 0.0) {
            montoMax = cuotaMaxima.multiply(BigDecimal.valueOf(plazoMeses)).setScale(2, RoundingMode.DOWN);
        } else {
            double factor = Math.pow(1.0 + i, plazoMeses);
            double principal = cuotaMaxima.doubleValue() * (factor - 1.0) / (i * factor);
            montoMax = BigDecimal.valueOf(principal).setScale(2, RoundingMode.DOWN);
        }

        while (montoMax.signum() > 0
                && calcularCuotaMensual(montoMax, tasaInteresAnual, plazoMeses).compareTo(cuotaMaxima) > 0) {
            montoMax = montoMax.subtract(CENTAVO);
        }
        return montoMax;
    }

    private static void validarParametros(BigDecimal monto, BigDecimal tasaInteresAnual, int plazoMeses)
            throws ValidacionException {
        Validador.positivo(monto, "Monto del préstamo");
        validarTasa(tasaInteresAnual);
        Validador.positivo(plazoMeses, "Plazo en meses");
    }

    private static void validarTasa(BigDecimal tasaInteresAnual) throws ValidacionException {
        if (tasaInteresAnual == null
                || tasaInteresAnual.signum() < 0
                || tasaInteresAnual.compareTo(CIEN) > 0) {
            throw new ValidacionException("La tasa de interés anual debe estar entre 0 % y 100 %.");
        }
    }

    // ---------------------------------------------------------------------
    // Vista del simulador (Integrante 3): fila de la tabla de amortización
    // ---------------------------------------------------------------------

    /** Fila de la tabla de amortización que muestra {@code /views/simulador.jsp}. */
    public static class Fila implements java.io.Serializable {
        private static final long serialVersionUID = 1L;
        private final int numero;
        private final LocalDate vencimiento;
        private final BigDecimal capital;
        private final BigDecimal interes;
        private final BigDecimal cuota;
        private final BigDecimal saldo;

        public Fila(int numero, LocalDate vencimiento, BigDecimal capital, BigDecimal interes,
                    BigDecimal cuota, BigDecimal saldo) {
            this.numero = numero;
            this.vencimiento = vencimiento;
            this.capital = capital;
            this.interes = interes;
            this.cuota = cuota;
            this.saldo = saldo;
        }

        public int getNumero() { return numero; }
        public LocalDate getVencimiento() { return vencimiento; }
        public BigDecimal getCapital() { return capital; }
        public BigDecimal getInteres() { return interes; }
        public BigDecimal getCuota() { return cuota; }
        public BigDecimal getSaldo() { return saldo; }
    }

    /**
     * Tabla de amortización para el simulador, con el primer vencimiento indicado
     * (las demás cuotas vencen cada mes). Usa {@link #generarPlanPagos}, así que
     * coincide con el plan que genera la base de datos al desembolsar.
     */
    public List<Fila> generarPlan(BigDecimal monto, BigDecimal tasaInteresAnual, int plazoMeses,
                                  LocalDate primerVencimiento) throws ValidacionException {
        LocalDate base = (primerVencimiento == null ? LocalDate.now().plusMonths(1) : primerVencimiento).minusMonths(1);
        List<Fila> filas = new ArrayList<>(plazoMeses);
        for (Cuota c : generarPlanPagos(monto, tasaInteresAnual, plazoMeses, base)) {
            filas.add(new Fila(c.getNumeroCuota(), c.getFechaVencimiento(), c.getCapital(), c.getInteres(),
                    c.getMontoCuota(), c.getSaldoRestante()));
        }
        return filas;
    }
}
