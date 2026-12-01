package prueba;

import excepciones.CrediManagerException;
import excepciones.ValidacionException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import modelo.Cliente;
import modelo.Cuota;
import modelo.ResumenCartera;
import modelo.TipoPrestamo;
import modelo.enums.EstadoPrestamo;
import servicio.AmortizacionService;
import servicio.PagoService;
import servicio.PrestamoService;
import servicio.PrestamoService.EvaluacionPrestamo;
import servicio.TableroService;
import servicio.TableroService.DatosTablero;

/**
 * Pruebas automatizadas de los cálculos financieros (cuota fija, intereses,
 * tabla de amortización, mora por días de atraso, capacidad de pago y tablero)
 * con casos conocidos del sistema.
 * <p>
 * Formas de ejecución:
 * <ul>
 *   <li>En NetBeans: clic derecho sobre este archivo → <b>Run File</b>.</li>
 *   <li>Con Maven: {@code mvn test}.</li>
 * </ul>
 */
public class PruebaCalculosTest {

    private final AmortizacionService amortizacionService = new AmortizacionService();
    private final PagoService pagoService = new PagoService();
    private final PrestamoService prestamoService = new PrestamoService();
    private final TableroService tableroService = new TableroService();

    public void testCuotaFijaCasosConocidos() throws Exception {
        // Caso 1: L 60,000 al 18 % anual por 12 meses -> L 5,500.80 (PruebaConexion)
        asegurarIgual("Cuota 60k / 18% / 12m",
                new BigDecimal("5500.80"),
                amortizacionService.calcularCuotaMensual(new BigDecimal("60000"), new BigDecimal("18"), 12));

        // Caso 2: Vehicular L 250,000 al 14 % anual por 36 meses -> L 8,544.41
        asegurarIgual("Cuota 250k / 14% / 36m",
                new BigDecimal("8544.41"),
                amortizacionService.calcularCuotaMensual(new BigDecimal("250000"), new BigDecimal("14"), 36));

        // Caso 3: Microempresa L 40,000 al 22 % anual por 6 meses -> L 7,100.92
        asegurarIgual("Cuota 40k / 22% / 6m",
                new BigDecimal("7100.92"),
                amortizacionService.calcularCuotaMensual(new BigDecimal("40000"), new BigDecimal("22"), 6));

        // Caso 4: Personal L 25,000 al 18 % anual por 12 meses -> L 2,292.00
        asegurarIgual("Cuota 25k / 18% / 12m",
                new BigDecimal("2292.00"),
                amortizacionService.calcularCuotaMensual(new BigDecimal("25000"), new BigDecimal("18"), 12));

        // Caso 5: Hipotecario L 900,000 al 11 % anual por 120 meses -> L 12,397.50
        asegurarIgual("Cuota 900k / 11% / 120m",
                new BigDecimal("12397.50"),
                amortizacionService.calcularCuotaMensual(new BigDecimal("900000"), new BigDecimal("11"), 120));

        // Caso 6: Tasa 0 % -> división exacta entre meses
        asegurarIgual("Cuota 12k / 0% / 12m",
                new BigDecimal("1000.00"),
                amortizacionService.calcularCuotaMensual(new BigDecimal("12000"), BigDecimal.ZERO, 12));
    }

    public void testValidacionParametrosInvalidosAmortizacion() {
        asegurarExcepcion("Monto negativo", ValidacionException.class,
                () -> amortizacionService.calcularCuotaMensual(new BigDecimal("-5000"), new BigDecimal("18"), 12));
        asegurarExcepcion("Plazo cero", ValidacionException.class,
                () -> amortizacionService.calcularCuotaMensual(new BigDecimal("10000"), new BigDecimal("18"), 0));
        asegurarExcepcion("Tasa mayor a 100%", ValidacionException.class,
                () -> amortizacionService.calcularCuotaMensual(new BigDecimal("10000"), new BigDecimal("120"), 12));
    }

