package controlador;

import dao.UsuarioDAO;
import dao.impl.UsuarioDAOImpl;
import excepciones.PersistenciaException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import modelo.Usuario;
import util.Seguridad;
import util.Sesion;
import util.Validador;
import excepciones.ValidacionException;

@WebServlet(name="PerfilServlet",urlPatterns={"/perfil"})
public class PerfilServlet extends HttpServlet{
    private static final long serialVersionUID=1L;
    private final UsuarioDAO usuarioDAO=new UsuarioDAOImpl();
    @Override protected void doGet(HttpServletRequest req,HttpServletResponse resp)throws ServletException,IOException{
        Usuario actual=Sesion.actual(req); if(actual==null){resp.sendRedirect(req.getContextPath()+"/login");return;}
        try{Usuario u=usuarioDAO.buscarPorId(actual.getId()).orElseThrow(()->new IllegalArgumentException("No se encontró el usuario."));req.setAttribute("perfil",u);req.getRequestDispatcher("/views/perfil.jsp").forward(req,resp);}
        catch(PersistenciaException e){throw new ServletException("No se pudo cargar el perfil.",e);}
    }
    @Override protected void doPost(HttpServletRequest req,HttpServletResponse resp)throws ServletException,IOException{
        req.setCharacterEncoding("UTF-8"); Usuario actual=Sesion.actual(req); if(actual==null){resp.sendRedirect(req.getContextPath()+"/login");return;}
        try{
            Usuario u=usuarioDAO.buscarPorId(actual.getId()).orElseThrow(()->new IllegalArgumentException("No se encontró el usuario."));
            char[] actualClave=req.getParameter("contrasenaActual")==null?new char[0]:req.getParameter("contrasenaActual").toCharArray();
            char[] nueva=req.getParameter("nuevaContrasena")==null?new char[0]:req.getParameter("nuevaContrasena").toCharArray();
            String confirmar=req.getParameter("confirmarContrasena");
            if(!Seguridad.verificar(actualClave,u.getSal(),u.getIteraciones(),u.getHuella()))throw new IllegalArgumentException("La contraseña actual es incorrecta.");
            try{Validador.contrasena(nueva);}catch(ValidacionException e){throw new IllegalArgumentException(e.getMessage());}
            if(!new String(nueva).equals(confirmar))throw new IllegalArgumentException("La confirmación no coincide con la nueva contraseña.");
            String sal=Seguridad.nuevaSal();String hash=Seguridad.huella(nueva,sal,Seguridad.ITERACIONES);
            if(!usuarioDAO.cambiarContrasena(u.getId(),sal,hash,Seguridad.ITERACIONES))throw new IllegalArgumentException("No se pudo actualizar la contraseña.");
            req.getSession().setAttribute("mensajePerfil","Contraseña actualizada correctamente.");
            java.util.Arrays.fill(actualClave,'\0');java.util.Arrays.fill(nueva,'\0');
            resp.sendRedirect(req.getContextPath()+"/perfil");
        }catch(IllegalArgumentException|PersistenciaException e){req.setAttribute("error",e.getMessage());doGet(req,resp);}
    }
}
