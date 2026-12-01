package filtro;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.*;
import java.io.IOException;
import modelo.enums.Rol;
import util.Sesion;

/** Autenticación y autorización centralizada de rutas. */
@WebFilter(filterName="FiltroSesion",urlPatterns={"/*"})
public class FiltroSesion implements Filter {
    @Override public void doFilter(ServletRequest request,ServletResponse response,FilterChain chain)throws IOException,ServletException{
        HttpServletRequest req=(HttpServletRequest)request;HttpServletResponse resp=(HttpServletResponse)response;
        String uri=req.getRequestURI().substring(req.getContextPath().length());
        if(uri.isEmpty()||uri.equals("/")||uri.equals("/index.html")||uri.equals("/login")||uri.startsWith("/assets/")||uri.startsWith("/error/")||uri.startsWith("/views/errores/")||uri.equals("/favicon.ico")){chain.doFilter(request,response);return;}
        if(!Sesion.activa(req)){resp.sendRedirect(req.getContextPath()+"/login");return;}
        Rol[] permitidos=rolesPara(uri);
        if(permitidos!=null&&!Sesion.tieneRol(req,permitidos)){resp.setStatus(HttpServletResponse.SC_FORBIDDEN);req.getRequestDispatcher("/views/errores/acceso-denegado.jsp").forward(req,resp);return;}
        chain.doFilter(request,response);
    }
    private Rol[] rolesPara(String uri){
        if(uri.startsWith("/usuarios")||uri.startsWith("/tipos")||uri.startsWith("/views/usuarios/")||uri.startsWith("/views/tipos/"))return new Rol[]{Rol.ADMIN};
        if(uri.startsWith("/pagos")||uri.startsWith("/views/pagos/")||uri.startsWith("/views/reportes/"))return new Rol[]{Rol.ADMIN,Rol.CAJERO};
        if(uri.startsWith("/reportes"))return new Rol[]{Rol.ADMIN,Rol.CAJERO};
        if(uri.startsWith("/clientes")||uri.startsWith("/prestamos")||uri.startsWith("/simulador")||uri.startsWith("/garantias")||uri.startsWith("/views/clientes/")||uri.startsWith("/views/prestamos/")||uri.startsWith("/views/garantias/")||uri.startsWith("/views/simulador"))return new Rol[]{Rol.ADMIN,Rol.ASESOR};
        return null;
    }
}