    public void testInteresesYTablaAmortizacionCompleta() throws Exception {
        LocalDate fechaDesembolso = LocalDate.of(2026, 1, 15);
        List<Cuota> plan = amortizacionService.generarPlanPagos(
                new BigDecimal("60000.00"), new BigDecimal("18.00"), 12, fechaDesembolso);

        asegurarVerdadero("Cantidad de cuotas = 12", plan.size() == 12);

        // Cuota 1: saldo inicial 60,000 * 0.015 = 900.00 de interés; capital = 5,500.80 - 900.00 = 4,600.80
        Cuota c1 = plan.get(0);
        asegurarIgual("Cuota 1 interés", new BigDecimal("900.00"), c1.getInteres());
        asegurarIgual("Cuota 1 capital", new BigDecimal("4600.80"), c1.getCapital());
        asegurarIgual("Cuota 1 monto", new BigDecimal("5500.80"), c1.getMontoCuota());
        asegurarIgual("Cuota 1 saldo restante", new BigDecimal("55399.20"), c1.getSaldoRestante());
        asegurarIgual("Cuota 1 vencimiento", LocalDate.of(2026, 2, 15), c1.getFechaVencimiento());

        // Cuota 2: 55,399.20 * 0.015 = 830.99 de interés; capital = 5,500.80 - 830.99 = 4,669.81
        Cuota c2 = plan.get(1);
        asegurarIgual("Cuota 2 interés", new BigDecimal("830.99"), c2.getInteres());
        asegurarIgual("Cuota 2 capital", new BigDecimal("4669.81"), c2.getCapital());
        asegurarIgual("Cuota 2 saldo restante", new BigDecimal("50729.39"), c2.getSaldoRestante());

        BigDecimal sumaCapital = BigDecimal.ZERO;
        for (Cuota c : plan) {
            asegurarIgual("Monto cuota #" + c.getNumeroCuota() + " = capital + interés",
                    c.getCapital().add(c.getInteres()), c.getMontoCuota());
            sumaCapital = sumaCapital.add(c.getCapital());
        }
        asegurarIgual("Suma de capital == 60,000.00", new BigDecimal("60000.00"), sumaCapital);
        asegurarIgual("Saldo final cuota 12 == 0.00", new BigDecimal("0.00"), plan.get(11).getSaldoRestante());
        asegurarIgual("Vencimiento cuota 12", LocalDate.of(2027, 1, 15), plan.get(11).getFechaVencimiento());
    }

    public void testCalculoMoraPorDiasDeAtraso() {
        LocalDate vencimiento = LocalDate.of(2026, 6, 10);

        asegurarVerdadero("Días atraso pago anticipado = 0",
                pagoService.calcularDiasAtraso(vencimiento, LocalDate.of(2026, 6, 5)) == 0);
        asegurarVerdadero("Días atraso mismo día = 0",
                pagoService.calcularDiasAtraso(vencimiento, vencimiento) == 0);
        asegurarIgual("Mora sin atraso",
                new BigDecimal("0.00"),
                pagoService.calcularMora(new BigDecimal("5500.80"), new BigDecimal("5.00"), 0));

        // 30 días exactos al 5 % mensual sobre L 5,500.80 -> L 275.04
        asegurarIgual("Mora 30 días (5% de 5500.80)",
                new BigDecimal("275.04"),
                pagoService.calcularMora(new BigDecimal("5500.80"), new BigDecimal("5.00"), 30));

        // Cuota L 7,100.92, mora 6 %, 10 días de atraso -> L 142.02
        int dias = pagoService.calcularDiasAtraso(vencimiento, LocalDate.of(2026, 6, 20));
        asegurarVerdadero("Días atraso del 10 al 20 = 10", dias == 10);
        asegurarIgual("Mora 10 días (6% de 7100.92)",
                new BigDecimal("142.02"),
                pagoService.calcularMora(new BigDecimal("7100.92"), new BigDecimal("6.00"), dias));

        // 15 días de atraso al 5 % mensual sobre L 4,000.00 -> L 100.00
        asegurarIgual("Mora 15 días (5% de 4000.00)",
                new BigDecimal("100.00"),
                pagoService.calcularMora(new BigDecimal("4000.00"), new BigDecimal("5.00"), 15));
    }

