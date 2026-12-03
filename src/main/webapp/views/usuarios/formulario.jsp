<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="modelo.Usuario,modelo.enums.Rol,util.Web"%>
<%
    Usuario u = (Usuario) request.getAttribute("usuario");
    boolean edicion = u != null && u.getId() > 0;
    String titulo = edicion ? "Editar usuario" : "Registrar usuario";
    request.setAttribute("tituloPagina", titulo);
    String error = (String) request.getAttribute("error");
    String ctx = request.getContextPath();
%>
<jsp:include page="/includes/header.jsp"/>
<jsp:include page="/includes/menu.jsp"/>

<div class="page-heading">
    <div>
        <p class="eyebrow">CONTROL DE ACCESO</p>
        <h1><%=Web.esc(titulo)%></h1>
        <p class="subtitle">Configura las credenciales y privilegios del operador dentro de CrediManager.</p>
    </div>
    <a class="btn btn-outline-secondary btn-sm px-3" href="<%=ctx%>/usuarios?accion=listar">
        <i class="bi bi-arrow-left me-1"></i> Volver a usuarios
    </a>
</div>

<% if (error != null) { %>
    <div class="alert alert-danger d-flex align-items-center gap-2">
        <i class="bi bi-exclamation-octagon-fill"></i><span><%=Web.esc(error)%></span>
    </div>
<% } %>

<div class="panel form-panel">
    <form action="<%=ctx%>/usuarios" method="post" class="row g-3">
        <input type="hidden" name="accion" value="guardar">
        <% if (edicion) { %>
            <input type="hidden" name="usuario_id" value="<%=u.getId()%>">
        <% } %>

        <div class="col-12"><div class="form-section-title">Datos de la cuenta y rol</div></div>

        <div class="col-md-6">
            <label class="form-label">Nombre de usuario *</label>
            <div class="input-group">
                <span class="input-group-text">@</span>
                <input class="form-control" name="username" required minlength="4" maxlength="30"
                       pattern="[a-z0-9._]{4,30}" placeholder="ej. asesor.juan"
                       value="<%=u == null ? "" : Web.esc(u.getNombreUsuario())%>">
            </div>
            <div class="form-text">4 a 30 caracteres: letras minúsculas, números, punto o guion bajo.</div>
        </div>

        <div class="col-md-6">
            <label class="form-label">Nombre completo *</label>
            <input class="form-control" name="nombre" required maxlength="100" placeholder="Ej. Juan Carlos Pineda"
                   value="<%=u == null ? "" : Web.esc(u.getNombreCompleto())%>">
        </div>

        <div class="col-md-6">
            <label class="form-label">Rol de permisos *</label>
            <select class="form-select" name="rol" required>
                <option value="">Seleccione un rol...</option>
                <% for (Rol r : Rol.values()) { %>
                    <option value="<%=r.name()%>" <%=u != null && u.getRol() == r ? "selected" : ""%>><%=r.getDescripcion()%></option>
                <% } %>
            </select>
        </div>

        <div class="col-md-6">
            <label class="form-label">Estado de la cuenta</label>
            <select class="form-select" name="activo">
                <option value="true">Activo</option>
                <option value="false" <%=u != null && !u.isActivo() ? "selected" : ""%>>Inactivo</option>
            </select>
        </div>

        <div class="col-12 mt-4"><div class="form-section-title">Credenciales de seguridad</div></div>

        <div class="col-md-6">
            <label class="form-label"><%=edicion ? "Nueva contraseña (opcional)" : "Contraseña inicial *"%></label>
            <input class="form-control" type="password" name="password" minlength="8"
                   <%=edicion ? "" : "required"%> autocomplete="new-password"
                   placeholder="<%=edicion ? "Dejar vacío para conservar la actual" : "Mínimo 8 caracteres"%>">
        </div>

        <div class="col-md-6">
            <label class="form-label">Confirmar contraseña <%=edicion ? "" : "*"%></label>
            <input class="form-control" type="password" name="password2" minlength="8"
                   <%=edicion ? "" : "required"%> autocomplete="new-password"
                   placeholder="Repite la contraseña">
        </div>

        <div class="form-actions">
            <a class="btn btn-outline-secondary" href="<%=ctx%>/usuarios?accion=listar">Cancelar</a>
            <button class="btn btn-primary" type="submit">
                <i class="bi bi-check2-circle me-1"></i> <%=edicion ? "Guardar cambios" : "Crear usuario"%>
            </button>
        </div>
    </form>
</div>
<jsp:include page="/includes/footer.jsp"/>
