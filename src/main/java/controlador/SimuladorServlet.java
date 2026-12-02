package controlador;

import excepciones.CrediManagerException;
import excepciones.PersistenciaException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import modelo.TipoPrestamo;
import servicio.AmortizacionService;
import servicio.TipoPrestamoService;
import util.Formato;
import util.Web;

@WebServlet(name="SimuladorServlet",urlPatterns={"/simulador"})
public class SimuladorServlet extends HttpServlet{
    private static final long serialVersionUID=1L;
    private final TipoPrestamoService tipoService=new TipoPrestamoService();
    private final AmortizacionService amortizacion=new AmortizacionService();
    @Override protected void doGet(HttpServletRequest req,HttpServletResponse resp)throws ServletException,IOException{
        try{req.setAttribute("tipos",tipoService.listarActivos());req.getRequestDispatcher("/views/simulador.jsp").forward(req,resp);}
        catch(PersistenciaException e){throw new ServletException("No se pudieron cargar los tipos de préstamo.",e);}
    }
    @Override protected void doPost(HttpServletRequest req,HttpServletResponse resp)throws ServletException,IOException{
        req.setCharacterEncoding("UTF-8");
        try{
            int tipoId=Formato.aEntero(req.getParameter("tipoPrestamoId")); int plazo=Formato.aEntero(req.getParameter("plazoMeses"));
            BigDecimal monto=Formato.aDecimal(req.getParameter("monto"));
            TipoPrestamo tipo=tipoService.buscarPorId(tipoId).filter(TipoPrestamo::isActivo).orElseThrow(()->new IllegalArgumentException("Seleccione un tipo de préstamo activo."));
            if(monto==null||monto.compareTo(tipo.getMontoMinimo())<0||monto.compareTo(tipo.getMontoMaximo())>0)throw new IllegalArgumentException("El monto debe estar entre L "+tipo.getMontoMinimo()+" y L "+tipo.getMontoMaximo()+".");
            if(plazo<tipo.getPlazoMinimoMeses()||plazo>tipo.getPlazoMaximoMeses())throw new IllegalArgumentException("El plazo debe estar entre "+tipo.getPlazoMinimoMeses()+" y "+tipo.getPlazoMaximoMeses()+" meses.");
            req.setAttribute("tipoSeleccionado",tipo);req.setAttribute("montoSimulado",monto);req.setAttribute("plazoSimulado",plazo);
            req.setAttribute("cuotaSimulada",amortizacion.calcularCuota(monto,tipo.getTasaInteresAnual(),plazo));
            req.setAttribute("planSimulado",amortizacion.generarPlan(monto,tipo.getTasaInteresAnual(),plazo,LocalDate.now().plusMonths(1)));
        }catch(IllegalArgumentException|CrediManagerException e){req.setAttribute("error",e.getMessage());}
        try{req.setAttribute("tipos",tipoService.listarActivos());req.getRequestDispatcher("/views/simulador.jsp").forward(req,resp);}
        catch(PersistenciaException e){throw new ServletException("No se pudo completar el simulador.",e);}
    }
}