    public void testEvaluacionCapacidadPagoYMontoMaximo() throws CrediManagerException {
        TipoPrestamo personal = new TipoPrestamo(1, "Personal");
        personal.setTasaInteresAnual(new BigDecimal("18.00"));
        personal.setMontoMinimo(new BigDecimal("5000.00"));
        personal.setMontoMaximo(new BigDecimal("150000.00"));
        personal.setPlazoMinimoMeses(6);
        personal.setPlazoMaximoMeses(36);
        personal.setPorcentajeMora(new BigDecimal("5.00"));
        personal.setRequiereGarantia(false);

        // Daniela: ingreso L 12,000 -> capacidad máxima (40 %) = L 4,800.00
        Cliente daniela = new Cliente("0301-1999-05521", "Daniela", "Zelaya", "8877-6655",
                "daniela@correo.hn", "Tegucigalpa", "Asistente", new BigDecimal("12000.00"));

        EvaluacionPrestamo evRechazo = prestamoService.evaluarCondiciones(
                daniela, personal, new BigDecimal("150000.00"), 36, null, false);
        asegurarVerdadero("Daniela no cumple capacidad de pago para 150k", !evRechazo.isAprobable());
        asegurarIgual("Cuota máxima Daniela (40% de 12,000)",
                new BigDecimal("4800.00"), evRechazo.getCuotaMaximaCliente());

        BigDecimal cuotaConMontoMax = amortizacionService.calcularCuotaMensual(
                evRechazo.getMontoMaximoPorIngreso(), new BigDecimal("18.00"), 36);
        asegurarVerdadero("Cuota del monto máximo por ingreso <= 4800.00",
                cuotaConMontoMax.compareTo(new BigDecimal("4800.00")) <= 0);

        // Carlos: ingreso L 25,000 (40% = L 10,000) solicita L 60,000 a 12m -> Aprobable
        Cliente carlos = new Cliente("0801-1988-04512", "Carlos", "Mejía", "9988-1122",
                "carlos@correo.hn", "Tegucigalpa", "Contador", new BigDecimal("25000.00"));
        EvaluacionPrestamo evAprobado = prestamoService.evaluarCondiciones(
                carlos, personal, new BigDecimal("60000.00"), 12, null, false);
        asegurarVerdadero("Carlos sí califica para L 60,000 a 12 meses", evAprobado.isAprobable());

        TipoPrestamo vehicular = new TipoPrestamo(2, "Vehicular");
        vehicular.setTasaInteresAnual(new BigDecimal("14.00"));
        vehicular.setMontoMinimo(new BigDecimal("50000.00"));
        vehicular.setMontoMaximo(new BigDecimal("800000.00"));
        vehicular.setPlazoMinimoMeses(12);
        vehicular.setPlazoMaximoMeses(60);
        vehicular.setRequiereGarantia(true);

        EvaluacionPrestamo sinGarantia = prestamoService.evaluarCondiciones(
                carlos, vehicular, new BigDecimal("200000.00"), 36, null, false);
        asegurarVerdadero("Vehicular sin garantía no es aprobable", !sinGarantia.isAprobable());

        EvaluacionPrestamo conGarantia = prestamoService.evaluarCondiciones(
                carlos, vehicular, new BigDecimal("200000.00"), 36, null, true);
        asegurarVerdadero("Vehicular con garantía sí es aprobable", conGarantia.isAprobable());
    }

    public void testConsolidacionTablero() {
        ResumenCartera activos = crearResumen(EstadoPrestamo.ACTIVO, 3, "180000.00", "115000.50");
        ResumenCartera enMora = crearResumen(EstadoPrestamo.EN_MORA, 1, "250000.00", "235000.25");
        ResumenCartera cancelados = crearResumen(EstadoPrestamo.CANCELADO, 2, "80000.00", "0.00");

        Cuota vencida = new Cuota();
        vencida.setMoraAlDia(new BigDecimal("415.75"));

        DatosTablero datos = tableroService.construirResumen(
                Arrays.asList(activos, enMora, cancelados),
                Arrays.asList(vencida),
                10,
                new BigDecimal("5500.80"),
                new BigDecimal("28450.00")
        );

        asegurarVerdadero("Préstamos activos = 3", datos.getPrestamosActivos() == 3);
        asegurarVerdadero("Préstamos en mora = 1", datos.getPrestamosEnMora() == 1);
        asegurarVerdadero("Préstamos vigentes = 4", datos.getPrestamosVigentes() == 4);
        asegurarIgual("Saldo pendiente total", new BigDecimal("350000.75"), datos.getSaldoPendiente());
        asegurarIgual("Mora acumulada al día", new BigDecimal("415.75"), datos.getMoraAcumulada());
    }

