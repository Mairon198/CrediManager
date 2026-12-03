package controlador;

import excepciones.PersistenciaException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import servicio.ReporteService;

@WebServlet(name="ReporteServlet",urlPatterns={"/reportes"})
public class ReporteServlet extends HttpServlet{
    private static final long serialVersionUID=1L; private final ReporteService service=new ReporteService();
    @Override protected void doGet(HttpServletRequest req,HttpServletResponse resp)throws ServletException,IOException{
        String accion=req.getParameter("accion");if(accion==null||accion.isBlank()){req.getRequestDispatcher("/views/reportes/index.jsp").forward(req,resp);return;}
        try{
            byte[] pdf;String nombre;
            switch(accion){
                case "cartera":pdf=service.generarCarteraPdf();nombre="reporte-cartera.pdf";break;
                case "mora":pdf=service.generarMoraPdf();nombre="reporte-mora.pdf";break;
                case "clientes":pdf=service.generarClientesConPrestamoPdf();nombre="reporte-clientes-con-prestamo.pdf";break;
                case "recibo":int id=Integer.parseInt(req.getParameter("id"));pdf=service.generarReciboPdf(id);nombre="recibo-pago-"+id+".pdf";break;
                default:resp.sendError(400,"Tipo de reporte no válido.");return;
            }
            resp.setContentType("application/pdf");resp.setHeader("Content-Disposition","inline; filename=\""+nombre+"\"");resp.setContentLength(pdf.length);resp.getOutputStream().write(pdf);
        }catch(IllegalArgumentException e){resp.sendError(400,e.getMessage());}
        catch(PersistenciaException e){throw new ServletException("No se pudo generar el reporte.",e);}
    }
}
