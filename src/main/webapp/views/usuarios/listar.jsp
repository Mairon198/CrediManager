<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List,modelo.Usuario,util.Formato,util.Web"%>
<%
    request.setAttribute("tituloPagina", "Usuarios");
    List<Usuario> usuarios = (List<Usuario>) request.getAttribute("usuarios");
    String mensaje = (String) session.getAttribute("mensajeUsuarios");
    if (mensaje != null) session.removeAttribute("mensajeUsuarios");
    String ctx = request.getContextPath();
%>
<jsp:include page="/includes/header.jsp"/>
<jsp:include page="/includes/menu.jsp"/>
<div class="page-heading">
 <div><p class="eyebrow">ADMINISTRACIÓN</p><h1>Usuarios</h1><p class="subtitle">Administra las cuentas de acceso de CrediManager.</p></div>
</div>
<% if (mensaje != null) { %><div class="alert alert-success"><%=Web.esc(mensaje)%></div><% } %>

<div class="view-toolbar">
 <div class="view-description">Administración de cuentas y permisos de acceso.</div>
 <a class="btn btn-primary btn-sm px-3" href="<%=ctx%>/usuarios?accion=nuevo"><i class="bi bi-plus-lg me-1"></i>Nuevo usuario</a>
</div>
<div class="panel view-panel">
 <div class="table-responsive">
 <table class="table table-hover align-middle mb-0">
 <thead><tr><th>Usuario</th><th>Nombre completo</th><th>Rol</th><th>Último acceso</th><th>Intentos fallidos</th><th>Estado</th><th>Acciones</th></tr></thead>
 <tbody>
 <% if (usuarios == null || usuarios.isEmpty()) { %>
  <tr><td colspan="7" class="empty-state"><i class="bi bi-inbox"></i><strong>No hay usuarios</strong><span>Registra el primer usuario.</span></td></tr>
 <% } else { for (Usuario u : usuarios) { %>
  <tr>
   <td><strong><%=Web.esc(u.getNombreUsuario())%></strong></td>
   <td><%=Web.esc(u.getNombreCompleto())%></td>
   <td><%=u.getRol().getDescripcion()%></td>
   <td><%=u.getUltimoAcceso() == null ? "—" : Formato.fechaHora(u.getUltimoAcceso())%></td>
   <td><%=u.getIntentosFallidos()%><% if (u.estaBloqueado(5)) { %> <span class="badge bg-danger">Bloqueado</span><% } %></td>
   <td><span class="badge <%=u.isActivo() ? "bg-success" : "bg-secondary"%>"><%=u.isActivo() ? "Activo" : "Inactivo"%></span></td>
   <td class="text-nowrap">
    <a class="btn btn-sm btn-outline-primary" title="Editar" href="<%=ctx%>/usuarios?accion=editar&id=<%=u.getId()%>"><i class="bi bi-pencil"></i></a>
    <% if (u.getIntentosFallidos() > 0) { %>
    <form class="d-inline" method="post" action="<%=ctx%>/usuarios">
     <input type="hidden" name="accion" value="desbloquear"><input type="hidden" name="id" value="<%=u.getId()%>">
     <button class="btn btn-sm btn-outline-warning" title="Desbloquear" type="submit"><i class="bi bi-unlock"></i></button>
    </form>
    <% } %>
    <% if (u.isActivo()) { %>
    <form class="d-inline" method="post" action="<%=ctx%>/usuarios" onsubmit="return confirm('¿Desactivar este usuario?');">
     <input type="hidden" name="accion" value="desactivar"><input type="hidden" name="id" value="<%=u.getId()%>">
     <button class="btn btn-sm btn-outline-danger" title="Desactivar" type="submit"><i class="bi bi-person-x"></i></button>
    </form>
    <% } %>
   </td>
  </tr>
 <% } } %>
 </tbody>
 </table></div>
</div>
<jsp:include page="/includes/footer.jsp"/>