    @FunctionalInterface
    private interface Bloque {
        void ejecutar() throws Exception;
    }

    public static void main(String[] args) {
        PruebaCalculosTest suite = new PruebaCalculosTest();
        int ok = 0;

        System.out.println("=== Pruebas de cálculos financieros y reglas de negocio (Integrante 2) ===");
        ok += correrCaso("1. Cuota fija (Sistema Francés) - casos conocidos", suite::testCuotaFijaCasosConocidos) ? 1 : 0;
        ok += correrCaso("2. Validación de parámetros inválidos", suite::testValidacionParametrosInvalidosAmortizacion) ? 1 : 0;
        ok += correrCaso("3. Intereses por período y tabla de amortización", suite::testInteresesYTablaAmortizacionCompleta) ? 1 : 0;
        ok += correrCaso("4. Mora por días de atraso", suite::testCalculoMoraPorDiasDeAtraso) ? 1 : 0;
        ok += correrCaso("5. Evaluación crediticia (40 % ingreso y garantías)", suite::testEvaluacionCapacidadPagoYMontoMaximo) ? 1 : 0;
        ok += correrCaso("6. Consolidación de totales del tablero (Dashboard)", suite::testConsolidacionTablero) ? 1 : 0;
        int fallos = 6 - ok;

        System.out.printf("%nResultado final: %d suites correctas, %d con error%n", ok, fallos);
        if (fallos > 0) {
            System.exit(1);
        }
    }

    private static boolean correrCaso(String nombre, Bloque bloque) {
        try {
            bloque.ejecutar();
            System.out.printf("OK     %-56s%n", nombre);
            return true;
        } catch (Throwable e) {
            System.out.printf("ERROR  %-56s -> %s%n", nombre, e.getMessage());
            return false;
        }
    }

    private static ResumenCartera crearResumen(EstadoPrestamo estado, int cantidad, String prestado, String saldo) {
        ResumenCartera r = new ResumenCartera();
        r.setEstado(estado);
        r.setCantidad(cantidad);
        r.setMontoPrestado(new BigDecimal(prestado));
        r.setSaldoPendiente(new BigDecimal(saldo));
        return r;
    }

    private static void asegurarIgual(String descripcion, Object esperado, Object actual) {
        boolean iguales = (esperado instanceof BigDecimal && actual instanceof BigDecimal)
                ? ((BigDecimal) esperado).compareTo((BigDecimal) actual) == 0
                        && ((BigDecimal) esperado).scale() == ((BigDecimal) actual).scale()
                : esperado.equals(actual);
        if (!iguales) {
            throw new AssertionError(descripcion + " -> esperado: [" + esperado + "], actual: [" + actual + "]");
        }
    }

    private static void asegurarVerdadero(String descripcion, boolean condicion) {
        if (!condicion) {
            throw new AssertionError("Falló validación: " + descripcion);
        }
    }

    private static void asegurarExcepcion(String descripcion, Class<? extends Throwable> tipo, Bloque bloque) {
        try {
            bloque.ejecutar();
        } catch (Throwable t) {
            if (tipo.isInstance(t)) {
                return;
            }
            throw new AssertionError(descripcion + " -> se esperaba " + tipo.getSimpleName()
                    + " pero se lanzó " + t.getClass().getSimpleName());
        }
        throw new AssertionError(descripcion + " -> se esperaba excepción " + tipo.getSimpleName() + " pero no se lanzó ninguna.");
    }
}
