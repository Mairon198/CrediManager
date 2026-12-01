package servicio;

import dao.PrestamoDAO;
import dao.impl.PrestamoDAOImpl;
import excepciones.PersistenciaException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Cálculo de cuota fija y tabla francesa para el simulador; no persiste datos. */
public class AmortizacionService {
    public static class Fila {
        private final int numero; private final LocalDate vencimiento; private final BigDecimal capital, interes, cuota, saldo;
        public Fila(int n, LocalDate f, BigDecimal c, BigDecimal i, BigDecimal q, BigDecimal s) { numero=n; vencimiento=f; capital=c; interes=i; cuota=q; saldo=s; }
        public int getNumero(){return numero;} public LocalDate getVencimiento(){return vencimiento;} public BigDecimal getCapital(){return capital;} public BigDecimal getInteres(){return interes;} public BigDecimal getCuota(){return cuota;} public BigDecimal getSaldo(){return saldo;}
    }
    private final PrestamoDAO prestamoDAO;
    public AmortizacionService(){this(new PrestamoDAOImpl());}
    public AmortizacionService(PrestamoDAO dao){this.prestamoDAO=dao;}
    public BigDecimal calcularCuota(BigDecimal monto, BigDecimal tasaAnual, int plazo) throws PersistenciaException {
        validar(monto,tasaAnual,plazo);
        BigDecimal cuota=prestamoDAO.calcularCuota(monto,tasaAnual,plazo);
        if(cuota!=null) return cuota.setScale(2,RoundingMode.HALF_UP);
        return calcularCuotaLocal(monto,tasaAnual,plazo);
    }
    public List<Fila> generarPlan(BigDecimal monto, BigDecimal tasaAnual, int plazo, LocalDate primerVencimiento) throws PersistenciaException {
        validar(monto,tasaAnual,plazo); if(primerVencimiento==null) primerVencimiento=LocalDate.now().plusMonths(1);
        BigDecimal cuota=calcularCuota(monto,tasaAnual,plazo), saldo=monto.setScale(2,RoundingMode.HALF_UP), tasa=tasaAnual.divide(new BigDecimal("1200"),12,RoundingMode.HALF_UP);
        List<Fila> filas=new ArrayList<>();
        for(int n=1;n<=plazo;n++){
            BigDecimal interes=saldo.multiply(tasa).setScale(2,RoundingMode.HALF_UP);
            BigDecimal capital=cuota.subtract(interes).setScale(2,RoundingMode.HALF_UP);
            if(n==plazo || capital.compareTo(saldo)>0) capital=saldo;
            BigDecimal pago=capital.add(interes).setScale(2,RoundingMode.HALF_UP);
            saldo=saldo.subtract(capital).max(BigDecimal.ZERO).setScale(2,RoundingMode.HALF_UP);
            filas.add(new Fila(n,primerVencimiento.plusMonths(n-1),capital,interes,pago,saldo));
        }
        return filas;
    }
    private BigDecimal calcularCuotaLocal(BigDecimal monto,BigDecimal tasa,int plazo){
        BigDecimal r=tasa.divide(new BigDecimal("1200"),16,RoundingMode.HALF_UP);
        if(r.signum()==0)return monto.divide(BigDecimal.valueOf(plazo),2,RoundingMode.HALF_UP);
        double rd=r.doubleValue(); double factor=Math.pow(1+rd,-plazo);
        return monto.multiply(r).divide(BigDecimal.valueOf(1-factor),2,RoundingMode.HALF_UP);
    }
    private void validar(BigDecimal monto,BigDecimal tasa,int plazo){if(monto==null||monto.signum()<=0)throw new IllegalArgumentException("El monto debe ser mayor que cero.");if(tasa==null||tasa.signum()<0||tasa.compareTo(new BigDecimal("100"))>0)throw new IllegalArgumentException("La tasa debe estar entre 0 y 100% anual.");if(plazo<=0||plazo>600)throw new IllegalArgumentException("El plazo debe estar entre 1 y 600 meses.");}
}
