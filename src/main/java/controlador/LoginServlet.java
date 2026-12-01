package controlador;

import dao.UsuarioDAO;
import dao.impl.UsuarioDAOImpl;
import excepciones.PersistenciaException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.Optional;
import modelo.Usuario;
import util.Seguridad;
import util.Sesion;

@WebServlet(name="LoginServlet",urlPatterns={"/login"})
public class LoginServlet extends HttpServlet{
    private static final long serialVersionUID=1L; private final UsuarioDAO usuarioDAO=new UsuarioDAOImpl();
    @Override protected void doGet(HttpServletRequest req,HttpServletResponse resp)throws ServletException,IOException{
        String accion=req.getParameter("accion");
        if("salir".equals(accion)){Usuario u=Sesion.actual(req);if(u!=null){try{usuarioDAO.registrarSalida(u.getId(),u.getNombreUsuario());}catch(PersistenciaException ignored){}}Sesion.cerrar(req);resp.sendRedirect(req.getContextPath()+"/login?salida=1");return;}
        if(Sesion.activa(req)){resp.sendRedirect(req.getContextPath()+"/tablero");return;}
        req.getRequestDispatcher("/login.jsp").forward(req,resp);
    }
    @Override protected void doPost(HttpServletRequest req,HttpServletResponse resp)throws ServletException,IOException{
        req.setCharacterEncoding("UTF-8");String nombre=req.getParameter("usuario");String clave=req.getParameter("contrasena");
        try{
            Optional<Usuario> encontrado=usuarioDAO.buscarPorNombre(nombre==null?"":nombre.trim().toLowerCase());
            if(encontrado.isEmpty()){req.setAttribute("error","Usuario o contraseña incorrectos.");req.getRequestDispatcher("/login.jsp").forward(req,resp);return;}
            Usuario u=encontrado.get();
            if(!u.isActivo()){req.setAttribute("error","La cuenta está desactivada. Contacte al administrador.");req.getRequestDispatcher("/login.jsp").forward(req,resp);return;}
            if(u.estaBloqueado(5)){req.setAttribute("error","La cuenta está bloqueada por intentos fallidos. Contacte al administrador.");req.getRequestDispatcher("/login.jsp").forward(req,resp);return;}
            char[] password=clave==null?new char[0]:clave.toCharArray();boolean valida=Seguridad.verificar(password,u.getSal(),u.getIteraciones(),u.getHuella());java.util.Arrays.fill(password,'\0');
            if(!valida){int intentos=usuarioDAO.registrarFallo(u.getId());req.setAttribute("error",intentos>=5?"La cuenta ha sido bloqueada por intentos fallidos.":"Usuario o contraseña incorrectos. Intentos: "+intentos+" de 5.");req.getRequestDispatcher("/login.jsp").forward(req,resp);return;}
            usuarioDAO.registrarAcceso(u.getId(),u.getNombreUsuario());Sesion.iniciar(req,u);req.getSession().setAttribute("usuario",u);resp.sendRedirect(req.getContextPath()+"/tablero");
        }catch(PersistenciaException e){throw new ServletException("No se pudo validar el acceso. Revise la conexión con SQL Server.",e);}
    }
}
