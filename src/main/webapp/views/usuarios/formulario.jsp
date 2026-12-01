<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="modelo.Usuario,modelo.enums.Rol,util.Web"%>
<%
    Usuario u = (Usuario) request.getAttribute("usuario");
    boolean edicion = u != null && u.getId() > 0;
    String titulo = edicion ? "Editar usuario" : "Registrar usuario";
    request.setAttribute("tituloPagina", titulo);
    String error = (String) request.getAttribute("error");
%>
<jsp:include page="/includes/header.jsp"/>
<jsp:include page="/includes/menu.jsp"/>
<div class="page-heading">
 <div><p class="eyebrow">ADMINISTRACIÓN</p><h1><%=titulo%></h1><p class="subtitle">Cuenta de acceso al sistema.</p></div>
</div>
<% if (error != null) { %><div class="alert alert-danger"><%=Web.esc(error)%></div><% } %>
<div class="panel form-panel"><form action="<%=request.getContextPath()%>/usuarios" method="post" class="row g-3">
<input type="hidden" name="accion" value="guardar">
<% if (edicion) { %><input type="hidden" name="usuario_id" value="<%=u.getId()%>"><% } %>
<div class="col-md-6"><label class="form-label">Nombre de usuario *</label>
 <input class="form-control" name="username" required minlength="4" maxlength="30" pattern="[a-z0-9._]{4,30}" value="<%=u == null ? "" : Web.esc(u.getNombreUsuario())%>">
 <div class="form-text">4 a 30 caracteres: minúsculas, números, punto o guion bajo.</div></div>
<div class="col-md-6"><label class="form-label">Nombre completo *</label><input class="form-control" name="nombre" required maxlength="100" value="<%=u == null ? "" : Web.esc(u.getNombreCompleto())%>"></div>
<div class="col-md-6"><label class="form-label">Rol *</label><select class="form-select" name="rol" required><option value="">Seleccione</option>
 <% for (Rol r : Rol.values()) { %><option value="<%=r.name()%>" <%=u != null && u.getRol() == r ? "selected" : ""%>><%=r.getDescripcion()%></option><% } %>
</select></div>
<div class="col-md-6"><label class="form-label">Estado</label><select class="form-select" name="activo"><option value="true">Activo</option><option value="false" <%=u != null && !u.isActivo() ? "selected" : ""%>>Inactivo</option></select></div>
<div class="col-md-6"><label class="form-label"><%=edicion ? "Nueva contraseña (dejar vacío para no cambiarla)" : "Contraseña inicial *"%></label><input class="form-control" type="password" name="password" minlength="8" <%=edicion ? "" : "required"%> autocomplete="new-password"></div>
<div class="col-md-6"><label class="form-label">Repetir contraseña</label><input class="form-control" type="password" name="password2" minlength="8" <%=edicion ? "" : "required"%> autocomplete="new-password"></div>
<div class="form-actions"><a class="btn btn-light" href="<%=request.getContextPath()%>/usuarios?accion=listar">Cancelar</a><button class="btn btn-primary" type="submit"><%=edicion ? "Guardar cambios" : "Guardar usuario"%></button></div>
</form></div>
<jsp:include page="/includes/footer.jsp"/>
