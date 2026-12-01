package controlador;

import excepciones.PersistenciaException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.Optional;
import modelo.Garantia;
import modelo.Fiador;
import modelo.Prestamo;
import modelo.enums.TipoGarantia;
import servicio.GarantiaService;
import servicio.FiadorService;
import dao.PrestamoDAO;
import dao.impl.PrestamoDAOImpl;
import util.Formato;
import util.Web;

@WebServlet(name="GarantiaServlet", urlPatterns={"/garantias"})
public class GarantiaServlet extends HttpServlet {
    private static final long serialVersionUID=1L;
    private final GarantiaService garantiaService=new GarantiaService();
    private final FiadorService fiadorService=new FiadorService();
    private final PrestamoDAO prestamoDAO=new PrestamoDAOImpl();

    @Override protected void doGet(HttpServletRequest req,HttpServletResponse resp)throws ServletException,IOException{
        req.setCharacterEncoding("UTF-8"); String accion=Web.param(req,"accion"); if(accion.isEmpty())accion="listar";
        try{
            int prestamoId=Formato.aEntero(req.getParameter("prestamoId"));
            if("editarGarantia".equals(accion)){
                Garantia g=garantiaService.buscar(Formato.aEntero(req.getParameter("id"))); prestamoId=g.getPrestamoId(); req.setAttribute("garantia",g);
            } else if("editarFiador".equals(accion)){
                Fiador f=fiadorService.buscar(Formato.aEntero(req.getParameter("id"))); prestamoId=f.getPrestamoId(); req.setAttribute("fiador",f);
            }
            req.setAttribute("prestamos",prestamoDAO.listar());
            if(prestamoId>0){
                Optional<Prestamo> p=prestamoDAO.buscarPorId(prestamoId);
                if(p.isEmpty()){resp.sendError(404,"No se encontró el préstamo.");return;}
                req.setAttribute("prestamo",p.get());
                req.setAttribute("garantias",garantiaService.listarPorPrestamo(prestamoId));
                req.setAttribute("fiadores",fiadorService.listarPorPrestamo(prestamoId));
            }
            req.setAttribute("tiposGarantia",TipoGarantia.values());
            req.setAttribute("accion",accion);
            req.getRequestDispatcher("/views/garantias/listar.jsp").forward(req,resp);
        }catch(IllegalArgumentException e){resp.sendError(400,e.getMessage());}
        catch(PersistenciaException e){throw new ServletException("No se pudieron cargar las garantías y fiadores.",e);}
    }
    @Override protected void doPost(HttpServletRequest req,HttpServletResponse resp)throws ServletException,IOException{
        req.setCharacterEncoding("UTF-8"); String accion=Web.param(req,"accion"); int prestamoId=Formato.aEntero(req.getParameter("prestamoId"));
        try{
            switch(accion){
                case "guardarGarantia":{
                    Garantia g=new Garantia(); g.setId(Formato.aEntero(req.getParameter("garantiaId"))); g.setPrestamoId(prestamoId);
                    g.setTipo(TipoGarantia.valueOf(Web.param(req,"tipo"))); g.setDescripcion(Web.param(req,"descripcion"));
                    g.setValorEstimado(new BigDecimal(Web.param(req,"valorEstimado"))); garantiaService.guardar(g); mensaje(req,"Garantía guardada correctamente.",false); break;
                }
                case "guardarFiador":{
                    Fiador f=new Fiador(); f.setId(Formato.aEntero(req.getParameter("fiadorId"))); f.setPrestamoId(prestamoId);
                    f.setIdentidad(Web.param(req,"identificacion")); f.setNombre(Web.param(req,"nombre")); f.setApellido(Web.param(req,"apellido"));
                    f.setTelefono(Web.param(req,"telefono")); f.setDireccion(Web.param(req,"direccion")); f.setParentesco(Web.param(req,"parentesco"));
                    String ingreso=Web.param(req,"ingresoMensual"); f.setIngresoMensual(ingreso.isEmpty()?BigDecimal.ZERO:new BigDecimal(ingreso));
                    fiadorService.guardar(f); mensaje(req,"Fiador guardado correctamente.",false); break;
                }
                case "desactivarGarantia": garantiaService.desactivar(Formato.aEntero(req.getParameter("id"))); mensaje(req,"Garantía desactivada.",false); break;
                case "desactivarFiador": fiadorService.desactivar(Formato.aEntero(req.getParameter("id"))); mensaje(req,"Fiador desactivado.",false); break;
                default: resp.sendError(400,"Acción no válida.");return;
            }
        }catch(IllegalArgumentException|PersistenciaException e){mensaje(req,e.getMessage(),true);}
        resp.sendRedirect(req.getContextPath()+"/garantias?prestamoId="+prestamoId);
    }
    private void mensaje(HttpServletRequest r,String t,boolean error){r.getSession().setAttribute(error?"errorGarantias":"mensajeGarantias",t);}
}
